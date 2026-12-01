package com.ollysharp.veylora.mobile

import android.os.Bundle
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject

private val Night = Color(0xFF07090F)
private val Panel = Color(0xFF121E2B)
private val PanelRaised = Color(0xFF182636)
private val AccentFill = Color(0xFF17434A)
private val Cyan = Color(0xFF5EF6FF)
private val PrimaryText = Color(0xFFF4F8FB)
private val Muted = Color(0xFF91A5B3)
private data class MediaTitle(val title: String, val type: String) {
 val key: String get() = "$type:${title.trim().lowercase()}"
 val kind: String get() = if (type == "tv") "TV SERIES" else "FILM"
}
private enum class MobileTab(val label: String, val glyph: String) {
 Home("Home", "⌂"), Browse("Browse", "⌕"), Library("Library", "☆"), Notes("Notes", "✎"), Tools("Tools", "⌘"), QR("QR", "▦"), Settings("Settings", "⚙")
}

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  window.statusBarColor = android.graphics.Color.rgb(7, 9, 15)
  window.navigationBarColor = android.graphics.Color.rgb(7, 9, 15)
  val catalogue = try {
   val raw = assets.open("wallhaven-catalog.json").bufferedReader().use { it.readText() }
   val array = JSONObject(raw).optJSONArray("titles")
   buildList {
    if (array != null) for (i in 0 until array.length()) {
     val item = array.optJSONObject(i) ?: continue
     val title = item.optString("title").trim()
     val type = item.optString("type")
     if (title.isNotEmpty() && (type == "film" || type == "tv")) add(MediaTitle(title, type))
    }
   }.distinctBy { it.key }
  } catch (_: Exception) { emptyList() }
  val prefs = getSharedPreferences("veylora-mobile", MODE_PRIVATE)
  val saved = prefs.getStringSet("saved_media_v2", null)?.toSet() ?: run {
   val legacyTitles = prefs.getStringSet("saved_titles", emptySet()).orEmpty()
   catalogue.filter { it.title in legacyTitles }.map { it.key }.toSet().also {
    prefs.edit().putStringSet("saved_media_v2", it).apply()
   }
  }
  setContent {
   MaterialTheme(colorScheme = darkColorScheme(
    primary = Cyan, onPrimary = Night, secondary = Muted,
    background = Night, surface = Panel, surfaceVariant = PanelRaised,
    primaryContainer = AccentFill, onPrimaryContainer = PrimaryText,
    onBackground = Color(0xFFF2F6FA), onSurface = Color(0xFFF2F6FA),
    onSurfaceVariant = Muted, outline = Color(0xFF344657)
   )) {
    VeyloraApp(
     catalogue,
     saved,
     prefs.getString("scratch_note", "").orEmpty(),
     { prefs.edit().putStringSet("saved_media_v2", it.toSet()).apply() },
     { prefs.edit().putString("scratch_note", it).apply() }
    )
   }
  }
 }
}

@Composable
private fun VeyloraApp(catalogue: List<MediaTitle>, initialSaved: Set<String>, initialNote: String, persist: (Set<String>) -> Unit, persistNote: (String) -> Unit) {
 var tab by remember { mutableStateOf(MobileTab.Home) }
 var toolsPage by remember { mutableStateOf(false) }
 var noteText by remember { mutableStateOf(initialNote) }
 val saved = remember { mutableStateListOf<String>().apply { addAll(initialSaved) } }
 fun toggle(item: MediaTitle) {
  if (saved.contains(item.key)) saved.remove(item.key) else saved.add(item.key)
  persist(saved.toSet())
 }
 BackHandler(enabled = toolsPage || tab != MobileTab.Home) { if (toolsPage) toolsPage = false else tab = MobileTab.Home }
 Scaffold(containerColor = Night, contentWindowInsets = WindowInsets.systemBars, bottomBar = {
  NavigationBar(containerColor = Panel, tonalElevation = 0.dp) {
   MobileTab.entries.forEach { item ->
    NavigationBarItem(selected = tab == item, onClick = { tab = item },
     icon = { Text(item.glyph, fontSize = 20.sp) }, label = { Text(item.label) },
     colors = NavigationBarItemDefaults.colors(
      selectedIconColor = Cyan, selectedTextColor = Cyan, indicatorColor = AccentFill,
      unselectedIconColor = Muted, unselectedTextColor = Muted
     ))
   }
  }
 }) { padding ->
  Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF102235), Night, Night))).padding(padding)) {
   when (tab) {
    MobileTab.Home -> HomeScreen(saved.size, catalogue.size, { tab = MobileTab.Browse }, { tab = MobileTab.Library }, { tab = MobileTab.Notes })
    MobileTab.Browse -> BrowseScreen(catalogue, saved.toSet(), ::toggle)
    MobileTab.Library -> LibraryScreen(catalogue.filter { saved.contains(it.key) }, ::toggle, { tab = MobileTab.Browse })
    MobileTab.Notes -> NotesScreen(noteText) { noteText = it; persistNote(it) }
    MobileTab.Tools -> if (toolsPage) EffectsStudioScreen { toolsPage = false } else TextToolsScreen { toolsPage = true }
    MobileTab.QR -> QrToolsScreen()
    MobileTab.Settings -> SettingsScreen(catalogue.size)
   }
  }
 }
}

