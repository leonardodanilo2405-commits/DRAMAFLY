package com.dramify.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF101525)
private val Panel = Color(0xFF1A2236)
private val PanelSoft = Color(0xFF222D45)
private val White = Color(0xFFF7F8FF)
private val Muted = Color(0xFFAAB4C8)
private val Sky = Color(0xFF9BD8F5)
private val Lilac = Color(0xFFC5B3FF)
private val Pink = Color(0xFFF2B9D6)

data class Drama(
    val id: Int,
    val title: String,
    val originalTitle: String,
    val country: String,
    val year: String,
    val genre: String,
    val rating: String,
    val episodes: String,
    val synopsis: String,
    val tags: List<String>,
    val colors: List<Color>,
    val posterUrl: String? = null
)

private val dramas = listOf(
    Drama(1, "Lovely Runner", "선재 업고 튀어", "Corea del Sur", "2024", "Romance · Fantasía", "9.2", "16 episodios", "Una fan apasionada tiene la oportunidad de cambiar el destino de su artista favorito y descubre que el amor puede viajar más allá del tiempo.", listOf("Romance", "Viajes en el tiempo", "Juventud"), listOf(Color(0xFF526F9F), Color(0xFFB5C9EA))),
    Drama(2, "Queen of Tears", "눈물의 여왕", "Corea del Sur", "2024", "Romance · Drama", "9.0", "16 episodios", "Una pareja que atraviesa una crisis inesperada descubre que todavía hay motivos para luchar por su historia.", listOf("Romance", "Drama", "Familia"), listOf(Color(0xFF554B78), Color(0xFFE0B9C9))),
    Drama(3, "Hidden Love", "偷偷藏不住", "China", "2023", "Romance · Coming of age", "9.1", "25 episodios", "Un cariño que comenzó en la adolescencia crece con el paso de los años hasta convertirse en una historia inolvidable.", listOf("Romance", "Dulce", "Juventud"), listOf(Color(0xFF8B9D78), Color(0xFFE7CDA6))),
    Drama(4, "The Untamed", "陈情令", "China", "2019", "Fantasía · Misterio", "9.3", "50 episodios", "Dos cultivadores recorren un mundo lleno de secretos, clanes y decisiones que pondrán a prueba su lealtad.", listOf("Fantasía", "Misterio", "Aventura"), listOf(Color(0xFF263D59), Color(0xFF9CB6C8))),
    Drama(5, "Bad Buddy", "แค่เพื่อนครับเพื่อน", "Tailandia", "2021", "BL · Romance · Comedia", "9.0", "12 episodios", "Dos chicos de familias rivales intentan mantener su amistad en secreto mientras sus sentimientos cambian.", listOf("BL", "Rivales a amantes", "Comedia"), listOf(Color(0xFFB86C78), Color(0xFFE9B6B8))),
    Drama(6, "A Tale of Thousand Stars", "นิทานพันดาว", "Tailandia", "2021", "BL · Romance · Drama", "9.1", "10 episodios", "Un joven llega a una aldea de montaña para cumplir una promesa y encuentra una conexión que transforma su vida.", listOf("BL", "Romance", "Naturaleza"), listOf(Color(0xFF4F786D), Color(0xFFB6D0B6))),
    Drama(7, "Semantic Error", "시맨틱 에러", "Corea del Sur", "2022", "BL · Romance · Comedia", "8.8", "8 episodios", "Un estudiante metódico y un compañero completamente opuesto chocan en una historia de tensión, humor y química.", listOf("BL", "Universidad", "Rivales a amantes"), listOf(Color(0xFF5A6E9B), Color(0xFFB9C7EA))),
    Drama(8, "The Glory", "더 글로리", "Corea del Sur", "2022", "Suspenso · Drama", "8.9", "16 episodios", "Años después de una etapa escolar dolorosa, una mujer construye un plan para enfrentar a quienes marcaron su pasado.", listOf("Suspenso", "Venganza", "Drama"), listOf(Color(0xFF48404D), Color(0xFFB19AA9))),
    Drama(9, "Twinkling Watermelon", "반짝이는 워터멜론", "Corea del Sur", "2023", "Juventud · Fantasía", "9.1", "16 episodios", "Un joven músico viaja inesperadamente al pasado y conoce una versión diferente de su familia.", listOf("Juventud", "Música", "Fantasía"), listOf(Color(0xFF4E8C91), Color(0xFFB5D9C9))),
    Drama(10, "My School President", "แฟนผมเป็นประธานนักเรียน", "Tailandia", "2022", "BL · Romance · Música", "9.0", "12 episodios", "El líder de una banda escolar busca conquistar al presidente del consejo estudiantil mientras persigue su sueño musical.", listOf("BL", "Música", "Escuela"), listOf(Color(0xFF5C83A9), Color(0xFFE6C77E))),
    Drama(11, "Moving", "무빙", "Corea del Sur", "2023", "Acción · Fantasía", "9.2", "20 episodios", "Jóvenes con habilidades extraordinarias y sus familias intentan vivir en calma mientras una amenaza se acerca.", listOf("Acción", "Fantasía", "Misterio"), listOf(Color(0xFF435C78), Color(0xFFB0C4D8))),
    Drama(12, "Cherry Magic", "チェリまほ", "Japón", "2023", "BL · Romance · Comedia", "8.7", "12 episodios", "Un empleado descubre una habilidad inesperada justo cuando empieza a conocer mejor a un compañero de trabajo.", listOf("BL", "Romance", "Oficina"), listOf(Color(0xFF8A6A91), Color(0xFFE4C6E7)))
)

