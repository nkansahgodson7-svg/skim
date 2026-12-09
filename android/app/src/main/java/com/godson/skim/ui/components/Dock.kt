package com.godson.skim.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.godson.skim.ui.theme.SkimTheme

class DockTab(val label: String, @DrawableRes val icon: Int)

/** Floating dock: black pill, the selected tab expands into an accent pill with its label. */
@Composable
fun Dock(tabs: List<DockTab>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val colors = SkimTheme.colors
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(32.dp))
            .background(colors.dock)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.forEachIndexed { index, tab ->
            val isSelected = index == selected
            Row(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(if (isSelected) colors.accent else Color.Transparent)
                    .selectable(selected = isSelected, role = Role.Tab, onClick = { onSelect(index) })
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val tint = if (isSelected) colors.onAccent else Color.White
                // The selected tab's label is read from its text; unselected tabs need a description.
                Icon(
                    painter = painterResource(tab.icon),
                    contentDescription = if (isSelected) null else tab.label,
                    tint = tint,
                )
                if (isSelected) {
                    Text(tab.label, color = tint, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
