package ie.spnvoip.phone.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ie.spnvoip.phone.R
import ie.spnvoip.phone.RegStatus

enum class Tab { Recents, Contacts, Keypad, Settings }

/** SPN mark: a blue handset with signal arcs. */
@Composable
fun SpnLogo(size: Dp, color: Color = Brand) {
    Box(Modifier.size(size)) {
        Icon(
            Icons.Filled.Call, null, tint = color,
            modifier = Modifier.size(size * 0.72f).align(Alignment.BottomStart),
        )
        Canvas(Modifier.fillMaxSize()) {
            val stroke = Stroke(width = this.size.minDimension * 0.07f, cap = StrokeCap.Round)
            val c = Offset(this.size.width * 0.52f, this.size.height * 0.48f)
            listOf(0.22f, 0.36f).forEach { r ->
                val rad = this.size.minDimension * r
                drawArc(
                    color = color, startAngle = -80f, sweepAngle = 70f, useCenter = false,
                    topLeft = Offset(c.x - rad, c.y - rad), size = Size(rad * 2, rad * 2), style = stroke,
                )
            }
        }
    }
}

/** "Active Account / 301" with a Connected pill, on a light grey band. */
@Composable
fun AccountHeader(reg: RegStatus, extension: String?) {
    Box(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SpnLogo(36.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.active_account), fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(extension ?: "—", fontSize = 26.sp, fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
            }
            StatusPill(reg)
        }
    }
}

@Composable
fun StatusPill(reg: RegStatus) {
    val (bg, fg, label) = when (reg) {
        RegStatus.Registered -> Triple(OkBg, OkFg, R.string.status_registered)
        RegStatus.Connecting -> Triple(WarnBg, WarnFg, R.string.status_connecting)
        RegStatus.Failed -> Triple(BadBg, BadFg, R.string.status_failed)
        RegStatus.Offline -> Triple(BadBg, BadFg, R.string.status_offline)
        RegStatus.NotConfigured -> Triple(WarnBg, WarnFg, R.string.status_not_configured)
    }
    Text(
        stringResource(label), color = fg, fontSize = 15.sp, fontWeight = FontWeight.Medium,
        modifier = Modifier.clip(RoundedCornerShape(50)).background(bg).padding(horizontal = 16.dp, vertical = 8.dp),
    )
}

/** Pink warning card shown while Android is allowed to put the app to sleep. */
@Composable
fun BatteryBanner(onTap: () -> Unit, onDismiss: () -> Unit) {
    Row(
        Modifier
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(BadBg)
            .clickable(onClick = onTap)
            .padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.BatteryAlert, null, tint = Color(0xFF3B0D0C), modifier = Modifier.size(28.dp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.battery_banner_title), fontWeight = FontWeight.Bold,
                color = Color(0xFF3B0D0C), fontSize = 16.sp)
            Text(stringResource(R.string.battery_banner_body), color = Color(0xFF5C2B29), fontSize = 14.sp)
        }
        IconButton(onClick = onDismiss) {
            Icon(Icons.Filled.Close, stringResource(R.string.dismiss), tint = Color(0xFF3B0D0C))
        }
    }
}

/** Bar with a circular notch cut out of its top edge around the raised Dial button. */
private class NotchShape(private val centerFraction: Float, private val radius: Dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val r = with(density) { radius.toPx() }
        val bar = Path().apply { addRect(Rect(0f, 0f, size.width, size.height)) }
        val notch = Path().apply {
            addOval(Rect(Offset(size.width * centerFraction, 0f), r))
        }
        return Outline.Generic(Path().apply { op(bar, notch, PathOperation.Difference) })
    }
}

/** Recents · Contacts · (raised Dial) · Settings */
@Composable
fun BottomBar(current: Tab, onSelect: (Tab) -> Unit, missed: Int) {
    val dialCenter = 0.625f  // centre of the 3rd of 4 slots
    Box(Modifier.fillMaxWidth()) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = remember { NotchShape(dialCenter, 44.dp) },
            modifier = Modifier.fillMaxWidth().padding(top = 22.dp),
        ) {
            Row(Modifier.navigationBarsPadding().height(72.dp)) {
                BarItem(Icons.Filled.History, R.string.tab_recents, current == Tab.Recents, missed,
                    Modifier.weight(1f)) { onSelect(Tab.Recents) }
                BarItem(Icons.Outlined.Contacts, R.string.tab_contacts, current == Tab.Contacts, 0,
                    Modifier.weight(1f)) { onSelect(Tab.Contacts) }
                // Dial slot: label only; the raised button sits above it.
                Box(Modifier.weight(1f).fillMaxSize().clickable(
                    interactionSource = remember { MutableInteractionSource() }, indication = null,
                ) { onSelect(Tab.Keypad) }, contentAlignment = Alignment.BottomCenter) {
                    Text(stringResource(R.string.tab_dial), fontSize = 15.sp,
                        color = if (current == Tab.Keypad) Brand else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (current == Tab.Keypad) FontWeight.Medium else FontWeight.Normal,
                        modifier = Modifier.padding(bottom = 12.dp))
                }
                BarItem(Icons.Outlined.Settings, R.string.settings, current == Tab.Settings, 0,
                    Modifier.weight(1f)) { onSelect(Tab.Settings) }
            }
        }
        // Raised Dial button, centred over the 3rd slot
        Row(Modifier.fillMaxWidth()) {
            Spacer(Modifier.weight(2f))
            Box(Modifier.weight(1f), contentAlignment = Alignment.TopCenter) {
                Box(
                    Modifier
                        .size(64.dp)
                        .shadow(6.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Brand)
                        .clickable { onSelect(Tab.Keypad) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.Dialpad, stringResource(R.string.tab_dial), tint = Color.White,
                        modifier = Modifier.size(30.dp))
                }
            }
            Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun BarItem(
    icon: ImageVector, label: Int, selected: Boolean, badge: Int, modifier: Modifier, onClick: () -> Unit,
) {
    val tint = if (selected) Brand else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier.fillMaxSize().clickable(onClick = onClick).padding(top = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BadgedBox(badge = { if (badge > 0) Badge { Text("$badge") } }) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(stringResource(label), fontSize = 15.sp, color = tint,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal)
    }
}
