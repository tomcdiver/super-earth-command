package com.superearth.command

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ResolveInfo
import android.os.BatteryManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import android.widget.ImageView
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.KeyEventType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

private val Black = Color(0xFF0D0F0C)
private val Panel = Color(0xFF191C16)
private val Panel2 = Color(0xFF24281F)
private val Yellow = Color(0xFFF2D34F)
private val White = Color(0xFFF0EFE5)
private val Muted = Color(0xFF9D9F91)
private val Green = Color(0xFF9AB66D)
private const val PREFS = "super_earth_command"
private const val FAVS = "favourites"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(13, 15, 12)
        window.navigationBarColor = android.graphics.Color.rgb(13, 15, 12)
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = 0
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize(), color = Black) { CommandLauncher() }
            }
        }
    }
}

@Composable
private fun CommandLauncher() {
    val context = LocalContext.current
    val pm = context.packageManager
    var apps by remember { mutableStateOf(loadApps(context)) }
    var page by remember { mutableStateOf(Page.HOME) }
    var query by remember { mutableStateOf("") }
    var clock by remember { mutableStateOf(Date()) }
    var battery by remember { mutableIntStateOf(readBattery(context)) }
    var showLabels by remember { mutableStateOf(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("labels", true)) }
    var use24Hour by remember { mutableStateOf(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("24hour", true)) }
    var backdrop by remember { mutableIntStateOf(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("backdrop", 0)) }
    val backgroundColor = when (backdrop) { 1 -> Color(0xFF151A12); 2 -> Color(0xFF111713); else -> Black }
    var favourites by remember { mutableStateOf(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getStringSet(FAVS, emptySet())?.toSet() ?: emptySet()) }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(Unit) {
        while (true) { clock = Date(); battery = readBattery(context); delay(1000) }
    }
    LaunchedEffect(page) {
        if (page == Page.APPS) apps = loadApps(context)
    }
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() { override fun onReceive(c: Context?, i: Intent?) { battery = readBattery(context) } }
        context.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }

    val sortedApps = apps.sortedBy { it.loadLabel(pm).toString().lowercase(Locale.getDefault()) }
    val favouriteApps = sortedApps.filter { favourites.contains(packageKey(it)) }
    val filteredApps = sortedApps.filter { it.loadLabel(pm).toString().contains(query, ignoreCase = true) }

    Column(Modifier.fillMaxSize().background(backgroundColor).windowInsetsPadding(WindowInsets.statusBars).windowInsetsPadding(WindowInsets.navigationBars).padding(horizontal = 20.dp)) {
        TopBar(battery = battery)
        when (page) {
            Page.HOME -> {
                Spacer(Modifier.height(22.dp))
                ClockBlock(clock, use24Hour)
                Spacer(Modifier.height(22.dp))
                SearchField(query, { query = it; if (it.isNotBlank()) page = Page.APPS }, "SEARCH APPLICATIONS")
                Spacer(Modifier.height(22.dp))
                if (query.isBlank()) {
                    SectionHeading("FAVOURITES", "QUICK DEPLOYMENT // LONG-PRESS AN APP TO PIN")
                    Spacer(Modifier.height(12.dp))
                    if (favouriteApps.isEmpty()) {
                        Text("NO FAVOURITES ASSIGNED. OPEN DIRECTORY AND LONG-PRESS AN APPLICATION TO PIN IT HERE.", color = Muted, fontSize = 10.sp, lineHeight = 16.sp)
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp), contentPadding = PaddingValues(vertical = 2.dp)) {
                            items(favouriteApps, key = { packageKey(it) }) { app -> FavouriteItem(app) { launchApp(context, it) } }
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    SectionHeading("SHIP STATUS", "LOCAL DEVICE // LIVE TELEMETRY")
                    Spacer(Modifier.height(12.dp))
                    StatusCard(battery)
                    Spacer(Modifier.weight(1f))
                    BottomNav(page, { page = Page.HOME; query = "" }, { page = Page.APPS; query = "" }, { page = Page.SETTINGS })
                } else {
                    AppDirectory(Modifier.weight(1f), filteredApps, showLabels, favourites, onLaunch = { launchApp(context, it) }, onToggleFavourite = { app ->
                        val key = packageKey(app)
                        favourites = if (favourites.contains(key)) favourites - key else favourites + key
                        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putStringSet(FAVS, favourites).apply()
                    })
                    BottomNav(page, { page = Page.HOME; query = "" }, { page = Page.APPS }, { page = Page.SETTINGS })
                }
            }
            Page.APPS -> {
                Spacer(Modifier.height(20.dp))
                SectionHeading("APPLICATION DIRECTORY", "${sortedApps.size} REGISTERED APPLICATIONS")
                Spacer(Modifier.height(14.dp))
                SearchField(query, { query = it }, "FILTER INSTALLED APPLICATIONS")
                Spacer(Modifier.height(12.dp))
                AppDirectory(Modifier.weight(1f), filteredApps, showLabels, favourites, onLaunch = { launchApp(context, it) }, onToggleFavourite = { app ->
                    val key = packageKey(app)
                    favourites = if (favourites.contains(key)) favourites - key else favourites + key
                    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putStringSet(FAVS, favourites).apply()
                })
                BottomNav(page, { page = Page.HOME; query = "" }, { page = Page.APPS }, { page = Page.SETTINGS })
            }
            Page.SETTINGS -> {
                Spacer(Modifier.height(20.dp))
                SectionHeading("SYSTEM CONFIGURATION", "MINISTRY OF UNITY // USER PREFERENCES")
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = 16.dp, bottom = 12.dp)) {
                    PreferenceRow("APPLICATION LABELS", if (showLabels) "VISIBLE" else "HIDDEN", "Show package identifiers beneath application names") {
                        showLabels = !showLabels
                        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("labels", showLabels).apply()
                    }
                    PreferenceRow("SHIP CHRONOMETER", if (use24Hour) "24-HOUR" else "12-HOUR", "Switch the home-screen clock format") {
                        use24Hour = !use24Hour
                        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("24hour", use24Hour).apply()
                    }
                    PreferenceRow("TERMINAL BACKDROP", listOf("STANDARD", "OLIVE", "FIELD GREEN")[backdrop], "Cycle between three dark command-terminal backgrounds") {
                        backdrop = (backdrop + 1) % 3
                        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt("backdrop", backdrop).apply()
                    }
                    PreferenceRow("WI-FI CONTROL", "OPEN SETTINGS", "Manage wireless network connections") {
                        openSystemSettings(context, android.provider.Settings.ACTION_WIFI_SETTINGS)
                    }
                    PreferenceRow("BLUETOOTH CONTROL", "OPEN SETTINGS", "Manage Bluetooth connections") {
                        openSystemSettings(context, android.provider.Settings.ACTION_BLUETOOTH_SETTINGS)
                    }
                    PreferenceRow("DISPLAY CONFIGURATION", "OPEN SETTINGS", "Manage brightness, display and screen timeout") {
                        openSystemSettings(context, android.provider.Settings.ACTION_DISPLAY_SETTINGS)
                    }
                    PreferenceRow("SOUND CONFIGURATION", "OPEN SETTINGS", "Manage ringtones and device volume") {
                        openSystemSettings(context, android.provider.Settings.ACTION_SOUND_SETTINGS)
                    }
                    PreferenceRow("CLEAR FAVOURITES", "${favourites.size} PINNED", "Remove all pinned applications") {
                        favourites = emptySet()
                        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(FAVS).apply()
                    }
                    PreferenceRow("ANDROID SETTINGS", "OPEN SYSTEM", "Device settings remain managed by Android") {
                        openSystemSettings(context, android.provider.Settings.ACTION_SETTINGS)
                    }
                    Text("SUPER EARTH COMMAND // VERSION 1.1.0\nUNOFFICIAL FAN-MADE INTERFACE. NOT AFFILIATED WITH ARROWHEAD GAME STUDIOS OR PLAYSTATION.", color = Muted, fontSize = 9.sp, lineHeight = 14.sp, modifier = Modifier.padding(top = 8.dp))
                }
                BottomNav(page, { page = Page.HOME }, { page = Page.APPS }, { page = Page.SETTINGS })
            }
        }
    }
}

