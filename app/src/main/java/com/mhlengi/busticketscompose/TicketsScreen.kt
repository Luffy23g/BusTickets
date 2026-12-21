package com.mhlengi.busticketscompose

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

private val Muted = Color(0xFF8A8A8A)
private val InkColor = Color(0xFF1C1C1E)

// ───────── Shapes ─────────

enum class NotchMode { CENTER_TOP_BOTTOM, SIDES_BOTTOM, SIDES_TOP }

class TicketShape(
    private val corner: Dp = 20.dp,
    private val notch: Dp = 12.dp,
    private val mode: NotchMode = NotchMode.CENTER_TOP_BOTTOM,
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val c = with(density) { corner.toPx() }
        val n = with(density) { notch.toPx() }
        val w = size.width
        val h = size.height
        val round = CornerRadius(c)
        val top = if (mode == NotchMode.SIDES_TOP) CornerRadius.Zero else round
        val bottom = if (mode == NotchMode.SIDES_BOTTOM) CornerRadius.Zero else round
        val base = Path().apply {
            addRoundRect(RoundRect(Rect(0f, 0f, w, h), top, top, bottom, bottom))
        }
        val holes = Path().apply {
            when (mode) {
                NotchMode.CENTER_TOP_BOTTOM -> {
                    addOval(Rect(Offset(w / 2, 0f), n))
                    addOval(Rect(Offset(w / 2, h), n))
                }
                NotchMode.SIDES_BOTTOM -> {
                    addOval(Rect(Offset(0f, h), n))
                    addOval(Rect(Offset(w, h), n))
                }
                NotchMode.SIDES_TOP -> {
                    addOval(Rect(Offset(0f, 0f), n))
                    addOval(Rect(Offset(w, 0f), n))
                }
            }
        }
        return Outline.Generic(Path.combine(PathOperation.Difference, base, holes))
    }
}

@Composable
private fun Ink(content: @Composable () -> Unit) =
    CompositionLocalProvider(LocalContentColor provides InkColor, content = content)

// ───────── Screen ─────────

@Composable
fun TicketsScreen(modifier: Modifier = Modifier, vm: TicketsViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    BackHandler(enabled = state.opened != null) { vm.close() }

    Box(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            PillToggle(state.tab, vm::selectTab)
            Spacer(Modifier.height(8.dp))
            AnimatedContent(
                targetState = state.tab,
                transitionSpec = {
                    val dir = if (targetState.ordinal > initialState.ordinal) 1 else -1
                    (slideInHorizontally(tween(300)) { it * dir } + fadeIn(tween(300))) togetherWith
                            (slideOutHorizontally(tween(300)) { -it * dir } + fadeOut(tween(300)))
                },
                label = "tickets",
            ) { tab ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ) {
                    items(state.ticketsFor(tab), key = { it.id }) { t ->
                        TicketCard(t) { vm.open(t.id) }
                    }
                }
            }
        }
        state.opened?.let { TicketDetail(it, onReturn = vm::close) }
    }
}

@Composable
fun PillToggle(tab: TicketTab, onSelect: (TicketTab) -> Unit) {
    BoxWithConstraints(
        Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .fillMaxWidth()
            .height(48.dp)
            .clip(CircleShape)
            .background(Color(0x22FFFFFF))
    ) {
        val half = maxWidth / 2
        val x by animateDpAsState(if (tab == TicketTab.Upcoming) 0.dp else half, tween(300), label = "pill")
        Box(
            Modifier
                .offset(x = x)
                .width(half)
                .fillMaxHeight()
                .padding(4.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
        Row(Modifier.fillMaxSize()) {
            TicketTab.entries.forEach { t ->
                val color by animateColorAsState(if (tab == t) Red else Color.White, tween(250), label = "txt")
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onSelect(t) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(t.name, color = color, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

// ───────── Ticket card ─────────

@Composable
fun TicketCard(t: Ticket, onShow: () -> Unit) {
    Ink {
        Column(
            Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .clip(TicketShape(20.dp, 12.dp))
                .background(Cream)
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(t.date, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(
                    if (t.expired) "Expired" else "Active",
                    fontSize = 11.sp,
                    color = if (t.expired) Muted else Color.White,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (t.expired) Color(0x14000000) else Red)
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }
            Spacer(Modifier.height(12.dp))
            StationRow("Bus station", t.from, "Departure", t.departure)
            Spacer(Modifier.height(8.dp))
            StationRow("Bus station", t.to, "Arrival", t.arrival)
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Person, null, Modifier.size(16.dp))
                Text(" ${t.passengers}     🚌 ${t.bus}", fontSize = 12.sp)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                t.code, Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
                fontSize = 11.sp, letterSpacing = 1.sp, color = Muted,
            )
            Spacer(Modifier.height(14.dp))
            val btn = Modifier.fillMaxWidth().height(48.dp)
            if (t.expired) {
                OutlinedButton(
                    onClick = onShow, modifier = btn, shape = CircleShape,
                    border = BorderStroke(1.dp, Red),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Red),
                ) { Text("Show Ticket") }
            } else {
                Button(
                    onClick = onShow, modifier = btn, shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Red, contentColor = Color.White),
                ) { Text("Show Ticket") }
            }
        }
    }
}

@Composable
private fun StationRow(l1: String, v1: String, l2: String, v2: String) {
    Row(verticalAlignment = Alignment.Bottom) {
        Column(Modifier.weight(1f)) {
            Text(l1, fontSize = 10.sp, color = Muted)
            Text(v1, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(l2, fontSize = 10.sp, color = Muted)
            Text(v2, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// ───────── Ticket detail ─────────

@Composable
fun TicketDetail(t: Ticket, onReturn: () -> Unit) {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val p by animateFloatAsState(
        if (entered) 1f else 0f, tween(900, easing = FastOutSlowInEasing), label = "slide",
    )
    Column(Modifier.fillMaxSize().background(Red).padding(horizontal = 20.dp)) {
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Bus Ticket", color = Color.White, fontSize = 26.sp,
                fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f),
            )
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(Color(0x33FFFFFF)),
                contentAlignment = Alignment.Center,
            ) { Text(t.passenger.take(1), color = Color.White, fontWeight = FontWeight.Bold) }
        }
        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFFB30C24))
                .padding(12.dp)
        ) {
            Box(Modifier.graphicsLayer { translationY = -(1f - p) * (size.height + 40.dp.toPx()) }) {
                TicketBody(t)
            }
        }
        Button(
            onClick = onReturn,
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp).height(52.dp),
            shape = RoundedCornerShape(26.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0x33FFFFFF), contentColor = Color.White),
        ) { Text("←  Return") }
    }
}

