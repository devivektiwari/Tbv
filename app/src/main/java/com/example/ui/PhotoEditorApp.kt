package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.engine.ImageCompressor
import com.example.model.EditorTab
import com.example.ui.components.AddStickerDialog
import com.example.ui.components.AddTextDialog
import com.example.ui.components.AdjustPanel
import com.example.ui.components.CompressorPanel
import com.example.ui.components.CropRotatePanel
import com.example.ui.components.DoodlePanel
import com.example.ui.components.EditorBottomNavigation
import com.example.ui.components.EditorTopBar
import com.example.ui.components.ExportSaveDialog
import com.example.ui.components.FiltersPanel
import com.example.ui.components.InteractiveCanvas
import com.example.ui.components.TextStickerPanel
import com.example.ui.theme.SleekBackground
import com.example.ui.theme.SleekPrimary
import com.example.ui.theme.SleekSurface
import com.example.ui.theme.SleekTextPrimary
import kotlinx.coroutines.launch

@Composable
fun PhotoEditorApp(
    viewModel: PhotoEditorViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Media Photo Picker Launcher
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.loadFromUri(uri)
        }
    }

    // React to Toast messages
    LaunchedEffect(uiState.toastMessage) {
        uiState.toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(
                message = msg,
                duration = SnackbarDuration.Short
            )
            viewModel.dismissToast()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("photo_editor_screen"),
        containerColor = SleekBackground,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        topBar = {
            EditorTopBar(
                canUndo = uiState.canUndo,
                canRedo = uiState.canRedo,
                onUndo = { viewModel.undo() },
                onRedo = { viewModel.redo() },
                onReset = { viewModel.resetAll() },
                onPickImage = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onSelectSample = { sampleType ->
                    viewModel.loadSamplePhoto(sampleType)
                },
                onHoldCompare = { isComparing ->
                    viewModel.setComparingOriginal(isComparing)
                },
                onExport = {
                    viewModel.openExportDialog()
                }
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SleekSurface)
            ) {
                // Active Editing Tool Panel
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SleekSurface
                ) {
                    when (uiState.activeTab) {
                        EditorTab.ADJUST -> {
                            AdjustPanel(
                                adjustments = uiState.currentSnapshot.adjustments,
                                activeParam = uiState.activeAdjustParam,
                                onSelectParam = { viewModel.selectAdjustParam(it) },
                                onValueChange = { param, value -> viewModel.updateAdjustment(param, value) },
                                onSliderRelease = { viewModel.onAdjustmentSliderRelease() },
                                onResetCurrent = { viewModel.resetCurrentAdjustment() },
                                onResetAll = { viewModel.resetAllAdjustments() }
                            )
                        }
                        EditorTab.FILTERS -> {
                            FiltersPanel(
                                selectedFilter = uiState.currentSnapshot.filter,
                                onSelectFilter = { viewModel.selectFilter(it) }
                            )
                        }
                        EditorTab.CROP_TRANSFORM -> {
                            CropRotatePanel(
                                activeRatio = uiState.activeAspectRatio,
                                transformState = uiState.currentSnapshot.transform,
                                cropRect = uiState.currentSnapshot.cropRect,
                                onSelectRatio = { viewModel.setAspectRatio(it) },
                                onRotate90 = { viewModel.rotate90(it) },
                                onFlipHorizontal = { viewModel.flipHorizontal() },
                                onFlipVertical = { viewModel.flipVertical() },
                                onFineAngleChange = { viewModel.setFineAngle(it) },
                                onResetCrop = { viewModel.resetCrop() }
                            )
                        }
                        EditorTab.DOODLE -> {
                            DoodlePanel(
                                currentColorArgb = uiState.currentDoodleColor,
                                currentStrokeWidth = uiState.currentDoodleWidth,
                                isEraser = uiState.isDoodleEraser,
                                onColorSelected = { viewModel.setDoodleColor(it) },
                                onStrokeWidthChange = { viewModel.setDoodleWidth(it) },
                                onToggleEraser = { viewModel.setDoodleEraser(it) },
                                onClearDoodles = { viewModel.clearDoodles() }
                            )
                        }
                        EditorTab.TEXT_STICKER -> {
                            TextStickerPanel(
                                textOverlays = uiState.currentSnapshot.textOverlays,
                                stickers = uiState.currentSnapshot.stickers,
                                onOpenAddText = { viewModel.openAddTextDialog() },
                                onEditExistingText = { viewModel.openAddTextDialog(it) },
                                onRemoveText = { viewModel.removeTextOverlay(it) },
                                onOpenAddSticker = { viewModel.openAddStickerDialog() },
                                onRemoveSticker = { viewModel.removeSticker(it) }
                            )
                        }
                        EditorTab.COMPRESS -> {
                            CompressorPanel(
                                config = uiState.compressionConfig,
                                compressedPayload = uiState.compressionInfo,
                                onConfigChange = { viewModel.updateCompressionConfig(it) },
                                onApplyPreset = { viewModel.applyReductionPreset(it) },
                                onSetTargetKb = { viewModel.setTargetFileKb(it) },
                                onSetFormat = { viewModel.setCompressionFormat(it) },
                                onSetQuality = { viewModel.setCompressionQuality(it) },
                                onSetScalePercent = { viewModel.setCompressionScalePercent(it) }
                            )
                        }
                    }
                }

                // Bottom Tab Bar
                EditorBottomNavigation(
                    activeTab = uiState.activeTab,
                    onTabSelected = { viewModel.selectTab(it) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Interactive Photo Canvas
            InteractiveCanvas(
                originalBitmap = uiState.originalBitmap,
                previewBitmap = uiState.previewBitmap,
                compressedBitmap = uiState.compressedPreviewBitmap,
                activeTab = uiState.activeTab,
                cropRect = uiState.currentSnapshot.cropRect,
                isComparingOriginal = uiState.isComparingOriginal,
                inProgressStroke = uiState.inProgressStroke,
                currentDoodleColor = uiState.currentDoodleColor,
                currentDoodleWidth = uiState.currentDoodleWidth,
                textOverlays = uiState.currentSnapshot.textOverlays,
                stickers = uiState.currentSnapshot.stickers,
                onAddDoodlePoint = { viewModel.addDoodlePoint(it) },
                onFinishDoodleStroke = { viewModel.finishDoodleStroke() },
                onUpdateTextPosition = { id, x, y -> viewModel.updateTextPosition(id, x, y) },
                onRemoveText = { viewModel.removeTextOverlay(it) },
                onUpdateStickerPosition = { id, x, y -> viewModel.updateStickerPosition(id, x, y) },
                onRemoveSticker = { viewModel.removeSticker(it) }
            )

            // Loading / Processing Overlay
            if (uiState.isProcessing || uiState.isExporting) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(SleekSurface)
                            .padding(24.dp)
                    ) {
                        CircularProgressIndicator(
                            color = SleekPrimary,
                            strokeWidth = 3.dp
                        )
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 12.dp))
                        Text(
                            text = if (uiState.isExporting) "Compressing & Saving..." else "Processing image...",
                            color = SleekTextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }

    // Dialogs
    if (uiState.showAddTextDialog) {
        AddTextDialog(
            initialItem = uiState.editingTextItem,
            onDismiss = { viewModel.closeAddTextDialog() },
            onSaveText = { text, color, bg, size, bold ->
                viewModel.saveTextOverlay(text, color, bg, size, bold)
            }
        )
    }

    if (uiState.showAddStickerDialog) {
        AddStickerDialog(
            onDismiss = { viewModel.closeAddStickerDialog() },
            onSelectSticker = { symbol ->
                viewModel.addSticker(symbol)
            }
        )
    }

    if (uiState.showExportDialog) {
        ExportSaveDialog(
            config = uiState.compressionConfig,
            payload = uiState.compressionInfo,
            onDismiss = { viewModel.closeExportDialog() },
            onConfirmSave = { viewModel.exportAndSaveImage() },
            onShare = {
                scope.launch {
                    val payload = uiState.compressionInfo ?: return@launch
                    val file = ImageCompressor.writeToCache(context, payload.bytes, uiState.compressionConfig.format)
                    val shareUri = androidx.core.content.FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        file
                    )
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = uiState.compressionConfig.format.mimeType
                        putExtra(Intent.EXTRA_STREAM, shareUri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share Compressed Photo"))
                }
            }
        )
    }
}
