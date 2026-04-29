package com.test.note.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val MemoColors = listOf(
    Color(0xFFFFFFFF),  // 0 = none
    Color(0xFFEF9A9A),  // 1 = red
    Color(0xFFFFCC80),  // 2 = orange
    Color(0xFFFFF59D),  // 3 = yellow
    Color(0xFFA5D6A7),  // 4 = green
    Color(0xFF90CAF9),  // 5 = blue
)

@Composable
fun ColorPickerRow(selected: Int, onSelect: (Int) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        MemoColors.forEachIndexed { index, color ->
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(color)
                    .then(
                        if (index == selected)
                            Modifier.border(2.dp, Color.DarkGray, CircleShape)
                        else
                            Modifier.border(1.dp, Color.LightGray, CircleShape)
                    )
                    .clickable { onSelect(index) }
            )
        }
    }
}