private enum class Tab(val label: String, val glyph: String) {
    HOME("Inicio", "⌂"), EXPLORE("Explorar", "⌕"), SAVED("Mi lista", "♡"), PROFILE("Perfil", "◉")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { DramifyApp(this) }
    }
}

@Composable
private fun DramifyApp(context: Context) {
    val prefs = remember { context.getSharedPreferences("dramify_local", Context.MODE_PRIVATE) }
    val favorites = remember { mutableStateListOf<Int>().apply {
        addAll(prefs.getStringSet("favorites", emptySet())?.mapNotNull { it.toIntOrNull() } ?: emptyList())
    } }
    var selectedTab by rememberSaveable { mutableStateOf(Tab.HOME) }
    var selectedDrama by remember { mutableStateOf<Drama?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var selectedFilter by rememberSaveable { mutableStateOf("Todos") }
    var darkMode by rememberSaveable { mutableStateOf(true) }
    var catalog by remember { mutableStateOf(dramas) }
    var defaultCatalog by remember { mutableStateOf(dramas) }
    var catalogLoading by remember { mutableStateOf(true) }
    var updateStatus by rememberSaveable { mutableStateOf("") }
    var checkingUpdate by remember { mutableStateOf(false) }
    val appScope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        val loaded = loadExpandedCatalog(dramas)
        defaultCatalog = loaded
        catalog = loaded
        catalogLoading = false
    }
    LaunchedEffect(query, defaultCatalog) {
        val term = query.trim()
        if (term.length < 2) {
            catalog = defaultCatalog
        } else {
            delay(450)
            val onlineResults = searchAsianDramas(term)
            catalog = (defaultCatalog + onlineResults).distinctBy { it.id }
        }
    }

    val bg = if (darkMode) Night else Color(0xFFF3F6FC)
    val fg = if (darkMode) White else Color(0xFF1B2740)
    val muted = if (darkMode) Muted else Color(0xFF66738A)
    val panel = if (darkMode) Panel else Color.White

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Sky, secondary = Lilac, background = bg, surface = panel,
        onPrimary = Night, onSecondary = Night, onBackground = fg, onSurface = fg
    )) {
        Box(Modifier.fillMaxSize().background(bg)) {
            if (selectedDrama != null) {
                DramaDetail(
                    drama = selectedDrama!!,
                    isFavorite = favorites.contains(selectedDrama!!.id),
                    onBack = { selectedDrama = null },
                    onFavorite = { toggleFavorite(favorites, prefs, selectedDrama!!.id) },
                    fg = fg, muted = muted, panel = panel
                )
            } else {
                Scaffold(
                    containerColor = bg,
                    bottomBar = {
                        NavigationBar(containerColor = panel, contentColor = fg, tonalElevation = 0.dp) {
                            Tab.values().forEach { tab ->
                                NavigationBarItem(
                                    selected = selectedTab == tab,
                                    onClick = { selectedTab = tab },
                                    icon = { Text(tab.glyph, fontSize = 23.sp, fontWeight = FontWeight.Light) },
                                    label = { Text(tab.label, fontSize = 10.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Sky, selectedTextColor = Sky,
                                        indicatorColor = if (darkMode) Color(0xFF2D3D58) else Color(0xFFDDEEFF),
                                        unselectedIconColor = muted, unselectedTextColor = muted
                                    )
                                )
                            }
                        }
                    }
                ) { padding ->
                    when (selectedTab) {
                        Tab.HOME -> HomeScreen(
                            padding, fg, muted, panel, favorites, catalog, catalogLoading, onOpen = { selectedDrama = it },
                            onFavorite = { toggleFavorite(favorites, prefs, it) },
                            onExplore = { selectedTab = Tab.EXPLORE }
                        )
                        Tab.EXPLORE -> ExploreScreen(
                            padding, fg, muted, panel, catalog, query, { query = it }, selectedFilter,
                            { selectedFilter = it }, onOpen = { selectedDrama = it },
                            onFavorite = { toggleFavorite(favorites, prefs, it) }, favorites = favorites
                        )
                        Tab.SAVED -> SavedScreen(
                            padding, fg, muted, panel, favorites.mapNotNull { id -> catalog.find { it.id == id } },
                            onOpen = { selectedDrama = it }, onFavorite = { toggleFavorite(favorites, prefs, it) }
                        )
                        Tab.PROFILE -> ProfileScreen(
                            padding, fg, muted, panel, darkMode, { darkMode = it },
                            updateStatus = updateStatus, checkingUpdate = checkingUpdate,
                            onCheckUpdate = {
                                appScope.launch {
                                    checkingUpdate = true
                                    updateStatus = "Buscando una nueva versión…"
                                    try {
                                        val release = findDramifyUpdate()
                                        if (release == null) {
                                            updateStatus = "Aún no hay una versión publicada para actualizar."
                                        } else if (!isNewerVersion(release.version, BuildConfig.VERSION_NAME)) {
                                            updateStatus = "Ya tienes la versión más reciente."
                                        } else if (!canInstallDramifyUpdates(context)) {
                                            updateStatus = "Permite instalar actualizaciones de DRAMIFY y vuelve a tocar el botón."
                                            openInstallPermissionSettings(context)
                                        } else {
                                            updateStatus = "Descargando DRAMIFY ${release.version}…"
                                            downloadAndInstallDramify(context, release.apkUrl)
                                            updateStatus = "Descarga lista. Confirma la instalación de Android."
                                        }
                                    } catch (e: Exception) {
                                        updateStatus = "No se pudo buscar la actualización. Revisa tu conexión."
                                    } finally {
                                        checkingUpdate = false
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

private fun toggleFavorite(list: MutableList<Int>, prefs: android.content.SharedPreferences, id: Int) {
    if (list.contains(id)) list.remove(id) else list.add(id)
    prefs.edit().putStringSet("favorites", list.map { it.toString() }.toSet()).apply()
}

@Composable
private fun HomeScreen(
    padding: PaddingValues, fg: Color, muted: Color, panel: Color, favorites: List<Int>,
    catalog: List<Drama>, catalogLoading: Boolean, onOpen: (Drama) -> Unit, onFavorite: (Int) -> Unit, onExplore: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        item {
            Column(Modifier.padding(horizontal = 20.dp).padding(top = 18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("DRAMIFY", color = fg, fontSize = 22.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                        Text("Every story has a universe.", color = muted, fontSize = 11.sp)
                    }
                    Box(Modifier.size(42.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Lilac, Sky))), contentAlignment = Alignment.Center) {
                        Text("D", color = Night, fontSize = 21.sp, fontWeight = FontWeight.Black)
                    }
                }
                Spacer(Modifier.height(24.dp))
                Text("Tu próximo universo", color = fg, fontSize = 27.sp, fontWeight = FontWeight.Bold, lineHeight = 32.sp)
                Text("Historias que merecen quedarse contigo.", color = muted, fontSize = 13.sp)
                if (catalogLoading) { Spacer(Modifier.height(8.dp)); Text("Preparando catálogo y portadas…", color = Sky, fontSize = 11.sp) }
            }
        }
        item {
            if (catalog.isNotEmpty()) FeaturedCard(drama = catalog[0], onClick = { onOpen(catalog[0]) })
        }
        item {
            SectionHeader("Tendencias", "Lo que todos están viendo", fg, muted, onExplore)
            LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(13.dp)) {
                items(catalog.take(10)) { drama ->
                    PosterCard(drama, favorites.contains(drama.id), onClick = { onOpen(drama) }, onFavorite = { onFavorite(drama.id) }, width = 142.dp)
                }
            }
        }
        item {
            SectionHeader("Romance para suspirar", "Historias que hacen latir el corazón", fg, muted, onExplore)
            LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(13.dp)) {
                items(catalog.filter { it.tags.any { tag -> tag.contains("Romance", true) || tag == "BL" || it.genre.contains("Romance", true) } }.take(10)) { drama ->
                    PosterCard(drama, favorites.contains(drama.id), onClick = { onOpen(drama) }, onFavorite = { onFavorite(drama.id) }, width = 142.dp)
                }
            }
        }
        item {
            SectionHeader("Para descubrir", "Un universo nuevo te espera", fg, muted, onExplore)
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                catalog.drop(6).take(5).forEach { DramaRow(it, favorites.contains(it.id), fg, muted, onOpen = { onOpen(it) }, onFavorite = { onFavorite(it.id) }) }
            }
        }
    }
}

@Composable
private fun FeaturedCard(drama: Drama, onClick: () -> Unit) {
    Box(
        Modifier.padding(horizontal = 20.dp).fillMaxWidth().height(222.dp).shadow(16.dp, RoundedCornerShape(28.dp))
            .clip(RoundedCornerShape(28.dp)).background(Brush.linearGradient(listOf(Color(0xFF384C75), Color(0xFF242342), Color(0xFF8C79B8))))
            .clickable(onClick = onClick)
    ) {
        if (drama.posterUrl != null) AsyncImage(model = drama.posterUrl, contentDescription = drama.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xFF11182B).copy(alpha = .94f), Color(0xFF11182B).copy(alpha = .55f), Color.Transparent))))
        Box(Modifier.align(Alignment.TopEnd).padding(18.dp).size(130.dp).clip(CircleShape).background(Color.White.copy(alpha = .07f)))
        Box(Modifier.align(Alignment.BottomEnd).padding(end = 32.dp, bottom = 26.dp).size(88.dp).clip(CircleShape).background(Color(0xFFB9DFFF).copy(alpha = .13f)))
        Column(Modifier.align(Alignment.CenterStart).padding(22.dp).fillMaxWidth(.75f)) {
            Text("SELECCIÓN DRAMIFY", color = Sky, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Spacer(Modifier.height(9.dp))
            Text(drama.title, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 31.sp)
            Text("Una historia para recordar", color = Color.White.copy(alpha = .78f), fontSize = 12.sp)
            Spacer(Modifier.height(15.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("★ ${drama.rating}", color = Color(0xFFFFD98B), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(12.dp))
                Text(drama.year + "  ·  " + drama.country, color = Color.White.copy(alpha = .78f), fontSize = 10.sp)
            }
            Spacer(Modifier.height(14.dp))
            Box(Modifier.clip(RoundedCornerShape(50)).background(Color.White).padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text("Descubrir  →", color = Color(0xFF22243A), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        Text("✦", Modifier.align(Alignment.TopEnd).padding(30.dp), color = Color.White.copy(alpha = .8f), fontSize = 24.sp)
    }
}

@Composable
private fun SectionHeader(title: String, subtitle: String, fg: Color, muted: Color, onMore: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = fg, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = muted, fontSize = 11.sp)
        }
        Text("Ver todo  ›", color = Sky, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable(onClick = onMore))
    }
    Spacer(Modifier.height(13.dp))
}

@Composable
private fun PosterCard(drama: Drama, favorite: Boolean, onClick: () -> Unit, onFavorite: () -> Unit, width: androidx.compose.ui.unit.Dp) {
    Column(Modifier.width(width)) {
        Box(Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(18.dp)).background(Brush.linearGradient(drama.colors)).clickable(onClick = onClick)) {
            if (drama.posterUrl != null) AsyncImage(model = drama.posterUrl, contentDescription = drama.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = .03f), Color.Black.copy(alpha = .5f)))))
            Box(Modifier.align(Alignment.TopEnd).padding(9.dp).size(30.dp).clip(CircleShape).background(Color.Black.copy(alpha = .22f)).clickable(onClick = onFavorite), contentAlignment = Alignment.Center) {
                Text(if (favorite) "♥" else "♡", color = if (favorite) Pink else Color.White, fontSize = 17.sp)
            }
            Box(Modifier.align(Alignment.Center).padding(12.dp), contentAlignment = Alignment.Center) {
                Text(drama.title.split(" ").take(3).joinToString("\n"), color = Color.White.copy(alpha = .94f), fontSize = 20.sp, fontWeight = FontWeight.Black, lineHeight = 22.sp)
            }
            Text(drama.country.uppercase(), Modifier.align(Alignment.BottomStart).padding(11.dp), color = Color.White.copy(alpha = .8f), fontSize = 8.sp, letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        Text(drama.title, color = MaterialTheme.colorScheme.onBackground, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text("★ ${drama.rating}  ·  ${drama.year}", color = Muted, fontSize = 10.sp)
    }
}

