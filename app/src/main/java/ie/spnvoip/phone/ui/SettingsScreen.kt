package ie.spnvoip.phone.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ie.spnvoip.phone.AccountConfig
import ie.spnvoip.phone.R
import ie.spnvoip.phone.SipManager
import ie.spnvoip.phone.Transport

/**
 * Sign-in card (first run) and account settings (afterwards).
 * Centred card with the SPN mark, icon-led fields and one blue primary button.
 */
@Composable
fun SettingsScreen(
    current: AccountConfig?,
    onSave: (AccountConfig) -> Unit,
    onRemove: () -> Unit,
) {
    var username by rememberSaveable { mutableStateOf(current?.username ?: "") }
    var password by rememberSaveable { mutableStateOf(current?.password ?: "") }
    var domain by rememberSaveable { mutableStateOf(current?.domain ?: "") }
    var showPassword by rememberSaveable { mutableStateOf(false) }
    var transport by rememberSaveable { mutableStateOf(current?.transport ?: Transport.TCP) }
    var keepAlive by rememberSaveable {
        mutableStateOf((current?.keepAliveSeconds ?: AccountConfig.DEFAULT_KEEPALIVE_TCP).toString())
    }
    var expiry by rememberSaveable {
        mutableStateOf((current?.registerExpirySeconds ?: AccountConfig.DEFAULT_REGISTER_EXPIRY).toString())
    }
    var pickupCode by rememberSaveable { mutableStateOf(current?.pickupCode ?: AccountConfig.DEFAULT_PICKUP_CODE) }
    var directedPrefix by rememberSaveable {
        mutableStateOf(current?.directedPickupPrefix ?: AccountConfig.DEFAULT_DIRECTED_PREFIX)
    }
    var proxy by rememberSaveable { mutableStateOf(current?.outboundProxy ?: "") }
    val stats by SipManager.regStats.collectAsStateWithLifecycle()
    var showAdvanced by rememberSaveable { mutableStateOf(!current?.outboundProxy.isNullOrBlank()) }

    val valid = username.isNotBlank() && domain.isNotBlank()

    Box(
        Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(20.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
        ) {
            Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                SpnLogo(64.dp)
                Spacer(Modifier.height(10.dp))
                Text("SPN", fontSize = 30.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurface)
                Text(stringResource(R.string.brand_subtitle), fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(24.dp))

                Field(R.string.username, username, { username = it.trim() }, Icons.Filled.Person)
                Field(
                    R.string.password, password, { password = it }, Icons.Filled.Lock,
                    keyboard = KeyboardType.Password,
                    hidden = !showPassword,
                    trailing = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                stringResource(if (showPassword) R.string.hide_password else R.string.show_password),
                            )
                        }
                    },
                )
                Field(R.string.server, domain, { domain = it.trim() }, Icons.Filled.Dns,
                    keyboard = KeyboardType.Uri, placeholder = "pbx.example.com")

                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        onSave(
                            AccountConfig(
                                username, password, domain, transport,
                                (keepAlive.toIntOrNull() ?: AccountConfig.DEFAULT_KEEPALIVE_TCP).coerceIn(15, 900),
                                (expiry.toIntOrNull() ?: AccountConfig.DEFAULT_REGISTER_EXPIRY).coerceIn(60, 86400),
                                pickupCode.ifBlank { AccountConfig.DEFAULT_PICKUP_CODE },
                                directedPrefix.ifBlank { AccountConfig.DEFAULT_DIRECTED_PREFIX },
                                proxy.trim(),
                            )
                        )
                    },
                    enabled = valid,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Brand),
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.Login, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.size(8.dp))
                    Text(stringResource(if (current == null) R.string.sign_in else R.string.save_changes),
                        fontSize = 17.sp, fontWeight = FontWeight.Medium)
                }

                if (current != null) {
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onRemove,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, null, tint = HangRed, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.size(8.dp))
                        Text(stringResource(R.string.sign_out), color = HangRed)
                    }
                }

                TextButton(onClick = { showAdvanced = !showAdvanced }, modifier = Modifier.padding(top = 8.dp)) {
                    Text(stringResource(R.string.advanced))
                    Icon(if (showAdvanced) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown, null)
                }

                if (showAdvanced) {
                    Column(Modifier.fillMaxWidth()) {
                        SmallField(R.string.outbound_proxy, proxy, { proxy = it.trim() }, KeyboardType.Uri,
                            R.string.outbound_proxy_hint)
                        Spacer(Modifier.height(6.dp))
                        Text(stringResource(R.string.transport), style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(6.dp))
                        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                            Transport.entries.forEachIndexed { i, t ->
                                SegmentedButton(
                                    selected = transport == t,
                                    onClick = {
                                        transport = t
                                        keepAlive = (if (t == Transport.UDP) AccountConfig.DEFAULT_KEEPALIVE_UDP
                                        else AccountConfig.DEFAULT_KEEPALIVE_TCP).toString()
                                    },
                                    shape = SegmentedButtonDefaults.itemShape(i, Transport.entries.size),
                                ) { Text(t.name) }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        SmallField(R.string.keepalive_seconds, keepAlive, { keepAlive = it.filter(Char::isDigit).take(4) },
                            KeyboardType.Number, R.string.keepalive_hint)
                        SmallField(R.string.register_expiry, expiry, { expiry = it.filter(Char::isDigit).take(5) },
                            KeyboardType.Number, R.string.register_expiry_hint)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(Modifier.weight(1f)) {
                                SmallField(R.string.pickup_code, pickupCode, { pickupCode = it.trim() }, KeyboardType.Phone)
                            }
                            Box(Modifier.weight(1f)) {
                                SmallField(R.string.directed_pickup, directedPrefix, { directedPrefix = it.trim() }, KeyboardType.Phone)
                            }
                        }
                        Text(stringResource(R.string.pickup_hint), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)

                        if (stats.count > 0) {
                            Spacer(Modifier.height(14.dp))
                            val fmt = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
                            val gap = if (stats.previousAt > 0) " · " + stringResource(
                                R.string.reg_gap, ((stats.lastAt - stats.previousAt) / 1000).toInt()
                            ) else ""
                            Text(
                                stringResource(R.string.reg_stats, stats.count, fmt.format(java.util.Date(stats.lastAt))) + gap,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Label above a rounded, filled field with a leading icon (sign-in card style). */
@Composable
private fun Field(
    label: Int, value: String, onChange: (String) -> Unit, icon: ImageVector,
    keyboard: KeyboardType = KeyboardType.Text,
    hidden: Boolean = false,
    placeholder: String? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Column(Modifier.fillMaxWidth().padding(bottom = 14.dp)) {
        Text(stringResource(label), fontWeight = FontWeight.Medium, fontSize = 15.sp,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp))
        OutlinedTextField(
            value = value, onValueChange = onChange, singleLine = true,
            leadingIcon = { Icon(icon, null) },
            trailingIcon = trailing,
            placeholder = placeholder?.let { { Text(it) } },
            visualTransformation = if (hidden) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboard),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedBorderColor = Brand,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun SmallField(label: Int, value: String, onChange: (String) -> Unit, keyboard: KeyboardType, hint: Int? = null) {
    OutlinedTextField(
        value = value, onValueChange = onChange, singleLine = true,
        label = { Text(stringResource(label)) },
        supportingText = hint?.let { { Text(stringResource(it)) } },
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
    )
}
