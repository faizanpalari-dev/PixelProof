package com.pixelproof.app.ui.scan

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pixelproof.app.ui.components.ScanItemRow
import com.pixelproof.app.ui.theme.Lime
import com.pixelproof.app.ui.theme.Muted
import com.pixelproof.app.ui.theme.Panel
import com.pixelproof.app.ui.theme.Red

@Composable
fun ScanScreen(
    sharedUri: String?,
    onSharedHandled: () -> Unit,
    onOpenResult: (Long) -> Unit,
    onSeeAll: () -> Unit,
    viewModel: ScanViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val recent by viewModel.recent.collectAsStateWithLifecycle()

    // Opens the phone's photo picker.
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.scan(uri.toString())
    }

    // An image shared from WhatsApp: scan it right away.
    LaunchedEffect(sharedUri) {
        if (sharedUri != null) {
            viewModel.scan(sharedUri)
            onSharedHandled()
        }
    }

    // When the scan finishes, open the result screen.
    LaunchedEffect(Unit) {
        viewModel.openResult.collect { id -> onOpenResult(id) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 16.dp)
    ) {
        Text("Scan a photo", fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text("Pick an image, or share one straight from WhatsApp.", color = Muted)

        Spacer(Modifier.height(24.dp))

        UploadBox(isLoading = state.isLoading) {
            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        state.error?.let {
            Text(it, color = Red, fontSize = 13.sp, modifier = Modifier.padding(top = 12.dp))
        }

        Spacer(Modifier.height(28.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Recent", fontWeight = FontWeight.Bold)
            Text("See all", color = Lime, fontSize = 12.sp, modifier = Modifier.clickable { onSeeAll() })
        }

        Spacer(Modifier.height(4.dp))

        if (recent.isEmpty()) {
            Text(
                "No scans yet. Your results will show here.",
                color = Muted,
                modifier = Modifier.padding(vertical = 24.dp).fillMaxWidth()
            )
        } else {
            recent.forEach { scan ->
                Spacer(Modifier.height(12.dp))
                ScanItemRow(scan = scan, onClick = { onOpenResult(scan.id) })
            }
        }
    }
}

@Composable
private fun UploadBox(isLoading: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(205.dp)
            .clip(shape)
            .background(Panel)
            .clickable(enabled = !isLoading, onClick = onClick)
            .drawBehind {
                // Dashed border like in the prototype.
                drawRoundRect(
                    color = Muted,
                    cornerRadius = CornerRadius(18.dp.toPx()),
                    style = Stroke(
                        width = 3f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 14f))
                    )
                )
            }
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (isLoading) {
                CircularProgressIndicator(color = Lime)
                Text("Scanning image…", fontWeight = FontWeight.Bold)
                Text("This can take a few seconds", color = Muted, fontSize = 12.sp)
            } else {
                Text("⇧", fontSize = 30.sp, color = Lime)
                Text("Tap to choose an image", fontWeight = FontWeight.Bold)
                Text("JPG, PNG or WebP · up to 20 MB", color = Muted, fontSize = 12.sp)
            }
        }
    }
}