@Composable
private fun ExploreScreen(
    padding: PaddingValues, fg: Color, muted: Color, panel: Color, catalog: List<Drama>, query: String, onQuery: (String) -> Unit,
    filter: String, onFilter: (String) -> Unit, onOpen: (Drama) -> Unit, onFavorite: (Int) -> Unit, favorites: List<Int>
) {
    val filters = listOf("Todos", "Corea", "China", "Tailandia", "Japón", "BL", "Romance")
    val results = catalog.filter { d ->
        val matchesQuery = query.isBlank() || listOf(d.title, d.originalTitle, d.country, d.genre, d.tags.joinToString()).any { it.contains(query, true) }
        val matchesFilter = when (filter) {
            "Corea" -> d.country == "Corea del Sur"
            "China" -> d.country == "China"
            "Tailandia" -> d.country == "Tailandia"
            "Japón" -> d.country == "Japón"
            "BL" -> d.tags.contains("BL")
            "Romance" -> d.genre.contains("Romance", true) || d.tags.contains("Romance")
            else -> true
        }
        matchesQuery && matchesFilter
    }
    LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(top = 22.dp, bottom = 24.dp)) {
        item {
            Column(Modifier.padding(horizontal = 20.dp)) {
                Text("Explora historias", color = fg, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                Text("Encuentra tu siguiente obsesión.", color = muted, fontSize = 13.sp)
                Spacer(Modifier.height(18.dp))
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(panel).padding(horizontal = 15.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("⌕", color = Sky, fontSize = 23.sp)
                    Spacer(Modifier.width(10.dp))
                    BasicTextField(value = query, onValueChange = onQuery, modifier = Modifier.weight(1f), singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(color = fg, fontSize = 14.sp), decorationBox = { inner ->
                        if (query.isEmpty()) Text("Buscar drama, país o género...", color = muted, fontSize = 13.sp)
                        inner()
                    })
                    if (query.isNotEmpty()) Text("×", color = muted, fontSize = 20.sp, modifier = Modifier.clickable { onQuery("") })
                }
                Spacer(Modifier.height(16.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filters) { item ->
                        val active = filter == item
                        Box(Modifier.clip(RoundedCornerShape(50)).background(if (active) Sky else panel).clickable { onFilter(item) }.padding(horizontal = 15.dp, vertical = 9.dp)) {
                            Text(item, color = if (active) Night else muted, fontSize = 11.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text("${results.size} historias para descubrir", color = muted, fontSize = 11.sp)
                Spacer(Modifier.height(8.dp))
            }
        }
        if (results.isEmpty()) {
            item { EmptyState("No encontramos ese drama", "Prueba con otro título o categoría.") }
        } else {
            items(results) { drama ->
                DramaRow(drama, favorites.contains(drama.id), fg, muted, onOpen = { onOpen(drama) }, onFavorite = { onFavorite(drama.id) }, modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp))
            }
        }
    }
}

@Composable
private fun DramaRow(
    drama: Drama, favorite: Boolean, fg: Color, muted: Color, onOpen: () -> Unit, onFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Panel).clickable(onClick = onOpen).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(width = 76.dp, height = 94.dp).clip(RoundedCornerShape(13.dp)).background(Brush.linearGradient(drama.colors)), contentAlignment = Alignment.Center) {
            if (drama.posterUrl != null) AsyncImage(model = drama.posterUrl, contentDescription = drama.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            else Text(drama.title.split(" ").take(2).joinToString("\n"), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f)) {
            Text(drama.title, color = fg, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("${drama.country} · ${drama.year}", color = muted, fontSize = 10.sp)
            Spacer(Modifier.height(5.dp))
            Text(drama.genre, color = Sky, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(5.dp))
            Text("★ ${drama.rating}   ·   ${drama.episodes}", color = muted, fontSize = 10.sp)
        }
        Text(if (favorite) "♥" else "♡", color = if (favorite) Pink else muted, fontSize = 22.sp, modifier = Modifier.clickable(onClick = onFavorite).padding(8.dp))
    }
}

@Composable
private fun SavedScreen(padding: PaddingValues, fg: Color, muted: Color, panel: Color, saved: List<Drama>, onOpen: (Drama) -> Unit, onFavorite: (Int) -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Mi lista", color = fg, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text("Tus historias guardadas, siempre a mano.", color = muted, fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
        }
        if (saved.isEmpty()) item { EmptyState("Tu lista está esperando", "Guarda los dramas que quieras ver y aparecerán aquí.") }
        else items(saved) { drama ->
            DramaRow(drama, true, fg, muted, onOpen = { onOpen(drama) }, onFavorite = { onFavorite(drama.id) })
        }
    }
}

