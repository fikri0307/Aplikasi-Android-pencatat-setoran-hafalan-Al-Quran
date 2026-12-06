package com.fikri.hafalanquran.ui.screen.detailsurah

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.AddTask
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fikri.hafalanquran.R
import com.fikri.hafalanquran.data.local.entity.SetoranEntity
import com.fikri.hafalanquran.data.local.entity.StatusSetoran
import com.fikri.hafalanquran.data.local.entity.SurahEntity
import com.fikri.hafalanquran.data.remote.dto.AyatDto
import com.fikri.hafalanquran.data.repository.UiResult
import com.fikri.hafalanquran.ui.components.StatusSetoranBadge
import com.fikri.hafalanquran.ui.theme.AmiriFontFamily
import com.fikri.hafalanquran.ui.theme.ArabicVerseTextStyle
import com.fikri.hafalanquran.ui.theme.ChipLancarContainer
import com.fikri.hafalanquran.ui.theme.ForestGreen
import com.fikri.hafalanquran.ui.theme.HafalanSpacing
import com.fikri.hafalanquran.ui.theme.ParchmentDivider
import com.fikri.hafalanquran.ui.theme.ParchmentTrack
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun DetailSurahScreen(
    uiState: DetailSurahUiState,
    onBack: () -> Unit,
    onTambahSetoran: (Int) -> Unit,
    onEditSetoran: (Long) -> Unit,
    onHapusSetoran: (SetoranEntity) -> Unit,
    onRetryAyat: () -> Unit,
    modifier: Modifier = Modifier
) {
    var setoranPendingHapus by remember { mutableStateOf<SetoranEntity?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        DetailSurahTopBar(onBack = onBack)

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(
                start = HafalanSpacing.Margin,
                end = HafalanSpacing.Margin,
                top = HafalanSpacing.SpaceMd,
                bottom = HafalanSpacing.SpaceLg
            ),
            verticalArrangement = Arrangement.spacedBy(HafalanSpacing.GutterSm)
        ) {
            uiState.surah?.let { surah ->
                item(key = "hero") {
                    SurahHeroCard(
                        surah = surah,
                        ayatTerhafal = uiState.ayatTerhafal,
                        progresPersen = uiState.progresPersen
                    )
                    Spacer(modifier = Modifier.height(HafalanSpacing.SpaceSm))
                }
            }

            item(key = "riwayat_header") {
                SectionHeader(
                    icon = Icons.Outlined.HistoryEdu,
                    title = stringResource(R.string.section_riwayat_setoran),
                    trailingText = stringResource(
                        R.string.jumlah_catatan_format,
                        uiState.daftarSetoran.size
                    )
                )
            }

            if (uiState.daftarSetoran.isEmpty()) {
                item(key = "riwayat_empty") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, ParchmentDivider)
                    ) {
                        Text(
                            text = stringResource(R.string.riwayat_kosong),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(HafalanSpacing.SpaceMd)
                        )
                    }
                }
            } else {
                items(
                    items = uiState.daftarSetoran,
                    key = { "setoran_${it.id}" }
                ) { setoran ->
                    SetoranHistoryCard(
                        setoran = setoran,
                        onEdit = { onEditSetoran(setoran.id) },
                        onDeleteRequest = { setoranPendingHapus = setoran }
                    )
                }
            }

            item(key = "ayat_header") {
                Spacer(modifier = Modifier.height(HafalanSpacing.SpaceSm))
                SectionHeader(
                    icon = Icons.AutoMirrored.Outlined.MenuBook,
                    title = stringResource(R.string.section_ayat),
                    trailingText = stringResource(R.string.ayat_dihafal_format, uiState.ayatTerhafal),
                    trailingColor = MaterialTheme.colorScheme.primaryContainer
                )
            }

            when (val ayatState = uiState.ayatState) {
                is UiResult.Loading -> {
                    item(key = "ayat_loading") {
                        AyatLoadingCard()
                    }
                }

                is UiResult.Error -> {
                    item(key = "ayat_error") {
                        AyatErrorCard(
                            message = ayatState.message,
                            onRetry = onRetryAyat
                        )
                    }
                }

                is UiResult.Success -> {
                    items(
                        items = ayatState.data,
                        key = { "ayat_${it.nomorAyat}" }
                    ) { ayat ->
                        AyatItemCard(
                            ayat = ayat,
                            isLancar = ayat.nomorAyat in uiState.ayatLancar
                        )
                    }
                }
            }
        }

        BottomTambahSetoranTray(
            onClick = { onTambahSetoran(uiState.nomorSurah) }
        )
    }

    setoranPendingHapus?.let { target ->
        AlertDialog(
            onDismissRequest = { setoranPendingHapus = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = stringResource(R.string.dialog_hapus_title),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = stringResource(
                        R.string.dialog_hapus_pesan,
                        target.ayatMulai,
                        target.ayatSelesai
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onHapusSetoran(target)
                        setoranPendingHapus = null
                    }
                ) {
                    Text(
                        text = stringResource(R.string.btn_hapus),
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { setoranPendingHapus = null }) {
                    Text(text = stringResource(R.string.btn_batal))
                }
            }
        )
    }
}

