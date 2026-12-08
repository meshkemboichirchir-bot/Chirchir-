package com.example.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.StudioLogoMark
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldMetallic
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite

@Composable
fun AdminAuthScreen(
    hasPasscode: Boolean,
    recoveryHint: String,
    onSetupPasscode: (String, String, (Result<Unit>) -> Unit) -> Unit,
    onVerifyPasscode: (String, (Boolean) -> Unit) -> Unit,
    onBackToPublic: () -> Unit
) {
    var passcode by remember { mutableStateOf("") }
    var confirmPasscode by remember { mutableStateOf("") }
    var hint by remember { mutableStateOf("") }
    var showPasscode by remember { mutableStateOf(false) }
    var showHint by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
            border = BorderStroke(1.dp, GoldMetallic.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                StudioLogoMark(size = 64.dp)
                Spacer(Modifier.height(14.dp))
                Text(
                    text = if (hasPasscode) "Studio Admin Login" else "Create Admin Passcode",
                    style = MaterialTheme.typography.headlineLarge,
                    color = PureWhite
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (hasPasscode) {
                        "Enter your private studio passcode to manage portfolio, rate card, clients, and enquiries."
                    } else {
                        "Set up a private administrator passcode (4+ characters) to protect your studio dashboard."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSlate
                )
                Spacer(Modifier.height(20.dp))

                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldMetallic,
                    unfocusedBorderColor = BorderHairline,
                    focusedContainerColor = ObsidianBlack,
                    unfocusedContainerColor = ObsidianBlack
                )

                OutlinedTextField(
                    value = passcode,
                    onValueChange = {
                        passcode = it
                        errorMessage = null
                    },
                    label = { Text(if (hasPasscode) "Admin Passcode" else "New Passcode (4+ chars)") },
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = GoldMetallic) },
                    trailingIcon = {
                        IconButton(onClick = { showPasscode = !showPasscode }) {
                            Icon(
                                if (showPasscode) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = "Toggle passcode visibility"
                            )
                        }
                    },
                    visualTransformation = if (showPasscode) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_passcode_input")
                )

                if (!hasPasscode) {
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = confirmPasscode,
                        onValueChange = {
                            confirmPasscode = it
                            errorMessage = null
                        },
                        label = { Text("Confirm Passcode") },
                        visualTransformation = if (showPasscode) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_confirm_passcode_input")
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = hint,
                        onValueChange = { hint = it },
                        label = { Text("Optional Recovery Hint") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (errorMessage != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CrimsonError
                    )
                }

                if (hasPasscode && recoveryHint.isNotBlank()) {
                    TextButton(onClick = { showHint = !showHint }) {
                        Text(
                            if (showHint) "Hint: $recoveryHint" else "Show Passcode Hint",
                            color = GoldHighlight
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                GoldPrimaryButton(
                    text = if (hasPasscode) "Unlock Admin Studio" else "Set Passcode & Enter",
                    testTag = "admin_unlock_button",
                    onClick = {
                        if (hasPasscode) {
                            onVerifyPasscode(passcode) { ok ->
                                if (!ok) errorMessage = "Incorrect passcode. Please try again."
                            }
                        } else {
                            if (passcode.trim().length < 4) {
                                errorMessage = "Passcode must be at least 4 characters."
                            } else if (passcode != confirmPasscode) {
                                errorMessage = "Passcodes do not match."
                            } else {
                                onSetupPasscode(passcode, hint) { res ->
                                    res.onFailure { errorMessage = it.message ?: "Setup failed" }
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                GoldOutlinedButton(
                    text = "Back to Public Website",
                    onClick = onBackToPublic,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "admin_back_public_button"
                )
            }
        }
    }
}
