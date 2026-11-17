package com.mediscan.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mediscan.ui.theme.*
import com.mediscan.utils.Constants

@Composable
fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor, borderColor, label) = when (status.lowercase()) {
        Constants.STATUS_GENUINE, "valid", "active" -> Quad(
            GreenSuccessBg.copy(alpha = 0.4f),
            GreenSuccess,
            GreenSuccess.copy(alpha = 0.6f),
            "GENUINE / ACTIVE"
        )
        Constants.STATUS_SUSPICIOUS, "recalled", "flagged" -> Quad(
            RedDangerBg.copy(alpha = 0.45f),
            RedDanger,
            RedDanger,
            "SUSPICIOUS / RECALLED"
        )
        Constants.STATUS_EXPIRED -> Quad(
            AmberWarningBg.copy(alpha = 0.4f),
            AmberWarning,
            AmberWarning,
            "EXPIRED"
        )
        Constants.STATUS_NOT_FOUND -> Quad(
            SlateBorder.copy(alpha = 0.5f),
            TextSecondary,
            SlateBorder,
            "NOT REGISTERED"
        )
        "pending" -> Quad(
            AmberWarningBg.copy(alpha = 0.35f),
            AmberWarning,
            AmberWarning.copy(alpha = 0.5f),
            "PENDING REVIEW"
        )
        "rejected" -> Quad(
            RedDangerBg.copy(alpha = 0.35f),
            RedDanger,
            RedDanger.copy(alpha = 0.5f),
            "REJECTED"
        )
        else -> Quad(
            SlateBorder.copy(alpha = 0.4f),
            TextSecondary,
            SlateBorder,
            status.uppercase()
        )
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
