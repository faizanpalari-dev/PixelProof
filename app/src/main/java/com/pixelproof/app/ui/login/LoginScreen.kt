package com.pixelproof.app.ui.login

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pixelproof.app.ui.theme.Lime
import com.pixelproof.app.ui.theme.Muted
import com.pixelproof.app.ui.theme.OnLime
import com.pixelproof.app.ui.theme.Panel
import com.pixelproof.app.ui.theme.Red

@Composable
fun LoginScreen(
    onLoggedIn: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val buttonShape = RoundedCornerShape(14.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 20.dp)
    ) {
        // Logo and app name
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(Lime),
                contentAlignment = Alignment.Center
            ) { Text("▦", color = OnLime, fontWeight = FontWeight.Black) }
            Text("PixelProof", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
        }

        Spacer(Modifier.height(36.dp))
        Text("Know what's real.", fontSize = 31.sp, fontWeight = FontWeight.Bold)
        Text("Check if a photo was made by AI in seconds.", color = Muted)

        Spacer(Modifier.height(28.dp))

        // Log in / Register tabs
        Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Panel).padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ModeTab("Log in", selected = !state.isRegister, modifier = Modifier.weight(1f)) {
                viewModel.onModeChange(false)
            }
            ModeTab("Register", selected = state.isRegister, modifier = Modifier.weight(1f)) {
                viewModel.onModeChange(true)
            }
        }

        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = state.email,
            onValueChange = viewModel::onEmailChange,
            label = { Text("Email") },
            placeholder = { Text("you@example.com") },
            singleLine = true,
            shape = RoundedCornerShape(13.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = state.password,
            onValueChange = viewModel::onPasswordChange,
            label = { Text("Password") },
            singleLine = true,
            shape = RoundedCornerShape(13.dp),
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Forgot password?",
            color = Lime,
            fontSize = 12.sp,
            modifier = Modifier
                .align(Alignment.End)
                .padding(vertical = 10.dp)
                .clickable { viewModel.onComingSoon() }
        )

        state.message?.let {
            Text(it, color = Red, fontSize = 13.sp, modifier = Modifier.padding(bottom = 8.dp))
        }

        Button(
            onClick = { if (viewModel.submit()) onLoggedIn() },
            shape = buttonShape,
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text(if (state.isRegister) "Create account" else "Log in", fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(18.dp))
        Text("or", color = Muted, fontSize = 12.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(18.dp))

        OutlinedButton(
            onClick = viewModel::onComingSoon,
            shape = buttonShape,
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) { Text("Continue with Google") }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = viewModel::onComingSoon,
            shape = buttonShape,
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) { Text("Continue with Apple") }
    }
}

@Composable
private fun ModeTab(text: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(11.dp))
            .background(if (selected) Lime else Panel)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = if (selected) OnLime else Muted, fontWeight = FontWeight.Bold)
    }
}
