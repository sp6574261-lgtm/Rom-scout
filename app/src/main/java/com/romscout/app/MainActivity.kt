package com.romscout.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { WorldClockScreen() }
    }
}

private data class ClockCity(val name: String, val zoneId: String)

private val clockCities = listOf(
    ClockCity("Your local time", ZoneId.systemDefault().id),
    ClockCity("London", "Europe/London"),
    ClockCity("New York", "America/New_York"),
    ClockCity("Los Angeles", "America/Los_Angeles"),
    ClockCity("Tokyo", "Asia/Tokyo"),
    ClockCity("Sydney", "Australia/Sydney"),
    ClockCity("Dubai", "Asia/Dubai"),
    ClockCity("Paris", "Europe/Paris")
).distinctBy { it.zoneId }

@Composable
private fun WorldClockScreen() {
    var currentTime by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            currentTime = System.currentTimeMillis()
            delay(1_000)
        }
    }

    val instant = Instant.ofEpochMilli(currentTime)
    val mainTime = DateTimeFormatter.ofPattern("HH:mm:ss", Locale.getDefault())
        .withZone(ZoneId.systemDefault()).format(instant)
    val mainDate = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.getDefault())
        .withZone(ZoneId.systemDefault()).format(instant)

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFF2F5FB)) {
            Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 24.dp)) {
                Text(
                    "WORLD CLOCK",
                    color = Color(0xFF6580A5),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp
                )
                Text("Time around the world", color = Color(0xFF172E4D), fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(20.dp))
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .background(Brush.linearGradient(listOf(Color(0xFF214F85), Color(0xFF508BC2))), RoundedCornerShape(26.dp))
                        .padding(vertical = 25.dp, horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("LOCAL TIME", color = Color(0xFFD5E7F8), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Text(mainTime, color = Color.White, fontSize = 54.sp, fontWeight = FontWeight.Light, textAlign = TextAlign.Center)
                    Text(mainDate, color = Color(0xFFE0EDF9), fontSize = 15.sp, textAlign = TextAlign.Center)
                }
                Spacer(Modifier.height(22.dp))
                Text("WORLD CITIES", color = Color(0xFF172E4D), fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(clockCities) { city ->
                        CityClock(city = city, instant = instant)
                    }
                }
            }
        }
    }
}

@Composable
private fun CityClock(city: ClockCity, instant: Instant) {
    val zone = remember(city.zoneId) { ZoneId.of(city.zoneId) }
    val time = DateTimeFormatter.ofPattern("HH:mm:ss", Locale.getDefault()).withZone(zone).format(instant)
    val date = DateTimeFormatter.ofPattern("EEE, d MMM", Locale.getDefault()).withZone(zone).format(instant)
    val offset = zone.rules.getOffset(instant).id.replace("Z", "UTC+00:00").let { if (it.startsWith("+") || it.startsWith("-")) "UTC$it" else it }

    Row(
        modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(18.dp)).padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(city.name, color = Color(0xFF203C5E), fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Text("$date  ·  $offset", color = Color(0xFF7C8DA3), fontSize = 12.sp)
        }
        Text(time, color = Color(0xFF214F85), fontSize = 22.sp, fontWeight = FontWeight.Medium)
    }
}
