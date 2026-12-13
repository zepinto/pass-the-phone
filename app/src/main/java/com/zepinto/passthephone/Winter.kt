package com.zepinto.passthephone

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * The season of the whole app. Winter is laid over every screen of every game: snow falls in front of it and the
 * top of the screen is frosted. The games themselves are not changed (they are the same code as their own apps),
 * so the season can be changed or taken away here alone.
 */
class PartyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            // by now the activity has set its content, so the snow goes on top of it
            override fun onActivityStarted(activity: Activity) = Winter.install(activity)
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
            override fun onActivityResumed(activity: Activity) = Unit
            override fun onActivityPaused(activity: Activity) = Unit
            override fun onActivityStopped(activity: Activity) = Unit
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
            override fun onActivityDestroyed(activity: Activity) = Unit
        })
    }
}

object Winter {
    private const val TAG = "winter-overlay"

    /** Lay the snow over [activity], once. The layer takes no touches: everything under it works as before. */
    fun install(activity: Activity) {
        val host = activity as? ComponentActivity ?: return
        val content = host.findViewById<ViewGroup>(android.R.id.content) ?: return
        if (content.findViewWithTag<View>(TAG) != null) return
        val layer = ComposeView(host).apply {
            tag = TAG
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
            setContent { Snowfall(Modifier.fillMaxSize()) }
        }
        host.addContentView(layer, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
    }
}

private class Flake(rng: Random) {
    val x = rng.nextFloat()
    val y = rng.nextFloat()
    /** 0 is far away (small, slow, faint), 1 is close. */
    val depth = rng.nextFloat()
    val sway = 0.008f + 0.03f * rng.nextFloat()
    val pace = 0.5f + rng.nextFloat()
    val phase = rng.nextFloat() * 6.28f
    /** One flake in six is big enough to show its six arms. */
    val star = rng.nextInt(8) == 0
}

/** Falling snow and a breath of frost at the top of the screen. Draws only; it never takes a touch. */
@Composable
fun Snowfall(modifier: Modifier = Modifier, count: Int = 46) {
    val flakes = remember { val rng = Random(2026); List(count) { Flake(rng) } }
    var time by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        while (true) withFrameNanos { time = (it - start) / 1e9f }
    }
    Canvas(modifier) {
        val t = time
        drawRect(
            Brush.verticalGradient(0f to Color(0xFFCFEAFF).copy(alpha = 0.20f), 1f to Color.Transparent, endY = size.height * 0.2f),
            size = Size(size.width, size.height * 0.2f),
        )
        flakes.forEach { f ->
            val speed = 0.035f + 0.07f * f.depth
            val y = ((f.y + t * speed) % 1.08f - 0.04f) * size.height
            val x = (f.x + f.sway * sin(t * f.pace + f.phase)) * size.width
            val alpha = 0.28f + 0.42f * f.depth
            val r = (1.1f + 2.3f * f.depth).dp.toPx()
            if (f.star && f.depth > 0.4f) {
                val arm = r * 2.4f
                val turn = t * 0.4f * f.pace + f.phase
                for (i in 0 until 3) {
                    val a = turn + i * (PI.toFloat() / 3f)
                    val d = Offset(cos(a) * arm, sin(a) * arm)
                    drawLine(Color.White.copy(alpha = alpha), Offset(x, y) - d, Offset(x, y) + d, strokeWidth = r * 0.5f, cap = StrokeCap.Round)
                }
            } else {
                drawCircle(Color.White.copy(alpha = alpha), r, Offset(x, y))
            }
        }
    }
}
