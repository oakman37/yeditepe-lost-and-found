package com.yeditepe.lostandfound.ui.report

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.LocalTextStyle
import com.yeditepe.lostandfound.ui.report.theme.Sora
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.yeditepe.lostandfound.data.SampleData
import com.yeditepe.lostandfound.model.Category
import com.yeditepe.lostandfound.model.Item
import com.yeditepe.lostandfound.model.Location
import com.yeditepe.lostandfound.ui.report.theme.ReportTheme
import com.yeditepe.lostandfound.ui.report.theme.YlfTheme
import kotlinx.coroutines.launch

private const val MAX_TITLE = 60
private const val MAX_DESCRIPTION = 500

// ---------------------------------------------------------------------------
// SCREENS
// ---------------------------------------------------------------------------

/** Report a found item (design: Figma 08 — Report Found Item). */
@Composable
fun ReportFoundScreen(
    onSubmit: (Item) -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null
) {
    ReportItemScreen(type = ItemType.FOUND, onSubmit = onSubmit, onBack = onBack, modifier = modifier)
}

/** Report a lost item. (Not used for now, by team decision.) */
@Composable
fun ReportLostScreen(
    onSubmit: (Item) -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null
) {
    ReportItemScreen(type = ItemType.LOST, onSubmit = onSubmit, onBack = onBack, modifier = modifier)
}