@Composable
private fun HomeScreen(savedCount: Int, catalogueCount: Int, browse: () -> Unit, library: () -> Unit, notes: () -> Unit) {
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp), verticalArrangement = Arrangement.spacedBy(22.dp)) {
  Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
   Text("VEYLORA", color = Cyan, fontSize = 17.sp, fontWeight = FontWeight.Black, letterSpacing = 4.sp)
   Text("MOBILE", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
  }
  Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
   Text("Your space.", color = PrimaryText, fontSize = 31.sp, fontWeight = FontWeight.Bold)
   Text("Media and useful tools, in one place.", color = Muted, fontSize = 14.sp)
  }
  Card(colors = CardDefaults.cardColors(containerColor = PanelRaised), shape = RoundedCornerShape(22.dp)) {
   Column(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(PanelRaised, Panel))).padding(22.dp),
    verticalArrangement = Arrangement.spacedBy(13.dp)) {
    Text("EVERYDAY HUB", color = Cyan, fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
    Text("A few useful things, ready when you need them.", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.SemiBold)
    Text(catalogueCount.toString() + " media titles · " + savedCount + " saved · notes stay on this phone", color = Muted, fontSize = 13.sp)
    Button(onClick = notes) { Text("Open quick notes") }
   }
  }
  Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
   ActionCard("DISCOVER", "Browse films and TV", browse, Modifier.weight(1f))
   ActionCard("LIBRARY", savedCount.toString() + " saved titles", library, Modifier.weight(1f))
  }
  ActionCard("QUICK NOTES", "Offline scratchpad", notes, Modifier.fillMaxWidth())
  Text("Veylora is a utility and media hub. It does not stream films or replace your Android Home screen.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
 }
}

@Composable
private fun ActionCard(kicker: String, title: String, action: () -> Unit, modifier: Modifier) {
 Card(modifier.clickable(onClick = action), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
  Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
   Text(kicker, color = Cyan, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
   Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
   Text("OPEN", color = Muted, fontSize = 10.sp, letterSpacing = 1.sp)
  }
 }
}

@Composable
private fun BrowseScreen(catalogue: List<MediaTitle>, saved: Set<String>, toggle: (MediaTitle) -> Unit) {
 var query by remember { mutableStateOf("") }
 var filter by remember { mutableStateOf("all") }
 val results = catalogue.filter { (filter == "all" || it.type == filter) && it.title.contains(query, ignoreCase = true) }
 Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 20.dp)) {
  Text("Discover", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
  Text("Search the Veylora starter catalogue", color = Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp, bottom = 14.dp))
  OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("Search films and series") })
  Row(Modifier.padding(vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
   listOf("all" to "All", "film" to "Films", "tv" to "TV").forEach { (value, label) ->
    FilterChip(filter == value, { filter = value }, label = { Text(label) })
   }
  }
  Text(results.size.toString() + " titles", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(bottom = 6.dp))
  LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 8.dp)) {
   items(results, key = { it.key }) { item -> MediaRow(item, saved.contains(item.key)) { toggle(item) } }
  }
 }
}

@Composable
private fun LibraryScreen(items: List<MediaTitle>, toggle: (MediaTitle) -> Unit, browse: () -> Unit) {
 Column(Modifier.fillMaxSize().padding(20.dp)) {
  Text("Your library", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
  Text(items.size.toString() + " saved titles", color = Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp, bottom = 18.dp))
  if (items.isEmpty()) {
   Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
    Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
     Text("Nothing saved yet", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
     Text("Add films and series from Discover. They'll stay on this phone.", color = Muted, fontSize = 13.sp)
     Button(onClick = browse) { Text("Browse catalogue") }
    }
   }
  } else LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 8.dp)) {
   items(items, key = { it.key }) { item -> MediaRow(item, true) { toggle(item) } }
  }
 }
}

