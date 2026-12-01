package ie.spnvoip.phone.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ie.spnvoip.phone.R
import ie.spnvoip.phone.RegStatus
import ie.spnvoip.phone.label

enum class Tab { Keypad, Recents, Settings }

/** Navy brand header: SPN wordmark on the left, extension + registration state on the right. */
@Composable
fun BrandHeader(reg: RegStatus, extension: String?) {
    val dot = when (reg) {
        RegStatus.Registered -> CallGreen
        RegStatus.Connecting -> Amber
        RegStatus.Failed -> HangRed
        else -> Color(0xFF8A97AB)
    }
    Box(
        Modifier
            .fillMaxWidth()
            .background(Navy)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("SPN", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
            Spacer(Modifier.width(6.dp))
            Text(
                stringResource(R.string.brand_tagline), color = Color.White.copy(alpha = 0.6f),
                fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp),
            )
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(dot))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(reg.label()), color = Color.White, fontSize = 13.sp)
                }
                if (!extension.isNullOrBlank()) {
                    Text(
                        stringResource(R.string.ext_label, extension),
                        color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp,
                    )
                }
            }
        }
    }
}

@Composable
fun BottomTabs(current: Tab, onSelect: (Tab) -> Unit, missed: Int) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
        NavigationBarItem(
            selected = current == Tab.Keypad, onClick = { onSelect(Tab.Keypad) },
            icon = { Icon(Icons.Filled.Dialpad, null) },
            label = { Text(stringResource(R.string.tab_keypad)) },
        )
        NavigationBarItem(
            selected = current == Tab.Recents, onClick = { onSelect(Tab.Recents) },
            icon = { Icon(Icons.Filled.History, null) },
            label = {
                Text(
                    if (missed > 0) stringResource(R.string.tab_recents_missed, missed)
                    else stringResource(R.string.tab_recents)
                )
            },
        )
        NavigationBarItem(
            selected = current == Tab.Settings, onClick = { onSelect(Tab.Settings) },
            icon = { Icon(Icons.Filled.Settings, null) },
            label = { Text(stringResource(R.string.settings)) },
        )
    }
}
