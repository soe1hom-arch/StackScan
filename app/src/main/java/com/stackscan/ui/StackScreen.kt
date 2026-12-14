/*
 * Copyright (C) 2026 soe1hom-arch (https://github.com/soe1hom-arch)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.stackscan.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.stackscan.R
import com.stackscan.processing.BitmapLoader
import com.stackscan.processing.ImageStacker
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun StackScreen(
    viewModel: StackViewModel,
    onPickImages: () -> Unit,
    onPickDarkFrames: () -> Unit,
    onPickFlatFrames: () -> Unit,
) {
    val state by viewModel.ui.collectAsStateWithLifecycle()
    val context = LocalContext.current

    if (state.settingsOpen) {
        SettingsScreen(
            onBack = viewModel::closeSettings,
            state = state,
            onModeChange = viewModel::onModeChange,
            onAlgorithmChange = viewModel::onAlgorithmChange,
            onQualityChange = viewModel::onQualityChange,
            onUpscaleChange = viewModel::onUpscaleChange,
            onSharpenChange = viewModel::onSharpenStrengthChange,
            onVignetteCorrectionChange = viewModel::onVignetteCorrectionChange,
            onVignetteStrengthChange = viewModel::onVignetteStrengthChange,
            onLprChange = viewModel::onLprChange,
            onLprStrengthChange = viewModel::onLprStrengthChange,
            onSkyBrightnessChange = viewModel::onSkyBrightnessChange,
            onSaveTiffChange = viewModel::onSaveTiffChange,
            onAutoBrightnessChange = viewModel::onAutoBrightnessChange,
            onMergePixelsChange = viewModel::onMergePixelsChange,
            onHdrChange = viewModel::onHdrChange,
            onResetAlgorithm = viewModel::resetAlgorithmSettings,
            onResetCorrection = viewModel::resetCorrectionSettings,
            onResetOutput = viewModel::resetOutputSettings,
            onPresetChange = viewModel::onPresetChange,
            onApplyCustomPreset = viewModel::applyCustomPreset,
            onDeleteCustomPreset = viewModel::deleteCustomPreset,
            onSaveCustomPreset = viewModel::saveCurrentAsPreset,
            onKappaChange = viewModel::onKappaChange,
            onKappaPassesChange = viewModel::onKappaPassesChange,
            onExposureNormalizeChange = viewModel::onExposureNormalizeChange,
            onRemoveHotPixelsChange = viewModel::onRemoveHotPixelsChange,
            onEnhanceStarColorChange = viewModel::onEnhanceStarColorChange,
            onStarColorStrengthChange = viewModel::onStarColorStrengthChange,
            onFreezeGroundChange = viewModel::onFreezeGroundChange,
            onHorizonFractionChange = viewModel::onHorizonFractionChange,
            onAutoSkyMaskChange = viewModel::onAutoSkyMaskChange,
            onDarkSceneChange = viewModel::onDarkSceneChange,
            onWbTemperatureChange = viewModel::onWbTemperatureChange,
            onColorSpaceChange = viewModel::onColorSpaceChange,
        )
        return
    }

    var menuOpen by remember { mutableStateOf(false) }
    var showGuide by remember { mutableStateOf(false) }
    var showLicense by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }

    if (showGuide) {
        GuideDialog(onDismiss = { showGuide = false })
    }
    if (showLicense) {
        AboutDialog(onDismiss = { showLicense = false })
    }
    if (showHistory) {
        HistoryDialog(
            entries = state.history,
            onOpen = { entry ->
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(Uri.parse(entry.uri), "image/*")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                try {
                    context.startActivity(intent)
                } catch (_: Throwable) {
                    // Viewer eksternal tidak tersedia — biarkan dialog tetap terbuka.
                }
            },
            onRemove = viewModel::removeHistoryEntry,
            onClear = viewModel::clearHistory,
            onDismiss = { showHistory = false },
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF22315E), Color(0xFF0B1022)),
                                    ),
                                )
                                .border(1.dp, Color(0x4477D2FF), RoundedCornerShape(11.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painterResource(R.drawable.ic_frame_stack),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text("StackScan", fontWeight = FontWeight.Bold)
                            Text(
                                "Stacking foto: serangga, makro, astro",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
                actions = {
                    TextButton(onClick = viewModel::openSettings) {
                        Text("Setelan", fontWeight = FontWeight.SemiBold)
                    }
                    Box {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(
                                painterResource(R.drawable.ic_more),
                                contentDescription = "Menu lainnya",
                            )
                        }
                        DropdownMenu(
                            expanded = menuOpen,
                            onDismissRequest = { menuOpen = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text("Riwayat hasil") },
                                onClick = {
                                    menuOpen = false
                                    showHistory = true
                                },
                                leadingIcon = {
                                    Icon(painterResource(R.drawable.ic_layers), contentDescription = null)
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Panduan singkat") },
                                onClick = {
                                    menuOpen = false
                                    showGuide = true
                                },
                                leadingIcon = {
                                    Icon(painterResource(R.drawable.ic_info), contentDescription = null)
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Tentang & lisensi") },
                                onClick = {
                                    menuOpen = false
                                    showLicense = true
                                },
                                leadingIcon = {
                                    Icon(painterResource(R.drawable.ic_info), contentDescription = null)
                                },
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            PickSection(
                hasPhotos = state.selectedUris.isNotEmpty(),
                onPickImages = onPickImages,
            )

            if (state.selectedUris.isNotEmpty()) {
                PhotoSection(
                    uris = state.selectedUris,
                    onRemove = viewModel::removePhoto,
                    onClear = viewModel::clearPhotos,
                )
                CalibrationFrameCard(
                    title = "Dark frames (opsional)",
                    count = state.darkFrameUris.size,
                    activeText = "${state.darkFrameUris.size} foto gelap dipilih — noise sensor dikurangi sebelum stacking.",
                    emptyText = "Foto gelap (lensa tertutup) untuk mengurangi noise sensor — disarankan untuk astro.",
                    onPick = onPickDarkFrames,
                    onClear = viewModel::clearDarkFrames,
                )
                CalibrationFrameCard(
                    title = "Flat frames (opsional)",
                    count = state.flatFrameUris.size,
                    activeText = "${state.flatFrameUris.size} foto flat dipilih — vignette lensa dikoreksi sebelum stacking.",
                    emptyText = "Foto flat (bidik permukaan terang merata) untuk koreksi vignette lensa — disarankan untuk astro.",
                    onPick = onPickFlatFrames,
                    onClear = viewModel::clearFlatFrames,
                )
            } else {
                EmptyStateCard()
            }

            state.warning?.let { warning -> WarningCard(warning, viewModel::dismissWarning) }

            SettingsSummaryCard(
                state = state,
                onOpenSettings = viewModel::openSettings,
            )

            Button(
                onClick = { viewModel.startStacking(context) },
                enabled = state.selectedUris.size >= 2 && !state.isProcessing,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
            ) {
                Text(
                    if (state.isProcessing) "Memproses..." else "Stack & Simpan",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            if (state.isProcessing) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        LinearProgressIndicator(
                            progress = { state.progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                state.progressLabel,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(
                                onClick = { viewModel.cancelStacking(context) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            ) {
                                Text("Batalkan")
                            }
                        }
                        Text(
                            "Proses berjalan di latar belakang — boleh keluar dari aplikasi; " +
                                "notifikasi memberi tahu saat selesai.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            state.error?.let { error -> ErrorCard(error, viewModel::dismissError) }

            state.resultUri?.let { uri ->
                ResultCard(
                    uri = uri,
                    usedFrames = state.usedFrames,
                    isAlignOnly = state.algorithm == StackAlgorithm.ALIGN,
                    width = state.resultWidth,
                    height = state.resultHeight,
                    sizeBytes = state.resultSizeBytes,
                    processingMillis = state.processingMillis,
                    tiffUri = state.tiffUri,
                    onRestart = viewModel::clearPhotos,
                )
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun PickSection(hasPhotos: Boolean, onPickImages: () -> Unit) {
    OutlinedButton(
        onClick = onPickImages,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
    ) {
        Icon(painterResource(R.drawable.ic_add), contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(
            if (hasPhotos) "Tambah Foto" else "Pilih Foto",
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun PhotoSection(uris: List<Uri>, onRemove: (Int) -> Unit, onClear: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "${uris.size} foto dipilih",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    if (uris.size > ImageStacker.MAX_FRAMES) {
                        Text(
                            "Mode Pro: ${uris.size} frame diproses streaming (lebih lama, lebih bersih)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
                TextButton(
                    onClick = onClear,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                ) { Text("Bersihkan") }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                itemsIndexed(uris) { index, uri ->
                    ThumbnailItem(index = index, uri = uri, onRemove = { onRemove(index) })
                }
            }
        }
    }
}

@Composable
private fun CalibrationFrameCard(
    title: String,
    count: Int,
    activeText: String,
    emptyText: String,
    onPick: () -> Unit,
    onClear: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (count > 0) {
                        TextButton(
                            onClick = onClear,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        ) { Text("Hapus") }
                    }
                    TextButton(
                        onClick = onPick,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    ) { Text(if (count > 0) "Tambah" else "Pilih", fontWeight = FontWeight.SemiBold) }
                }
            }
            Text(
                if (count > 0) activeText else emptyText,
                style = MaterialTheme.typography.bodySmall,
                color = if (count > 0) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
    }
}

@Composable
private fun ThumbnailItem(index: Int, uri: Uri, onRemove: () -> Unit) {
    val context = LocalContext.current
    val thumb by produceState<ImageBitmap?>(null, uri) {
        value = withContext(Dispatchers.IO) {
            try {
                BitmapLoader.loadBitmap(context, uri, 192).asImageBitmap()
            } catch (_: Throwable) {
                null
            }
        }
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Box {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                thumb?.let {
                    Image(
                        bitmap = it,
                        contentDescription = "Foto ${index + 1}",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                }
            }
            IconButton(
                onClick = onRemove,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(2.dp)
                    .size(24.dp)
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f), CircleShape),
            ) {
                Icon(
                    painterResource(R.drawable.ic_delete),
                    contentDescription = "Hapus foto ${index + 1}",
                    modifier = Modifier.size(15.dp),
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }
        Text(
            "${index + 1}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun EmptyStateCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
    ) {
        Row(
            Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                painterResource(R.drawable.ic_info),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                "Belum ada foto. Pilih minimal 2 foto dari scene yang sama — 17+ foto otomatis Mode Pro streaming (tanpa batas).",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun WarningCard(warning: String, onDismiss: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
    ) {
        Row(
            Modifier.padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                painterResource(R.drawable.ic_warning),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            Text(
                warning,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.weight(1f),
            )
            TextButton(
                onClick = onDismiss,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Text("Tutup", color = MaterialTheme.colorScheme.onTertiaryContainer)
            }
        }
    }
}

@Composable
private fun ErrorCard(error: String, onDismiss: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                error,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
            TextButton(
                onClick = onDismiss,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Text("Tutup", color = MaterialTheme.colorScheme.onErrorContainer, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun ResultCard(
    uri: Uri,
    usedFrames: Int,
    isAlignOnly: Boolean,
    width: Int,
    height: Int,
    sizeBytes: Long,
    processingMillis: Long,
    tiffUri: Uri?,
    onRestart: () -> Unit,
) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(null, uri) {
        value = withContext(Dispatchers.IO) {
            try {
                BitmapLoader.loadBitmap(context, uri, 1600).asImageBitmap()
            } catch (_: Throwable) {
                null
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painterResource(R.drawable.ic_check_circle),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "Hasil Stack",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        if (isAlignOnly) {
                            "Selesai — $usedFrames frame terselaraskan & disimpan"
                        } else {
                            "Selesai — $usedFrames foto digunakan"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            bitmap?.let {
                Image(
                    bitmap = it,
                    contentDescription = "Hasil stacking",
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.FillWidth,
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                        RoundedCornerShape(10.dp),
                    )
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    "Resolusi ${width}x${height} · ${formatSize(sizeBytes)} · ${formatTime(processingMillis)}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    if (tiffUri != null) {
                        "Tersimpan di Pictures/StackScan (JPG + TIFF 16-bit)"
                    } else {
                        "Tersimpan di Pictures/StackScan"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "image/jpeg"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(intent, "Bagikan hasil"))
                    },
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Icon(painterResource(R.drawable.ic_share), contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Bagikan")
                }
                if (tiffUri != null && tiffUri.scheme == "content") {
                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "image/tiff"
                                putExtra(Intent.EXTRA_STREAM, tiffUri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(intent, "Bagikan TIFF 16-bit"))
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary,
                        ),
                    ) {
                        Icon(painterResource(R.drawable.ic_share), contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Bagikan TIFF")
                    }
                }
                OutlinedButton(
                    onClick = onRestart,
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text("Mulai Lagi")
                }
            }
        }
    }
}

@Composable
private fun SettingsSummaryCard(state: StackUiState, onOpenSettings: () -> Unit) {
    val activeBadge = when (state.preset) {
        StackPreset.MANUAL -> "Manual"
        StackPreset.CUSTOM -> state.customPresets.firstOrNull { it.id == state.customPresetId }?.name ?: "Kustom"
        else -> state.preset.label
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            "Setelan",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        ) {
                            Text(
                                activeBadge,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Text(
                        if (state.preset == StackPreset.MANUAL) {
                            "${state.mode.label} · ${state.algorithm.label} · ${state.quality.label}" +
                                " · Ketajaman ${(state.sharpenStrength * 100).toInt()}%" +
                                " · LPR ${if (state.lightPollutionReduction) "Aktif" else "Mati"}" +
                                " · TIFF ${if (state.saveTiff) "Aktif" else "Mati"}"
                        } else {
                            "${state.algorithm.label} · ${state.quality.label} · TIFF ${if (state.saveTiff) "Aktif" else "Mati"}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TextButton(
                    onClick = onOpenSettings,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                ) { Text("Ubah", fontWeight = FontWeight.SemiBold) }
            }
        }
    }
}

@Composable
private fun AboutDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val versionName = remember {
        try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: ""
        } catch (_: Throwable) {
            ""
        }
    }
    val notices by produceState<String?>(null) {
        value = withContext(Dispatchers.IO) {
            try {
                context.assets.open("licenses/THIRD_PARTY_NOTICES.txt").bufferedReader().use { it.readText() }
            } catch (_: Throwable) {
                null
            }
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tutup", fontWeight = FontWeight.SemiBold) }
        },
        text = {
            Column(
                Modifier
                    .heightIn(max = 540.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                AboutHero(versionName)
                AboutSection("Tentang aplikasi") {
                    Text(
                        "StackScan menggabungkan banyak foto menjadi satu hasil yang lebih tajam dan bersih — " +
                            "dari objek makro sehari-hari hingga langit malam. Setiap frame diselaraskan dan " +
                            "ditumpuk secara presisi, lalu dikoreksi untuk menghasilkan detail terbaik.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                AboutSection("Fitur utama") {
                    AboutFeatureChips()
                }
                AboutSection("Teknologi") {
                    Text(
                        "Dibangun dengan OpenCV, LibRaw (decode RAW/DNG), Kotlin & Jetpack Compose. " +
                            "Algoritma stacking mengikuti teknik standar astronomi/fotografi yang terdokumentasi publik.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        "100% pemrosesan offline di perangkat — foto Anda tidak pernah dikirim, " +
                            "diunggah, atau dikumpulkan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                AboutSection("Pengembang") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                try {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/soe1hom-arch/StackScan")),
                                    )
                                } catch (_: Throwable) {
                                    // Browser tidak tersedia — abaikan.
                                }
                            },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Row(
                            Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFF1E2A52), Color(0xFF0C1122)),
                                        ),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painterResource(R.drawable.ic_star_sharp),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.starAccent,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "soe1hom-arch",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    "Kode sumber terbuka — laporan masalah & saran diterima.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Icon(
                                painterResource(R.drawable.ic_share),
                                contentDescription = "Buka GitHub",
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                AboutSection("Lisensi") {
                    Text(
                        "© 2026 soe1hom-arch. Aplikasi dilisensikan di bawah Apache License 2.0. " +
                            "StackScan tidak berafiliasi dengan lembaga mana pun.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    TextButton(
                        onClick = {
                            try {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse("https://www.apache.org/licenses/LICENSE-2.0")),
                                )
                            } catch (_: Throwable) {
                                // Browser tidak tersedia — abaikan.
                            }
                        },
                    ) {
                        Text("Apache License 2.0")
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        "Lisensi Pihak Ketiga",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        notices ?: "Teks lisensi tidak ditemukan.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
    )
}

@Composable
private fun AboutHero(versionName: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF1E2A52), Color(0xFF0A0E1E)),
                ),
            )
            .padding(horizontal = 16.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF2E6BFF), Color(0xFF6EC6FF)),
                        ),
                    )
                    .border(1.dp, Color(0x5577D2FF), RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painterResource(R.drawable.ic_frame_stack),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(38.dp),
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    painterResource(R.drawable.ic_star_sharp),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.starAccent,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    "StackScan",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            Text(
                "Stacking foto presisi: makro, serangga & astrofotografi",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AboutChip("v$versionName", MaterialTheme.colorScheme.starAccent)
                AboutChip("100% offline", MaterialTheme.colorScheme.secondary)
                AboutChip("Open source", MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun AboutChip(label: String, tint: Color) {
    Text(
        label,
        modifier = Modifier
            .background(
                MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                RoundedCornerShape(50),
            )
            .padding(horizontal = 10.dp, vertical = 4.dp),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = tint,
    )
}

@Composable
private fun AboutSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(16.dp)
                    .background(
                        MaterialTheme.colorScheme.starAccent,
                        RoundedCornerShape(2.dp),
                    ),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
        }
        content()
    }
}

@Composable
private fun AboutFeatureChips() {
    val features = listOf(
        "Preset cerdas" to "Astro, makro & pemandangan",
        "Stacking streaming" to "Tanpa batas jumlah frame",
        "RAW/DNG" to "Baca negative RAW kamera",
        "Koreksi optik" to "Vignette, noise & cahaya",
        "TIFF 16-bit" to "Export kualitas profesional",
        "Penyelarasan presisi" to "Deteksi fitur + refine ECC",
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        features.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (title, desc) ->
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Text(desc, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tutup", fontWeight = FontWeight.SemiBold) }
        },
        title = { Text("Panduan singkat", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "1. Ambil beberapa foto tanpa menggeser posisi (burst) — makin banyak foto, makin bersih hasilnya.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    "2. Pilih foto-foto itu, lalu tekan Stack & Simpan.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    "3. Untuk bintang: pakai tripod, preset Astro, dan foto RAW/DNG dari galeri.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    "4. Stacking berjalan di latar belakang — boleh keluar aplikasi; " +
                        "notifikasi memberi tahu saat selesai.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        },
    )
}

private fun formatSize(bytes: Long): String {
    if (bytes <= 0) return "-"
    return if (bytes >= 1024 * 1024) {
        String.format(Locale.US, "%.1f MB", bytes / 1024f / 1024f)
    } else {
        String.format(Locale.US, "%.0f KB", bytes / 1024f)
    }
}

private fun formatTime(millis: Long): String {
    if (millis <= 0) return "-"
    val seconds = millis / 1000f
    return if (seconds < 60) {
        String.format(Locale.US, "%.1f dtk", seconds)
    } else {
        String.format(Locale.US, "%.1f mnt", seconds / 60f)
    }
}

@Composable
private fun HistoryDialog(
    entries: List<StackHistoryEntry>,
    onOpen: (StackHistoryEntry) -> Unit,
    onRemove: (Int) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        title = { Text("Riwayat Hasil", fontWeight = FontWeight.Bold) },
        text = {
            if (entries.isEmpty()) {
                Text(
                    "Belum ada hasil stacking. Setiap hasil yang berhasil tersimpan otomatis di sini — termasuk frame Align only.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 440.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    itemsIndexed(entries) { index, entry ->
                        HistoryRow(entry = entry, onClick = { onOpen(entry) }, onRemove = { onRemove(index) })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tutup", fontWeight = FontWeight.SemiBold) }
        },
        dismissButton = {
            if (entries.isNotEmpty()) {
                TextButton(onClick = onClear) { Text("Bersihkan semua") }
            }
        },
    )
}

@Composable
private fun HistoryRow(entry: StackHistoryEntry, onClick: () -> Unit, onRemove: () -> Unit) {
    val context = LocalContext.current
    val thumb by produceState<ImageBitmap?>(null, entry.uri) {
        value = withContext(Dispatchers.IO) {
            try {
                BitmapLoader.loadBitmap(context, Uri.parse(entry.uri), 96).asImageBitmap()
            } catch (_: Throwable) {
                null
            }
        }
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
    ) {
        Row(
            Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center,
            ) {
                thumb?.let {
                    Image(
                        bitmap = it,
                        contentDescription = "Thumbnail hasil",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    "${entry.algorithm} · ${entry.mode}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
                Text(
                    "${entry.usedFrames} frame · ${formatHistoryDate(entry.timestamp)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    "${entry.width}×${entry.height} · ${formatHistorySize(entry.sizeBytes)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onRemove) {
                Icon(
                    painterResource(R.drawable.ic_delete),
                    contentDescription = "Hapus dari riwayat",
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

private fun formatHistoryDate(timestamp: Long): String =
    SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(timestamp))

private fun formatHistorySize(bytes: Long): String = when {
    bytes >= 1_000_000L -> String.format(Locale.getDefault(), "%.1f MB", bytes / 1_000_000f)
    bytes >= 1_000L -> String.format(Locale.getDefault(), "%.0f KB", bytes / 1_000f)
    else -> "$bytes B"
}
