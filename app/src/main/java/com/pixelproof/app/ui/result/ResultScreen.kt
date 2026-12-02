package com.pixelproof.app.ui.result

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.pixelproof.app.domain.model.ScanResult
import com.pixelproof.app.domain.model.Verdict
import com.pixelproof.app.ui.components.verdictColor
import com.pixelproof.app.ui.theme.Line
import com.pixelproof.app.ui.theme.Muted
import com.pixelproof.app.ui.theme.Panel

@Composable
fun ResultScreen(
    onBack: () -> Unit,
    onScanAnother: () -> Unit,
    viewModel: ResultViewModel = hiltViewModel()
) {
    val result by viewModel.result.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) { Text("‹  Back", color = Muted) }
            Text("SCAN REPORT", color = Muted, fontSize = 12.sp)
        }

        val scan = result
        if (scan == null) {
            Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            ResultContent(
                scan = scan,
                onShare = {
                    val text = "PixelProof report: ${scan.fileName} is ${headline(scan.verdict)} " +
                        "(AI score ${scan.aiScore}%)."
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, text)
                    }
                    context.startActivity(Intent.createChooser(intent, "Share report"))
                },
                onScanAnother = onScanAnother
            )
        }
    }
}

@Composable
private fun ResultContent(scan: ScanResult, onShare: () -> Unit, onScanAnother: () -> Unit) {
    val color = verdictColor(scan.verdict)
    val cardShape = RoundedCornerShape(17.dp)

    AsyncImage(
        model = scan.imageUri,
        contentDescription = "Scanned image",
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Line)
    )

    Spacer(Modifier.height(20.dp))

    // Verdict card
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(Panel)
            .border(1.dp, color.copy(alpha = 0.5f), cardShape)
            .padding(18.dp)
    ) {
        Text("Verdict", color = Muted, fontSize = 12.sp)
        Text(headline(scan.verdict), color = color, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(explanation(scan.verdict), color = Muted, fontSize = 13.sp)

        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("AI score", fontSize = 13.sp)
            Text("${scan.aiScore}%", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(7.dp))
        LinearProgressIndicator(
            progress = { scan.aiScore / 100f },
            color = color,
            trackColor = Line,
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(10.dp))
        )
    }

    Spacer(Modifier.height(14.dp))

    // How it was shared + the error-rate promise
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(Panel)
            .border(1.dp, Line, cardShape)
            .padding(16.dp)
    ) {
        Text("Sharing route", color = Muted, fontSize = 12.sp)
        Text(scan.route, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text("Error rate", color = Muted, fontSize = 12.sp)
        Text(
            "On this route, at most ${scan.errorRate}% of real images are wrongly called AI.",
            fontSize = 14.sp
        )
    }

    Spacer(Modifier.height(16.dp))

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
            onClick = onShare,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).height(50.dp)
        ) { Text("Share report", fontWeight = FontWeight.Bold) }
        OutlinedButton(
            onClick = onScanAnother,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).height(50.dp)
        ) { Text("Scan another") }
    }

    Text(
        "PixelProof checks if an image was made by AI. It does not check if a caption or claim is true.",
        color = Muted,
        fontSize = 12.sp,
        modifier = Modifier.padding(vertical = 14.dp)
    )
}

private fun headline(verdict: Verdict) = when (verdict) {
    Verdict.AI -> "Likely AI-generated"
    Verdict.REAL -> "Likely a real photo"
    Verdict.CANT_TELL -> "Can't tell"
}

private fun explanation(verdict: Verdict) = when (verdict) {
    Verdict.AI -> "This image looks like it was made by AI."
    Verdict.REAL -> "This image looks like a real photo."
    Verdict.CANT_TELL -> "The image is too compressed or damaged for a safe answer."
}
