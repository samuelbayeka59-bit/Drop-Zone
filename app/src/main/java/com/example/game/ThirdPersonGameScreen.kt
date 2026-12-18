package com.example.game

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundEffects
import com.example.data.model.AppLanguage
import com.example.data.model.CatalogPatch
import com.example.data.model.GameMode
import com.example.data.model.GameSettings
import com.example.data.model.MatchResultSummary
import com.example.data.model.PlayerProfile
import com.example.ui.theme.CyanZone
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.DeepSlateSurface
import com.example.ui.theme.EmeraldTactical
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OutfitColors
import com.example.ui.theme.SkinTonePalette
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.SunsetCoral
import com.example.ui.theme.SunsetGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ThirdPersonGameScreen(
    profile: PlayerProfile,
    cityId: String,
    mode: GameMode,
    maxPlayers: Int,
    catalogPatch: CatalogPatch,
    settings: GameSettings,
    soundEffects: SoundEffects,
    onMatchFinished: (MatchResultSummary) -> Unit,
    onAbandonMatch: () -> Unit
) {
    val engine = remember(cityId, mode, maxPlayers) {
        BattleRoyaleEngine(profile, cityId, mode, maxPlayers, catalogPatch, soundEffects)
    }

    var hud by remember { mutableStateOf(engine.snapshot()) }
    var showFullMap by remember { mutableStateOf(false) }
    var showQuitDialog by remember { mutableStateOf(false) }
    var joyKnob by remember { mutableStateOf(Offset.Zero) }

    BackHandler { showQuitDialog = true }

    LaunchedEffect(engine) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos != 0L) {
                    val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0.005f, 0.05f)
                    val result = engine.step(dt)
                    hud = engine.snapshot()
                    if (result != null) {
                        onMatchFinished(result)
                        return@withFrameNanos
                    }
                }
                lastNanos = nanos
            }
            if (hud.phase == MatchPhase.FINISHED) break
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .navigationBarsPadding()
    ) {
        // 3rd-Person Perspective Canvas + Right-Side Camera Aim Drag
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(settings.cameraSensitivity) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        engine.rotateCamera(dragAmount.x * 0.0045f * (0.5f + settings.cameraSensitivity))
                    }
                }
        ) {
            renderThirdPersonWorld(hud, engine.mapLayout)
        }

        // Top-Left Match Info & Minimap
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // Minimap (tap to open full map; top banner stays visible above!)
            Box(
                modifier = Modifier
                    .size(78.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianBg.copy(alpha = 0.78f))
                    .border(1.5.dp, SunsetAmber, RoundedCornerShape(12.dp))
                    .clickable { showFullMap = !showFullMap }
                    .testTag("minimap_button")
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawMinimap(hud, engine.mapLayout)
                }
                Icon(
                    imageVector = Icons.Filled.Map,
                    contentDescription = "Carte",
                    tint = SunsetGold,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                        .size(14.dp)
                )
            }

            // Center Match Status (City, Alive, Kills, Match Timer)
            Surface(
                color = ObsidianBg.copy(alpha = 0.76f),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${hud.cityName} • ${hud.aliveCount}/${hud.totalCount}",
                        color = SunsetGold,
                        style = MaterialTheme.typography.labelLarge
                    )
                    val mins = hud.matchRemainingSec / 60
                    val secs = hud.matchRemainingSec % 60
                    Text(
                        text = String.format("%02d:%02d • Kills: %d", mins, secs, hud.localPlayer.kills),
                        color = TextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Zone: ${hud.zoneShrinkCountdownSec}s",
                        color = CyanZone,
                        fontSize = 10.sp
                    )
                }
            }

            IconButton(
                onClick = { showQuitDialog = true },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(ObsidianBg.copy(alpha = 0.72f))
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Quitter", tint = TextPrimary)
            }
        }

        // Teammate Distress Alert / Zone Warning / Locked Weapon Hint
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 66.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (hud.isOutsideZone) {
                Surface(color = DangerCrimson.copy(alpha = 0.9f), shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = if (settings.language == AppLanguage.FR) "HORS ZONE ! Rentre dans le cercle" else "OUTSIDE SAFE ZONE!",
                        color = TextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            hud.teammateDistressMessage?.let { alert ->
                Surface(color = SunsetCoral.copy(alpha = 0.92f), shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = alert,
                        color = TextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            hud.lockedLootHint?.let { hint ->
                Surface(color = ObsidianBg.copy(alpha = 0.88f), shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = hint,
                        color = SunsetGold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            hud.killFeed.takeLast(2).forEach { entry ->
                Surface(color = Color.Black.copy(alpha = 0.55f), shape = RoundedCornerShape(6.dp)) {
                    Text(entry.text, color = TextPrimary, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                }
            }
        }

        // Crosshair in Combat
        if (hud.phase == MatchPhase.COMBAT) {
            Icon(
                imageVector = Icons.Filled.MyLocation,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.72f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(28.dp)
            )
        }

        // Plane Jump CTA or Parachute Altitude HUD
        if (hud.phase == MatchPhase.PLANE) {
            Button(
                onClick = { engine.jumpFromPlane() },
                colors = ButtonDefaults.buttonColors(containerColor = SunsetCoral),
                modifier = Modifier
                    .align(Alignment.Center)
                    .height(54.dp)
                    .testTag("plane_jump_button")
            ) {
                Text(
                    text = if (settings.language == AppLanguage.FR) "SAUTER EN PARACHUTE" else "PARACHUTE JUMP",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        } else if (hud.phase == MatchPhase.PARACHUTE) {
            Surface(
                color = ObsidianBg.copy(alpha = 0.82f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 110.dp)
            ) {
                Text(
                    text = if (settings.language == AppLanguage.FR) {
                        "Dirige ton atterrissage avec le joystick • Alt: ${hud.localPlayer.z.toInt()}m"
                    } else {
                        "Steer landing with joystick • Alt: ${hud.localPlayer.z.toInt()}m"
                    },
                    color = SunsetGold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        // Full Map Overlay (Top Banner above remains visible!)
        if (showFullMap) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.8f))
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${hud.cityName} — ${engine.mapLayout.city.districts.joinToString(" • ")}",
                        color = SunsetGold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .size(190.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(2.dp, SunsetAmber, RoundedCornerShape(16.dp))
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawMinimap(hud, engine.mapLayout)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { showFullMap = false },
                        colors = ButtonDefaults.buttonColors(containerColor = SunsetAmber)
                    ) {
                        Text(if (settings.language == AppLanguage.FR) "FERMER CARTE" else "CLOSE MAP", color = ObsidianBg, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Bottom HUD: Left Virtual Joystick + Center HP/Armor/Weapon + Right Action Buttons
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            // Left Joystick
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .size(106.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f))
                    .border(1.5.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                    .pointerInput(Unit) {
                        val maxRadius = 36.dp.toPx()
                        detectDragGestures(
                            onDragEnd = {
                                joyKnob = Offset.Zero
                                engine.setJoystick(0f, 0f)
                            },
                            onDragCancel = {
                                joyKnob = Offset.Zero
                                engine.setJoystick(0f, 0f)
                            }
                        ) { change, dragAmount ->
                            change.consume()
                            val next = joyKnob + dragAmount
                            val len = next.getDistance()
                            joyKnob = if (len > maxRadius) next * (maxRadius / len) else next
                            engine.setJoystick(joyKnob.x / maxRadius, joyKnob.y / maxRadius)
                        }
                    }
                    .testTag("left_joystick"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SunsetAmber.copy(alpha = 0.85f))
                )
            }

            // Center HP + Armor + Weapon Bar
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 120.dp)
                    .widthIn(max = 280.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    color = ObsidianBg.copy(alpha = 0.82f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "HP ${hud.localPlayer.hp.toInt()} • Armure ${hud.localPlayer.vestArmor.toInt()}",
                            color = TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        LinearProgressIndicator(
                            progress = { (hud.localPlayer.hp / hud.localPlayer.maxHp).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (hud.localPlayer.hp > 35f) EmeraldTactical else DangerCrimson,
                            trackColor = Color.White.copy(alpha = 0.2f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${hud.localPlayer.weaponId.uppercase()} (${hud.localPlayer.ammoInMag}/${hud.localPlayer.reserveAmmo})",
                                color = SunsetGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(
                                onClick = { engine.switchOwnedWeapon() },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Filled.SwapHoriz, contentDescription = "Changer arme", tint = TextPrimary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            // Right Action Buttons (Fire, Jump, Crouch, Reload, Heal, Grenade)
            Column(
                modifier = Modifier.align(Alignment.BottomEnd),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SmallActionBtn("SAUT", onClick = { engine.jumpAction() })
                    SmallActionBtn(
                        label = if (hud.localPlayer.isCrouching) "DEBOUT" else "ACCROUP.",
                        onClick = { engine.toggleCrouch() }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconActionBtn(
                        icon = Icons.Filled.LocalHospital,
                        badge = "${hud.localPlayer.medkits}",
                        tint = EmeraldTactical,
                        onClick = { engine.useMedkit() }
                    )
                    IconActionBtn(
                        icon = Icons.Filled.Refresh,
                        badge = if (hud.isReloading) "..." else "R",
                        tint = SunsetGold,
                        onClick = { engine.startReload() }
                    )
                    SmallActionBtn("GREN (${hud.localPlayer.grenades})", onClick = { engine.throwGrenade() })
                }
                // Main Fire Button (Hold or Tap)
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(SunsetCoral)
                        .border(2.5.dp, SunsetGold, CircleShape)
                        .pointerInput(Unit) {
                            awaitPointerEventScope {
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val pressed = event.changes.any { it.pressed }
                                    engine.setFiring(pressed)
                                }
                            }
                        }
                        .testTag("fire_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text("TIRER", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }

    if (showQuitDialog) {
        AlertDialog(
            onDismissRequest = { showQuitDialog = false },
            containerColor = DeepSlateSurface,
            title = { Text(if (settings.language == AppLanguage.FR) "Quitter la partie ?" else "Leave match?", color = SunsetGold) },
            text = { Text(if (settings.language == AppLanguage.FR) "Veux-tu retourner au Lobby ?" else "Return to Lobby?", color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        showQuitDialog = false
                        onAbandonMatch()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerCrimson)
                ) {
                    Text(if (settings.language == AppLanguage.FR) "QUITTER" else "LEAVE", color = TextPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showQuitDialog = false }) {
                    Text(if (settings.language == AppLanguage.FR) "Continuer" else "Resume", color = SunsetAmber)
                }
            }
        )
    }
}

@Composable
private fun SmallActionBtn(label: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        color = ObsidianBg.copy(alpha = 0.78f),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
    ) {
        Box(modifier = Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
            Text(label, color = TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun IconActionBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    badge: String,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        color = ObsidianBg.copy(alpha = 0.78f),
        shape = CircleShape,
        border = androidx.compose.foundation.BorderStroke(1.dp, tint)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = badge, tint = tint, modifier = Modifier.size(20.dp))
            Text(
                text = badge,
                color = TextPrimary,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp)
            )
        }
    }
}

/**
 * 3rd-person perspective behind-the-character projection onto Compose Canvas.
 */
private fun DrawScope.renderThirdPersonWorld(hud: MatchHudSnapshot, layout: CityMapLayout) {
    val w = size.width
    val h = size.height
    val horizonY = h * 0.36f
    val city = layout.city

    // 1. Sunset Sky Dome
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(city.skyTopColor, city.skyHorizonColor, city.groundColor),
            startY = 0f,
            endY = horizonY + 50f
        ),
        size = Size(w, horizonY + 50f)
    )

    // Glowing sunset sun
    val sunX = w * 0.5f - sin(hud.localPlayer.yawRad) * w * 0.25f
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFFFFF3B0), city.skyHorizonColor.copy(alpha = 0.2f), Color.Transparent),
            center = Offset(sunX, horizonY - 40f),
            radius = 120f
        ),
        radius = 120f,
        center = Offset(sunX, horizonY - 40f)
    )

    // Distant Volcano / Ocean / Skyline silhouette on horizon
    if (city.hasOcean) {
        drawRect(
            color = Color(0xFF0E7490).copy(alpha = 0.55f),
            topLeft = Offset(0f, horizonY - 12f),
            size = Size(w, 18f)
        )
    }
    if (city.hasVolcano) {
        val vPath = Path().apply {
            moveTo(w * 0.2f, horizonY)
            lineTo(w * 0.45f, horizonY - 95f)
            lineTo(w * 0.7f, horizonY)
            close()
        }
        drawPath(vPath, Color(0xFF33293A))
    }

    // 2. Ground Plane
    drawRect(
        color = city.groundColor,
        topLeft = Offset(0f, horizonY),
        size = Size(w, h - horizonY)
    )

    val player = hud.localPlayer
    val camBackDist = if (hud.phase == MatchPhase.COMBAT) 18f else 28f
    val camX = player.x - cos(player.yawRad) * camBackDist
    val camY = player.y - sin(player.yawRad) * camBackDist
    val camHeight = 14f + player.z * 0.65f
    val cosY = cos(player.yawRad)
    val sinY = sin(player.yawRad)
    val focal = w * 0.85f

    fun project(wx: Float, wy: Float, wz: Float = 0f): Triple<Float, Float, Float>? {
        val dx = wx - camX
        val dy = wy - camY
        val depth = dx * cosY + dy * sinY
        if (depth < 2f || depth > 280f) return null
        val lateral = -dx * sinY + dy * cosY
        val sx = w * 0.5f + (lateral / depth) * focal
        val sy = horizonY + ((camHeight - wz) / depth) * (h * 0.55f)
        return Triple(sx, sy, depth)
    }

    // 3. Draw Roads (Cross boulevards)
    for (step in 20..240 step 14) {
        val p1 = project(camX + cosY * step - sinY * 45f, camY + sinY * step + cosY * 45f)
        val p2 = project(camX + cosY * step + sinY * 45f, camY + sinY * step - cosY * 45f)
        if (p1 != null && p2 != null) {
            drawLine(
                color = city.roadColor.copy(alpha = 0.28f),
                start = Offset(p1.first, p1.second),
                end = Offset(p2.first, p2.second),
                strokeWidth = 3f
            )
        }
    }

    // 4. Collect depth-sorted world entities (Buildings, Vehicles, Trees, Loot, Combatants)
    data class Renderable(val depth: Float, val draw: DrawScope.() -> Unit)
    val renderables = mutableListOf<Renderable>()

    layout.buildings.forEach { b ->
        val p = project(b.x, b.y, 0f) ?: return@forEach
        renderables.add(Renderable(p.third) {
            val scale = (focal / p.third).coerceIn(0.4f, 6f)
            val bw = b.width * scale * 0.35f
            val bh = b.height * scale * 0.35f
            drawRect(
                color = b.wallColor,
                topLeft = Offset(p.first - bw * 0.5f, p.second - bh),
                size = Size(bw, bh)
            )
            // Roof
            drawRect(
                color = b.roofColor,
                topLeft = Offset(p.first - bw * 0.54f, p.second - bh - 5f),
                size = Size(bw * 1.08f, 6f)
            )
            // Enterable doorway
            drawRect(
                color = Color(0xFF0F172A),
                topLeft = Offset(p.first - bw * 0.14f, p.second - bh * 0.35f),
                size = Size(bw * 0.28f, bh * 0.35f)
            )
        })
    }

    layout.vehicles.forEach { v ->
        val p = project(v.x, v.y, 0f) ?: return@forEach
        renderables.add(Renderable(p.third) {
            val s = (focal / p.third) * 0.14f
            drawRoundRect(
                color = v.bodyColor,
                topLeft = Offset(p.first - 14f * s, p.second - 11f * s),
                size = Size(28f * s, 11f * s),
                cornerRadius = CornerRadius(3f * s, 3f * s)
            )
            drawRoundRect(
                color = Color(0xFF0F172A),
                topLeft = Offset(p.first - 9f * s, p.second - 17f * s),
                size = Size(18f * s, 7f * s),
                cornerRadius = CornerRadius(2f * s, 2f * s)
            )
        })
    }

    layout.trees.forEach { t ->
        val p = project(t.x, t.y, 0f) ?: return@forEach
        renderables.add(Renderable(p.third) {
            val s = (focal / p.third) * 0.16f
            drawLine(
                color = Color(0xFF5C4033),
                start = Offset(p.first, p.second),
                end = Offset(p.first, p.second - 22f * s),
                strokeWidth = (4f * s).coerceAtLeast(2f)
            )
            drawCircle(
                color = Color(0xFF15803D),
                radius = (t.canopyRadius * s * 0.7f).coerceAtLeast(4f),
                center = Offset(p.first, p.second - 24f * s)
            )
        })
    }

    hud.loot.forEach { item ->
        val p = project(item.x, item.y, 1f) ?: return@forEach
        renderables.add(Renderable(p.third) {
            val col = when (item.type) {
                LootType.WEAPON -> SunsetGold
                LootType.MEDKIT -> EmeraldTactical
                LootType.GRENADE -> SunsetCoral
                else -> CyanZone
            }
            drawCircle(col.copy(alpha = 0.35f), 11f, Offset(p.first, p.second))
            drawCircle(col, 5.5f, Offset(p.first, p.second))
        })
    }

    hud.enemiesAndAllies.forEach { c ->
        val p = project(c.x, c.y, c.z) ?: return@forEach
        renderables.add(Renderable(p.third) {
            val scale = (focal / p.third * 0.085f).coerceIn(0.28f, 1.8f)
            drawWorldHumanCharacter(c, p.first, p.second, scale, isTeam = c.teamId == player.teamId)
        })
    }

    // Draw far -> near
    renderables.sortedByDescending { it.depth }.forEach { it.draw(this) }

    // 5. Bullet tracers
    hud.tracers.forEach { tr ->
        val a = project(tr.startX, tr.startY, 4f)
        val b = project(tr.endX, tr.endY, 4f)
        if (a != null && b != null) {
            drawLine(
                color = if (tr.isLocal) SunsetGold else SunsetCoral,
                start = Offset(a.first, a.second),
                end = Offset(b.first, b.second),
                strokeWidth = 3f
            )
        }
    }

    // 6. Local Player Character in 3rd-Person Foreground (behind-the-character camera!)
    val localScreen = project(player.x, player.y, player.z)
    if (localScreen != null && hud.phase != MatchPhase.PLANE) {
        if (hud.phase == MatchPhase.PARACHUTE) {
            // Parachute canopy above player
            drawArc(
                color = SunsetCoral,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(localScreen.first - 56f, localScreen.second - 132f),
                size = Size(112f, 54f)
            )
            drawLine(Color.White, Offset(localScreen.first - 48f, localScreen.second - 105f), Offset(localScreen.first - 10f, localScreen.second - 60f), 1.5f)
            drawLine(Color.White, Offset(localScreen.first + 48f, localScreen.second - 105f), Offset(localScreen.first + 10f, localScreen.second - 60f), 1.5f)
        }
        drawWorldHumanCharacter(
            combatant = player,
            cx = localScreen.first,
            baseY = localScreen.second,
            scale = 1.25f,
            isTeam = true
        )
    } else if (hud.phase == MatchPhase.PLANE) {
        // Airplane silhouette flying overhead
        drawRoundRect(
            color = Color(0xFFE2E8F0),
            topLeft = Offset(w * 0.5f - 48f, h * 0.25f),
            size = Size(96f, 22f),
            cornerRadius = CornerRadius(10f, 10f)
        )
        drawRect(
            color = SunsetAmber,
            topLeft = Offset(w * 0.5f - 10f, h * 0.22f),
            size = Size(20f, 44f)
        )
    }
}

private fun DrawScope.drawWorldHumanCharacter(
    combatant: Combatant,
    cx: Float,
    baseY: Float,
    scale: Float,
    isTeam: Boolean
) {
    val skin = SkinTonePalette.getOrElse(combatant.skinToneIndex.coerceIn(0, SkinTonePalette.lastIndex)) { SkinTonePalette[2] }
    val (coat, trim) = OutfitColors[combatant.outfitId] ?: Pair(EmeraldTactical, SunsetAmber)
    val crouchFactor = if (combatant.isCrouching || combatant.isKnocked) 0.65f else 1f

    // Shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.4f),
        topLeft = Offset(cx - 16f * scale, baseY - 4f * scale),
        size = Size(32f * scale, 8f * scale)
    )
    // Legs
    drawLine(Color(0xFF1E293B), Offset(cx - 6f * scale, baseY - 26f * scale * crouchFactor), Offset(cx - 8f * scale, baseY), 6f * scale, StrokeCap.Round)
    drawLine(Color(0xFF1E293B), Offset(cx + 6f * scale, baseY - 26f * scale * crouchFactor), Offset(cx + 8f * scale, baseY), 6f * scale, StrokeCap.Round)
    // Torso jacket
    drawRoundRect(
        color = coat,
        topLeft = Offset(cx - 13f * scale, baseY - 56f * scale * crouchFactor),
        size = Size(26f * scale, 32f * scale * crouchFactor),
        cornerRadius = CornerRadius(6f * scale, 6f * scale)
    )
    // Backpack accent
    drawRoundRect(
        color = trim,
        topLeft = Offset(cx - 8f * scale, baseY - 52f * scale * crouchFactor),
        size = Size(16f * scale, 18f * scale * crouchFactor),
        cornerRadius = CornerRadius(4f * scale, 4f * scale)
    )
    // Head + hair
    val headY = baseY - 66f * scale * crouchFactor
    drawCircle(skin, 9f * scale, Offset(cx, headY))
    drawArc(
        color = Color(0xFF14110F),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(cx - 9f * scale, headY - 10f * scale),
        size = Size(18f * scale, 12f * scale)
    )
    // Enemy/Ally HP Indicator
    if (!combatant.isLocalPlayer) {
        val barCol = if (isTeam) CyanZone else DangerCrimson
        drawRect(
            color = Color.Black.copy(alpha = 0.6f),
            topLeft = Offset(cx - 16f * scale, headY - 18f * scale),
            size = Size(32f * scale, 4f * scale)
        )
        drawRect(
            color = barCol,
            topLeft = Offset(cx - 16f * scale, headY - 18f * scale),
            size = Size(32f * scale * (combatant.hp / combatant.maxHp).coerceIn(0f, 1f), 4f * scale)
        )
    }
}

private fun DrawScope.drawMinimap(hud: MatchHudSnapshot, layout: CityMapLayout) {
    val w = size.width
    val h = size.height
    val scaleX = w / layout.worldSize
    val scaleY = h / layout.worldSize

    drawRect(layout.city.groundColor.copy(alpha = 0.85f), size = size)

    // Buildings
    layout.buildings.forEach { b ->
        drawRect(
            color = b.roofColor.copy(alpha = 0.7f),
            topLeft = Offset(b.x * scaleX - 2f, b.y * scaleY - 2f),
            size = Size(4f, 4f)
        )
    }

    // Safe Zone Circle
    drawCircle(
        color = CyanZone,
        radius = hud.zoneRadius * scaleX,
        center = Offset(hud.zoneCenterX * scaleX, hud.zoneCenterY * scaleY),
        style = Stroke(width = 2f)
    )

    // Other combatants
    hud.enemiesAndAllies.forEach { c ->
        val col = if (c.teamId == hud.localPlayer.teamId) EmeraldTactical else DangerCrimson
        drawCircle(col, 2.5f, Offset(c.x * scaleX, c.y * scaleY))
    }

    // Local Player Arrow
    drawCircle(
        color = SunsetGold,
        radius = 4f,
        center = Offset(hud.localPlayer.x * scaleX, hud.localPlayer.y * scaleY)
    )
}
