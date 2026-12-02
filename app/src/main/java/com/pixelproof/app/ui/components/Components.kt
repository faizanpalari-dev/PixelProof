package com.pixelproof.app.ui.components

import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.pixelproof.app.domain.model.ScanResult
import com.pixelproof.app.domain.model.Verdict
import com.pixelproof.app.ui.theme.Gold
import com.pixelproof.app.ui.theme.Line
import com.pixelproof.app.ui.theme.Lime
import com.pixelproof.app.ui.theme.Muted
import com.pixelproof.app.ui.theme.Panel
import com.pixelproof.app.ui.theme.Red

fun verdictColor(verdict: Verdict): Color = when (verdict) {
    Verdict.AI -> Red
    Verdict.REAL -> Lime
    Verdict.CANT_TELL -> Gold
}

fun timeAgo(time: Long): String =
    DateUtils.getRelativeTimeSpanString(
        time, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS
    ).toString()

@Composable
fun VerdictPill(verdict: Verdict, score: Int) {
    val color = verdictColor(verdict)
    Text(
        text = "${verdict.label} · $score%",
        color = color,
        fontSize = 11.sp,
        modifier = Modifier
            .border(1.dp, color, RoundedCornerShape(20.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    )
}

// One row in the Recent list and in the History list.
@Composable
fun ScanItemRow(scan: ScanResult, onClick: () -> Unit) {
    val shape = RoundedCornerShape(17.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Panel)
            .border(1.dp, Line, shape)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AsyncImage(
            model = scan.imageUri,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Line)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = scan.fileName,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(text = timeAgo(scan.time), color = Muted, fontSize = 12.sp)
        }
        VerdictPill(scan.verdict, scan.aiScore)
    }
}
