package com.unilife.survivor.ui.screens.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Visual State for the MindTree Bonsai Companion based on student struggles
 */
enum class BonsaiState(
    val title: String,
    val subtitle: String,
    val narrative: String,
    val badgeColor: Color
) {
    PEAK(
        title = "นิสิตตัวตึง",
        subtitle = "Peak Performer",
        narrative = "ต้นบอนไซเปล่งประกาย สดชื่นท่ามกลางแสงแดดอบอุ่น ใบไม้เหรียญทองดก ดอกไม้และผลไม้บานสะพรั่งเต็มต้น",
        badgeColor = Color(0xFFD4AF37) // Gold
    ),
    DETERMINED(
        title = "นิสิตสู้ชีวิต",
        subtitle = "Determined",
        narrative = "ต้นบอนไซตั้งตรงมั่นคง มีผ้าคาดหัวสีแดงบนดิน ใบเหรียญและดอกไม้กำลังผลิดอกรับวันใหม่",
        badgeColor = Color(0xFF2D6A4F) // Forest Green
    ),
    SLEEPY(
        title = "ง่วงนอนตลอดเวลา",
        subtitle = "Sleepy",
        narrative = "กิ่งก้านโค้งลู่ลงด้วยความเหนื่อยล้า แก้วกาแฟว่างเปล่าข้างกระถาง ท่ามกลางบรรยากาศยามเย็นที่อยากนอนพัก",
        badgeColor = Color(0xFF4A6B82) // Twilight Slate
    ),
    CHAOTIC(
        title = "สติกระเจิง",
        subtitle = "Stressed Out",
        narrative = "ใบไม้พันกันยุ่งเหยิง เมฆมืดครึ้มและสายฝนโปรยปรายสะท้อนความเครียดสะสม",
        badgeColor = Color(0xFF8B5CF6) // Stressed Violet
    ),
    ZOMBIE(
        title = "โหมดซอมบี้",
        subtitle = "Zombie Mode",
        narrative = "สภาพเหี่ยวเฉาวิกฤต ลำต้นโค้งงออย่างหนัก มีผ้าพันแผลเล็กๆ ที่กิ่ง พายุโหมกระหน่ำและดินแห้งแตก",
        badgeColor = Color(0xFFDC2626) // Crimson Danger
    ),
    GAME_OVER(
        title = "สภาพสิ้นหวัง",
        subtitle = "Exhausted",
        narrative = "กิ่งก้านแห้งกรอบ ดินแห้งผาก ร่างกายและจิตใจไม่สามารถทนต่อความเหนื่อยล้าได้อีกต่อไป",
        badgeColor = Color(0xFF4B5563) // Charcoal Grave
    )
}

/**
 * Determine the Bonsai state from student parameters scaled to their archetype max capacity
 */
fun calculateBonsaiState(
    energy: Int,
    sanity: Int,
    maxEnergy: Int = 100,
    maxSanity: Int = 100
): BonsaiState {
    val safeMaxEnergy = if (maxEnergy > 0) maxEnergy else 100
    val safeMaxSanity = if (maxSanity > 0) maxSanity else 100
    val energyPct = (energy.toFloat() / safeMaxEnergy.toFloat()) * 100f
    val sanityPct = (sanity.toFloat() / safeMaxSanity.toFloat()) * 100f

    return when {
        energy <= 0 || sanity <= 0 -> BonsaiState.GAME_OVER
        energyPct < 28f || sanityPct < 28f -> BonsaiState.ZOMBIE
        energyPct < 50f && sanityPct >= 50f -> BonsaiState.SLEEPY
        sanityPct < 50f && energyPct >= 50f -> BonsaiState.CHAOTIC
        energyPct >= 70f && sanityPct >= 70f -> BonsaiState.PEAK
        else -> BonsaiState.DETERMINED
    }
}

/**
 * Cute, minimal, and highly reactive Animated Bonsai Canvas.
 * Dynamically transforms in real-time according to:
 * - Energy (Trunk vitality & branch posture)
 * - Sanity (Atmosphere, weather & sky aura)
 * - Money (Coin/Banknote leaf density & wind gust blow-off)
 * - GPA (Flowers & ripe golden fruit harvest)
 */
