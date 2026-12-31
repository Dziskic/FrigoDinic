package com.FrigoDinic.com

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun FrigoBrandLogo(
    modifier: Modifier = Modifier,
    iconSize: Dp = 44.dp,
    showTitle: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_frigodinic_logo),
            contentDescription = "FrigoDinic logo",
            modifier = Modifier.size(iconSize),
            contentScale = ContentScale.Fit
        )
        if (showTitle) {
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "FrigoDinic",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
