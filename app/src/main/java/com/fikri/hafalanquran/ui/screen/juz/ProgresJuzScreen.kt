package com.fikri.hafalanquran.ui.screen.juz

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarViewMonth
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fikri.hafalanquran.R
import com.fikri.hafalanquran.ui.theme.CanvasCream
import com.fikri.hafalanquran.ui.theme.HafalanSpacing
import com.fikri.hafalanquran.ui.theme.JuzTier0Bg
import com.fikri.hafalanquran.ui.theme.JuzTier1Bg
import com.fikri.hafalanquran.ui.theme.JuzTier2Bg
import com.fikri.hafalanquran.ui.theme.JuzTier3Bg
import com.fikri.hafalanquran.ui.theme.ParchmentDivider
import com.fikri.hafalanquran.ui.theme.ParchmentTrack
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ProgresJuzScreen(
    uiState: ProgresJuzUiState,
    onJuzSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = HafalanSpacing.Margin,
                vertical = HafalanSpacing.SpaceMd
            ),
        verticalArrangement = Arrangement.spacedBy(HafalanSpacing.SpaceMd)
    ) {
        ProgresJuzHeader(totalJuzEkuivalen = uiState.totalJuzEkuivalen)

        SummaryMetricRibbon(
            jumlahKhatam = uiState.jumlahKhatam,
            jumlahBerjalan = uiState.jumlahBerjalan,
            jumlahBelumMulai = uiState.jumlahBelumMulai
        )

        JuzMatrixCard(
            daftarJuz = uiState.daftarJuz,
            selectedJuzNomor = uiState.selectedJuz?.nomorJuz,
            onJuzSelected = onJuzSelected
        )

        JuzLegendCard()

        uiState.selectedJuz?.let { selected ->
            SelectedJuzDetailPanel(juz = selected)
        }

        Spacer(modifier = Modifier.height(HafalanSpacing.SpaceSm))
    }
}

@Composable
private fun ProgresJuzHeader(totalJuzEkuivalen: Float) {
    val formattedTotal = String.format(Locale.forLanguageTag("id-ID"), "%.1f", totalJuzEkuivalen)
    Column(verticalArrangement = Arrangement.spacedBy(HafalanSpacing.SpaceXs)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.juz_eyebrow).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = stringResource(R.string.juz_total_badge_format, formattedTotal),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
        Text(
            text = stringResource(R.string.title_progres_juz),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = stringResource(R.string.juz_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SummaryMetricRibbon(
    jumlahKhatam: Int,
    jumlahBerjalan: Int,
    jumlahBelumMulai: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(HafalanSpacing.SpaceSm)
    ) {
        SummaryStatCard(
            label = stringResource(R.string.juz_stat_khatam),
            count = jumlahKhatam,
            valueColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f)
        )
        SummaryStatCard(
            label = stringResource(R.string.juz_stat_berjalan),
            count = jumlahBerjalan,
            valueColor = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.weight(1f)
        )
        SummaryStatCard(
            label = stringResource(R.string.juz_stat_belum),
            count = jumlahBelumMulai,
            valueColor = MaterialTheme.colorScheme.outline,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SummaryStatCard(
    label: String,
    count: Int,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, ParchmentDivider)
    ) {
        Column(modifier = Modifier.padding(HafalanSpacing.GutterSm)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.juz_count_unit_format, count),
                style = MaterialTheme.typography.titleMedium,
                color = valueColor
            )
        }
    }
}

