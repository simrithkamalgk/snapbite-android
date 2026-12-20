package com.snapbite.app.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.snapbite.app.data.GeminiFoodScanner
import com.snapbite.app.data.MealSlot
import com.snapbite.app.data.ScanDraft
import com.snapbite.app.ui.components.SnapCard
import com.snapbite.app.ui.theme.SnapColors
import com.snapbite.app.viewmodel.ScanUiState
import java.io.File
import java.util.UUID

@Composable
fun ScanScreen(
    scanState: ScanUiState,
    hasApiKey: Boolean,
    geminiModel: String,
    onClose: () -> Unit,
    onPhotoSelected: (Uri) -> Unit,
    onNoteChange: (String) -> Unit,
    onSlotChange: (MealSlot) -> Unit,
    onAnalyzeClick: () -> Unit,
    onDemoScanClick: (ScanDraft) -> Unit,
    onPortionChange: (Double) -> Unit,
    onRemoveItem: (String) -> Unit,
    onSaveDraft: () -> Unit,
    onManualAdd: (String, Int, Double, Double, Double, MealSlot) -> Unit,
    onGoToSettings: () -> Unit
) {
    val context = LocalContext.current
    var modeTab by remember { mutableIntStateOf(0) } // 0 = Photo Scan, 1 = Quick Type
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            pendingCameraUri?.let(onPhotoSelected)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = createTempPhotoUri(context)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let(onPhotoSelected)
    }

    fun launchCamera() {
        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            val uri = createTempPhotoUri(context)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.Close, contentDescription = "Close scanner")
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Snap & Track", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                Text(
                    if (hasApiKey) "Gemini AI ready ($geminiModel)" else "Demo mode ready • Add key anytime",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (hasApiKey) SnapColors.Emerald else SnapColors.CitrusDeep
                )
            }
            Spacer(Modifier.width(48.dp))
        }

        if (scanState.draft == null) {
            TabRow(selectedTabIndex = modeTab) {
                Tab(
                    selected = modeTab == 0,
                    onClick = { modeTab = 0 },
                    text = { Text("Photo Scan", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = modeTab == 1,
                    onClick = { modeTab = 1 },
                    text = { Text("Quick Entry", fontWeight = FontWeight.Bold) }
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when {
                scanState.isAnalyzing -> {
                    AnalyzingStateCard()
                }
                scanState.draft != null -> {
                    DraftReviewContent(
                        draft = scanState.draft,
                        multiplier = scanState.portionMultiplier,
                        selectedSlot = scanState.selectedSlot,
                        onSlotChange = onSlotChange,
                        onPortionChange = onPortionChange,
                        onRemoveItem = onRemoveItem,
                        onSave = onSaveDraft
                    )
                }
                modeTab == 0 -> {
                    PhotoScanEntryContent(
                        scanState = scanState,
                        hasApiKey = hasApiKey,
                        onTakePhoto = ::launchCamera,
                        onPickGallery = {
                            galleryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onNoteChange = onNoteChange,
                        onAnalyzeClick = onAnalyzeClick,
                        onDemoScanClick = onDemoScanClick,
                        onGoToSettings = onGoToSettings
                    )
                }
                else -> {
                    ManualEntryContent(
                        selectedSlot = scanState.selectedSlot,
                        onSlotChange = onSlotChange,
                        onAdd = onManualAdd
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
        }
    }
}

@Composable
private fun PhotoScanEntryContent(
    scanState: ScanUiState,
    hasApiKey: Boolean,
    onTakePhoto: () -> Unit,
    onPickGallery: () -> Unit,
    onNoteChange: (String) -> Unit,
    onAnalyzeClick: () -> Unit,
    onDemoScanClick: (ScanDraft) -> Unit,
    onGoToSettings: () -> Unit
) {
    val context = LocalContext.current

    // API key gentle banner if missing
    if (!hasApiKey) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SnapColors.CitrusSoft,
            border = BorderStroke(1.dp, SnapColors.Citrus.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onGoToSettings)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🔑", fontSize = 20.sp)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Try Sample Scans or add your Gemini key",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF7C2D12),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Tap here to paste your Gemini API key for live camera scanning.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF92400E)
                    )
                }
            }
        }
    }

    // Photo preview or friendly viewfinder box
    SnapCard(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
        if (scanState.selectedPhotoUri != null) {
            val bitmap = remember(scanState.selectedPhotoUri) {
                runCatching {
                    context.contentResolver.openInputStream(scanState.selectedPhotoUri)?.use {
                        BitmapFactory.decodeStream(it)
                    }
                }.getOrNull()
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Selected meal photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Photo selected ✓", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp, horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(SnapColors.EmeraldSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.CameraAlt,
                        contentDescription = null,
                        tint = SnapColors.EmeraldDark,
                        modifier = Modifier.size(34.dp)
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    "Take a clear photo of your plate",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    "Gemini spots each item, estimates grams, calories, protein, carbs & fat automatically.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }

    // Two big friendly buttons
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Button(
            onClick = onTakePhoto,
            modifier = Modifier
                .weight(1f)
                .height(52.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Camera", fontWeight = FontWeight.Bold)
        }
        OutlinedButton(
            onClick = onPickGallery,
            modifier = Modifier
                .weight(1f)
                .height(52.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Gallery", fontWeight = FontWeight.Bold)
        }
    }

    // Optional note for better Gemini accuracy
    OutlinedTextField(
        value = scanState.userNote,
        onValueChange = onNoteChange,
        label = { Text("Extra detail (optional)") },
        placeholder = { Text("e.g., cooked in ghee, ate half bowl") },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    )

    if (scanState.selectedPhotoUri != null) {
        Button(
            onClick = onAnalyzeClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Scan Food with Gemini", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
    }

    // Error card if any
    scanState.errorMessage?.let { msg ->
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.errorContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(msg, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onErrorContainer, fontWeight = FontWeight.Bold)
                if (scanState.errorDetail.isNotBlank()) {
                    Text(scanState.errorDetail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                }
            }
        }
    }

    // Instant Sample Scans (non-tech friendly demo!)
    Spacer(Modifier.height(4.dp))
    Text("Try a Sample Meal Scan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Text(
        "Tap any meal to see the instant AI breakdown & portion adjuster.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    GeminiFoodScanner.SAMPLE_MEALS.chunked(2).forEach { pair ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            pair.forEach { sample ->
                val cals = sample.scaledTotals(1.0).calories
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onDemoScanClick(sample) },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(sample.emoji, fontSize = 26.sp)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            sample.mealName,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2
                        )
                        Text(
                            "$cals kcal • ${sample.healthTag}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalyzingStateCard() {
    SnapCard(containerColor = SnapColors.MintTint) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 56.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(
                color = SnapColors.Emerald,
                strokeWidth = 4.dp,
                modifier = Modifier.size(54.dp)
            )
            Spacer(Modifier.height(18.dp))
            Text(
                "Scanning your plate...",
                style = MaterialTheme.typography.headlineSmall,
                color = SnapColors.EmeraldDark,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Gemini is identifying every item, estimating portions, and calculating calories & macros.",
                style = MaterialTheme.typography.bodyMedium,
                color = SnapColors.EmeraldDark.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun DraftReviewContent(
    draft: ScanDraft,
    multiplier: Double,
    selectedSlot: MealSlot,
    onSlotChange: (MealSlot) -> Unit,
    onPortionChange: (Double) -> Unit,
    onRemoveItem: (String) -> Unit,
    onSave: () -> Unit
) {
    val totals = draft.scaledTotals(multiplier)

    SnapCard(containerColor = SnapColors.EmeraldDark) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(draft.emoji, fontSize = 38.sp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        draft.mealName,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        "${draft.healthTag}  •  ${if (draft.isDemo) "Demo Sample" else "Gemini Confidence: ${draft.confidence}"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SnapColors.EmeraldSoft
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DraftStat("Calories", "${totals.calories}", "kcal")
                DraftStat("Protein", "${totals.proteinG.toInt()}", "g")
                DraftStat("Carbs", "${totals.carbsG.toInt()}", "g")
                DraftStat("Fat", "${totals.fatG.toInt()}", "g")
            }
        }
    }

    // Coach Tip
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SnapColors.MintTint,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = SnapColors.Emerald, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(draft.coachTip, style = MaterialTheme.typography.bodySmall, color = SnapColors.EmeraldDark)
        }
    }

    // Portion Multiplier
    Text("How much did you eat?", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf(0.5 to "Half", 0.75 to "3/4×", 1.0 to "1×", 1.5 to "1.5×", 2.0 to "2×").forEach { (valMult, label) ->
            FilterChip(
                selected = multiplier == valMult,
                onClick = { onPortionChange(valMult) },
                label = { Text(label, fontWeight = FontWeight.Bold) },
                modifier = Modifier.weight(1f)
            )
        }
    }

    // Meal slot picker
    Text("Log under", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MealSlot.entries.forEach { slot ->
            FilterChip(
                selected = selectedSlot == slot,
                onClick = { onSlotChange(slot) },
                label = { Text("${slot.emoji} ${slot.label}") }
            )
        }
    }

    // Detected food items
    Text("Detected items (${draft.items.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    SnapCard {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            draft.items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "${item.portionDescription} (~${(item.grams * multiplier).toInt()}g)  •  P ${(item.proteinG * multiplier).toInt()}g C ${(item.carbsG * multiplier).toInt()}g F ${(item.fatG * multiplier).toInt()}g",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        "${(item.calories * multiplier).toInt()} kcal",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    if (draft.items.size > 1) {
                        IconButton(
                            onClick = { onRemoveItem(item.id) },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove item", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }

    Button(
        onClick = onSave,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Icon(Icons.Rounded.CheckCircle, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("Save Meal & Keep Streak!", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DraftStat(label: String, value: String, unit: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value, style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.ExtraBold)
            Text(" $unit", style = MaterialTheme.typography.labelSmall, color = SnapColors.EmeraldSoft)
        }
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFFA7F3D0))
    }
}

@Composable
private fun ManualEntryContent(
    selectedSlot: MealSlot,
    onSlotChange: (MealSlot) -> Unit,
    onAdd: (String, Int, Double, Double, Double, MealSlot) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }

    SnapCard {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Quick Manual Log", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Meal name") },
                placeholder = { Text("e.g., Chai & Marie Biscuits") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = calories,
                onValueChange = { calories = it.filter(Char::isDigit) },
                label = { Text("Calories (kcal)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = protein,
                    onValueChange = { protein = it },
                    label = { Text("Protein g") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = carbs,
                    onValueChange = { carbs = it },
                    label = { Text("Carbs g") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = fat,
                    onValueChange = { fat = it },
                    label = { Text("Fat g") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MealSlot.entries.forEach { slot ->
                    FilterChip(
                        selected = selectedSlot == slot,
                        onClick = { onSlotChange(slot) },
                        label = { Text("${slot.emoji} ${slot.label}") }
                    )
                }
            }
            Button(
                onClick = {
                    val calVal = calories.toIntOrNull() ?: 0
                    if (calVal > 0) {
                        onAdd(
                            name,
                            calVal,
                            protein.toDoubleOrNull() ?: 0.0,
                            carbs.toDoubleOrNull() ?: 0.0,
                            fat.toDoubleOrNull() ?: 0.0,
                            selectedSlot
                        )
                    }
                },
                enabled = (calories.toIntOrNull() ?: 0) > 0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Add to ${selectedSlot.label}", fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun createTempPhotoUri(context: Context): Uri {
    val dir = File(context.cacheDir, "camera_photos").apply { mkdirs() }
    val file = File(dir, "snap_${UUID.randomUUID()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}