private enum class Page { HOME, APPS, SETTINGS }

private fun loadApps(context: Context): List<ResolveInfo> {
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    @Suppress("DEPRECATION")
    return context.packageManager.queryIntentActivities(intent, 0)
        .filter { it.activityInfo.packageName != context.packageName }
        .distinctBy { it.activityInfo.packageName }
}

private fun packageKey(app: ResolveInfo) = app.activityInfo.packageName

private fun openSystemSettings(context: Context, action: String) {
    runCatching { context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        .recoverCatching { context.startActivity(Intent(android.provider.Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}
private fun readBattery(context: Context): Int {
    val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    return if (level >= 0 && scale > 0) (level * 100) / scale else -1
}
private fun launchApp(context: Context, app: ResolveInfo) {
    val intent = context.packageManager.getLaunchIntentForPackage(app.activityInfo.packageName)
    if (intent != null) runCatching { context.startActivity(intent) }
}

@Composable
private fun TopBar(battery: Int) {
    Row(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("SUPER EARTH", color = Yellow, fontSize = 16.sp, fontWeight = FontWeight.Black, letterSpacing = 2.2.sp)
            Text("MINISTRY OF UNITY // PERSONAL TERMINAL", color = Muted, fontSize = 7.sp, letterSpacing = 1.sp)
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("● SYSTEM ONLINE", color = Green, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            Text(if (battery >= 0) "POWER ${battery}%" else "POWER UNKNOWN", color = Muted, fontSize = 8.sp)
        }
    }
    Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF514A2C)))
}

@Composable
private fun ClockBlock(date: Date, use24Hour: Boolean) {
    val time = SimpleDateFormat(if (use24Hour) "HH:mm" else "h:mm a", Locale.getDefault()).format(date)
    val day = SimpleDateFormat("EEEE // dd MMMM yyyy", Locale.getDefault()).format(date).uppercase(Locale.getDefault())
    Column(Modifier.fillMaxWidth().background(Panel, CutCornerShape(topEnd = 26.dp, bottomStart = 3.dp)).padding(horizontal = 18.dp, vertical = 20.dp)) {
        Text("SUPER DESTROYER // SHIP CHRONOMETER", color = Muted, fontSize = 8.sp, letterSpacing = 1.3.sp)
        Text(time, color = Yellow, fontSize = 66.sp, lineHeight = 72.sp, fontWeight = FontWeight.Black, letterSpacing = (-3).sp)
        Text(day, color = White, fontSize = 9.sp, letterSpacing = 1.sp)
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(6.dp).background(Green, RoundedCornerShape(50)))
            Spacer(Modifier.width(7.dp))
            Text("ALL SYSTEMS NOMINAL // READY FOR DEPLOYMENT", color = Green, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = .5.sp)
        }
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, color = Yellow, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.4.sp)
        Text(subtitle, color = Muted, fontSize = 7.sp, letterSpacing = .8.sp)
        Spacer(Modifier.height(3.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF514A2C)))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SearchField(value: String, onValue: (String) -> Unit, hint: String) {
    Row(Modifier.fillMaxWidth().background(Panel2, CutCornerShape(topEnd = 12.dp)).padding(horizontal = 13.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("⌕", color = Yellow, fontSize = 20.sp)
        Spacer(Modifier.width(9.dp))
        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) Text(hint, color = Muted, fontSize = 9.sp, letterSpacing = .6.sp)
            BasicTextField(value, onValue, singleLine = true, cursorBrush = SolidColor(Yellow), textStyle = androidx.compose.ui.text.TextStyle(color = White, fontSize = 12.sp))
        }
        if (value.isNotEmpty()) Text("×", color = Yellow, fontSize = 18.sp, modifier = Modifier.combinedClickable(onClick = { onValue("") }, onLongClick = { onValue("") }))
    }
}

