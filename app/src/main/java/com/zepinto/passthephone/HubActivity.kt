package com.zepinto.passthephone

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.sin
import kotlin.random.Random

/** One game of the collection: what the list shows, and the activity that is the game. */
private class Game(
    val key: String,
    val name: Int,
    val iconBack: Int,
    val iconFront: Int,
    val players: String,
    val about: Map<String, String>,
)

private val games = listOf(
    Game(
        "mrwhite", com.zepinto.mrwhite.R.string.mrwhite_app_name,
        com.zepinto.mrwhite.R.drawable.mrwhite_ic_launcher_background, com.zepinto.mrwhite.R.drawable.mrwhite_ic_launcher_foreground,
        "3–20",
        mapOf("en" to "Everyone gets a word. Find who got a different one.", "pt" to "Todos recebem uma palavra. Descobre quem recebeu outra.", "es" to "Todos reciben una palabra. Descubre quién recibió otra."),
    ),
    Game(
        "mimica", com.zepinto.mimica.R.string.mimica_app_name,
        com.zepinto.mimica.R.drawable.mimica_ic_launcher_background, com.zepinto.mimica.R.drawable.mimica_ic_launcher_foreground,
        "4+",
        mapOf("en" to "Mime the word without a sound. Your team guesses.", "pt" to "Faz a mímica sem um som. A tua equipa adivinha.", "es" to "Haz la mímica sin un sonido. Tu equipo adivina."),
    ),
    Game(
        "trauteia", com.zepinto.trauteia.R.string.trauteia_app_name,
        com.zepinto.trauteia.R.drawable.trauteia_ic_launcher_background, com.zepinto.trauteia.R.drawable.trauteia_ic_launcher_foreground,
        "4+",
        mapOf("en" to "Hum the song in your headphones. Your team names it.", "pt" to "Trauteia a música dos auscultadores. A tua equipa adivinha.", "es" to "Tararea la canción de tus auriculares. Tu equipo la adivina."),
    ),
    Game(
        "quizada", com.zepinto.quizada.R.string.quizada_app_name,
        com.zepinto.quizada.R.drawable.quizada_ic_launcher_background, com.zepinto.quizada.R.drawable.quizada_ic_launcher_foreground,
        "4+",
        mapOf("en" to "A pub quiz: every team on its own phone, everybody at once.", "pt" to "Quiz de bar: cada equipa no seu telemóvel, todos ao mesmo tempo.", "es" to "Quiz de bar: cada equipo en su teléfono, todos a la vez."),
    ),
    Game(
        "aponta", com.zepinto.aponta.R.string.aponta_app_name,
        com.zepinto.aponta.R.drawable.aponta_ic_launcher_background, com.zepinto.aponta.R.drawable.aponta_ic_launcher_foreground,
        "3–16",
        mapOf("en" to "Who is most likely to…? Everybody points.", "pt" to "Quem é o mais provável de…? Todos apontam.", "es" to "¿Quién es más probable que…? Todos señalan."),
    ),
    Game(
        "peta", com.zepinto.peta.R.string.peta_app_name,
        com.zepinto.peta.R.drawable.peta_ic_launcher_background, com.zepinto.peta.R.drawable.peta_ic_launcher_foreground,
        "3–12",
        mapOf("en" to "Two truths and a fib. Can they spot it?", "pt" to "Duas verdades e uma peta. Quem a apanha?", "es" to "Dos verdades y una trola. ¿Quién la pilla?"),
    ),
    Game(
        "testa", com.zepinto.testa.R.string.testa_app_name,
        com.zepinto.testa.R.drawable.testa_ic_launcher_background, com.zepinto.testa.R.drawable.testa_ic_launcher_foreground,
        "3–12",
        mapOf("en" to "A word on your forehead. Ask until you know who you are.", "pt" to "Uma palavra na testa. Pergunta até saberes quem és.", "es" to "Una palabra en la frente. Pregunta hasta saber quién eres."),
    ),
    Game(
        "sussurra", com.zepinto.sussurra.R.string.sussurra_app_name,
        com.zepinto.sussurra.R.drawable.sussurra_ic_launcher_background, com.zepinto.sussurra.R.drawable.sussurra_ic_launcher_foreground,
        "3–20",
        mapOf("en" to "Whisper a phrase round the table. What comes out?", "pt" to "Uma frase sussurrada à volta da mesa. O que sai no fim?", "es" to "Una frase susurrada alrededor de la mesa. ¿Qué sale al final?"),
    ),
    Game(
        "between", com.zepinto.between.R.string.between_app_name,
        com.zepinto.between.R.drawable.between_ic_launcher_background, com.zepinto.between.R.drawable.between_ic_launcher_foreground,
        "2–16",
        mapOf("en" to "One clue. Guess where it lands on the scale.", "pt" to "Uma pista. Adivinha onde cai na escala.", "es" to "Una pista. Adivina dónde cae en la escala."),
    ),
    Game(
        "mutiny", com.zepinto.mutiny.R.string.mutiny_app_name,
        com.zepinto.mutiny.R.drawable.mutiny_ic_launcher_background, com.zepinto.mutiny.R.drawable.mutiny_ic_launcher_foreground,
        "5–10",
        mapOf("en" to "Mutineers hide among the crew. Find them in five voyages.", "pt" to "Há amotinados na tripulação. Descobre-os em cinco viagens.", "es" to "Hay amotinados en la tripulación. Descúbrelos en cinco viajes."),
    ),
    Game(
        "mafia", com.zepinto.mafia.R.string.mafia_app_name,
        com.zepinto.mafia.R.drawable.mafia_ic_launcher_background, com.zepinto.mafia.R.drawable.mafia_ic_launcher_foreground,
        "5–16",
        mapOf("en" to "The town against the Mafia. The phone is the narrator.", "pt" to "A vila contra a Máfia. O telemóvel é o narrador.", "es" to "El pueblo contra la Mafia. El teléfono es el narrador."),
    ),
    Game(
        "kraken", com.zepinto.kraken.R.string.kraken_app_name,
        com.zepinto.kraken.R.drawable.kraken_ic_launcher_background, com.zepinto.kraken.R.drawable.kraken_ic_launcher_foreground,
        "2+",
        mapOf("en" to "Two crews, one sea chart, two phones. Don't wake the Kraken.", "pt" to "Duas tripulações, um mapa, dois telemóveis. Não acordes o Kraken.", "es" to "Dos tripulaciones, un mapa, dos teléfonos. No despiertes al Kraken."),
    ),
)