@Composable
private fun DramaDetail(drama: Drama, isFavorite: Boolean, onBack: () -> Unit, onFavorite: () -> Unit, fg: Color, muted: Color, panel: Color) {
    LazyColumn(Modifier.fillMaxSize().background(Night), contentPadding = PaddingValues(bottom = 36.dp)) {
        item {
            Box(Modifier.fillMaxWidth().height(330.dp).background(Brush.linearGradient(drama.colors))) {
                if (drama.posterUrl != null) AsyncImage(model = drama.posterUrl, contentDescription = drama.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = .04f), Night.copy(alpha = .96f)))))
                Text("‹", Modifier.align(Alignment.TopStart).padding(start = 20.dp, top = 38.dp).clip(CircleShape).background(Color.Black.copy(alpha = .28f)).clickable(onClick = onBack).padding(horizontal = 14.dp, vertical = 4.dp), color = Color.White, fontSize = 32.sp)
                Column(Modifier.align(Alignment.BottomStart).padding(22.dp)) {
                    Text(drama.country.uppercase() + "  ·  " + drama.year, color = Sky, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Text(drama.title, color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 36.sp)
                    Text(drama.originalTitle, color = Color.White.copy(alpha = .72f), fontSize = 13.sp)
                }
            }
        }
        item {
            Column(Modifier.padding(22.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("★ ${drama.rating}", color = Color(0xFFFFD98B), fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text("${drama.episodes}  ·  ${drama.genre}", color = muted, fontSize = 11.sp)
                    }
                    Button(onClick = onFavorite, colors = ButtonDefaults.buttonColors(containerColor = if (isFavorite) Color(0xFF39435B) else Sky, contentColor = if (isFavorite) White else Night), shape = RoundedCornerShape(14.dp)) {
                        Text(if (isFavorite) "♥ Guardado" else "♡ Mi lista", fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(24.dp))
                Text("Sobre esta historia", color = fg, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(drama.synopsis, color = muted, fontSize = 14.sp, lineHeight = 22.sp)
                Spacer(Modifier.height(22.dp))
                Text("Etiquetas", color = fg, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    drama.tags.forEach { tag ->
                        Box(Modifier.clip(RoundedCornerShape(50)).background(PanelSoft).padding(horizontal = 13.dp, vertical = 8.dp)) {
                            Text(tag, color = Sky, fontSize = 11.sp)
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
                Text("Disponible en DRAMIFY", color = fg, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("Consulta la plataforma oficial de tu región para conocer las opciones de reproducción.", color = muted, fontSize = 12.sp, lineHeight = 18.sp)
            }
        }
    }
}

@Composable
private fun ProfileScreen(padding: PaddingValues, fg: Color, muted: Color, panel: Color, darkMode: Boolean, onDarkMode: (Boolean) -> Unit, updateStatus: String, checkingUpdate: Boolean, onCheckUpdate: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(padding).padding(22.dp)) {
        Text("Tu espacio", color = fg, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Personaliza tu experiencia DRAMIFY.", color = muted, fontSize = 13.sp)
        Spacer(Modifier.height(26.dp))
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Brush.linearGradient(listOf(Color(0xFF394D75), Color(0xFF74639C)))).padding(22.dp)) {
            Column {
                Box(Modifier.size(54.dp).clip(CircleShape).background(Color.White.copy(alpha = .18f)), contentAlignment = Alignment.Center) {
                    Text("D", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Black)
                }
                Spacer(Modifier.height(15.dp))
                Text("Bienvenido a DRAMIFY", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Every story has a universe.", color = Color.White.copy(alpha = .75f), fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(25.dp))
        Text("APARIENCIA", color = Sky, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(panel).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Modo oscuro", color = fg, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text("Una experiencia más cinematográfica", color = muted, fontSize = 11.sp)
            }
            Switch(checked = darkMode, onCheckedChange = onDarkMode, colors = SwitchDefaults.colors(checkedThumbColor = Night, checkedTrackColor = Sky))
        }
        Spacer(Modifier.height(22.dp))
        Text("ACTUALIZACIONES", color = Sky, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(Modifier.height(8.dp))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(panel).padding(16.dp)) {
            Text("Mantén DRAMIFY al día", color = fg, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(5.dp))
            Text("Busca versiones nuevas y abre el instalador de Android sin tener que borrar la aplicación.", color = muted, fontSize = 11.sp, lineHeight = 17.sp)
            Spacer(Modifier.height(12.dp))
            Button(onClick = onCheckUpdate, enabled = !checkingUpdate, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Sky, contentColor = Night)) {
                Text(if (checkingUpdate) "Buscando…" else "Buscar actualizaciones", fontWeight = FontWeight.Bold)
            }
            if (updateStatus.isNotBlank()) {
                Spacer(Modifier.height(9.dp))
                Text(updateStatus, color = muted, fontSize = 11.sp, lineHeight = 16.sp)
            }
        }
        Spacer(Modifier.height(22.dp))
        Text("ACERCA DE", color = Sky, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(Modifier.height(8.dp))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(panel).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row { Text("Versión", color = muted, modifier = Modifier.weight(1f), fontSize = 13.sp); Text(BuildConfig.VERSION_NAME, color = fg, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
            HorizontalDivider(color = muted.copy(alpha = .18f))
            Row { Text("Catálogo", color = muted, modifier = Modifier.weight(1f), fontSize = 13.sp); Text("Dramas asiáticos", color = fg, fontSize = 13.sp) }
            HorizontalDivider(color = muted.copy(alpha = .18f))
            Text("DRAMIFY es un espacio para descubrir historias de Corea, China, Tailandia y Japón. Catálogo e imágenes: TVmaze.", color = muted, fontSize = 12.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun EmptyState(title: String, message: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 52.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("✦", color = Lilac, fontSize = 38.sp)
        Spacer(Modifier.height(12.dp))
        Text(title, color = MaterialTheme.colorScheme.onBackground, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(5.dp))
        Text(message, color = Muted, fontSize = 12.sp)
    }
}
