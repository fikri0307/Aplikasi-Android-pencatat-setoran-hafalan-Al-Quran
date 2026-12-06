package com.fikri.hafalanquran.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fikri.hafalanquran.R
import com.fikri.hafalanquran.data.local.entity.StatusSetoran
import com.fikri.hafalanquran.ui.theme.ChipLancarContainer
import com.fikri.hafalanquran.ui.theme.ChipUlangContainer

@Composable
fun StatusSetoranBadge(
    status: StatusSetoran,
    modifier: Modifier = Modifier
) {
    val isLancar = status == StatusSetoran.LANCAR
    val bgColor = if (isLancar) ChipLancarContainer else ChipUlangContainer
    val fgColor = if (isLancar) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.onSecondaryContainer
    }
    val dotColor = if (isLancar) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.secondary
    }

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = bgColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(color = dotColor, shape = CircleShape)
            )
            Text(
                text = stringResource(
                    if (isLancar) R.string.status_lancar else R.string.status_perlu_diulang
                ),
                style = MaterialTheme.typography.labelSmall,
                color = fgColor
            )
        }
    }
}