// ---------------------------------------------------------------------------
// SHARED FORM
// The screen only DISPLAYS. Data and rules live in ReportViewModel (MVVM).
// ---------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReportItemScreen(
    type: ItemType,
    onSubmit: (Item) -> Unit,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    viewModel: ReportViewModel = viewModel(key = "report-${type.name}")
) {
    val isLost = type == ItemType.LOST
    val form = viewModel.form
    val status = viewModel.submitStatus
    val showErrors = form.showErrors
    val errors = validateReportForm(
        form.title, form.category, form.location, form.description,
        photoCount = form.photoUris.size
    )


    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // --- Gallery (Android Photo Picker: no permission needed) ---
    // With 1 slot left the single picker opens, with 2-3 the multi picker (design: 08.16-08.19).
    val remainingPhotos = MAX_PHOTOS - form.photoUris.size

    // Copies picked photos into the app's folder and adds them to the form
    // (gallery access ends when the app stops; the copy stays).
    fun addFromGallery(uris: List<Uri>) {
        val room = MAX_PHOTOS - viewModel.form.photoUris.size
        scope.launch {
            uris.take(room).forEach { picked ->
                val localUri = PhotoStorage.copyToAppStorage(context, picked)
                if (localUri != null) viewModel.onPhotoAdded(localUri)
            }
        }
    }

    val pickOnePhoto = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) addFromGallery(listOf(uri))
    }

    // The multi picker needs at least 2; reuse the same object while the count is unchanged
    val multiContract = remember(remainingPhotos) {
        ActivityResultContracts.PickMultipleVisualMedia(maxOf(2, remainingPhotos))
    }
    val pickManyPhotos = rememberLauncherForActivityResult(multiContract) { uris ->
        addFromGallery(uris)
    }

    fun openGallery() {
        val request = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        if (remainingPhotos <= 1) pickOnePhoto.launch(request) else pickManyPhotos.launch(request)
    }

    // --- Camera (CameraX) and camera permission ---
    var showCamera by rememberSaveable { mutableStateOf(false) }
    var cameraDenied by rememberSaveable { mutableStateOf(false) }

    val requestCameraPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        cameraDenied = !granted
        if (granted) showCamera = true
    }

    fun openCamera() {
        val alreadyGranted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (alreadyGranted) showCamera = true
        else requestCameraPermission.launch(Manifest.permission.CAMERA)
    }

    // Tell the caller when saving succeeded
    LaunchedEffect(status) {
        if (status is SubmitStatus.Success) {
            onSubmit(status.item)
            viewModel.onSubmitStatusShown()
        }
    }

    // While the camera is open, show it instead of the form
    if (showCamera) {
        CameraCaptureScreen(
            onPhotoTaken = { uri ->
                viewModel.onPhotoAdded(uri)
                showCamera = false
            },
            onClose = { showCamera = false },
            modifier = modifier
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // ---------- Top bar: ✕ (cancel) + title (design: 08, Inter Bold 20) ----------
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 24.dp, top = 12.dp, bottom = 8.dp)
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
                    CloseIcon()
                }
            }
            Text(
                text = if (isLost) "Report lost item" else "Report found item",
                color = MaterialTheme.colorScheme.onBackground,
                fontFamily = Sora,               // design: Sora Bold 20 (screen titles)
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 10.dp)
            )
        }

        // ---------- Scrollable form ----------
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1) Photos: label + "0 / 3" counter, tiles below
            Column {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FieldLabel("Photos")
                    Text(
                        text = "${form.photoUris.size} / $MAX_PHOTOS",
                        color = YlfTheme.colors.note,
                        fontSize = 12.sp
                    )
                }
                PhotosRow(
                    photoUris = form.photoUris,
                    onTakePhoto = ::openCamera,
                    onPickFromGallery = ::openGallery,
                    onRemove = { uri ->
                        viewModel.onPhotoRemoved(uri)
                        PhotoStorage.deleteIfOwned(context, uri)   // delete the copy too
                    }
                )
                // Red error when there is no photo (design: 08.3)
                if (showErrors && errors.photos != null) {
                    Text(
                        text = errors.photos,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                // If camera permission was denied: explanation + open settings
                if (cameraDenied) {
                    Text(
                        text = "Camera permission is needed to take a photo. " +
                            "You can still choose one from the gallery.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    TextButton(onClick = {
                        context.startActivity(
                            Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", context.packageName, null)
                            )
                        )
                    }) { Text("Open settings") }
                }
            }

            // 2) Title
            Column {
                FieldLabel("Title")
                OutlinedTextField(
                    value = form.title,
                    onValueChange = viewModel::onTitleChange,
                    placeholder = { Text("e.g. Blue backpack with a keychain", fontSize = 15.sp) },
                    textStyle = LocalTextStyle.current.copy(fontSize = 15.sp),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = ylfFieldColors(),
                    isError = showErrors && errors.title != null,
                    supportingText = errorText(showErrors, errors.title),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 3) Category (no date field in the design; the listing date is set to today)
            Column {
                FieldLabel("Category")
                OptionField(
                    title = "Category",
                    options = SampleData.categories,   // shared list (Developer 3)
                    selected = form.category,
                    optionLabel = { it.name },
                    onSelect = viewModel::onCategoryChange,
                    placeholder = "Select category",
                    error = if (showErrors) errors.category else null
                )
            }

            // 4) Building
            Column {
                FieldLabel("Building")
                OptionField(
                    title = "Building",
                    options = SampleData.locations,    // shared list (Developer 3)
                    selected = form.location,
                    optionLabel = { it.name },
                    onSelect = viewModel::onLocationChange,
                    placeholder = "Select building",
                    error = if (showErrors) errors.location else null,
                    leading = { LucideIcon(ICON_BUILDING, size = 20.dp, color = YlfTheme.colors.placeholder) }
                )
            }

            // 5) Description (optional)
            Column {
                FieldLabel("Description")
                OutlinedTextField(
                    value = form.description,
                    onValueChange = viewModel::onDescriptionChange,
                    placeholder = {
                        Text("Where and how you found it, and details that help the owner recognise it", fontSize = 15.sp)
                    },
                    textStyle = LocalTextStyle.current.copy(fontSize = 15.sp),
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    colors = ylfFieldColors(),
                    isError = showErrors && errors.description != null,
                    supportingText = errorText(showErrors, errors.description),
                    modifier = Modifier.fillMaxWidth()
                )
                // Info note (design: 08)
                InfoNote("The exact spot (room, lab) is shared in the forum.")
            }
        }

        // ---------- Pinned bottom button (white bar with a thin top line) ----------
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (status is SubmitStatus.Error) {
                Text(
                    text = status.message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Button(
                onClick = { viewModel.submit(type) },
                enabled = status !is SubmitStatus.Loading,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (status is SubmitStatus.Loading) {
                    CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                } else {
                    Text("Publish listing", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// HELPER COMPOSABLES
// ---------------------------------------------------------------------------

/** Bold label above a field ("Category", "Building" ...). Design: Inter Bold 13, #30292F */
@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        color = YlfTheme.colors.label,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

/** Small muted info note with an ⓘ icon under the description (design: 08). */
@Composable
private fun InfoNote(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = 12.dp)
    ) {
        LucideIcon(ICON_INFO, size = 14.dp, color = YlfTheme.colors.note)
        Text(
            text = text,
            fontSize = 12.sp,
            color = YlfTheme.colors.note,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}

// Lucide icons (the set the designer used). Drawn by CameraCaptureScreen.kt > LucideIcon
private val ICON_BUILDING = listOf(
    "M10 12h4",
    "M10 8h4",
    "M14 21v-3a2 2 0 0 0-4 0v3",
    "M6 10H4a2 2 0 0 0-2 2v7a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2V9a2 2 0 0 0-2-2h-2",
    "M6 21V5a2 2 0 0 1 2-2h8a2 2 0 0 1 2 2v16"
)

private val ICON_INFO = listOf(
    "M2 12a10 10 0 1 0 20 0a10 10 0 1 0 -20 0",   // circle (cx=12 cy=12 r=10)
    "M12 16v-4",
    "M12 8h.01"
)

/** Field colours from the design: white fill, dark value text, grey placeholder. */
@Composable
private fun ylfFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
    errorContainerColor = MaterialTheme.colorScheme.surface,
    focusedTextColor = YlfTheme.colors.fieldText,
    unfocusedTextColor = YlfTheme.colors.fieldText,
    errorTextColor = YlfTheme.colors.fieldText,
    focusedPlaceholderColor = YlfTheme.colors.placeholder,
    unfocusedPlaceholderColor = YlfTheme.colors.placeholder,
    errorPlaceholderColor = YlfTheme.colors.placeholder
)

/**
 * Photo row (design: 08, 08.5-08.7): the added photos first,
 * then the "Camera" and "Gallery" tiles. At most MAX_PHOTOS photos;
 * the tiles disappear when full (08.6). The row scrolls sideways.
 */
@Composable
private fun PhotosRow(
    photoUris: List<String>,
    onTakePhoto: () -> Unit,
    onPickFromGallery: () -> Unit,
    onRemove: (String) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.horizontalScroll(rememberScrollState())
    ) {
        photoUris.forEach { uri ->
            Box(Modifier.size(96.dp)) {
                AsyncImage(
                    model = Uri.parse(uri),
                    contentDescription = "Item photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(14.dp))
                )
                // Dark round delete button in the top right corner
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurface)
                        .clickable { onRemove(uri) }
                ) {
                    Text("✕", color = MaterialTheme.colorScheme.onPrimary, fontSize = 10.sp)
                }
            }
        }

        if (photoUris.size < MAX_PHOTOS) {
            AddPhotoTile(label = "Camera", onClick = onTakePhoto) { CameraIcon() }
            AddPhotoTile(label = "Gallery", onClick = onPickFromGallery) { GalleryIcon() }
        }
    }
}

/** White add tile with a dashed border (Camera / Gallery). */
@Composable
private fun AddPhotoTile(
    label: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    val dashColor = YlfTheme.colors.dash
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
        modifier = Modifier
            .size(96.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface)
            .drawBehind {
                drawRoundRect(
                    color = dashColor,
                    style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(5.dp.toPx(), 4.dp.toPx()), 0f
                        )
                    ),
                    cornerRadius = CornerRadius(14.dp.toPx())
                )
            }
            .clickable(onClick = onClick)
    ) {
        icon()
        Text(
            label,
            color = MaterialTheme.colorScheme.primary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/** Down chevron on the right of selection fields, light grey. */
@Composable
private fun ChevronDownIcon() {
    val color = YlfTheme.colors.muted // theme colour (light/dark)
    Canvas(Modifier.size(width = 10.dp, height = 5.dp)) {
        val p = Path().apply {
            moveTo(0f, 0f)
            lineTo(size.width / 2f, size.height)
            lineTo(size.width, 0f)
        }
        drawPath(
            path = p,
            color = color,
            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/** Blue ✓ next to the selected option. */
@Composable
private fun CheckIcon() {
    val color = MaterialTheme.colorScheme.primary // theme colour (light/dark)
    Canvas(Modifier.size(width = 13.dp, height = 9.dp)) {
        val p = Path().apply {
            moveTo(0f, size.height * 0.5f)
            lineTo(size.width * 0.35f, size.height)
            lineTo(size.width, 0f)
        }
        drawPath(
            path = p,
            color = color,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/** Cancel (✕) icon: 12dp, dark navy, 2dp stroke (design: 08). */
@Composable
private fun CloseIcon() {
    val color = MaterialTheme.colorScheme.onBackground // theme colour (light/dark)
    Canvas(Modifier.size(12.dp)) {
        val w = 2.dp.toPx()
        drawLine(
            color = color,
            start = Offset(0f, 0f),
            end = Offset(size.width, size.height),
            strokeWidth = w,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(size.width, 0f),
            end = Offset(0f, size.height),
            strokeWidth = w,
            cap = StrokeCap.Round
        )
    }
}

/** Simple camera icon (blue outline). No icon library needed. */
@Composable
private fun CameraIcon() {
    val color = MaterialTheme.colorScheme.primary // theme colour (light/dark)
    Canvas(Modifier.size(width = 20.dp, height = 16.dp)) {
        val u = size.width / 20f // 1 unit = 1/20 of the icon
        val line = Stroke(width = 1.5.dp.toPx(), join = StrokeJoin.Round)
        drawRoundRect(
            color = color,
            topLeft = Offset(0.75f * u, 3.5f * u),
            size = Size(18.5f * u, 11.75f * u),
            cornerRadius = CornerRadius(3f * u),
            style = line
        )
        val top = Path().apply {
            moveTo(6f * u, 3.5f * u)
            lineTo(7.5f * u, 1f * u)
            lineTo(12.5f * u, 1f * u)
            lineTo(14f * u, 3.5f * u)
        }
        drawPath(top, color = color, style = line)
        drawCircle(
            color = color,
            radius = 3.25f * u,
            center = Offset(10f * u, 9.25f * u),
            style = line
        )
    }
}

/** Simple gallery (image) icon (blue outline). */
@Composable
private fun GalleryIcon() {
    val color = MaterialTheme.colorScheme.primary // theme colour (light/dark)
    Canvas(Modifier.size(18.dp)) {
        val u = size.width / 18f
        val line = Stroke(width = 1.5.dp.toPx(), join = StrokeJoin.Round)
        drawRoundRect(
            color = color,
            topLeft = Offset(0.75f * u, 0.75f * u),
            size = Size(16.5f * u, 16.5f * u),
            cornerRadius = CornerRadius(3f * u),
            style = line
        )
        drawCircle(
            color = color,
            radius = 1.75f * u,
            center = Offset(6f * u, 6f * u),
            style = line
        )
        val hills = Path().apply {
            moveTo(1f * u, 15f * u)
            lineTo(6.5f * u, 10f * u)
            lineTo(10f * u, 13f * u)
            lineTo(13f * u, 10.5f * u)
            lineTo(17f * u, 14f * u)
        }
        drawPath(hills, color = color, style = line)
    }
}

/**
 * Selection field (category, building). Tapping it opens a bottom sheet
 * (design: 08.1 Category, 08.2 Building). The selected option is bold blue with a ✓.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> OptionField(
    title: String,
    options: List<T>,
    selected: T?,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    placeholder: String,
    error: String?,
    leading: (@Composable () -> Unit)? = null
) {
    var open by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    ClickableField(
        value = selected?.let(optionLabel) ?: "",
        placeholder = placeholder,
        trailing = { ChevronDownIcon() },
        leading = leading,
        error = error,
        onClick = { open = true }
    )

    if (open) {
        ModalBottomSheet(
            onDismissRequest = { open = false },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            scrimColor = YlfTheme.colors.scrim,
            dragHandle = { SheetGrabber() }
        ) {
            Text(
                text = title,
                color = YlfTheme.colors.fieldText,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 10.dp)
            )
            Column(Modifier.verticalScroll(rememberScrollState())) {
                options.forEach { option ->
                    val isSelected = option == selected
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clickable {
                                onSelect(option)
                                // Slide the sheet away, then remove it
                                scope.launch { sheetState.hide() }
                                    .invokeOnCompletion { open = false }
                            }
                            .padding(horizontal = 24.dp)
                    ) {
                        Text(
                            text = optionLabel(option),
                            color = if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurface,
                            fontSize = 15.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.weight(1f)
                        )
                        if (isSelected) CheckIcon()
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

/** Small grey handle at the top of the bottom sheet. */
@Composable
private fun SheetGrabber() {
    Box(
        Modifier
            .padding(top = 10.dp)
            .size(width = 40.dp, height = 4.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(YlfTheme.colors.grabber)
    )
}

/** Read-only field that opens something when tapped (category, building). */
@Composable
private fun ClickableField(
    value: String,
    placeholder: String,
    trailing: @Composable () -> Unit,
    error: String?,
    onClick: () -> Unit,
    leading: (@Composable () -> Unit)? = null
) {
    Box(Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(fontSize = 15.sp),
            placeholder = { Text(placeholder, fontSize = 15.sp) },
            leadingIcon = leading,
            trailingIcon = trailing,
            shape = RoundedCornerShape(12.dp),
            colors = ylfFieldColors(),
            isError = error != null,
            supportingText = errorText(error != null, error),
            modifier = Modifier.fillMaxWidth()
        )
        // Transparent clickable layer on top of the field
        Box(
            Modifier
                .matchParentSize()
                .clickable(onClick = onClick)
        )
    }
}

private fun errorText(show: Boolean, message: String?): (@Composable () -> Unit)? =
    if (show && message != null) {
        { Text(message, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }   // design: Inter Semi Bold 12
    } else null

// ---------------------------------------------------------------------------
// VALIDATION
// ---------------------------------------------------------------------------

data class ReportFormErrors(
    val photos: String? = null,
    val title: String? = null,
    val category: String? = null,
    val location: String? = null,
    val description: String? = null
) {
    val isValid: Boolean
        get() = listOf(photos, title, category, location, description).all { it == null }
}

fun validateReportForm(
    title: String,
    category: Category?,
    location: Location?,
    description: String,
    photoCount: Int
): ReportFormErrors = ReportFormErrors(
    // Design (08.3) and prototype: at least one photo is required
    photos = if (photoCount < 1) "Add at least one photo." else null,
    title = when {
        title.isBlank() -> "Write a title."
        title.trim().length < 2 -> "Enter at least 2 characters."
        title.length > MAX_TITLE -> "Maximum $MAX_TITLE characters."
        else -> null
    },
    category = if (category == null) "Select a category." else null,
    location = if (location == null) "Select a building." else null,
    description = if (description.length > MAX_DESCRIPTION) "Maximum $MAX_DESCRIPTION characters." else null
)

// ---------------------------------------------------------------------------
// PREVIEWS (Split / Design view on the right in Android Studio)
// ---------------------------------------------------------------------------

@Preview(showBackground = true, backgroundColor = 0xFFF5F6FA, name = "Report found item")
@Composable
private fun ReportFoundScreenPreview() {
    ReportTheme(darkTheme = false) {
        ReportItemScreen(
            type = ItemType.FOUND,
            onSubmit = {},
            onBack = {},
            viewModel = ReportViewModel()
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F121A, name = "Report found item - dark")
@Composable
private fun ReportFoundScreenDarkPreview() {
    ReportTheme(darkTheme = true) {
        ReportItemScreen(
            type = ItemType.FOUND,
            onSubmit = {},
            onBack = {},
            viewModel = ReportViewModel()
        )
    }
}
