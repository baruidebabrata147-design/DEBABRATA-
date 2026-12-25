package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.DuskPlum
import com.example.ui.theme.GulabRose
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.RoyalPlum
import com.example.ui.theme.WarmIvory
import com.google.firebase.Timestamp

@Composable
fun ProfileAvatar(
    displayName: String,
    photoUrl: String,
    size: Dp = 42.dp,
    showGoldRing: Boolean = true,
    modifier: Modifier = Modifier
) {
    val ringModifier = if (showGoldRing) {
        Modifier.border(
            width = 1.5.dp,
            brush = Brush.linearGradient(listOf(MarigoldGold, GulabRose)),
            shape = CircleShape
        )
    } else {
        Modifier
    }

    val initial = displayName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "क"

    Box(
        modifier = modifier
            .size(size)
            .then(ringModifier)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(DuskPlum, RoyalPlum)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        if (photoUrl.isNotBlank()) {
            AsyncImage(
                model = photoUrl,
                contentDescription = "$displayName avatar",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Text(
                text = initial,
                fontFamily = PlayfairDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.42f).sp,
                color = MarigoldGold
            )
        }
    }
}

fun formatRelativeTime(timestamp: Timestamp?): String {
    if (timestamp == null) return "अभी"
    val diffSec = ((System.currentTimeMillis() - timestamp.toDate().time) / 1000L).coerceAtLeast(0L)
    return when {
        diffSec < 60L -> "अभी"
        diffSec < 3600L -> "${diffSec / 60L} मि"
        diffSec < 86400L -> "${diffSec / 3600L} घं"
        diffSec < 604800L -> "${diffSec / 86400L} दि"
        else -> "${diffSec / 604800L} स"
    }
}

fun formatDuration(durationMs: Long): String {
    if (durationMs <= 0L) return "0:15"
    val totalSec = durationMs / 1000L
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return "%d:%02d".format(min, sec)
}