@Composable
private fun JuzMatrixCard(
    daftarJuz: List<JuzItemUi>,
    selectedJuzNomor: Int?,
    onJuzSelected: (Int) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, ParchmentDivider)
    ) {
        Column(
            modifier = Modifier.padding(HafalanSpacing.SpaceMd),
            verticalArrangement = Arrangement.spacedBy(HafalanSpacing.GutterSm)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarViewMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.juz_matrix_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = stringResource(R.string.juz_matrix_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            val rows = daftarJuz.chunked(5)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { juz ->
                            JuzGridCell(
                                juz = juz,
                                isSelected = juz.nomorJuz == selectedJuzNomor,
                                onClick = { onJuzSelected(juz.nomorJuz) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JuzGridCell(
    juz: JuzItemUi,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val persenInt = juz.progresPersen.roundToInt()
    val (bgColor, textColor, subTextColor) = when {
        juz.progresPersen <= 0f -> Triple(
            JuzTier0Bg,
            MaterialTheme.colorScheme.onSurfaceVariant,
            MaterialTheme.colorScheme.outline
        )
        juz.progresPersen <= 35f -> Triple(
            JuzTier1Bg,
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.onSurfaceVariant
        )
        juz.progresPersen <= 75f -> Triple(
            JuzTier2Bg,
            CanvasCream,
            CanvasCream.copy(alpha = 0.9f)
        )
        else -> Triple(
            JuzTier3Bg,
            CanvasCream,
            CanvasCream.copy(alpha = 0.9f)
        )
    }

    val borderStroke = if (isSelected) {
        BorderStroke(2.dp, MaterialTheme.colorScheme.secondary)
    } else {
        BorderStroke(1.dp, ParchmentDivider)
    }

    Surface(
        modifier = modifier
            .height(56.dp)
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.small,
        color = bgColor,
        border = borderStroke
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(R.string.juz_cell_label_format, juz.nomorJuz),
                style = MaterialTheme.typography.labelSmall,
                color = subTextColor
            )
            Text(
                text = stringResource(R.string.juz_cell_percent_format, persenInt),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (persenInt > 0) FontWeight.Bold else FontWeight.Normal,
                color = textColor
            )
        }
    }
}

@Composable
private fun JuzLegendCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, ParchmentDivider)
    ) {
        Column(
            modifier = Modifier.padding(HafalanSpacing.GutterSm),
            verticalArrangement = Arrangement.spacedBy(HafalanSpacing.SpaceSm)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.juz_legend_title).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = stringResource(R.string.juz_legend_categories),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LegendSwatchItem(
                    color = JuzTier0Bg,
                    label = stringResource(R.string.juz_legend_0),
                    modifier = Modifier.weight(1f)
                )
                LegendSwatchItem(
                    color = JuzTier1Bg,
                    label = stringResource(R.string.juz_legend_1),
                    modifier = Modifier.weight(1f)
                )
                LegendSwatchItem(
                    color = JuzTier2Bg,
                    label = stringResource(R.string.juz_legend_2),
                    modifier = Modifier.weight(1f)
                )
                LegendSwatchItem(
                    color = JuzTier3Bg,
                    label = stringResource(R.string.juz_legend_3),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun LegendSwatchItem(
    color: Color,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraSmall,
        color = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .background(color = color, shape = MaterialTheme.shapes.extraSmall)
                    .border(1.dp, ParchmentDivider, MaterialTheme.shapes.extraSmall)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SelectedJuzDetailPanel(juz: JuzItemUi) {
    val persenInt = juz.progresPersen.roundToInt()
    val namaAwal = juz.namaSurahAwal
        ?: stringResource(R.string.juz_surah_fallback_format, juz.surahAwal)
    val namaAkhir = juz.namaSurahAkhir
        ?: stringResource(R.string.juz_surah_fallback_format, juz.surahAkhir)

    val rangeDescription = if (juz.surahAwal == juz.surahAkhir) {
        stringResource(R.string.juz_range_single_surah_format, namaAwal, juz.ayatAwal, juz.ayatAkhir)
    } else {
        stringResource(
            R.string.juz_range_format,
            namaAwal,
            juz.ayatAwal,
            namaAkhir,
            juz.ayatAkhir
        )
    }

    val barColor = when {
        juz.progresPersen >= 76f -> JuzTier3Bg
        juz.progresPersen >= 36f -> MaterialTheme.colorScheme.secondary
        juz.progresPersen > 0f -> JuzTier2Bg
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    val accentColor = MaterialTheme.colorScheme.secondary

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .drawBehind {
                drawRect(
                    color = accentColor,
                    topLeft = Offset.Zero,
                    size = Size(4.dp.toPx(), size.height)
                )
            },
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, ParchmentDivider)
    ) {
        Column(
            modifier = Modifier.padding(
                start = HafalanSpacing.Margin,
                end = HafalanSpacing.SpaceMd,
                top = HafalanSpacing.SpaceMd,
                bottom = HafalanSpacing.SpaceMd
            ),
            verticalArrangement = Arrangement.spacedBy(HafalanSpacing.SpaceSm)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.extraSmall,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = stringResource(R.string.juz_selected_badge).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.juz_detail_title_format, juz.nomorJuz, persenInt),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = rangeDescription,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.width(HafalanSpacing.GutterSm))

                Surface(
                    modifier = Modifier.size(52.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, ParchmentDivider)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(R.string.juz_cell_percent_format, persenInt),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            LinearProgressIndicator(
                progress = { (juz.progresPersen / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = barColor,
                trackColor = ParchmentTrack,
                gapSize = 0.dp,
                drawStopIndicator = {}
            )

            Text(
                text = stringResource(
                    R.string.juz_detail_ayat_format,
                    juz.ayatTerhafal,
                    juz.totalAyat
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