@Composable
fun BonsaiTreeCanvas(
    energy: Int,
    sanity: Int,
    money: Int,
    gpa: Double,
    maxEnergy: Int = 100,
    maxSanity: Int = 100,
    modifier: Modifier = Modifier
) {
    val state = calculateBonsaiState(energy, sanity, maxEnergy, maxSanity)

    // Infinite transitions for smooth, natural organic life motion
    val transition = rememberInfiniteTransition(label = "BonsaiCycle")

    // 1. Gentle rhythmic breathing/sway of trunk and branches
    val swayPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sway"
    )

    // 2. Wind gust cycle (swirls leaves and coins horizontally)
    val windPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wind"
    )

    // 3. Falling rain drops cycle for low sanity
    val rainPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rain"
    )

    // 4. Warm sunbeam pulse for high sanity
    val sunPulse by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sunPulse"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(230.dp)
    ) {
        val width = size.width
        val height = size.height

        // 1. DRAW ATMOSPHERE / SKY BACKGROUND
        drawSkyAtmosphere(state, sanity, width, height, sunPulse, rainPhase)

        // 2. DRAW STUDENT STUDY DESK & BONSAI POT
        val deskTopY = height * 0.82f
        drawDeskAndPot(state, width, height, deskTopY)

        // If dead, draw fallen withered branch & RIP marker
        if (state == BonsaiState.GAME_OVER) {
            drawGameOverBonsai(width, deskTopY)
            return@Canvas
        }

        // 3. CALCULATE POSTURE & SWAY
        // Healthy trunk stands proud; exhausted trunk droops and sags
        val energyFactor = (energy.toFloat() / (if (maxEnergy > 0) maxEnergy else 100).toFloat()).coerceIn(0.1f, 1f)
        val swayAmount = (sin(swayPhase) * 6f * energyFactor)

        val potCenterX = width * 0.5f
        val trunkBaseY = deskTopY - 14.dp.toPx()

        // 4. DRAW BONSAI TRUNK & BRANCHES
        val (branchLeftTip, branchRightTip, branchTopTip) = drawBonsaiTrunk(
            state = state,
            energyFactor = energyFactor,
            potCenterX = potCenterX,
            trunkBaseY = trunkBaseY,
            swayAmount = swayAmount
        )

        // 5. DRAW MONEY LEAVES & GOLDEN COINS (Money effect)
        drawMoneyLeavesAndCoins(
            money = money,
            state = state,
            branchLeftTip = branchLeftTip,
            branchRightTip = branchRightTip,
            branchTopTip = branchTopTip,
            swayPhase = swayPhase
        )

        // 6. DRAW GPA FLOWERS & RIPE GOLDEN FRUITS
        drawGpaFruitsAndBlossoms(
            gpa = gpa,
            state = state,
            branchLeftTip = branchLeftTip,
            branchRightTip = branchRightTip,
            branchTopTip = branchTopTip,
            swayPhase = swayPhase
        )

        // 7. DRAW BLOWING LEAF & COIN PARTICLES (Wind gust effect)
        drawWindParticles(
            state = state,
            money = money,
            width = width,
            height = height,
            windPhase = windPhase
        )
    }
}

/**
 * Draws the atmospheric background and weather based on Sanity level
 */