private val tagline = mapOf(
    "en" to { n: Int -> "$n party games for one phone" },
    "pt" to { n: Int -> "$n jogos de festa num só telemóvel" },
    "es" to { n: Int -> "$n juegos de fiesta en un solo teléfono" },
)
private val backHint = mapOf(
    "en" to "The Back button brings you here again from any game.",
    "pt" to "O botão Voltar traz-te de novo aqui a partir de qualquer jogo.",
    "es" to "El botón Atrás te trae aquí de nuevo desde cualquier juego.",
)

@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
private val Fredoka = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold).map { w ->
        Font(R.font.fredoka, weight = w, variationSettings = FontVariation.Settings(FontVariation.weight(w.weight)))
    }
)

private object Ice {
    val Night = Color(0xFF071530)
    val Deep = Color(0xFF12305C)
    val Dusk = Color(0xFF2B5E8E)
    val Sky = Color(0xFF8FD0FF)
    val Snow = Color(0xFFEAF4FF)
    val Pine = Color(0xFF0E3B46)
}

/** The first screen of the app: the list of games, on a winter night. */
class HubActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val base = Typography()
            fun TextStyle.fredoka() = copy(fontFamily = Fredoka)
            MaterialTheme(
                colorScheme = darkColorScheme(background = Ice.Night, surface = Ice.Night),
                typography = base.copy(bodyLarge = base.bodyLarge.fredoka(), bodyMedium = base.bodyMedium.fredoka(), labelLarge = base.labelLarge.fredoka()),
            ) { Hub() }
        }
    }
}

