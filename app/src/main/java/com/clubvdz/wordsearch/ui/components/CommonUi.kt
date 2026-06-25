package com.clubvdz.wordsearch.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

// Tap targets are generous and buttons are big with plain-language labels
// (spec §2). These wrappers keep that consistent across every screen.

private val BigButtonShape = RoundedCornerShape(18.dp)
private val MinTouchTarget = 64.dp

@Composable
fun BigPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = BigButtonShape,
        modifier = modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 14.dp, horizontal = 20.dp),
    ) {
        ButtonRow(text, icon)
    }
}

@Composable
fun BigSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = BigButtonShape,
        modifier = modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 14.dp, horizontal = 20.dp),
    ) {
        ButtonRow(text, icon)
    }
}

@Composable
private fun ButtonRow(text: String, icon: ImageVector?) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth(),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(28.dp).padding(end = 0.dp))
            androidx.compose.foundation.layout.Spacer(Modifier.size(12.dp))
        }
        Text(text, style = MaterialTheme.typography.titleLarge)
    }
}