private fun DrawScope.drawSkyAtmosphere(
    state: BonsaiState,
    sanity: Int,
    width: Float,
    height: Float,
    sunPulse: Float,
    rainPhase: Float
) {
    val skyBrush = when (state) {
        BonsaiState.PEAK -> Brush.verticalGradient(
            colors = listOf(Color(0xFFFFF9E6), Color(0xFFE8F5E9), Color(0xFFF1F8F5))
        )
        BonsaiState.DETERMINED -> Brush.verticalGradient(
            colors = listOf(Color(0xFFF3F7F5), Color(0xFFE5EFEA), Color(0xFFF7FAF8))
        )
        BonsaiState.SLEEPY -> Brush.verticalGradient(
            colors = listOf(Color(0xFFE2E8F0), Color(0xFFCBD5E1), Color(0xFFEBEFF3))
        )
        BonsaiState.CHAOTIC -> Brush.verticalGradient(
            colors = listOf(Color(0xFF475569), Color(0xFF64748B), Color(0xFF94A3B8))
        )
        BonsaiState.ZOMBIE -> Brush.verticalGradient(
            colors = listOf(Color(0xFF1E293B), Color(0xFF334155), Color(0xFF475569))
        )
        BonsaiState.GAME_OVER -> Brush.verticalGradient(
            colors = listOf(Color(0xFF27272A), Color(0xFF3F3F46), Color(0xFF52525B))
        )
    }

    drawRect(brush = skyBrush, size = Size(width, height))

    // Radiant Sun for Peak & High Sanity
    if (state == BonsaiState.PEAK || (sanity >= 70 && state != BonsaiState.GAME_OVER)) {
        val sunCenter = Offset(width * 0.82f, height * 0.22f)
        val sunRadius = 26.dp.toPx() * sunPulse

        // Outer glow
        drawCircle(
            color = Color(0xFFFFD54F).copy(alpha = 0.25f),
            radius = sunRadius * 1.5f,
            center = sunCenter
        )
        // Core sun
        drawCircle(
            color = Color(0xFFFFC107).copy(alpha = 0.85f),
            radius = sunRadius,
            center = sunCenter
        )

        // Warm sunbeam arcs
        for (i in 0 until 6) {
            val angle = (i * 60f) * (PI / 180f).toFloat()
            val rayStart = sunCenter + Offset(cos(angle) * sunRadius * 1.2f, sin(angle) * sunRadius * 1.2f)
            val rayEnd = sunCenter + Offset(cos(angle) * sunRadius * 1.6f, sin(angle) * sunRadius * 1.6f)
            drawLine(
                color = Color(0xFFFFE082).copy(alpha = 0.5f),
                start = rayStart,
                end = rayEnd,
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }

    // Clouds & Rain for Chaotic / Stressed & Zombie
    if (state == BonsaiState.CHAOTIC || state == BonsaiState.ZOMBIE) {
        // Dark clouds
        val cloudColor = if (state == BonsaiState.ZOMBIE) Color(0xFF1E293B) else Color(0xFF475569)
        drawCircle(color = cloudColor.copy(alpha = 0.8f), radius = 24.dp.toPx(), center = Offset(width * 0.28f, height * 0.18f))
        drawCircle(color = cloudColor.copy(alpha = 0.8f), radius = 32.dp.toPx(), center = Offset(width * 0.40f, height * 0.16f))
        drawCircle(color = cloudColor.copy(alpha = 0.8f), radius = 26.dp.toPx(), center = Offset(width * 0.52f, height * 0.18f))

        // Animated falling rain streaks
        val rainColor = Color(0xFF93C5FD).copy(alpha = 0.6f)
        for (i in 0 until 14) {
            val rx = (width * 0.15f) + (i * (width * 0.7f / 14f))
            val baseProgress = (rainPhase + (i * 0.13f)) % 1f
            val ry = (height * 0.22f) + (baseProgress * (height * 0.55f))
            drawLine(
                color = rainColor,
                start = Offset(rx, ry),
                end = Offset(rx - 6.dp.toPx(), ry + 12.dp.toPx()),
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Draws the study desk surface, ceramic bonsai pot, and rich soil
 */
private fun DrawScope.drawDeskAndPot(
    state: BonsaiState,
    width: Float,
    height: Float,
    deskTopY: Float
) {
    // 1. Wooden Desk surface
    val deskColor = Color(0xFF795548) // Warm Walnut Wood
    drawRect(
        color = deskColor,
        topLeft = Offset(0f, deskTopY),
        size = Size(width, height - deskTopY)
    )
    // Desk edge highlight
    drawLine(
        color = Color(0xFF8D6E63),
        start = Offset(0f, deskTopY),
        end = Offset(width, deskTopY),
        strokeWidth = 3.dp.toPx()
    )

    // 2. Ceramic Bonsai Pot
    val potWidth = 110.dp.toPx()
    val potHeight = 24.dp.toPx()
    val potLeft = (width - potWidth) / 2f
    val potTop = deskTopY - potHeight + 4.dp.toPx()

    // Pot shadow
    drawOval(
        color = Color(0x33000000),
        topLeft = Offset(potLeft - 6.dp.toPx(), deskTopY - 2.dp.toPx()),
        size = Size(potWidth + 12.dp.toPx(), 8.dp.toPx())
    )

    // Ceramic pot body (Refined sage green / slate)
    val potColor = Color(0xFF1B4D3E) // Emerald Green Pot
    drawRoundRect(
        color = potColor,
        topLeft = Offset(potLeft, potTop),
        size = Size(potWidth, potHeight),
        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
    )
    // Pot rim accent in champagne gold
    drawRoundRect(
        color = Color(0xFFD4AF37),
        topLeft = Offset(potLeft - 4.dp.toPx(), potTop - 2.dp.toPx()),
        size = Size(potWidth + 8.dp.toPx(), 5.dp.toPx()),
        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
    )

    // 3. Soil mound
    val soilColor = if (state == BonsaiState.ZOMBIE || state == BonsaiState.GAME_OVER) {
        Color(0xFF8D7B68) // Dry cracked pale soil
    } else {
        Color(0xFF3E2723) // Rich fertile loam
    }
    drawOval(
        color = soilColor,
        topLeft = Offset(potLeft + 4.dp.toPx(), potTop - 5.dp.toPx()),
        size = Size(potWidth - 8.dp.toPx(), 10.dp.toPx())
    )

    // 4. Little decorative accessories based on student state
    when (state) {
        BonsaiState.DETERMINED -> {
            // Red Headband "สู้ชีวิต" on the pot
            val bandY = potTop + 10.dp.toPx()
            drawLine(
                color = Color(0xFFE53935),
                start = Offset(potLeft + 15.dp.toPx(), bandY),
                end = Offset(potLeft + potWidth - 15.dp.toPx(), bandY),
                strokeWidth = 3.dp.toPx()
            )
            // Knot tail
            drawLine(
                color = Color(0xFFE53935),
                start = Offset(potLeft + potWidth - 15.dp.toPx(), bandY),
                end = Offset(potLeft + potWidth - 6.dp.toPx(), bandY + 8.dp.toPx()),
                strokeWidth = 2.5.dp.toPx()
            )
        }
        BonsaiState.SLEEPY -> {
            // Little crumpled coffee cup on desk
            val cupX = potLeft + potWidth + 14.dp.toPx()
            val cupY = deskTopY - 14.dp.toPx()
            drawRoundRect(
                color = Color(0xFFE0E0E0),
                topLeft = Offset(cupX, cupY),
                size = Size(10.dp.toPx(), 14.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
            drawCircle(
                color = Color(0xFF6F4E37),
                radius = 3.dp.toPx(),
                center = Offset(cupX + 5.dp.toPx(), cupY + 2.dp.toPx())
            )
        }
        else -> {}
    }
}

/**
 * Draws the living bonsai trunk and branches based on energy level
 * Returns the anchor tips for left, right, and top branch clusters
 */
private fun DrawScope.drawBonsaiTrunk(
    state: BonsaiState,
    energyFactor: Float,
    potCenterX: Float,
    trunkBaseY: Float,
    swayAmount: Float
): Triple<Offset, Offset, Offset> {
    val barkColor = if (state == BonsaiState.ZOMBIE) {
        Color(0xFF5D4037)
    } else {
        Color(0xFF4E342E) // Healthy rich wood
    }

    // Trunk curvature depends on energy
    val droopFactor = (1f - energyFactor).coerceIn(0f, 0.85f)
    val bendX = swayAmount + (droopFactor * 24.dp.toPx())
    val topYDrop = droopFactor * 28.dp.toPx()

    val trunkTopX = potCenterX + bendX
    val trunkTopY = trunkBaseY - 95.dp.toPx() + topYDrop

    // Main Trunk Path
    val trunkPath = Path().apply {
        moveTo(potCenterX - 8.dp.toPx(), trunkBaseY)
        quadraticBezierTo(
            potCenterX - 20.dp.toPx() + (bendX * 0.5f),
            trunkBaseY - 45.dp.toPx(),
            trunkTopX,
            trunkTopY
        )
        lineTo(trunkTopX + 8.dp.toPx(), trunkTopY)
        quadraticBezierTo(
            potCenterX + 6.dp.toPx() + (bendX * 0.5f),
            trunkBaseY - 45.dp.toPx(),
            potCenterX + 8.dp.toPx(),
            trunkBaseY
        )
        close()
    }
    drawPath(path = trunkPath, color = barkColor)

    // Left Branch
    val leftBranchTip = Offset(
        x = trunkTopX - 45.dp.toPx() + swayAmount * 0.7f,
        y = trunkTopY + 10.dp.toPx() + (droopFactor * 16.dp.toPx())
    )
    val leftBranchPath = Path().apply {
        moveTo(trunkTopX - 2.dp.toPx(), trunkTopY + 20.dp.toPx())
        quadraticBezierTo(
            trunkTopX - 25.dp.toPx(),
            trunkTopY + 12.dp.toPx(),
            leftBranchTip.x,
            leftBranchTip.y
        )
    }
    drawPath(
        path = leftBranchPath,
        color = barkColor,
        style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
    )

    // Right Branch
    val rightBranchTip = Offset(
        x = trunkTopX + 48.dp.toPx() + swayAmount * 0.8f,
        y = trunkTopY - 5.dp.toPx() + (droopFactor * 20.dp.toPx())
    )
    val rightBranchPath = Path().apply {
        moveTo(trunkTopX + 4.dp.toPx(), trunkTopY + 10.dp.toPx())
        quadraticBezierTo(
            trunkTopX + 26.dp.toPx(),
            trunkTopY + 2.dp.toPx(),
            rightBranchTip.x,
            rightBranchTip.y
        )
    }
    drawPath(
        path = rightBranchPath,
        color = barkColor,
        style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
    )

    // Center/Top Branch Tip
    val topBranchTip = Offset(
        x = trunkTopX + (swayAmount * 1.1f),
        y = trunkTopY - 20.dp.toPx()
    )
    val topBranchPath = Path().apply {
        moveTo(trunkTopX, trunkTopY)
        quadraticBezierTo(
            trunkTopX + 5.dp.toPx(),
            trunkTopY - 10.dp.toPx(),
            topBranchTip.x,
            topBranchTip.y
        )
    }
    drawPath(
        path = topBranchPath,
        color = barkColor,
        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
    )

    // Bandages on branches if in Zombie mode
    if (state == BonsaiState.ZOMBIE) {
        drawRoundRect(
            color = Color(0xFFF5F5F5),
            topLeft = Offset(trunkTopX - 6.dp.toPx(), trunkTopY + 28.dp.toPx()),
            size = Size(12.dp.toPx(), 6.dp.toPx()),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
    }

    return Triple(leftBranchTip, rightBranchTip, topBranchTip)
}

/**
 * Draws the foliage: golden coins and emerald banknote leaves representing student Money
 */
private fun DrawScope.drawMoneyLeavesAndCoins(
    money: Int,
    state: BonsaiState,
    branchLeftTip: Offset,
    branchRightTip: Offset,
    branchTopTip: Offset,
    swayPhase: Float
) {
    if (state == BonsaiState.GAME_OVER) return

    val moneyTier = when {
        money >= 4000 -> 3 // Abundant
        money >= 2000 -> 2 // Healthy
        money >= 600 -> 1  // Sparse
        else -> 0          // Near broke
    }

    val clusters = listOf(
        branchTopTip to (if (moneyTier >= 2) 7 else 3),
        branchLeftTip to (if (moneyTier >= 2) 5 else 2),
        branchRightTip to (if (moneyTier >= 2) 5 else 2),
        Offset((branchLeftTip.x + branchTopTip.x) / 2f, (branchLeftTip.y + branchTopTip.y) / 2f) to (if (moneyTier >= 3) 4 else 1),
        Offset((branchRightTip.x + branchTopTip.x) / 2f, (branchRightTip.y + branchTopTip.y) / 2f) to (if (moneyTier >= 3) 4 else 1)
    )

    clusters.forEachIndexed { clusterIdx, (center, leafCount) ->
        val dynamicCount = if (moneyTier == 0) (leafCount / 2).coerceAtLeast(1) else leafCount

        for (i in 0 until dynamicCount) {
            val angle = ((i * 360f / dynamicCount) + (clusterIdx * 30f)) * (PI / 180f).toFloat()
            val dist = 12.dp.toPx() + (i * 2.dp.toPx())
            val leafOffset = center + Offset(cos(angle) * dist, sin(angle) * dist)

            // Banknote Leaf (Soft emerald rounded leaf)
            val leafColor = if (state == BonsaiState.ZOMBIE) {
                Color(0xFF6B7280) // Withering gray
            } else {
                Color(0xFF2D6A4F) // Imperial Jade Emerald
            }

            drawOval(
                color = leafColor,
                topLeft = Offset(leafOffset.x - 7.dp.toPx(), leafOffset.y - 4.dp.toPx()),
                size = Size(14.dp.toPx(), 8.dp.toPx())
            )

            // Sparkling Gold Coins on leaf tips (if student has healthy money)
            if (moneyTier >= 1 && (i % 2 == 0) && state != BonsaiState.ZOMBIE) {
                val coinCenter = leafOffset + Offset(3.dp.toPx(), -2.dp.toPx())
                val coinRadius = 4.5.dp.toPx()

                // Gold coin disc
                drawCircle(
                    color = Color(0xFFD4AF37),
                    radius = coinRadius,
                    center = coinCenter
                )
                // Inner rim
                drawCircle(
                    color = Color(0xFFFFF3B0),
                    radius = coinRadius * 0.6f,
                    center = coinCenter,
                    style = Stroke(width = 1.dp.toPx())
                )
            }
        }
    }
}

/**
 * Draws blooming flowers and ripe golden fruits representing student GPA
 */
private fun DrawScope.drawGpaFruitsAndBlossoms(
    gpa: Double,
    state: BonsaiState,
    branchLeftTip: Offset,
    branchRightTip: Offset,
    branchTopTip: Offset,
    swayPhase: Float
) {
    if (state == BonsaiState.GAME_OVER || state == BonsaiState.ZOMBIE) return

    val fruitPositions = listOf(
        branchTopTip + Offset(-12.dp.toPx(), 14.dp.toPx()),
        branchTopTip + Offset(14.dp.toPx(), 16.dp.toPx()),
        branchLeftTip + Offset(6.dp.toPx(), 12.dp.toPx()),
        branchRightTip + Offset(-8.dp.toPx(), 12.dp.toPx()),
        Offset((branchLeftTip.x + branchTopTip.x) / 2f, branchTopTip.y + 22.dp.toPx())
    )

    // Number of fruits scales with GPA
    val fruitCount = when {
        gpa >= 3.60 -> 5 // Honor scholar (full bloom & fruits)
        gpa >= 3.00 -> 3 // Good GPA
        gpa >= 2.20 -> 1 // Passing
        else -> 0        // Struggling academic standing
    }

    for (i in 0 until fruitCount.coerceAtMost(fruitPositions.size)) {
        val pos = fruitPositions[i]

        // Fruit Stem
        drawLine(
            color = Color(0xFF4E342E),
            start = pos + Offset(0f, -4.dp.toPx()),
            end = pos,
            strokeWidth = 1.5.dp.toPx()
        )

        // Ripe Golden Fruit (or cherry blossom red)
        val fruitColor = if (i % 2 == 0) Color(0xFFFF9800) else Color(0xFFE53935)
        drawCircle(
            color = fruitColor,
            radius = 5.dp.toPx(),
            center = pos
        )
        // Highlighting gleam
        drawCircle(
            color = Color(0xFFFFF59D),
            radius = 1.5.dp.toPx(),
            center = pos + Offset(-1.5.dp.toPx(), -1.5.dp.toPx())
        )
    }

    // Tiny pink blooming cherry blossoms for high GPA
    if (gpa >= 3.20) {
        val blossomPos = branchTopTip + Offset(0f, -6.dp.toPx())
        drawCircle(
            color = Color(0xFFF48FB1), // Blossom Pink
            radius = 4.dp.toPx(),
            center = blossomPos
        )
        drawCircle(
            color = Color(0xFFFFEB3B), // Floral Center
            radius = 1.5.dp.toPx(),
            center = blossomPos
        )
    }
}

/**
 * Draws dynamic particles: Banknote leaves and gold coins blowing horizontally in the wind
 */
private fun DrawScope.drawWindParticles(
    state: BonsaiState,
    money: Int,
    width: Float,
    height: Float,
    windPhase: Float
) {
    if (state == BonsaiState.GAME_OVER) return

    val particleCount = if (money < 1000 || state == BonsaiState.ZOMBIE) 6 else 3

    for (i in 0 until particleCount) {
        val seed = i * 0.28f
        val cycle = (windPhase + seed) % 1f

        // Particles float from tree center across to the right side of the desk
        val startX = width * 0.42f
        val endX = width * 0.98f
        val px = startX + (cycle * (endX - startX))
        val py = (height * 0.35f) + (sin((cycle * 3f * PI.toFloat()) + seed) * 18.dp.toPx())

        if (i % 2 == 0) {
            // Golden Coin Particle blowing in wind
            drawCircle(
                color = Color(0xFFD4AF37).copy(alpha = (1f - cycle).coerceIn(0.2f, 0.9f)),
                radius = 3.5.dp.toPx(),
                center = Offset(px, py)
            )
        } else {
            // Banknote Leaf Particle tearing away
            drawOval(
                color = Color(0xFF2D6A4F).copy(alpha = (1f - cycle).coerceIn(0.2f, 0.9f)),
                topLeft = Offset(px - 5.dp.toPx(), py - 3.dp.toPx()),
                size = Size(10.dp.toPx(), 6.dp.toPx())
            )
        }
    }
}

/**
 * Draws the Game Over / Dead state: completely withered barren wood on dry cracked soil
 */
private fun DrawScope.drawGameOverBonsai(width: Float, deskTopY: Float) {
    val potCenterX = width * 0.5f
    val trunkBaseY = deskTopY - 14.dp.toPx()
    val deadColor = Color(0xFF6B7280) // Barren Ash Gray

    // Broken fallen branch resting across pot rim
    val fallenPath = Path().apply {
        moveTo(potCenterX - 20.dp.toPx(), trunkBaseY)
        quadraticBezierTo(
            potCenterX,
            trunkBaseY - 20.dp.toPx(),
            potCenterX + 35.dp.toPx(),
            trunkBaseY + 2.dp.toPx()
        )
    }
    drawPath(
        path = fallenPath,
        color = deadColor,
        style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
    )

    // Little wooden R.I.P sign on dry soil
    val ripX = potCenterX - 30.dp.toPx()
    val ripY = deskTopY - 32.dp.toPx()
    // Sign post
    drawLine(
        color = Color(0xFF4B5563),
        start = Offset(ripX + 8.dp.toPx(), ripY + 16.dp.toPx()),
        end = Offset(ripX + 8.dp.toPx(), deskTopY - 14.dp.toPx()),
        strokeWidth = 2.dp.toPx()
    )
    // Sign plate
    drawRoundRect(
        color = Color(0xFF9CA3AF),
        topLeft = Offset(ripX, ripY),
        size = Size(18.dp.toPx(), 14.dp.toPx()),
        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
    )
}
