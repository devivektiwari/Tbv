package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.engine.ImageCompressor
import com.example.engine.ImageProcessor
import com.example.engine.SampleImageGenerator
import com.example.model.Adjustments
import com.example.model.AspectRatioOption
import com.example.model.CompressionConfig
import com.example.model.CropRect
import com.example.model.DoodleStroke
import com.example.model.EditorTab
import com.example.model.ExportFormat
import com.example.model.FilterType
import com.example.model.PhotoEditSnapshot
import com.example.model.ReductionPreset
import com.example.model.StickerOverlayItem
import com.example.model.TextOverlayItem
import com.example.model.TransformState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class EditorUiState(
    val originalBitmap: Bitmap? = null,
    val previewBitmap: Bitmap? = null,
    val compressedPreviewBitmap: Bitmap? = null,
    val currentSnapshot: PhotoEditSnapshot = PhotoEditSnapshot(),
    val activeTab: EditorTab = EditorTab.ADJUST,
    val activeAdjustParam: AdjustParam = AdjustParam.BRIGHTNESS,
    val activeAspectRatio: AspectRatioOption = AspectRatioOption.ORIGINAL,
    val currentDoodleColor: Int = 0xFF00E5FF.toInt(),
    val currentDoodleWidth: Float = 14f,
    val isDoodleEraser: Boolean = false,
    val inProgressStroke: List<Offset> = emptyList(),
    val compressionConfig: CompressionConfig = CompressionConfig(),
    val compressionInfo: ImageCompressor.CompressedPayload? = null,
    val isComparingOriginal: Boolean = false,
    val compareSplitPosition: Float = 0.5f,
    val isProcessing: Boolean = false,
    val isExporting: Boolean = false,
    val toastMessage: String? = null,
    val savedFileUri: Uri? = null,
    val showExportDialog: Boolean = false,
    val showAddTextDialog: Boolean = false,
    val showAddStickerDialog: Boolean = false,
    val editingTextItem: TextOverlayItem? = null,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false
)

enum class AdjustParam(val label: String, val min: Float, val max: Float, val unit: String = "") {
    BRIGHTNESS("Brightness", -100f, 100f),
    CONTRAST("Contrast", -100f, 100f),
    SATURATION("Saturation", -100f, 100f),
    WARMTH("Warmth", -100f, 100f),
    TINT("Tint", -100f, 100f),
    EXPOSURE("Exposure", -100f, 100f),
    VIGNETTE("Vignette", 0f, 100f),
    HUE("Hue Shift", -180f, 180f, "°")
}

class PhotoEditorViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(EditorUiState())
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    private val undoStack = ArrayDeque<PhotoEditSnapshot>()
    private val redoStack = ArrayDeque<PhotoEditSnapshot>()

    private var renderJob: Job? = null
    private var compressionJob: Job? = null

    init {
        // Load initial rich sample image so user has instant playground
        loadSamplePhoto(SampleImageGenerator.SampleType.SUNSET_PEAKS)
    }

    fun loadSamplePhoto(type: SampleImageGenerator.SampleType) {
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true) }
            val bitmap = withContext(Dispatchers.Default) {
                SampleImageGenerator.generateSampleBitmap(type, 1280, 960)
            }
            undoStack.clear()
            redoStack.clear()
            val initialSnapshot = PhotoEditSnapshot()
            _uiState.update {
                it.copy(
                    originalBitmap = bitmap,
                    currentSnapshot = initialSnapshot,
                    previewBitmap = bitmap,
                    canUndo = false,
                    canRedo = false,
                    isProcessing = false,
                    toastMessage = "Loaded ${type.label}"
                )
            }
            updatePreviewAndCompression()
        }
    }

    fun loadFromUri(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true) }
            try {
                val context = getApplication<Application>()
                val bitmap = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        // Decode with sample size if oversized
                        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                        BitmapFactory.decodeStream(stream, null, options)
                        val maxDim = 2560
                        var sampleSize = 1
                        while ((options.outWidth / sampleSize) > maxDim || (options.outHeight / sampleSize) > maxDim) {
                            sampleSize *= 2
                        }
                        options.inJustDecodeBounds = false
                        options.inSampleSize = sampleSize
                        options.inPreferredConfig = Bitmap.Config.ARGB_8888

                        context.contentResolver.openInputStream(uri)?.use { stream2 ->
                            BitmapFactory.decodeStream(stream2, null, options)
                        }
                    }
                }

                if (bitmap != null) {
                    undoStack.clear()
                    redoStack.clear()
                    val initialSnapshot = PhotoEditSnapshot()
                    _uiState.update {
                        it.copy(
                            originalBitmap = bitmap,
                            currentSnapshot = initialSnapshot,
                            previewBitmap = bitmap,
                            canUndo = false,
                            canRedo = false,
                            isProcessing = false,
                            toastMessage = "Image imported (${bitmap.width}x${bitmap.height})"
                        )
                    }
                    updatePreviewAndCompression()
                } else {
                    _uiState.update { it.copy(isProcessing = false, toastMessage = "Failed to load image") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isProcessing = false, toastMessage = "Error: ${e.message}") }
            }
        }
    }

    fun selectTab(tab: EditorTab) {
        _uiState.update { it.copy(activeTab = tab) }
        if (tab == EditorTab.COMPRESS) {
            triggerCompressionUpdate()
        }
    }

    fun selectAdjustParam(param: AdjustParam) {
        _uiState.update { it.copy(activeAdjustParam = param) }
    }

    fun updateAdjustment(param: AdjustParam, value: Float) {
        val current = _uiState.value.currentSnapshot.adjustments
        val updated = when (param) {
            AdjustParam.BRIGHTNESS -> current.copy(brightness = value)
            AdjustParam.CONTRAST -> current.copy(contrast = value)
            AdjustParam.SATURATION -> current.copy(saturation = value)
            AdjustParam.WARMTH -> current.copy(warmth = value)
            AdjustParam.TINT -> current.copy(tint = value)
            AdjustParam.EXPOSURE -> current.copy(exposure = value)
            AdjustParam.VIGNETTE -> current.copy(vignette = value)
            AdjustParam.HUE -> current.copy(hue = value)
        }
        updateSnapshotSilently(_uiState.value.currentSnapshot.copy(adjustments = updated))
    }

    fun onAdjustmentSliderRelease() {
        pushUndoState(_uiState.value.currentSnapshot)
    }

    fun resetCurrentAdjustment() {
        val current = _uiState.value.currentSnapshot.adjustments
        val updated = when (_uiState.value.activeAdjustParam) {
            AdjustParam.BRIGHTNESS -> current.copy(brightness = 0f)
            AdjustParam.CONTRAST -> current.copy(contrast = 0f)
            AdjustParam.SATURATION -> current.copy(saturation = 0f)
            AdjustParam.WARMTH -> current.copy(warmth = 0f)
            AdjustParam.TINT -> current.copy(tint = 0f)
            AdjustParam.EXPOSURE -> current.copy(exposure = 0f)
            AdjustParam.VIGNETTE -> current.copy(vignette = 0f)
            AdjustParam.HUE -> current.copy(hue = 0f)
        }
        applySnapshot(_uiState.value.currentSnapshot.copy(adjustments = updated))
    }

    fun resetAllAdjustments() {
        applySnapshot(_uiState.value.currentSnapshot.copy(adjustments = Adjustments()))
    }

    fun selectFilter(filter: FilterType) {
        applySnapshot(_uiState.value.currentSnapshot.copy(filter = filter))
    }

    fun rotate90(clockwise: Boolean = true) {
        val curRot = _uiState.value.currentSnapshot.transform.rotationDegrees
        val newRot = if (clockwise) (curRot + 90) % 360 else (curRot + 270) % 360
        val updatedTransform = _uiState.value.currentSnapshot.transform.copy(rotationDegrees = newRot)
        applySnapshot(_uiState.value.currentSnapshot.copy(transform = updatedTransform))
    }

    fun setFineAngle(angle: Float) {
        val updatedTransform = _uiState.value.currentSnapshot.transform.copy(fineAngle = angle)
        updateSnapshotSilently(_uiState.value.currentSnapshot.copy(transform = updatedTransform))
    }

    fun flipHorizontal() {
        val cur = _uiState.value.currentSnapshot.transform.flipHorizontal
        val updatedTransform = _uiState.value.currentSnapshot.transform.copy(flipHorizontal = !cur)
        applySnapshot(_uiState.value.currentSnapshot.copy(transform = updatedTransform))
    }

    fun flipVertical() {
        val cur = _uiState.value.currentSnapshot.transform.flipVertical
        val updatedTransform = _uiState.value.currentSnapshot.transform.copy(flipVertical = !cur)
        applySnapshot(_uiState.value.currentSnapshot.copy(transform = updatedTransform))
    }

    fun setAspectRatio(option: AspectRatioOption) {
        _uiState.update { it.copy(activeAspectRatio = option) }
        val original = _uiState.value.originalBitmap ?: return
        val crop = when (option) {
            AspectRatioOption.FREE, AspectRatioOption.ORIGINAL -> CropRect()
            else -> {
                val targetRatio = option.ratio ?: 1f
                val imgRatio = original.width.toFloat() / original.height.toFloat()
                if (imgRatio > targetRatio) {
                    // Image is wider than target ratio: crop sides
                    val visibleWidthFraction = (targetRatio / imgRatio).coerceIn(0.1f, 1f)
                    val sideCut = (1f - visibleWidthFraction) / 2f
                    CropRect(left = sideCut, top = 0f, right = 1f - sideCut, bottom = 1f)
                } else {
                    // Image is taller than target ratio: crop top/bottom
                    val visibleHeightFraction = (imgRatio / targetRatio).coerceIn(0.1f, 1f)
                    val vCut = (1f - visibleHeightFraction) / 2f
                    CropRect(left = 0f, top = vCut, right = 1f, bottom = 1f - vCut)
                }
            }
        }
        applySnapshot(_uiState.value.currentSnapshot.copy(cropRect = crop))
    }

    fun setCropRect(cropRect: CropRect) {
        applySnapshot(_uiState.value.currentSnapshot.copy(cropRect = cropRect))
    }

    fun resetCrop() {
        _uiState.update { it.copy(activeAspectRatio = AspectRatioOption.ORIGINAL) }
        applySnapshot(_uiState.value.currentSnapshot.copy(cropRect = CropRect(), transform = TransformState()))
    }

    // --- Doodle Brush ---
    fun setDoodleColor(colorArgb: Int) {
        _uiState.update { it.copy(currentDoodleColor = colorArgb, isDoodleEraser = false) }
    }

    fun setDoodleWidth(width: Float) {
        _uiState.update { it.copy(currentDoodleWidth = width) }
    }

    fun setDoodleEraser(isEraser: Boolean) {
        _uiState.update { it.copy(isDoodleEraser = isEraser) }
    }

    fun addDoodlePoint(normPoint: Offset) {
        _uiState.update {
            it.copy(inProgressStroke = it.inProgressStroke + normPoint)
        }
    }

    fun finishDoodleStroke() {
        val points = _uiState.value.inProgressStroke
        if (points.size >= 2) {
            val stroke = DoodleStroke(
                points = points,
                colorArgb = _uiState.value.currentDoodleColor,
                strokeWidthPx = _uiState.value.currentDoodleWidth,
                isEraser = _uiState.value.isDoodleEraser
            )
            val updatedStrokes = _uiState.value.currentSnapshot.strokes + stroke
            applySnapshot(_uiState.value.currentSnapshot.copy(strokes = updatedStrokes))
        }
        _uiState.update { it.copy(inProgressStroke = emptyList()) }
    }

    fun clearDoodles() {
        applySnapshot(_uiState.value.currentSnapshot.copy(strokes = emptyList()))
    }

    // --- Text & Sticker Overlays ---
    fun openAddTextDialog(existingItem: TextOverlayItem? = null) {
        _uiState.update { it.copy(showAddTextDialog = true, editingTextItem = existingItem) }
    }

    fun closeAddTextDialog() {
        _uiState.update { it.copy(showAddTextDialog = false, editingTextItem = null) }
    }

    fun saveTextOverlay(text: String, colorArgb: Int, bgArgb: Int?, fontSize: Float, isBold: Boolean) {
        val currentList = _uiState.value.currentSnapshot.textOverlays.toMutableList()
        val existing = _uiState.value.editingTextItem

        if (existing != null) {
            val idx = currentList.indexOfFirst { it.id == existing.id }
            if (idx != -1) {
                currentList[idx] = existing.copy(
                    text = text,
                    colorArgb = colorArgb,
                    bgArgb = bgArgb,
                    fontSizeSp = fontSize,
                    isBold = isBold
                )
            }
        } else {
            currentList.add(
                TextOverlayItem(
                    text = text,
                    colorArgb = colorArgb,
                    bgArgb = bgArgb,
                    fontSizeSp = fontSize,
                    isBold = isBold,
                    normalizedX = 0.5f,
                    normalizedY = 0.4f + (currentList.size * 0.1f)
                )
            )
        }
        applySnapshot(_uiState.value.currentSnapshot.copy(textOverlays = currentList))
        closeAddTextDialog()
    }

    fun updateTextPosition(id: String, newNormX: Float, newNormY: Float) {
        val currentList = _uiState.value.currentSnapshot.textOverlays.map {
            if (it.id == id) it.copy(normalizedX = newNormX.coerceIn(0.05f, 0.95f), normalizedY = newNormY.coerceIn(0.05f, 0.95f)) else it
        }
        updateSnapshotSilently(_uiState.value.currentSnapshot.copy(textOverlays = currentList))
    }

    fun removeTextOverlay(id: String) {
        val currentList = _uiState.value.currentSnapshot.textOverlays.filterNot { it.id == id }
        applySnapshot(_uiState.value.currentSnapshot.copy(textOverlays = currentList))
    }

    fun openAddStickerDialog() {
        _uiState.update { it.copy(showAddStickerDialog = true) }
    }

    fun closeAddStickerDialog() {
        _uiState.update { it.copy(showAddStickerDialog = false) }
    }

    fun addSticker(symbol: String) {
        val currentList = _uiState.value.currentSnapshot.stickers + StickerOverlayItem(
            symbol = symbol,
            normalizedX = 0.5f,
            normalizedY = 0.5f
        )
        applySnapshot(_uiState.value.currentSnapshot.copy(stickers = currentList))
        closeAddStickerDialog()
    }

    fun updateStickerPosition(id: String, newNormX: Float, newNormY: Float) {
        val currentList = _uiState.value.currentSnapshot.stickers.map {
            if (it.id == id) it.copy(normalizedX = newNormX.coerceIn(0.05f, 0.95f), normalizedY = newNormY.coerceIn(0.05f, 0.95f)) else it
        }
        updateSnapshotSilently(_uiState.value.currentSnapshot.copy(stickers = currentList))
    }

    fun removeSticker(id: String) {
        val currentList = _uiState.value.currentSnapshot.stickers.filterNot { it.id == id }
        applySnapshot(_uiState.value.currentSnapshot.copy(stickers = currentList))
    }

    // --- Size Reduction & Compression Studio ---
    fun updateCompressionConfig(config: CompressionConfig) {
        _uiState.update { it.copy(compressionConfig = config) }
        triggerCompressionUpdate()
    }

    fun applyReductionPreset(preset: ReductionPreset) {
        val newConfig = _uiState.value.compressionConfig.copy(
            scalePercent = preset.scalePercent,
            quality = preset.quality,
            targetKb = null
        )
        _uiState.update { it.copy(compressionConfig = newConfig) }
        triggerCompressionUpdate()
    }

    fun setTargetFileKb(targetKb: Int?) {
        val newConfig = _uiState.value.compressionConfig.copy(targetKb = targetKb)
        _uiState.update { it.copy(compressionConfig = newConfig) }
        triggerCompressionUpdate()
    }

    fun setCompressionFormat(format: ExportFormat) {
        val newConfig = _uiState.value.compressionConfig.copy(format = format)
        _uiState.update { it.copy(compressionConfig = newConfig) }
        triggerCompressionUpdate()
    }

    fun setCompressionQuality(quality: Int) {
        val newConfig = _uiState.value.compressionConfig.copy(quality = quality, targetKb = null)
        _uiState.update { it.copy(compressionConfig = newConfig) }
        triggerCompressionUpdate()
    }

    fun setCompressionScalePercent(scale: Int) {
        val newConfig = _uiState.value.compressionConfig.copy(scalePercent = scale, targetKb = null)
        _uiState.update { it.copy(compressionConfig = newConfig) }
        triggerCompressionUpdate()
    }

    private fun triggerCompressionUpdate() {
        compressionJob?.cancel()
        compressionJob = viewModelScope.launch {
            delay(120) // debounce
            val source = _uiState.value.previewBitmap ?: return@launch
            val payload = ImageCompressor.compressBitmap(source, _uiState.value.compressionConfig)
            _uiState.update {
                it.copy(
                    compressionInfo = payload,
                    compressedPreviewBitmap = payload.bitmap
                )
            }
        }
    }

    // --- Compare Original Gesture ---
    fun setComparingOriginal(isComparing: Boolean) {
        _uiState.update { it.copy(isComparingOriginal = isComparing) }
    }

    fun setCompareSplitPosition(split: Float) {
        _uiState.update { it.copy(compareSplitPosition = split.coerceIn(0f, 1f)) }
    }

    // --- Undo / Redo / Snapshot Pipeline ---
    private fun applySnapshot(newSnapshot: PhotoEditSnapshot) {
        pushUndoState(_uiState.value.currentSnapshot)
        _uiState.update {
            it.copy(
                currentSnapshot = newSnapshot,
                canUndo = true,
                canRedo = false
            )
        }
        redoStack.clear()
        updatePreviewAndCompression()
    }

    private fun updateSnapshotSilently(newSnapshot: PhotoEditSnapshot) {
        _uiState.update { it.copy(currentSnapshot = newSnapshot) }
        updatePreviewAndCompression()
    }

    private fun pushUndoState(state: PhotoEditSnapshot) {
        undoStack.addLast(state)
        if (undoStack.size > 30) undoStack.removeFirst()
    }

    fun undo() {
        if (undoStack.isEmpty()) return
        val prev = undoStack.removeLast()
        redoStack.addLast(_uiState.value.currentSnapshot)
        _uiState.update {
            it.copy(
                currentSnapshot = prev,
                canUndo = undoStack.isNotEmpty(),
                canRedo = true
            )
        }
        updatePreviewAndCompression()
    }

    fun redo() {
        if (redoStack.isEmpty()) return
        val next = redoStack.removeLast()
        undoStack.addLast(_uiState.value.currentSnapshot)
        _uiState.update {
            it.copy(
                currentSnapshot = next,
                canUndo = true,
                canRedo = redoStack.isNotEmpty()
            )
        }
        updatePreviewAndCompression()
    }

    fun resetAll() {
        applySnapshot(PhotoEditSnapshot())
        _uiState.update { it.copy(toastMessage = "All edits reset to original") }
    }

    private fun updatePreviewAndCompression() {
        renderJob?.cancel()
        renderJob = viewModelScope.launch {
            val orig = _uiState.value.originalBitmap ?: return@launch
            val snapshot = _uiState.value.currentSnapshot
            val processed = withContext(Dispatchers.Default) {
                ImageProcessor.processFullBitmap(orig, snapshot)
            }
            _uiState.update { it.copy(previewBitmap = processed) }
            triggerCompressionUpdate()
        }
    }

    // --- Export & Save ---
    fun openExportDialog() {
        _uiState.update { it.copy(showExportDialog = true) }
    }

    fun closeExportDialog() {
        _uiState.update { it.copy(showExportDialog = false) }
    }

    fun exportAndSaveImage() {
        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true) }
            try {
                val orig = _uiState.value.originalBitmap ?: return@launch
                val snapshot = _uiState.value.currentSnapshot
                val config = _uiState.value.compressionConfig

                val finalBitmap = withContext(Dispatchers.Default) {
                    ImageProcessor.processFullBitmap(
                        orig,
                        snapshot,
                        targetScalePercent = config.scalePercent,
                        customWidth = config.customWidth,
                        customHeight = config.customHeight
                    )
                }

                val payload = ImageCompressor.compressBitmap(finalBitmap, config)
                val context = getApplication<Application>()
                val result = ImageCompressor.saveImageToGallery(context, payload.bytes, config.format)

                result.onSuccess { uri ->
                    _uiState.update {
                        it.copy(
                            isExporting = false,
                            savedFileUri = uri,
                            showExportDialog = false,
                            toastMessage = "Saved to Gallery! Size: ${ImageCompressor.formatFileSize(payload.bytes.size.toLong())} (Saved ${payload.info.savingsPercent}%)"
                        )
                    }
                }.onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isExporting = false,
                            toastMessage = "Save failed: ${err.localizedMessage}"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isExporting = false,
                        toastMessage = "Error: ${e.message}"
                    )
                }
            }
        }
    }

    fun dismissToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }
}
