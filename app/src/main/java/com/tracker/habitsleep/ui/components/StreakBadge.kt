package com.tracker.habitsleep.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tracker.habitsleep.ui.theme.AccentTeal
import com.tracker.habitsleep.ui.theme.StreakFlame

@Composable
fun StreakBadge(
    streakDays: Int,
    isQuitHabit: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (streakDays <= 0) return

    val daysText = when {
        streakDays % 10 == 1 && streakDays % 100 != 11 -> "$streakDays день"
        streakDays % 10 in 2..4 && streakDays % 100 !in 12..14 -> "$streakDays дня"
        else -> "$streakDays дней"
    }

    val icon = if (isQuitHabit) "🛡️" else "🔥"
    val badgeColor = if (isQuitHabit) AccentTeal else StreakFlame
    val badgeLabel = if (isQuitHabit) "$daysText чистоты" else daysText

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(badgeColor.copy(alpha = 0.15f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = icon,
            fontSize = 12.sp
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = badgeLabel,
            color = badgeColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