@Composable
private fun Hub() {
    val context = LocalContext.current
    val lang = Locale.getDefault().language.takeIf { it in tagline } ?: "en"
    Box(Modifier.fillMaxSize()) {
        WinterNight(Modifier.fillMaxSize())
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
        ) {
            Text(
                "Pass the Phone",
                fontFamily = Fredoka,
                fontWeight = FontWeight.Bold,
                fontSize = 38.sp,
                color = Color.White,
                style = TextStyle(shadow = Shadow(Ice.Deep, Offset(0f, 6f), 0f)),
            )
            Text("❄  " + tagline.getValue(lang)(games.size), fontFamily = Fredoka, color = Ice.Sky, fontSize = 15.sp)
            Spacer(Modifier.height(20.dp))
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                games.forEachIndexed { i, game ->
                    GameCard(game, i, lang) {
                        context.startActivity(Intent().setClassName(context, "com.zepinto.${game.key}.MainActivity"))
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(backHint.getValue(lang), fontFamily = Fredoka, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp, modifier = Modifier.padding(horizontal = 6.dp))
            Spacer(Modifier.height(90.dp))
        }
    }
}

/** A game in the list: a pane of dark ice with snow lying on its top edge. It sinks a little when pressed. */
@Composable
private fun GameCard(game: Game, index: Int, lang: String, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 0.96f else 1f, spring(stiffness = 900f), label = "press")
    // the cards arrive one after the other
    val enter = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(60L * index)
        enter.animateTo(1f, spring(dampingRatio = 0.7f, stiffness = 260f))
    }
    Row(
        Modifier
            .fillMaxWidth()
            .testTag("game-${game.key}")
            .graphicsLayer {
                scaleX = press; scaleY = press
                alpha = enter.value.coerceIn(0f, 1f)
                translationY = (1f - enter.value) * 40.dp.toPx()
            }
            .drawBehind { icePane(index) }
            .clip(RoundedCornerShape(24.dp))
            .clickable(source, indication = null, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(62.dp).clip(RoundedCornerShape(18.dp))) {
            Image(painterResource(game.iconBack), null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
            // a launcher icon's drawing sits in the middle two thirds of its canvas
            Image(painterResource(game.iconFront), null, Modifier.fillMaxSize().scale(1.5f))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(stringResource(game.name), fontFamily = Fredoka, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(game.about.getValue(lang), fontFamily = Fredoka, fontSize = 13.sp, lineHeight = 17.sp, color = Color.White.copy(alpha = 0.78f))
        }
        Spacer(Modifier.width(10.dp))
        Box(Modifier.background(Ice.Sky.copy(alpha = 0.18f), RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 5.dp)) {
            Text("👥 ${game.players}", fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Ice.Snow)
        }
    }
}

private fun DrawScope.icePane(seed: Int) {
    val r = CornerRadius(24.dp.toPx())
    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF1D4577).copy(alpha = 0.90f), Color(0xFF0F2A52).copy(alpha = 0.92f))), cornerRadius = r)
    drawRoundRect(Color.White.copy(alpha = 0.22f), cornerRadius = r, style = Stroke(1.5.dp.toPx()))
    // the snow that has settled on the top edge: a soft bank of uneven mounds
    val rng = Random(seed * 31 + 7)
    val left = 20.dp.toPx()
    val right = size.width - 20.dp.toPx()
    val path = Path()
    path.moveTo(left, 3.dp.toPx())
    var x = left
    while (x < right) {
        val w = (22f + 26f * rng.nextFloat()).dp.toPx().coerceAtMost(right - x)
        val h = (5f + 7f * rng.nextFloat()).dp.toPx()
        path.quadraticTo(x + w / 2f, -h * 2f + 3.dp.toPx(), x + w, 3.dp.toPx())
        x += w
    }
    path.lineTo(right, 5.dp.toPx())
    path.quadraticTo((left + right) / 2f, 9.dp.toPx(), left, 5.dp.toPx())
    path.close()
    drawPath(path, Ice.Snow)
    drawPath(path, Ice.Sky.copy(alpha = 0.25f), style = Stroke(1.dp.toPx()))
}