@Composable
private fun TicketBody(t: Ticket) {
    Ink {
        Column(Modifier.fillMaxWidth()) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(TicketShape(20.dp, 12.dp, NotchMode.SIDES_BOTTOM))
                    .background(Color.White)
                    .padding(start = 20.dp, top = 20.dp, end = 20.dp)
            ) {
                Text("🚌  Route ${t.bus}", fontSize = 11.sp, color = Red)
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(t.fromCode, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                        Text("${t.from}, Finland", fontSize = 10.sp, color = Muted)
                    }
                    Text("›", fontSize = 22.sp, color = Muted)
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                        Text(t.toCode, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                        Text("${t.to}, Finland", fontSize = 10.sp, color = Muted)
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row {
                    Info("Boarding", t.boarding, Modifier.weight(1f))
                    Info("Departure", t.departure, Modifier.weight(1f))
                    Info("Arrival", t.arrival, Modifier.weight(1f), end = true)
                }
                Spacer(Modifier.height(12.dp))
                Row {
                    Info("Passenger", t.passenger, Modifier.weight(1f))
                    Info("Date", t.date, end = true)
                }
                Spacer(Modifier.height(20.dp))
                Dashed(Modifier.padding(horizontal = 12.dp))
            }
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(TicketShape(20.dp, 12.dp, NotchMode.SIDES_TOP))
                    .background(Color.White)
                    .padding(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Row {
                            Info("Platform", t.platform, Modifier.weight(1f))
                            Info("Passengers", "${t.passengers}", Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(12.dp))
                        Row {
                            Info("Class", t.seatClass, Modifier.weight(1f))
                            Info("Seat", t.seat, Modifier.weight(1f))
                        }
                    }
                    Box(contentAlignment = Alignment.Center) {
                        QrPlaceholder(t.code, Modifier.size(96.dp).alpha(if (t.expired) 0.45f else 1f))
                        if (t.expired) {
                            Text(
                                "EXPIRED",
                                color = Red.copy(alpha = 0.8f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                modifier = Modifier
                                    .rotate(-15f)
                                    .border(1.5.dp, Red.copy(alpha = 0.8f), RoundedCornerShape(3.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Info(label: String, value: String, modifier: Modifier = Modifier, end: Boolean = false) {
    Column(modifier, horizontalAlignment = if (end) Alignment.End else Alignment.Start) {
        Text(label, fontSize = 10.sp, color = Muted)
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun Dashed(modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxWidth().height(2.dp)) {
        drawLine(
            Color(0x33000000), Offset(0f, 1f), Offset(size.width, 1f),
            strokeWidth = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f)),
        )
    }
}

@Composable
fun QrPlaceholder(seed: String, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val n = 21
        val cell = size.minDimension / n
        val rnd = kotlin.random.Random(seed.hashCode())
        val dark = Color(0xFF2B2B2B)
        for (y in 0 until n) for (x in 0 until n) {
            val inFinder = (x < 8 && y < 8) || (x >= n - 8 && y < 8) || (x < 8 && y >= n - 8)
            if (!inFinder && rnd.nextBoolean()) {
                drawRect(dark, Offset(x * cell, y * cell), Size(cell, cell))
            }
        }
        listOf(0 to 0, n - 7 to 0, 0 to n - 7).forEach { (fx, fy) ->
            drawRect(dark, Offset(fx * cell, fy * cell), Size(7 * cell, 7 * cell))
            drawRect(Color.White, Offset((fx + 1) * cell, (fy + 1) * cell), Size(5 * cell, 5 * cell))
            drawRect(dark, Offset((fx + 2) * cell, (fy + 2) * cell), Size(3 * cell, 3 * cell))
        }
    }
}