@Composable
private fun StatusCard(battery: Int) {
    Column(Modifier.fillMaxWidth().background(Panel, CutCornerShape(topEnd = 14.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("POWER CELL", color = White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text(if (battery >= 0) "$battery%" else "N/A", color = Yellow, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
        Box(Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFF3A3D31))) {
            Box(Modifier.fillMaxWidth((battery.coerceIn(0, 100)) / 100f).height(5.dp).background(if (battery in 0..15) Color(0xFFC76B45) else Green))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("DEVICE STATUS", color = Muted, fontSize = 8.sp)
            Text("● OPERATIONAL", color = Green, fontSize = 8.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FavouriteItem(app: ResolveInfo, onClick: () -> Unit) {
    val context = LocalContext.current
    Column(Modifier.width(64.dp).combinedClickable(onClick = onClick, onLongClick = {}).padding(vertical = 3.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(54.dp).background(Panel2, CutCornerShape(topEnd = 14.dp)), contentAlignment = Alignment.Center) {
            AndroidView(factory = { ImageView(it).apply { scaleType = ImageView.ScaleType.FIT_CENTER; setPadding(8, 8, 8, 8) } }, update = { it.setImageDrawable(app.loadIcon(context.packageManager)) }, modifier = Modifier.size(46.dp))
        }
        Text(app.loadLabel(context.packageManager).toString(), color = White, fontSize = 8.sp, maxLines = 2, textAlign = TextAlign.Center, overflow = TextOverflow.Ellipsis)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppDirectory(modifier: Modifier, apps: List<ResolveInfo>, showLabels: Boolean, favourites: Set<String>, onLaunch: (ResolveInfo) -> Unit, onToggleFavourite: (ResolveInfo) -> Unit) {
    val context = LocalContext.current
    if (apps.isEmpty()) {
        Box(modifier.fillMaxWidth().padding(30.dp), contentAlignment = Alignment.Center) { Text("NO MATCHING APPLICATIONS", color = Muted, fontSize = 10.sp) }
    } else {
        LazyColumn(modifier, verticalArrangement = Arrangement.spacedBy(2.dp), contentPadding = PaddingValues(bottom = 12.dp)) {
            items(apps, key = { packageKey(it) }) { app ->
                val label = app.loadLabel(context.packageManager).toString()
                Row(Modifier.fillMaxWidth().combinedClickable(onClick = { onLaunch(app) }, onLongClick = { onToggleFavourite(app) }).padding(vertical = 7.dp, horizontal = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(38.dp).background(Panel2, CutCornerShape(topEnd = 10.dp)), contentAlignment = Alignment.Center) {
                        AndroidView(factory = { ImageView(it).apply { scaleType = ImageView.ScaleType.FIT_CENTER; setPadding(6, 6, 6, 6) } }, update = { view -> runCatching { view.setImageDrawable(app.loadIcon(context.packageManager)) } }, modifier = Modifier.size(34.dp))
                    }
                    Spacer(Modifier.width(13.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(label, color = White, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (showLabels) Text(app.activityInfo.packageName, color = Muted, fontSize = 7.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (favourites.contains(packageKey(app))) Text("★", color = Yellow, fontSize = 14.sp)
                    else Text("›", color = Muted, fontSize = 18.sp)
                }
                Box(Modifier.fillMaxWidth().padding(start = 56.dp).height(.5.dp).background(Color(0xFF303329)))
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PreferenceRow(title: String, value: String, description: String, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(bottom = 9.dp).background(Panel, CutCornerShape(topEnd = 12.dp)).combinedClickable(onClick = onClick, onLongClick = {}).padding(13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, color = White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text(value, color = Yellow, fontSize = 8.sp, fontWeight = FontWeight.Bold)
        }
        Text(description, color = Muted, fontSize = 8.sp)
    }
}

@Composable
private fun BottomNav(page: Page, home: () -> Unit, apps: () -> Unit, settings: () -> Unit) {
    Row(Modifier.fillMaxWidth().background(Panel).padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
        NavigationItem("BRIDGE", page == Page.HOME, home)
        NavigationItem("DIRECTORY", page == Page.APPS, apps)
        NavigationItem("CONFIG", page == Page.SETTINGS, settings)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NavigationItem(label: String, selected: Boolean, onClick: () -> Unit) {
    Column(Modifier.combinedClickable(onClick = onClick, onLongClick = {}).padding(horizontal = 14.dp, vertical = 9.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(if (selected) "◆" else "◇", color = if (selected) Yellow else Muted, fontSize = 11.sp)
        Text(label, color = if (selected) Yellow else Muted, fontSize = 7.sp, fontWeight = FontWeight.Bold, letterSpacing = .8.sp)
    }
}
