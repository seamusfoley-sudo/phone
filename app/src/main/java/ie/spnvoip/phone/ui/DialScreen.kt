package ie.spnvoip.phone.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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
        Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.weight(1f))

        Text(
            number.ifEmpty { stringResource(R.string.enter_number) },
            fontSize = if (number.isEmpty()) 18.sp else 34.sp,
            fontWeight = FontWeight.Light,
            color = if (number.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant
            else MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Clip,
            modifier = Modifier.padding(bottom = 20.dp),
        )

        Dialpad(onKey = { onNumberChange(number + it) })

        Spacer(Modifier.height(20.dp))

        // Pickup | Call | Backspace
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.size(76.dp), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) {
                IconButton(onClick = { SipManager.pickup(number); onNumberChange("") }, enabled = registered) {
                    Icon(Icons.Filled.RingVolume, stringResource(R.string.pickup),
                        tint = if (registered) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(stringResource(R.string.pickup), style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            FilledIconButton(
                onClick = { SipManager.dial(number) },
                enabled = number.isNotBlank() && registered,
                modifier = Modifier.size(72.dp),
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = CallGreen),
            ) {
                Icon(Icons.Filled.Call, stringResource(R.string.call), tint = Color.White, modifier = Modifier.size(32.dp))
            }

            Box(Modifier.size(76.dp), contentAlignment = Alignment.Center) {
                if (number.isNotEmpty()) {
                    IconButton(onClick = { onNumberChange(number.dropLast(1)) }) {
                        Icon(Icons.AutoMirrored.Filled.Backspace, stringResource(R.string.delete),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

private val keys = listOf(
    "1" to "", "2" to "ABC", "3" to "DEF",
    "4" to "GHI", "5" to "JKL", "6" to "MNO",
    "7" to "PQRS", "8" to "TUV", "9" to "WXYZ",
    "*" to "", "0" to "+", "#" to "",
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Dialpad(
    onKey: (String) -> Unit,
    keyColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    digitColor: Color = MaterialTheme.colorScheme.onSurface,
    lettersColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        keys.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(26.dp)) {
                row.forEach { (digit, letters) ->
                    Column(
                        Modifier
                            .size(74.dp)
                            .clip(CircleShape)
                            .background(keyColor)
                            .border(1.dp, borderColor, CircleShape)
                            .combinedClickable(
                                onClick = { onKey(digit) },
                                onLongClick = { onKey(if (digit == "0") "+" else digit) },
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(digit, fontSize = 28.sp, color = digitColor)
                        if (letters.isNotEmpty()) {
                            Text(letters, fontSize = 10.sp, letterSpacing = 1.sp, color = lettersColor)
                        }
                    }
                }
            }
        }
    }
}
