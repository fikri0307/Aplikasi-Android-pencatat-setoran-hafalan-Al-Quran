package com.fikri.hafalanquran.ui.screen.formsetoran

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.EditCalendar
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SyncProblem
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fikri.hafalanquran.R
import com.fikri.hafalanquran.data.local.entity.StatusSetoran
import com.fikri.hafalanquran.data.local.entity.SurahEntity
import com.fikri.hafalanquran.ui.theme.AntiqueBrass
import com.fikri.hafalanquran.ui.theme.HafalanSpacing
import com.fikri.hafalanquran.ui.theme.ParchmentBorder
import com.fikri.hafalanquran.ui.theme.ParchmentDivider
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormSetoranScreen(
    uiState: FormSetoranUiState,
    onSurahSelected: (SurahEntity) -> Unit,
    onAyatMulaiChange: (String) -> Unit,
    onAyatSelesaiChange: (String) -> Unit,
    onTanggalSelected: (Long) -> Unit,
    onStatusSelected: (StatusSetoran) -> Unit,
    onCatatanChange: (String) -> Unit,
    onSimpan: () -> Unit,
    onBatal: () -> Unit,
    onRetryLoadSurah: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showSurahPicker by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            onBatal()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        FormTopBar(
            isEditMode = uiState.isEditMode,
            onBack = onBatal
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = HafalanSpacing.Margin,
                    vertical = HafalanSpacing.SpaceMd
                ),
            verticalArrangement = Arrangement.spacedBy(HafalanSpacing.SpaceMd)
        ) {
            FormHeaderSection(isEditMode = uiState.isEditMode)

            SurahSelectorField(
                selectedSurah = uiState.selectedSurah,
                error = uiState.surahError,
                onClick = { showSurahPicker = true }
            )

            AyatRangeSection(
                ayatMulai = uiState.ayatMulai,
                ayatSelesai = uiState.ayatSelesai,
                ayatMulaiError = uiState.ayatMulaiError,
                ayatSelesaiError = uiState.ayatSelesaiError,
                onAyatMulaiChange = onAyatMulaiChange,
                onAyatSelesaiChange = onAyatSelesaiChange
            )

            TanggalSelectorField(
                tanggalMillis = uiState.tanggalMillis,
                onClick = { showDatePicker = true }
            )

            StatusSelectorSection(
                selectedStatus = uiState.status,
                onStatusSelected = onStatusSelected
            )

            CatatanField(
                catatan = uiState.catatan,
                onCatatanChange = onCatatanChange
            )

            Spacer(modifier = Modifier.height(HafalanSpacing.SpaceXs))

            FormActionButtons(
                isEditMode = uiState.isEditMode,
                isSaving = uiState.isSaving,
                onSimpan = onSimpan,
                onBatal = onBatal
            )
        }
    }

    if (showSurahPicker) {
        SurahPickerBottomSheet(
            daftarSurah = uiState.daftarSurah,
            selectedNomor = uiState.selectedSurah?.nomor,
            isLoading = uiState.isLoadingSurah,
            loadError = uiState.surahLoadError,
            onRetry = onRetryLoadSurah,
            onSelect = { surah ->
                onSurahSelected(surah)
                showSurahPicker = false
            },
            onDismiss = { showSurahPicker = false }
        )
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = uiState.tanggalMillis
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let(onTanggalSelected)
                        showDatePicker = false
                    }
                ) {
                    Text(text = stringResource(R.string.btn_pilih))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(text = stringResource(R.string.btn_batal))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun FormTopBar(
    isEditMode: Boolean,
    onBack: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .padding(horizontal = HafalanSpacing.SpaceSm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.width(HafalanSpacing.SpaceXs))
                Text(
                    text = stringResource(
                        if (isEditMode) R.string.title_ubah_setoran else R.string.title_form_setoran
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            HorizontalDivider(thickness = 1.dp, color = ParchmentDivider)
        }
    }
}

@Composable
private fun FormHeaderSection(isEditMode: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(HafalanSpacing.SpaceXs)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(HafalanSpacing.SpaceXs)
        ) {
            Icon(
                imageVector = Icons.Outlined.AutoStories,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(R.string.form_section_eyebrow).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }
        Text(
            text = stringResource(
                if (isEditMode) R.string.form_header_ubah else R.string.form_header_tambah
            ),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = stringResource(R.string.form_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SurahSelectorField(
    selectedSurah: SurahEntity?,
    error: FieldError?,
    onClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(HafalanSpacing.SpaceXs)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.label_surah),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (selectedSurah != null) {
                Text(
                    text = stringResource(R.string.total_ayat_format, selectedSurah.jumlahAyat),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(MaterialTheme.shapes.medium)
                .clickable(onClick = onClick),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(
                width = 1.dp,
                color = if (error != null) MaterialTheme.colorScheme.error else ParchmentBorder
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(HafalanSpacing.GutterSm))
                Text(
                    text = if (selectedSurah != null) {
                        stringResource(
                            R.string.surah_option_format,
                            selectedSurah.nomor,
                            selectedSurah.namaLatin,
                            selectedSurah.jumlahAyat
                        )
                    } else {
                        stringResource(R.string.placeholder_pilih_surah)
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (selectedSurah != null) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.outline
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (error != null) {
            FieldErrorText(error = error)
        }
    }
}

@Composable
private fun AyatRangeSection(
    ayatMulai: String,
    ayatSelesai: String,
    ayatMulaiError: FieldError?,
    ayatSelesaiError: FieldError?,
    onAyatMulaiChange: (String) -> Unit,
    onAyatSelesaiChange: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(HafalanSpacing.SpaceMd)
    ) {
        AyatNumberField(
            label = stringResource(R.string.label_ayat_mulai),
            value = ayatMulai,
            error = ayatMulaiError,
            onValueChange = onAyatMulaiChange,
            modifier = Modifier.weight(1f)
        )
        AyatNumberField(
            label = stringResource(R.string.label_ayat_selesai),
            value = ayatSelesai,
            error = ayatSelesaiError,
            onValueChange = onAyatSelesaiChange,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun AyatNumberField(
    label: String,
    value: String,
    error: FieldError?,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(HafalanSpacing.SpaceXs)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = error != null,
            shape = MaterialTheme.shapes.medium,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = MaterialTheme.typography.titleMedium.copy(textAlign = TextAlign.Center),
            colors = formFieldColors()
        )
        if (error != null) {
            FieldErrorText(error = error)
        }
    }
}

@Composable
private fun TanggalSelectorField(
    tanggalMillis: Long,
    onClick: () -> Unit
) {
    val formattedDate = remember(tanggalMillis) {
        SimpleDateFormat("dd MMMM yyyy", Locale.forLanguageTag("id-ID")).format(Date(tanggalMillis))
    }

    Column(verticalArrangement = Arrangement.spacedBy(HafalanSpacing.SpaceXs)) {
        Text(
            text = stringResource(R.string.label_tanggal_setoran),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(MaterialTheme.shapes.medium)
                .clickable(onClick = onClick),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, ParchmentBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.CalendarToday,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(HafalanSpacing.GutterSm))
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Outlined.EditCalendar,
                    contentDescription = stringResource(R.string.cd_pilih_tanggal),
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun StatusSelectorSection(
    selectedStatus: StatusSetoran,
    onStatusSelected: (StatusSetoran) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(HafalanSpacing.SpaceXs)) {
        Text(
            text = stringResource(R.string.label_status_kelancaran),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(HafalanSpacing.SpaceSm)
        ) {
            val isLancar = selectedStatus == StatusSetoran.LANCAR
            StatusOptionChip(
                label = stringResource(R.string.status_lancar),
                selected = isLancar,
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedContentColor = MaterialTheme.colorScheme.onPrimary,
                selectedBorderColor = MaterialTheme.colorScheme.primaryContainer,
                icon = Icons.Filled.CheckCircle,
                onClick = { onStatusSelected(StatusSetoran.LANCAR) },
                modifier = Modifier.weight(1f)
            )
            StatusOptionChip(
                label = stringResource(R.string.status_perlu_diulang),
                selected = !isLancar,
                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                selectedContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                selectedBorderColor = AntiqueBrass,
                icon = Icons.Outlined.SyncProblem,
                onClick = { onStatusSelected(StatusSetoran.PERLU_DIULANG) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StatusOptionChip(
    label: String,
    selected: Boolean,
    selectedContainerColor: androidx.compose.ui.graphics.Color,
    selectedContentColor: androidx.compose.ui.graphics.Color,
    selectedBorderColor: androidx.compose.ui.graphics.Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor = if (selected) {
        selectedContainerColor
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val contentColor = if (selected) {
        selectedContentColor
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val borderColor = if (selected) selectedBorderColor else ParchmentDivider

    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = HafalanSpacing.GutterSm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CatatanField(
    catatan: String,
    onCatatanChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(HafalanSpacing.SpaceXs)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.label_catatan),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Text(
                    text = stringResource(R.string.label_opsional),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
        OutlinedTextField(
            value = catatan,
            onValueChange = onCatatanChange,
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            maxLines = 5,
            shape = MaterialTheme.shapes.medium,
            textStyle = MaterialTheme.typography.bodyMedium,
            placeholder = {
                Text(
                    text = stringResource(R.string.placeholder_catatan),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.outline
                )
            },
            colors = formFieldColors()
        )
    }
}

@Composable
private fun FormActionButtons(
    isEditMode: Boolean,
    isSaving: Boolean,
    onSimpan: () -> Unit,
    onBatal: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = HafalanSpacing.SpaceMd),
        verticalArrangement = Arrangement.spacedBy(HafalanSpacing.SpaceXs)
    ) {
        Button(
            onClick = onSimpan,
            enabled = !isSaving,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Icon(
                imageVector = Icons.Outlined.Save,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(HafalanSpacing.SpaceSm))
            Text(
                text = stringResource(
                    if (isEditMode) R.string.btn_simpan_perubahan else R.string.btn_simpan_setoran
                ),
                style = MaterialTheme.typography.titleSmall
            )
        }
        TextButton(
            onClick = onBatal,
            enabled = !isSaving,
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            Text(
                text = stringResource(R.string.btn_batal),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SurahPickerBottomSheet(
    daftarSurah: List<SurahEntity>,
    selectedNomor: Int?,
    isLoading: Boolean,
    loadError: String?,
    onRetry: () -> Unit,
    onSelect: (SurahEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var search by remember { mutableStateOf("") }

    val filtered = remember(daftarSurah, search) {
        val keyword = search.trim()
        if (keyword.isEmpty()) {
            daftarSurah
        } else {
            val nomor = keyword.toIntOrNull()
            daftarSurah.filter { surah ->
                surah.namaLatin.contains(keyword, ignoreCase = true) ||
                    (nomor != null && surah.nomor == nomor) ||
                    surah.nomor.toString().contains(keyword)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .padding(horizontal = HafalanSpacing.Margin)
        ) {
            Text(
                text = stringResource(R.string.dialog_pilih_surah),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(HafalanSpacing.GutterSm))
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                placeholder = {
                    Text(
                        text = stringResource(R.string.search_surah_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.outline
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = stringResource(R.string.cd_search),
                        tint = MaterialTheme.colorScheme.outline
                    )
                },
                trailingIcon = {
                    if (search.isNotEmpty()) {
                        IconButton(onClick = { search = "" }) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = stringResource(R.string.cd_clear_search),
                                tint = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                },
                colors = formFieldColors()
            )
            Spacer(modifier = Modifier.height(HafalanSpacing.SpaceSm))

            if (daftarSurah.isEmpty() && loadError != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = HafalanSpacing.SpaceLg),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(HafalanSpacing.SpaceSm)
                ) {
                    Text(
                        text = stringResource(R.string.error_title_surah),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = loadError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onRetry,
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.retry_button),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            } else if (daftarSurah.isEmpty() && isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = HafalanSpacing.SpaceXl),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.loading_surah),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = HafalanSpacing.SpaceXl),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.empty_search_title),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = HafalanSpacing.SpaceLg),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(
                        items = filtered,
                        key = { it.nomor }
                    ) { surah ->
                        val isSelected = surah.nomor == selectedNomor
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .clickable { onSelect(surah) },
                            shape = MaterialTheme.shapes.medium,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(
                                        R.string.surah_option_format,
                                        surah.nomor,
                                        surah.namaLatin,
                                        surah.jumlahAyat
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FieldErrorText(error: FieldError) {
    val text = if (error.arg != null) {
        stringResource(error.resId, error.arg)
    } else {
        stringResource(error.resId)
    }
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error
    )
}

@Composable
private fun formFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
    errorContainerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f),
    focusedBorderColor = MaterialTheme.colorScheme.primaryContainer,
    unfocusedBorderColor = ParchmentBorder,
    errorBorderColor = MaterialTheme.colorScheme.error,
    focusedTextColor = MaterialTheme.colorScheme.onSurface,
    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
)
