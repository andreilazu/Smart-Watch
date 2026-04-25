package com.example.myapplication.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.domain.model.Mood

/**
 * Round avatar that renders the [Mood]'s emoji on a tinted background.
 * Placeholder visual — swap in vector / illustration art later without
 * touching the screens that use this.
 */
@Composable
fun AvatarView(
    mood: Mood,
    modifier: Modifier = Modifier,
    size: Int = 96
) {
    val tint = when (mood) {
        Mood.BEACH_COOL -> Color(0xFFFFE082)
        Mood.TIRED_ZOMBIE -> Color(0xFFCFD8DC)
        Mood.GRUMPY -> Color(0xFFFFAB91)
        Mood.ANXIOUS -> Color(0xFFB39DDB)
        Mood.WOBBLY -> Color(0xFFEF9A9A)
        Mood.UNKNOWN -> MaterialTheme.colorScheme.surfaceVariant
    }
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(tint),
        contentAlignment = Alignment.Center
    ) {
        Text(text = mood.emoji, fontSize = (size * 0.55f).sp)
    }
}
