package ie.spnvoip.phone.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallMade
import androidx.compose.material.icons.automirrored.filled.CallMissed
import androidx.compose.material.icons.automirrored.filled.CallReceived
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ie.spnvoip.phone.R
import ie.spnvoip.phone.RecentCall
import java.text.DateFormat
import java.util.Calendar
import java.util.Date

@Composable
fun RecentsScreen(recents: List<RecentCall>, onPick: (String) -> Unit, onCall: (String) -> Unit) {
    if (recents.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.no_recents), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }
    LazyColumn(Modifier.fillMaxSize()) {
        items(recents, key = { it.id }) { r ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { onPick(r.number) }
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val (icon, tint) = when {
                    r.missed -> Icons.AutoMirrored.Filled.CallMissed to HangRed
                    r.incoming -> Icons.AutoMirrored.Filled.CallReceived to CallGreen
                    else -> Icons.AutoMirrored.Filled.CallMade to MaterialTheme.colorScheme.primary
                }
                Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        r.name.ifBlank { r.number },
                        fontWeight = FontWeight.Medium,
                        color = if (r.missed) HangRed else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                    )
                    val sub = buildString {
                        if (r.name.isNotBlank() && r.name != r.number) append(r.number).append(" · ")
                        append(formatWhen(r.startMs))
                        if (r.durationSec > 0) append(" · ").append(formatDur(r.durationSec))
                    }
                    Text(sub, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
                IconButton(onClick = { onCall(r.number) }) {
                    Icon(Icons.Filled.Call, stringResource(R.string.call), tint = CallGreen)
                }
            }
            HorizontalDivider(Modifier.padding(start = 56.dp), color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

private fun formatWhen(ms: Long): String {
    val then = Calendar.getInstance().apply { timeInMillis = ms }
    val now = Calendar.getInstance()
    val sameDay = then.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
        then.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR)
    return if (sameDay) DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(ms))
    else DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(ms))
}

private fun formatDur(s: Int): String =
    if (s >= 3600) "%d:%02d:%02d".format(s / 3600, (s % 3600) / 60, s % 60) else "%d:%02d".format(s / 60, s % 60)
