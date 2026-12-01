package ie.spnvoip.phone.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.SwapCalls
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ie.spnvoip.phone.CallPhase
import ie.spnvoip.phone.CallUi
import ie.spnvoip.phone.R
import ie.spnvoip.phone.SipManager
import kotlinx.coroutines.delay

private val Soft = Color.White.copy(alpha = 0.65f)

@Composable
fun CallScreen(call: CallUi) {
    var showKeypad by remember { mutableStateOf(false) }
    var showTransfer by remember { mutableStateOf(false) }
    var transferTo by remember { mutableStateOf("") }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }

    // Ticks only while a call is connected and this screen is visible.
    LaunchedEffect(call.phase) {
        while (call.phase == CallPhase.Active) {
            now = System.currentTimeMillis(); delay(1000)
        }
    }

    val subtitle = when (call.phase) {
        CallPhase.Incoming -> stringResource(R.string.incoming_call)
        CallPhase.Outgoing -> stringResource(R.string.calling_short)
        CallPhase.Active -> formatDuration(now - call.connectedAt)
        CallPhase.Ended -> stringResource(R.string.call_ended)
        CallPhase.Idle -> ""
    }
    val compact = showKeypad || showTransfer

    Box(Modifier.fillMaxSize().background(Navy)) {
        Column(
            Modifier.safeDrawingPadding().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("SPN", color = Soft, fontSize = 13.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
            Spacer(Modifier.height(if (compact) 16.dp else 48.dp))

            if (!compact) {
                Box(
                    Modifier.size(96.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(initials(call.remote), color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(Modifier.height(20.dp))
            }
            Text(call.remote, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Medium, maxLines = 1)
            Spacer(Modifier.height(6.dp))
            Text(subtitle, color = Soft, fontSize = 16.sp)
            call.notice?.let {
                Spacer(Modifier.height(10.dp))
                Text(
                    it, color = Color.White, fontSize = 14.sp,
                    modifier = Modifier.clip(CircleShape).background(Brand).padding(horizontal = 14.dp, vertical = 6.dp),
                )
            }

            Spacer(Modifier.weight(1f))

            if (call.phase == CallPhase.Incoming) {
                Row(horizontalArrangement = Arrangement.spacedBy(80.dp)) {
                    Labeled(stringResource(R.string.decline)) {
                        RoundButton(Icons.Filled.CallEnd, HangRed, stringResource(R.string.decline)) { SipManager.hangUp() }
                    }
                    Labeled(stringResource(R.string.answer)) {
                        RoundButton(Icons.Filled.Call, CallGreen, stringResource(R.string.answer)) { SipManager.answer() }
                    }
                }
            } else if (call.phase != CallPhase.Ended) {
                if (showTransfer && call.phase == CallPhase.Active) {
                    OutlinedTextField(
                        value = transferTo,
                        onValueChange = { v -> transferTo = v.filter { it.isLetterOrDigit() || it in "*#+@._-" } },
                        label = { Text(stringResource(R.string.transfer_to)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedBorderColor = Color.White, unfocusedBorderColor = Soft,
                            focusedLabelColor = Color.White, unfocusedLabelColor = Soft,
                            cursorColor = Color.White,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TextButton(onClick = { showTransfer = false; transferTo = "" }) {
                            Text(stringResource(R.string.cancel), color = Color.White)
                        }
                        Button(
                            onClick = { if (SipManager.transfer(transferTo)) showTransfer = false },
                            enabled = transferTo.isNotBlank() && !call.transferring,
                            colors = ButtonDefaults.buttonColors(containerColor = Brand),
                        ) { Text(stringResource(R.string.transfer)) }
                    }
                    Spacer(Modifier.height(24.dp))
                } else if (showKeypad) {
                    Dialpad(
                        onKey = { SipManager.sendDtmf(it.first()) },
                        keyColor = Color.White.copy(alpha = 0.10f),
                        borderColor = Color.Transparent,
                        digitColor = Color.White,
                        lettersColor = Soft,
                    )
                    Spacer(Modifier.height(24.dp))
                }

                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    Toggle(if (call.muted) Icons.Filled.MicOff else Icons.Filled.Mic, call.muted, stringResource(R.string.mute)) {
                        SipManager.toggleMute()
                    }
                    Toggle(Icons.Filled.Dialpad, showKeypad, stringResource(R.string.keypad)) {
                        showKeypad = !showKeypad
                        if (showKeypad) showTransfer = false
                    }
                    Toggle(Icons.AutoMirrored.Filled.VolumeUp, call.speaker, stringResource(R.string.speaker)) {
                        SipManager.toggleSpeaker()
                    }
                    if (call.phase == CallPhase.Active) {
                        Toggle(Icons.Filled.SwapCalls, showTransfer, stringResource(R.string.transfer)) {
                            showTransfer = !showTransfer
                            if (showTransfer) showKeypad = false
                        }
                    }
                }
                Spacer(Modifier.height(32.dp))
                RoundButton(Icons.Filled.CallEnd, HangRed, stringResource(R.string.hang_up)) { SipManager.hangUp() }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun Labeled(label: String, content: @Composable () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        content()
        Text(label, color = Soft, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
private fun RoundButton(icon: ImageVector, color: Color, label: String, onClick: () -> Unit) {
    FilledIconButton(
        onClick = onClick,
        modifier = Modifier.size(72.dp),
        colors = IconButtonDefaults.filledIconButtonColors(containerColor = color),
    ) { Icon(icon, label, tint = Color.White, modifier = Modifier.size(32.dp)) }
}

@Composable
private fun Toggle(icon: ImageVector, on: Boolean, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        FilledTonalIconToggleButton(
            checked = on, onCheckedChange = { onClick() }, modifier = Modifier.size(60.dp),
            colors = IconButtonDefaults.filledTonalIconToggleButtonColors(
                containerColor = Color.White.copy(alpha = 0.12f), contentColor = Color.White,
                checkedContainerColor = Color.White, checkedContentColor = Navy,
            ),
        ) { Icon(icon, label) }
        Text(label, color = Soft, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
    }
}

private fun initials(name: String): String {
    val parts = name.trim().split(" ", ".", "_").filter { it.isNotBlank() }
    return when {
        parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
        name.isNotBlank() -> name.trim().take(2).uppercase()
        else -> "?"
    }
}

private fun formatDuration(ms: Long): String {
    val s = (ms / 1000).coerceAtLeast(0)
    return if (s >= 3600) "%d:%02d:%02d".format(s / 3600, (s % 3600) / 60, s % 60)
    else "%02d:%02d".format(s / 60, s % 60)
}