/** The backdrop: a night sky with stars and a moon, snowy hills and a few pines. */
@Composable
private fun WinterNight(modifier: Modifier = Modifier) {
    val stars = remember { val rng = Random(11); List(70) { Triple(rng.nextFloat(), rng.nextFloat() * 0.75f, rng.nextFloat()) } }
    var time by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        while (true) withFrameNanos { time = (it - start) / 1e9f }
    }
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(Ice.Night, Ice.Deep, Ice.Dusk)))
        stars.forEach { (x, y, k) ->
            val twinkle = 0.35f + 0.65f * (0.5f + 0.5f * sin(time * (0.6f + k) + k * 40f))
            drawCircle(Color.White.copy(alpha = 0.75f * twinkle), (0.6f + 1.3f * k).dp.toPx(), Offset(x * w, y * h))
        }
        // the moon and its halo
        val moon = Offset(w * 0.84f, h * 0.085f)
        drawCircle(Brush.radialGradient(listOf(Ice.Sky.copy(alpha = 0.35f), Color.Transparent), moon, w * 0.3f), w * 0.3f, moon)
        drawCircle(Color(0xFFF6FAFF), w * 0.055f, moon)
        drawCircle(Ice.Deep.copy(alpha = 0.18f), w * 0.014f, moon + Offset(-w * 0.018f, -w * 0.01f))
        drawCircle(Ice.Deep.copy(alpha = 0.14f), w * 0.009f, moon + Offset(w * 0.02f, w * 0.018f))
        // far hills, pines, and the snow field in front
        val far = Path().apply {
            moveTo(0f, h * 0.86f)
            quadraticTo(w * 0.25f, h * 0.78f, w * 0.55f, h * 0.85f)
            quadraticTo(w * 0.8f, h * 0.90f, w, h * 0.80f)
            lineTo(w, h); lineTo(0f, h); close()
        }
        drawPath(far, Color(0xFF7FB2DB).copy(alpha = 0.55f))
        listOf(0.08f to 0.9f, 0.19f to 0.7f, 0.74f to 0.8f, 0.9f to 1.05f, 0.63f to 0.55f).forEach { (x, s) -> pine(Offset(x * w, h * 0.905f), w * 0.07f * s) }
        val near = Path().apply {
            moveTo(0f, h * 0.93f)
            quadraticTo(w * 0.3f, h * 0.885f, w * 0.6f, h * 0.93f)
            quadraticTo(w * 0.85f, h * 0.965f, w, h * 0.915f)
            lineTo(w, h); lineTo(0f, h); close()
        }
        drawPath(near, Brush.verticalGradient(listOf(Ice.Snow, Color(0xFFB9D6EF)), startY = h * 0.88f, endY = h))
    }
}

/** A pine with snow on its three tiers; [base] is the foot of the trunk and [size] half its width. */
private fun DrawScope.pine(base: Offset, size: Float) {
    drawRect(Color(0xFF3B2A20), Offset(base.x - size * 0.12f, base.y - size * 0.5f), Size(size * 0.24f, size * 0.6f))
    for (tier in 0 until 3) {
        val half = size * (1f - tier * 0.24f)
        val bottom = base.y - size * (0.45f + tier * 0.75f)
        val top = bottom - size * 1.15f
        val tree = Path().apply { moveTo(base.x - half, bottom); lineTo(base.x, top); lineTo(base.x + half, bottom); close() }
        drawPath(tree, Ice.Pine)
        val snow = Path().apply {
            moveTo(base.x - half * 0.5f, bottom - (bottom - top) * 0.5f)
            lineTo(base.x, top)
            lineTo(base.x + half * 0.5f, bottom - (bottom - top) * 0.5f)
            quadraticTo(base.x + half * 0.2f, bottom - (bottom - top) * 0.36f, base.x, bottom - (bottom - top) * 0.5f)
            quadraticTo(base.x - half * 0.2f, bottom - (bottom - top) * 0.36f, base.x - half * 0.5f, bottom - (bottom - top) * 0.5f)
            close()
        }
        drawPath(snow, Ice.Snow)
    }
}
