package com.aaronpeterson.nightclerkxr.content

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.core.ecs.CollisionComponent
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.InteractableComponent
import com.pico.spatial.core.ecs.ModelComponent
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.PhysicsMaterialResource
import com.pico.spatial.core.ecs.resource.ShapeResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.gesture.detectSpatialTapGesture
import android.util.Log
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.launch

private const val DIM = "2B2B33FF"

private class BoardPiece(val key: String, val isSuspect: Boolean, val litHex: String, size: Vector3, pos: Vector3) {
    val material: UnlitMaterial = UnlitMaterial.create(BlendingMode.OPAQUE).apply {
        setBaseColor(Color4.fromLinearHex(if (isSuspect) litHex else DIM))
    }
    val entity = Entity().apply {
        components.set(ModelComponent(MeshResource.createBox(size = size), material))
        components.set(TransformComponent().apply { setPosition(pos) })
        components.set(CollisionComponent(collisionShape = listOf(ShapeResource.createBox(size)), physicsMaterial = PhysicsMaterialResource()))
        components.set(InteractableComponent())
    }
    fun light(on: Boolean) = material.setBaseColor(Color4.fromLinearHex(if (on) litHex else DIM))
}

private fun buildBoard(): List<BoardPiece> {
    // SpatialView space: the board must stay inside its box; keep everything small and shallow.
    val pieces = mutableListOf<BoardPiece>()
    val card = Vector3(0.042f, 0.027f, 0.002f)
    CaseData.clues.forEachIndexed { i, c ->
        val col = i % 3; val row = i / 3
        pieces += BoardPiece(c.key, false, c.color, card, Vector3(-0.01f + col * 0.05f, 0.035f - row * 0.034f, 0f))
    }
    val pillar = Vector3(0.018f, 0.04f, 0.006f)
    CaseData.suspects.forEachIndexed { i, s ->
        pieces += BoardPiece(s.key, true, s.color, pillar, Vector3(-0.01f + i * 0.05f, -0.045f, 0f))
    }
    return pieces
}

data class Line(val who: String, val text: String)

@Composable
fun HomePage() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val client = remember { ClerkClient(Config.CLERK_ENDPOINT) }
    val board = remember { buildBoard() }
    val found = remember { mutableStateListOf<String>() }
    val transcript = remember { mutableStateListOf(Line("Walter Pike", "Evening, detective. Terrible business with Ms. Vance's violin. Ask me anything.")) }
    var selected by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var verdict by remember { mutableStateOf<String?>(null) }
    var live by remember { mutableStateOf<Boolean?>(null) }

    fun reveal(tags: List<String>) {
        tags.filter { t -> CaseData.clues.any { it.key == t } && t !in found }.forEach { t ->
            found += t; board.first { it.key == t }.light(true)
        }
    }

    fun ask(index: Int) {
        if (busy) return
        val q = CaseData.questions[index]
        transcript += Line("You", q.label)
        busy = true
        scope.launch {
            val r = client.ask(q.prompt, index)
            live = r.live
            transcript += Line("Walter Pike", r.text)
            reveal(r.clues)
            busy = false
        }
    }

    fun accuse(key: String) {
        Log.i("NightClerkXR", "accuse $key")
        val s = CaseData.suspects.first { it.key == key }
        verdict = if (key == CaseData.SOLUTION) {
            "Case closed. ${s.name} rode up behind Rosa and hid the violin in the floor 3 linen cart for the 6 AM pickup. Clues found: ${found.size} of ${CaseData.clues.size}."
        } else {
            "${s.name} did not take it. Walter looks at you a long moment. Keep digging, detective."
        }
        transcript += Line("You", "I accuse ${s.name}.")
    }

    Row(Modifier.fillMaxSize().background(Color(0xFF14141A)).padding(24.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
        Column(Modifier.weight(1f).fillMaxHeight()) {
            Text(CaseData.TITLE, fontSize = 30.sp, color = Color(0xFFE8D9A8))
            Text(CaseData.SETTING, fontSize = 15.sp, color = Color(0xFFB9B9C6))
            Spacer(Modifier.height(8.dp))
            Box(Modifier.weight(1f).fillMaxWidth()) {
                SpatialView(
                    modifier = Modifier.fillMaxSize().pointerInput(Unit) {
                        detectSpatialTapGesture(context = context, targetedToEntity = null) { ev ->
                            val hit = ev.targetEntity ?: return@detectSpatialTapGesture
                            board.firstOrNull { it.entity == hit }?.let { selected = it.key }
                        }
                    },
                    initial = { content, _ -> board.forEach { content.addEntity(it.entity) } },
                )
            }
            val detail = selected?.let { k ->
                CaseData.clues.firstOrNull { it.key == k }?.let { c -> if (k in found) "${c.title}: ${c.text}" else "${c.title}: not uncovered yet. Ask Walter the right question." }
                    ?: CaseData.suspects.firstOrNull { it.key == k }?.let { "${it.name}: ${it.blurb}" }
            } ?: "Tap a card or a suspect on the board."
            Text(verdict ?: detail, fontSize = 16.sp, color = if (verdict != null) Color(0xFFFFD166) else Color.White, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF23232D)).padding(12.dp))
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CaseData.suspects.forEach { s -> Button(onClick = { accuse(s.key) }) { Text("Accuse ${s.name.substringBefore(' ')}") } }
            }
        }
        Column(Modifier.weight(1f).fillMaxHeight()) {
            Text("Interrogate the night clerk", fontSize = 22.sp, color = Color(0xFFE8D9A8))
            Text(
                when (live) { true -> "Walter is live (frontier model)"; false -> "Offline mode: scripted Walter"; null -> "Clues found ${found.size} of ${CaseData.clues.size}" },
                fontSize = 13.sp, color = Color(0xFF9A9AAA),
            )
            val scroll = rememberScrollState()
            LaunchedEffect(transcript.size, verdict) { scroll.animateScrollTo(scroll.maxValue) }
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll).padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                transcript.forEach { l ->
                    Text("${l.who}: ${l.text}", fontSize = 16.sp, color = if (l.who == "You") Color(0xFF8FC1FF) else Color(0xFFF2EBD9))
                }
                verdict?.let { Text(it, fontSize = 18.sp, color = Color(0xFFFFD166)) }
            }
            CaseData.questions.chunked(2).forEachIndexed { r, pair ->
                Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEachIndexed { c, q -> Button(onClick = { ask(r * 2 + c) }, modifier = Modifier.weight(1f)) { Text(q.label) } }
                }
            }
        }
    }
}
