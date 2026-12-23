package com.example.tramoffline

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.tramoffline.data.StationDatabase
import com.example.tramoffline.data.TramLine
import com.example.tramoffline.data.TramStation
import com.example.tramoffline.location.DirectionMode
import com.example.tramoffline.location.GpsTracker
import com.example.tramoffline.location.StationMatch
import com.example.tramoffline.location.StationMatcher

private val Ink = Color(0xFF18222D)
private val Muted = Color(0xFF667481)
private val Page = Color(0xFFF4F6F8)
private val T1Color = Color(0xFFE87924)
private val T2Color = Color(0xFFE0BE25)
private val T3Color = Color(0xFF76509A)
private val T4Color = Color(0xFF3988BD)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TramOfflineApp() }
    }
}

@Composable
private fun TramOfflineApp() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val locationState = remember { mutableStateOf<Location?>(null) }
    val tracker = remember {
        GpsTracker(context) { newLocation -> locationState.value = newLocation }
    }

    var hasFinePermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        hasFinePermission = results[Manifest.permission.ACCESS_FINE_LOCATION] == true
    }

    DisposableEffect(lifecycleOwner, hasFinePermission) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> if (hasFinePermission) tracker.start()
                Lifecycle.Event.ON_STOP -> tracker.stop()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED) && hasFinePermission) {
            tracker.start()
        }
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            tracker.stop()
        }
    }

    var selectedLine by remember { mutableStateOf("ALL") }
    var directionMode by remember { mutableStateOf(DirectionMode.AUTO) }
    val location = locationState.value
    val filter = selectedLine.takeUnless { it == "ALL" }
    val match = remember(location, selectedLine, directionMode) {
        location?.let { StationMatcher.match(it, filter, directionMode) }
    }
    val gpsEnabled = tracker.isGpsEnabled()
    val totalStations = StationDatabase.allStations.size
    val geolocatedCount = StationDatabase.geoLocatedStations.size

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF176B64),
            onPrimary = Color.White,
            background = Page,
            surface = Color.White,
            onSurface = Ink
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Page) {
            CompositionDirectionRtl {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Header()
                    LocationCard(
                        hasPermission = hasFinePermission,
                        gpsEnabled = gpsEnabled,
                        location = location,
                        match = match,
                        onRequestPermission = {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    )
                    DirectionControls(
                        mode = directionMode,
                        onModeChanged = { directionMode = it }
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("خريطة شبكة الترامواي", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
                            Spacer(Modifier.weight(1f))
                            StatusPill("أوفلاين", Color(0xFF176B64))
                        }
                        NetworkDiagram(selectedLine = selectedLine)
                        Text(
                            "مخطط شبكي تخطيطي محفوظ داخل التطبيق، وليس خريطة شوارع. لا يحتاج إلى إنترنت.",
                            color = Muted,
                            fontSize = 11.sp
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("المحطات", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
                            Spacer(Modifier.weight(1f))
                            Text("$totalStations محطة", color = Muted, fontSize = 12.sp)
                        }
                        LineFilters(selectedLine = selectedLine, onSelected = { selectedLine = it })
                        val linesToShow = if (selectedLine == "ALL") StationDatabase.lines else StationDatabase.lines.filter { it.id == selectedLine }
                        linesToShow.forEach { line ->
                            LineStationList(line = line, highlight = match?.station?.id)
                        }
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF5E5)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text("ملاحظة حول دقة تحديد المحطة", fontWeight = FontWeight.Bold, color = Color(0xFF7C4B0B))
                            Text(
                                "تضم قاعدة البيانات حاليًا $geolocatedCount من أصل $totalStations محطة بإحداثيات منشورة. تظهر بقية المحطات في المخطط والقائمة، لكن لا تدخل في مطابقة GPS حتى تُضاف إحداثيات موثوقة لها. لذلك قد لا يتعرف التطبيق بعد على كل محطة.",
                                color = Color(0xFF745A37),
                                fontSize = 12.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }
                    Text(
                        "لا يستخدم التطبيق الإنترنت أو الخرائط السحابية. يعمل تحديد GPS أثناء فتح التطبيق فقط.",
                        modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp),
                        color = Muted,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun CompositionDirectionRtl(content: @Composable () -> Unit) {
    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl,
        content = content
    )
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("ترامواي الدار البيضاء", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
            Text("اعرف محطتك التالية دون اتصال بالإنترنت", fontSize = 12.sp, color = Muted)
        }
        Box(
            modifier = Modifier.size(48.dp).background(Color(0xFF176B64), RoundedCornerShape(15.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("T", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
private fun LocationCard(
    hasPermission: Boolean,
    gpsEnabled: Boolean,
    location: Location?,
    match: StationMatch?,
    onRequestPermission: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("موقعك الآن", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Ink)
                Spacer(Modifier.weight(1f))
                StatusPill(
                    text = when {
                        !hasPermission -> "إذن الموقع مطلوب"
                        !gpsEnabled -> "GPS مغلق"
                        location == null -> "بانتظار GPS"
                        else -> "GPS يعمل"
                    },
                    color = if (hasPermission && gpsEnabled && location != null) Color(0xFF16845B) else Color(0xFF9A6A16)
                )
            }
            if (!hasPermission) {
                Text("اسمح للتطبيق باستخدام موقع الهاتف حتى يحدد أقرب محطة. لا يتم إرسال موقعك إلى أي خادم.", color = Muted, fontSize = 13.sp, lineHeight = 20.sp)
                Button(onClick = onRequestPermission, modifier = Modifier.fillMaxWidth()) {
                    Text("السماح باستخدام الموقع")
                }
            } else if (!gpsEnabled) {
                Text("فعّل خدمة الموقع GPS من إعدادات الهاتف. لا يلزم تشغيل بيانات الهاتف أو Wi‑Fi.", color = Muted, fontSize = 13.sp, lineHeight = 20.sp)
            } else if (location == null) {
                Text("يجري انتظار إشارة الأقمار الصناعية. قد يستغرق التثبيت الأول بضع لحظات، خصوصًا داخل المباني.", color = Muted, fontSize = 13.sp, lineHeight = 20.sp)
            } else if (match == null) {
                Text("تم استلام موقعك، لكن لا توجد محطة ذات إحداثيات موثوقة قريبة بما يكفي أو أن دقة GPS ضعيفة.", color = Muted, fontSize = 13.sp, lineHeight = 20.sp)
                Text("دقة GPS الحالية: ${location.accuracy.toInt()} متر", color = Muted, fontSize = 11.sp)
            } else {
                Text(
                    if (match.distanceMeters <= 120) "أنت بالقرب من المحطة" else "أقرب محطة معروفة إليك",
                    color = Color(0xFF176B64),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(match.station.name, fontSize = 22.sp, color = Ink, fontWeight = FontWeight.ExtraBold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusPill(match.line.id, lineColor(match.line.id))
                    Spacer(Modifier.width(8.dp))
                    Text("تبعد حوالي ${match.distanceMeters.toInt()} م", color = Muted, fontSize = 12.sp)
                }
                Divider(color = Color(0xFFE8EDF0))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("المحطة التالية", color = Muted, fontSize = 11.sp)
                        Text(match.nextStation?.name ?: if (match.directionLabel != null) "نهاية الخط" else "حدّد اتجاه السير", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("الاتجاه", color = Muted, fontSize = 11.sp)
                        Text(match.directionLabel ?: "غير محدد", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Text("دقة الإشارة: ±${location.accuracy.toInt()} م", color = Muted, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun DirectionControls(mode: DirectionMode, onModeChanged: (DirectionMode) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text("اتجاه حركة الترام", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Ink)
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
            FilterChip(selected = mode == DirectionMode.AUTO, onClick = { onModeChanged(DirectionMode.AUTO) }, label = { Text("تلقائي") })
            FilterChip(selected = mode == DirectionMode.TO_END, onClick = { onModeChanged(DirectionMode.TO_END) }, label = { Text("نحو نهاية الخط") })
            FilterChip(selected = mode == DirectionMode.TO_START, onClick = { onModeChanged(DirectionMode.TO_START) }, label = { Text("نحو بداية الخط") })
        }
        Text("الوضع التلقائي يستنتج الاتجاه من بوصلة GPS أثناء الحركة؛ داخل المحطة يمكنك اختياره يدويًا.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun LineFilters(selectedLine: String, onSelected: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
        listOf("ALL", "T1", "T2", "T3", "T4").forEach { id ->
            FilterChip(
                selected = selectedLine == id,
                onClick = { onSelected(id) },
                label = { Text(if (id == "ALL") "الكل" else id, fontSize = 12.sp) }
            )
        }
    }
}

@Composable
private fun NetworkDiagram(selectedLine: String) {
    val lines = StationDatabase.lines
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            lines.forEach { line ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(Modifier.size(9.dp).background(lineColor(line.id), CircleShape))
                    Spacer(Modifier.width(4.dp))
                    Text(line.id, color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(290.dp)
                .background(Color(0xFFFBFCFD), RoundedCornerShape(16.dp))
                .padding(10.dp)
        ) {
            val laneXs = listOf(size.width * 0.13f, size.width * 0.38f, size.width * 0.63f, size.width * 0.88f)
            val top = 16f
            val bottom = size.height - 16f
            lines.forEachIndexed { lane, line ->
                val color = lineColor(line.id).copy(alpha = if (selectedLine == "ALL" || selectedLine == line.id) 1f else 0.22f)
                val x = laneXs[lane]
                val points = line.stations.size
                val path = Path().apply {
                    moveTo(x, top)
                    for (i in 1 until points) {
                        val y = top + (bottom - top) * i / (points - 1).toFloat()
                        val bend = if (i % 2 == 0) 5f else -5f
                        lineTo(x + bend, y)
                    }
                }
                drawPath(path, color, style = Stroke(width = if (selectedLine == line.id) 6f else 4f))
                line.stations.forEachIndexed { index, _ ->
                    val y = if (points == 1) top else top + (bottom - top) * index / (points - 1).toFloat()
                    drawCircle(color, radius = if (index == 0 || index == points - 1) 5f else 3f, center = androidx.compose.ui.geometry.Offset(x, y))
                }
            }
            // Published interchange pairs, drawn schematically rather than geographically.
            val connectors = listOf(
                (0 to 10) to (1 to 13), // T1 Abdelmoumen - T2 Anoual
                (0 to 14) to (3 to 0),  // T1 Place Mohammed V - T4 Parc de la Ligue Arabe
                (0 to 17) to (2 to 1),  // T1 Mohammed Diouri - T3 Mohammed Smiha
                (0 to 27) to (1 to 23), // T1 Ibn Tachfine - T2 Mdakra
                (0 to 30) to (3 to 16), // T1 Okba Ibnou Nafia - T4 Moulay Rachid
                (1 to 18) to (2 to 6),  // T2 Derb Sultan - T3 Derb Tolba
                (1 to 20) to (3 to 7),  // T2 Derb Milan - T4 Hay Tissir
                (2 to 2) to (3 to 2),   // T3 Place de la Victoire - T4 Jaber Ibn Hayane
                (2 to 16) to (3 to 12) // T3/T4 Idriss El Allam - El Harti
            )
            connectors.forEach { (a, b) ->
                val fromLine = lines[a.first]
                val toLine = lines[b.first]
                val fromY = top + (bottom - top) * a.second / (fromLine.stations.size - 1).toFloat()
                val toY = top + (bottom - top) * b.second / (toLine.stations.size - 1).toFloat()
                drawLine(
                    Color(0xFFCBD3D9).copy(alpha = if (selectedLine == "ALL") 0.9f else 0.35f),
                    androidx.compose.ui.geometry.Offset(laneXs[a.first], fromY),
                    androidx.compose.ui.geometry.Offset(laneXs[b.first], toY),
                    strokeWidth = 1.5f
                )
            }
        }
    }
}

@Composable
private fun LineStationList(line: TramLine, highlight: String?) {
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusPill(line.id, lineColor(line.id))
                Spacer(Modifier.width(8.dp))
                Text("${line.stations.size} محطة", fontSize = 12.sp, color = Muted)
                Spacer(Modifier.weight(1f))
                Text("${line.startName} ↔ ${line.endName}", fontSize = 10.sp, color = Muted, maxLines = 1)
            }
            line.stations.forEach { station ->
                val isHighlighted = station.id == highlight
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (isHighlighted) Color(0xFFE7F4F0) else Color.Transparent, RoundedCornerShape(9.dp))
                        .padding(horizontal = 7.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${station.order + 1}", color = Muted, fontSize = 11.sp, modifier = Modifier.width(25.dp), textAlign = TextAlign.Center)
                    Box(Modifier.size(8.dp).background(lineColor(line.id), CircleShape))
                    Spacer(Modifier.width(9.dp))
                    Text(station.name, modifier = Modifier.weight(1f), fontSize = 13.sp, color = if (isHighlighted) Color(0xFF075D4F) else Ink, fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Normal)
                    if (station.hasCoordinates) {
                        Text("GPS", color = Color(0xFF16845B), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusPill(text: String, color: Color) {
    Surface(color = color.copy(alpha = 0.12f), shape = RoundedCornerShape(50)) {
        Text(text, color = color, modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

private fun lineColor(id: String): Color = when (id) {
    "T1" -> T1Color
    "T2" -> T2Color
    "T3" -> T3Color
    "T4" -> T4Color
    else -> Muted
}
