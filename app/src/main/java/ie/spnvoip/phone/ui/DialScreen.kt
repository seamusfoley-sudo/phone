package ie.spnvoip.phone.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.RingVolume
import androidx.compose.material.icons.filled.Voicemail
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ie.spnvoip.phone.R
import ie.spnvoip.phone.RegStatus
import ie.spnvoip.phone.SipManager

@Composable
fun DialScreen(reg: RegStatus, number: String, onNumberChange: (String) -> Unit) {
    val registered = reg == RegStatus.Registered

    Column(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.weight(1f))

        // Number + backspace
        Row(Modifier.fillMaxWidth().height(56.dp), verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.size(48.dp))
            Text(
                number, fontSize = 34.sp, fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurface, maxLines = 1,
                overflow = TextOverflow.Clip, textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
            Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                if (number.isNotEmpty()) {
                    IconButton(onClick = { onNumberChange(number.dropLast(1)) }) {
                        Icon(Icons.AutoMirrored.Filled.Backspace, stringResource(R.string.delete),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        Dialpad(
            onKey = { onNumberChange(number + it) },
            onVoicemail = { if (registered) SipManager.dialVoicemail() },
        )

        Spacer(Modifier.height(20.dp))

        // Pickup | Call | (spacer)
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.size(80.dp), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) {
                IconButton(onClick = { SipManager.pickup(number); onNumberChange("") }, enabled = registered) {
                    Icon(Icons.Filled.RingVolume, stringResource(R.string.pickup),
                        tint = if (registered) Brand else MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(stringResource(R.string.pickup), fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            FilledIconButton(
                onClick = { SipManager.dial(number) },
                enabled = number.isNotBlank() && registered,
                modifier = Modifier.size(76.dp).shadow(6.dp, CircleShape),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = Brand, disabledContainerColor = Brand.copy(alpha = 0.45f),
                ),
            ) {
                Icon(Icons.Filled.Call, stringResource(R.string.call), tint = Color.White, modifier = Modifier.size(34.dp))
            }
            Spacer(Modifier.size(80.dp))
        }
        Spacer(Modifier.height(8.dp))
    }
}

private val keys = listOf(
    "1" to "", "2" to "ABC", "3" to "DEF",
    "4" to "GHI", "5" to "JKL", "6" to "MNO",
    "7" to "PQRS", "8" to "TUV", "9" to "WXYZ",
    "*" to "", "0" to "+", "#" to "",
)

/**
 * Plain dial pad: large digits, letters underneath, no key outlines.
 * Long-press 1 = voicemail, long-press 0 = "+".
 * In-call, pass [keyColor] to draw translucent round keys on the dark background.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Dialpad(
    onKey: (String) -> Unit,
    onVoicemail: (() -> Unit)? = null,
    keyColor: Color = Color.Transparent,
    digitColor: Color = MaterialTheme.colorScheme.onSurface,
    lettersColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        keys.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                row.forEach { (digit, letters) ->
                    Column(
                        Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(keyColor)
                            .combinedClickable(
                                onClick = { onKey(digit) },
                                onLongClick = {
                                    when {
                                        digit == "1" && onVoicemail != null -> onVoicemail()
                                        digit == "0" -> onKey("+")
                                        else -> onKey(digit)
                                    }
                                },
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(digit, fontSize = 36.sp, color = digitColor,
                            fontWeight = FontWeight.Light, lineHeight = 38.sp)
                        when {
                            digit == "1" && onVoicemail != null ->
                                Icon(Icons.Filled.Voicemail, stringResource(R.string.voicemail),
                                    tint = lettersColor, modifier = Modifier.size(16.dp))
                            letters.isNotEmpty() ->
                                Text(letters, fontSize = 13.sp, letterSpacing = 1.5.sp, color = lettersColor)
                            else -> Spacer(Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }
}