@Composable
private fun DetailSurahTopBar(onBack: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surface) {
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
                    text = stringResource(R.string.title_detail_surah),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            HorizontalDivider(thickness = 1.dp, color = ParchmentDivider)
        }
    }
}

@Composable
private fun SurahHeroCard(
    surah: SurahEntity,
    ayatTerhafal: Int,
    progresPersen: Float
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, ParchmentDivider)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(HafalanSpacing.SpaceMd),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = surah.nama,
                    fontFamily = AmiriFontFamily,
                    fontSize = 32.sp,
                    lineHeight = 48.sp,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(HafalanSpacing.SpaceXs))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = surah.namaLatin,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.detail_surah_arti_format, surah.arti),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(HafalanSpacing.SpaceSm))

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MetadataChip(text = surah.tempatTurun)
                MetadataChip(text = stringResource(R.string.detail_jumlah_ayat_format, surah.jumlahAyat))
            }

            Spacer(modifier = Modifier.height(HafalanSpacing.SpaceMd))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, ParchmentDivider)
            ) {
                Column(
                    modifier = Modifier.padding(HafalanSpacing.GutterSm),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.detail_progres_hafalan),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = stringResource(
                                R.string.detail_progres_nilai_format,
                                ayatTerhafal,
                                surah.jumlahAyat,
                                progresPersen.roundToInt()
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (progresPersen / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        trackColor = ParchmentTrack,
                        gapSize = 0.dp,
                        drawStopIndicator = {}
                    )
                }
            }
        }
    }
}

@Composable
private fun MetadataChip(text: String) {
    Surface(
        shape = MaterialTheme.shapes.extraSmall,
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun SectionHeader(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    trailingText: String,
    trailingColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            text = trailingText,
            style = MaterialTheme.typography.labelSmall,
            color = trailingColor
        )
    }
}

@Composable
private fun SetoranHistoryCard(
    setoran: SetoranEntity,
    onEdit: () -> Unit,
    onDeleteRequest: () -> Unit
) {
    val formattedDate = remember(setoran.tanggal) {
        SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID"))
            .format(Date(setoran.tanggal))
    }

    val isLancar = setoran.status == StatusSetoran.LANCAR

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onEdit),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, ParchmentDivider)
    ) {
        Column(
            modifier = Modifier.padding(HafalanSpacing.SpaceMd),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(
                            R.string.rentang_ayat_format,
                            setoran.ayatMulai,
                            setoran.ayatSelesai
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    StatusSetoranBadge(status = setoran.status)
                    IconButton(
                        onClick = onDeleteRequest,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_hapus_setoran),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (setoran.catatan.isNotBlank()) {
                Text(
                    text = stringResource(R.string.catatan_prefix_format, setoran.catatan),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AyatItemCard(
    ayat: AyatDto,
    isLancar: Boolean
) {
    val containerColor = if (isLancar) {
        MaterialTheme.colorScheme.surfaceContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .drawBehind {
                if (isLancar) {
                    val stripeWidth = 3.dp.toPx()
                    drawRect(
                        color = ForestGreen,
                        topLeft = Offset.Zero,
                        size = Size(stripeWidth, size.height)
                    )
                }
            },
        shape = MaterialTheme.shapes.medium,
        color = containerColor,
        border = BorderStroke(1.dp, ParchmentDivider)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = if (isLancar) 19.dp else HafalanSpacing.SpaceMd,
                    end = HafalanSpacing.SpaceMd,
                    top = HafalanSpacing.SpaceMd,
                    bottom = HafalanSpacing.SpaceMd
                ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .background(
                            color = if (isLancar) ChipLancarContainer else MaterialTheme.colorScheme.surfaceVariant,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = ayat.nomorAyat.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isLancar) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
                if (isLancar) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = stringResource(R.string.badge_hafal),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = ayat.teksArab,
                    style = ArabicVerseTextStyle,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Start
                )
            }

            Text(
                text = ayat.teksIndonesia,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun AyatLoadingCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, ParchmentDivider)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(HafalanSpacing.SpaceLg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.5.dp,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(HafalanSpacing.GutterSm))
            Text(
                text = stringResource(R.string.loading_ayat),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AyatErrorCard(
    message: String,
    onRetry: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, ParchmentDivider)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(HafalanSpacing.SpaceLg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(HafalanSpacing.SpaceSm)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.CloudOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
            }
            Text(
                text = stringResource(R.string.error_title_ayat),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = message,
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
    }
}

@Composable
private fun BottomTambahSetoranTray(onClick: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column {
            HorizontalDivider(thickness = 1.dp, color = ParchmentDivider)
            Button(
                onClick = onClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = HafalanSpacing.Margin,
                        vertical = HafalanSpacing.GutterSm
                    )
                    .height(48.dp),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Outlined.AddTask,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(HafalanSpacing.SpaceSm))
                Text(
                    text = stringResource(R.string.btn_tambah_setoran),
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }
}