@Composable
private fun MediaRow(item: MediaTitle, isSaved: Boolean, toggle: () -> Unit) {
 Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(17.dp), modifier = Modifier.fillMaxWidth()) {
  Row(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
   Box(Modifier.size(42.dp).background(AccentFill, RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
    Text(if (item.type == "tv") "▤" else "▶", color = Cyan, fontSize = 18.sp)
   }
   Spacer(Modifier.width(12.dp))
   Column(Modifier.weight(1f)) {
    Text(item.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
    Text(item.kind, color = Muted, fontSize = 9.sp, letterSpacing = 1.3.sp, modifier = Modifier.padding(top = 4.dp))
   }
   TextButton(onClick = toggle, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)) {
    Text(if (isSaved) "SAVED" else "＋ SAVE", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
   }
  }
 }
}


@Composable
private fun NotesScreen(note: String, onNoteChange: (String) -> Unit) {
 Column(Modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
  Text("Quick note", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
  Text("An offline scratchpad stored on this phone.", color = Muted, fontSize = 13.sp)
  OutlinedTextField(
   value = note,
   onValueChange = onNoteChange,
   modifier = Modifier.fillMaxWidth().weight(1f),
   label = { Text("Write something…") },
   placeholder = { Text("Ideas, reminders, snippets or anything worth keeping.") },
   minLines = 6,
   maxLines = 12
  )
  Text("Saved automatically on this device. No account or TV connection required.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
 }
}


@Composable
private fun TextToolsScreen(onOpenEffects: () -> Unit) {
 var source by remember { mutableStateOf("") }
 var result by remember { mutableStateOf("") }
 val context = LocalContext.current
 fun applyTransform(transform: (String) -> String) {
  result = transform(source)
 }
 Column(
  Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
  verticalArrangement = Arrangement.spacedBy(14.dp)
 ) {
  Text("Text tools", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
  Text("Clean up text locally, then copy or share the result.", color = Muted, fontSize = 13.sp)
  OutlinedButton(onClick = onOpenEffects, modifier = Modifier.fillMaxWidth()) { Text("Open Effects Studio · photo filters") }
  OutlinedTextField(
   value = source,
   onValueChange = { source = it },
   modifier = Modifier.fillMaxWidth(),
   label = { Text("Input text") },
   placeholder = { Text("Paste or type text here…") },
   minLines = 5,
   maxLines = 10
  )
  Text("CLEAN UP", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
   Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    OutlinedButton(onClick = { applyTransform { it.trim() } }, modifier = Modifier.weight(1f)) { Text("Trim edges") }
    OutlinedButton(onClick = { applyTransform { it.replace(Regex("\\s+"), " ").trim() } }, modifier = Modifier.weight(1f)) { Text("Fix spacing") }
   }
   Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    OutlinedButton(onClick = { applyTransform { it.uppercase() } }, modifier = Modifier.weight(1f)) { Text("UPPERCASE") }
    OutlinedButton(onClick = { applyTransform { it.lowercase() } }, modifier = Modifier.weight(1f)) { Text("lowercase") }
   }
   Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    OutlinedButton(onClick = { applyTransform { it.lines().filter { line -> line.isNotBlank() }.joinToString("\n") { line -> line.trim() } } }, modifier = Modifier.weight(1f)) { Text("Remove blank lines") }
    OutlinedButton(onClick = { source = ""; result = "" }, modifier = Modifier.weight(1f)) { Text("Clear") }
   }
  }
  Text("RESULT", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
  OutlinedTextField(
   value = result,
   onValueChange = { result = it },
   modifier = Modifier.fillMaxWidth(),
   placeholder = { Text("Your cleaned text will appear here.") },
   minLines = 4,
   maxLines = 10
  )
  Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
   Button(
    onClick = {
     val clipboard = context.getSystemService(ClipboardManager::class.java)
     clipboard?.setPrimaryClip(ClipData.newPlainText("Veylora text", result))
    },
    enabled = result.isNotBlank(),
    modifier = Modifier.weight(1f)
   ) { Text("Copy result") }
   OutlinedButton(
    onClick = {
     val intent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_TEXT, result)
     }
     context.startActivity(Intent.createChooser(intent, "Share text"))
    },
    enabled = result.isNotBlank(),
    modifier = Modifier.weight(1f)
   ) { Text("Share") }
  }
  Text("Processing happens on this device. Veylora does not upload the text.", color = Muted, fontSize = 11.sp)
 }
}

@Composable
private fun SettingsScreen(catalogueCount: Int) {
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
  Text("Settings", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
  Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
   Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text("About Veylora Mobile", color = Color.White, fontWeight = FontWeight.SemiBold)
    Text("Version 0.2.1 · Native Android app", color = Cyan, fontSize = 12.sp)
    Text(catalogueCount.toString() + " bundled catalogue titles. Your saved list is stored locally on this phone.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
    Text("Veylora does not replace your Android Home screen or take over the Home button.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
   }
  }
  Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
   Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text("Veylora TV companion", color = Color.White, fontWeight = FontWeight.SemiBold)
    Text("The TV launcher shares Veylora's visual identity and starter catalogue. The apps remain independent: saved titles and notes are stored locally and are not synced. TV pairing and remote control are not available yet.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
   }
  }
  Text("The phone app remains useful on its own and does not replace your Android Home screen.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
 }
}
