package uz.vohid.vport.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp
import uz.vohid.vport.data.BackgroundStyle
import kotlin.math.hypot

/** Fon qatlamlari: pastdan yuqoriga qarab chiziladi. O'lchamlar dp'da, joylashuv ekran ulushida (0..1). */
sealed class Layer {
    class Fill(val color: Color) : Layer()
    class VGrad(val colors: List<Color>) : Layer()
    /** Balandlikning [top]..[bottom] ulushini bo'yaydi. */
    class Block(val color: Color, val top: Float, val bottom: Float) : Layer()
    /** Teng yoki [weights] nisbatidagi bo'laklar; [angle]=0 bo'lsa tik bo'laklar. */
    class Bands(val colors: List<Color>, val weights: List<Float>, val angle: Float) : Layer()
    /** [base] ustiga [widthDp] enli, [gapDp] oraliqli chiziqlar. */
    class Stripes(val base: Color?, val line: Color, val gapDp: Float, val widthDp: Float, val angle: Float) : Layer()
    /** Markazdan tarqaluvchi halqalar (to'liq to'ldirilgan ikki rang navbatlanadi). */
    class Rings(val a: Color, val b: Color, val periodDp: Float, val cx: Float, val cy: Float, val squash: Float = 1f) : Layer()
    class Grid(val color: Color, val stepDp: Float) : Layer()
    class Dots(val color: Color, val rDp: Float, val dxDp: Float, val dyDp: Float, val oxDp: Float = 0f, val oyDp: Float = 0f) : Layer()
    class Checker(val a: Color, val b: Color, val sizeDp: Float) : Layer()
    /** Yumshoq nur dog'i: [radius] ekran enining ulushi. */
    class Glow(val color: Color, val cx: Float, val cy: Float, val radius: Float) : Layer()
    class Disc(val color: Color, val cx: Float, val cy: Float, val rDp: Float) : Layer()
    /** Chap-yuqori burchakdan yoyiluvchi nur. */
    class Beam(val color: Color, val angle: Float, val spread: Float) : Layer()
}

/** Bir uslubning bir rejimdagi (Kun yoki Tun) ko'rinishi: aksent, sirt rangi va qatlamlar. */
class BgPal(
    val accent: Color,
    /** Fonning o'rtacha rangi: menyu, dialog va qo'shimcha sirtlar shundan olinadi. */
    val surface: Color,
    /** Naqshli fon: kartalar ostiga yengil fon qo'shiladi, matn o'qilishi uchun. */
    val patterned: Boolean,
    val layers: List<Layer>,
)

class BgSpec(val night: BgPal, val day: BgPal)

private fun pal(accent: Long, surface: Long, patterned: Boolean, vararg layers: Layer) =
    BgPal(Color(accent), Color(surface), patterned, layers.toList())

private fun cs(vararg v: Long): List<Color> = v.map { Color(it) }

object BgSpecs {
    fun palette(style: BackgroundStyle, dark: Boolean): BgPal? {
        val spec = specs[style] ?: return null
        return if (dark) spec.night else spec.day
    }

    private val specs: Map<BackgroundStyle, BgSpec> = mapOf(
        BackgroundStyle.AYSBERG to BgSpec(
            night = pal(0xFF7FD6FF, 0xFF123A50, false,
                Layer.Bands(cs(0xFF0F2A3A, 0xFF123A50, 0xFF164A66, 0xFF1C5C7C), listOf(30f, 25f, 23f, 22f), 20f)),
            day = pal(0xFF0A6AA8, 0xFFBFE6F7, false,
                Layer.Bands(cs(0xFFEAF8FF, 0xFFBFE6F7, 0xFF8FD0EA, 0xFF5FB4D8), listOf(30f, 25f, 23f, 22f), 20f)),
        ),
        BackgroundStyle.PORT to BgSpec(
            night = pal(0xFFFFD27A, 0xFF101D3F, true,
                Layer.VGrad(cs(0xFF08122A, 0xFF142A55)), Layer.Dots(Color(0xCCFFD27A), 1f, 13f, 13f)),
            day = pal(0xFFB36A00, 0xFFC9D8F5, true,
                Layer.VGrad(cs(0xFFDFE9FF, 0xFFB9CDF3)), Layer.Dots(Color(0xAAF5A623), 1.2f, 13f, 13f)),
        ),
        BackgroundStyle.KONTEYNER to BgSpec(
            night = pal(0xFFFFD27A, 0xFF2B3550, true,
                Layer.Bands(cs(0xFF8A3420, 0xFF17525A, 0xFFA67A12, 0xFF1F375F, 0xFF612222), listOf(1f, 1f, 1f, 1f, 1f), 0f)),
            day = pal(0xFF7A2A12, 0xFFE8C9A0, true,
                Layer.Bands(cs(0xFFF0A58C, 0xFF8FD0D6, 0xFFF5D88A, 0xFF9DB8E8, 0xFFE8A0A0), listOf(1f, 1f, 1f, 1f, 1f), 0f)),
        ),
        BackgroundStyle.CHIZMA to BgSpec(
            night = pal(0xFF9CC4FF, 0xFF0F3F80, true,
                Layer.Fill(Color(0xFF0B3A78)), Layer.Grid(Color(0x33FFFFFF), 16f)),
            day = pal(0xFF1747A6, 0xFFE4EEFF, true,
                Layer.Fill(Color(0xFFE4EEFF)), Layer.Grid(Color(0x331F4FA8), 16f)),
        ),
        BackgroundStyle.YALPIZ to BgSpec(
            night = pal(0xFF5EE6B0, 0xFF0F3328, true,
                Layer.Fill(Color(0xFF0B2A22)), Layer.Grid(Color(0x333DE0A8), 14f)),
            day = pal(0xFF0A7A5A, 0xFFE3F7EE, true,
                Layer.Fill(Color(0xFFE3F7EE)), Layer.Grid(Color(0x330A7A5A), 14f)),
        ),
        BackgroundStyle.TOPO to BgSpec(
            night = pal(0xFF7EE0B3, 0xFF0D4333, true,
                Layer.Rings(Color(0xFF0E4D3A), Color(0xFF0B3B2D), 9f, 0.3f, 0.4f)),
            day = pal(0xFF0E6A4C, 0xFFCFE9DC, true,
                Layer.Rings(Color(0xFFCFE9DC), Color(0xFFBFDCC9), 9f, 0.3f, 0.4f)),
        ),
        BackgroundStyle.DENIM to BgSpec(
            night = pal(0xFF9CC0FF, 0xFF1F4070, true,
                Layer.Stripes(Color(0xFF1C3A6A), Color(0xFF244A82), 3f, 4f, 0f)),
            day = pal(0xFF1B4AA0, 0xFFB9CDEE, true,
                Layer.Stripes(Color(0xFFB9CDEE), Color(0xFFA8C0E8), 3f, 4f, 0f)),
        ),
        BackgroundStyle.PIKSEL to BgSpec(
            night = pal(0xFF8FB4FF, 0xFF142A4F, true,
                Layer.Checker(Color(0xFF10213F), Color(0xFF183463), 16f)),
            day = pal(0xFF1D4CB0, 0xFFCDDCF4, true,
                Layer.Checker(Color(0xFFD6E2F7), Color(0xFFC4D5F2), 16f)),
        ),
        BackgroundStyle.SYNTH to BgSpec(
            night = pal(0xFFFF7AC8, 0xFF2A0A4A, false,
                Layer.VGrad(cs(0xFF1A0536, 0xFF7A1A8A)), Layer.Disc(Color(0xFFFFB347), 0.5f, 0.55f, 80f),
                Layer.Block(Color(0xFF2A0A4A), 0.55f, 1f)),
            day = pal(0xFFA3126A, 0xFFE9D4FF, false,
                Layer.VGrad(cs(0xFFFFD9EC, 0xFFF3A6D8)), Layer.Disc(Color(0xFFFF9A3C), 0.5f, 0.55f, 80f),
                Layer.Block(Color(0xFFE9D4FF), 0.55f, 1f)),
        ),
        BackgroundStyle.DIAGONAL to BgSpec(
            night = pal(0xFF5EE69A, 0xFF0A2216, false,
                Layer.Stripes(Color(0xFF06130C), Color(0xFF0B2A1A), 8f, 8f, 45f)),
            day = pal(0xFF12703F, 0xFFDDEFE3, false,
                Layer.Stripes(Color(0xFFE3F3E9), Color(0xFFD3EAD9), 8f, 8f, 45f)),
        ),
        BackgroundStyle.NUR to BgSpec(
            night = pal(0xFF8FB4FF, 0xFF0A1230, false,
                Layer.VGrad(cs(0xFF0A1230, 0xFF05081A)), Layer.Beam(Color(0x667FB2FF), 55f, 28f)),
            day = pal(0xFF1D4CC0, 0xFFDCE6F8, false,
                Layer.VGrad(cs(0xFFEAF2FF, 0xFFCFDCF5)), Layer.Beam(Color(0xCCFFFFFF), 55f, 28f)),
        ),
        BackgroundStyle.TUMAN to BgSpec(
            night = pal(0xFF9BBCFF, 0xFF161D29, false,
                Layer.VGrad(cs(0xFF1A2230, 0xFF0D121B)), Layer.Glow(Color(0x558AA4C8), 0.5f, 0.3f, 0.9f)),
            day = pal(0xFF1F4F9A, 0xFFC4D1E0, false,
                Layer.VGrad(cs(0xFFCDD9E6, 0xFF9FB2C6)), Layer.Glow(Color(0xFFFFFFFF), 0.5f, 0.3f, 0.9f)),
        ),
        BackgroundStyle.TOLQIN to BgSpec(
            night = pal(0xFF6FE6EE, 0xFF0A4F58, true,
                Layer.Rings(Color(0xFF0A5A64), Color(0xFF07474F), 12f, 0.5f, 1.2f)),
            day = pal(0xFF0A6F7A, 0xFFBFF0F4, true,
                Layer.Rings(Color(0xFFBFF0F4), Color(0xFFA6E6EC), 12f, 0.5f, 1.2f)),
        ),
        BackgroundStyle.LAVA to BgSpec(
            night = pal(0xFFFF9A6A, 0xFF2A0D08, false,
                Layer.Fill(Color(0xFF100404)), Layer.Glow(Color(0xCCFF3B1F), 0.25f, 0.75f, 0.9f),
                Layer.Glow(Color(0xB3FF9A1F), 0.8f, 0.3f, 0.8f)),
            day = pal(0xFFB3260D, 0xFFFFE2D0, false,
                Layer.Fill(Color(0xFFFFF1E6)), Layer.Glow(Color(0xFFFF8A5C), 0.25f, 0.75f, 0.9f),
                Layer.Glow(Color(0xFFFFC06B), 0.8f, 0.3f, 0.8f)),
        ),
        BackgroundStyle.YULDUZ to BgSpec(
            night = pal(0xFF9FC2FF, 0xFF0B1028, true,
                Layer.Fill(Color(0xFF050818)), Layer.Dots(Color(0xFFFFFFFF), 0.8f, 23f, 29f),
                Layer.Dots(Color(0xFF9FC2FF), 0.6f, 17f, 21f, 11f, 14f)),
            day = pal(0xFF1D48B0, 0xFFD0DFFA, true,
                Layer.Fill(Color(0xFFDCE8FF)), Layer.Dots(Color(0xFFFFFFFF), 1.2f, 23f, 29f),
                Layer.Dots(Color(0xFF7AA2E8), 0.8f, 17f, 21f, 11f, 14f)),
        ),
        BackgroundStyle.DENGIZ to BgSpec(
            night = pal(0xFF6FE0FF, 0xFF063A52, true,
                Layer.VGrad(cs(0xFF0A5A7A, 0xFF021A2E)), Layer.Dots(Color(0x33FFFFFF), 1.5f, 30f, 37f)),
            day = pal(0xFF08607F, 0xFFA9DCEF, true,
                Layer.VGrad(cs(0xFFBFEAF7, 0xFF86CFE8)), Layer.Dots(Color(0x88FFFFFF), 1.5f, 30f, 37f)),
        ),
        BackgroundStyle.QUM to BgSpec(
            night = pal(0xFFFFC980, 0xFF3A2A14, true,
                Layer.Stripes(Color(0xFF3A2A14), Color(0xFF2F220F), 12f, 12f, 20f)),
            day = pal(0xFF7A4A0A, 0xFFE6C48F, true,
                Layer.Stripes(Color(0xFFEBCB96), Color(0xFFDDB57A), 12f, 12f, 20f)),
        ),
        BackgroundStyle.MATCHA to BgSpec(
            night = pal(0xFFA8E08A, 0xFF24402B, false,
                Layer.Bands(cs(0xFF1C3A24, 0xFF2A4A30), listOf(1f, 1f), 0f)),
            day = pal(0xFF2C6A34, 0xFFC7E3B0, false,
                Layer.Bands(cs(0xFF8FC08A, 0xFFDFF0C8), listOf(1f, 1f), 0f)),
        ),
        BackgroundStyle.POYGA to BgSpec(
            night = pal(0xFFFF5A4F, 0xFF16181C, true,
                Layer.Bands(cs(0xFF0B0B0B, 0xFFE10600, 0xFFFFFFFF, 0xFF0B0B0B), listOf(40f, 8f, 4f, 48f), -25f)),
            day = pal(0xFFC4000A, 0xFFECEFF3, true,
                Layer.Bands(cs(0xFFECEFF3, 0xFFE10600, 0xFF14161A, 0xFFECEFF3), listOf(40f, 8f, 4f, 48f), -25f)),
        ),
        BackgroundStyle.BAUHAUS to BgSpec(
            night = pal(0xFFFFD24A, 0xFF1B2A5A, true,
                Layer.Bands(cs(0xFF14306F, 0xFF8A1C14), listOf(1f, 1f), 0f), Layer.Disc(Color(0xFFC79A00), 0.3f, 0.3f, 70f)),
            day = pal(0xFF1B3FA0, 0xFFD8D4EE, true,
                Layer.Bands(cs(0xFFA9C0F0, 0xFFF2B0A8), listOf(1f, 1f), 0f), Layer.Disc(Color(0xFFF7D24A), 0.3f, 0.3f, 70f)),
        ),
        BackgroundStyle.ORIGAMI to BgSpec(
            night = pal(0xFF7FE6D0, 0xFF154A43, false,
                Layer.Bands(cs(0xFF1B5A50, 0xFF154A43, 0xFF237565, 0xFF0F3B36), listOf(1f, 1f, 1f, 1f), 45f)),
            day = pal(0xFF0F6A5C, 0xFFBFE8DF, false,
                Layer.Bands(cs(0xFFBFE8DF, 0xFFA8DDD2, 0xFFD3F2EA, 0xFF93CFC3), listOf(1f, 1f, 1f, 1f), 45f)),
        ),
        BackgroundStyle.QORAOQ to BgSpec(
            night = pal(0xFF9CC0FF, 0xFF161B24, false,
                Layer.Bands(cs(0xFF05070B, 0xFF2B3442), listOf(1f, 1f), 0f)),
            day = pal(0xFF1B4AA0, 0xFFE0E6EF, false,
                Layer.Bands(cs(0xFFCFD6E2, 0xFFF4F7FB), listOf(1f, 1f), 0f)),
        ),
        BackgroundStyle.VINIL to BgSpec(
            night = pal(0xFFFF8A5C, 0xFF181818, true,
                Layer.Rings(Color(0xFF111111), Color(0xFF1D1D1D), 4f, 0.5f, 0.5f)),
            day = pal(0xFFB8420F, 0xFFE4E6EB, true,
                Layer.Rings(Color(0xFFDCDFE5), Color(0xFFECEEF2), 4f, 0.5f, 0.5f)),
        ),
        BackgroundStyle.KARBON to BgSpec(
            night = pal(0xFF7AD7FF, 0xFF141414, true,
                Layer.Checker(Color(0xFF0B0B0B), Color(0xFF1C1C1C), 8f)),
            day = pal(0xFF0A5F85, 0xFFDDE0E5, true,
                Layer.Checker(Color(0xFFE4E6EA), Color(0xFFD3D6DC), 8f)),
        ),
        BackgroundStyle.OYNA to BgSpec(
            night = pal(0xFFFF6A7A, 0xFF14090C, false,
                Layer.Fill(Color(0xFF08080A)), Layer.Glow(Color(0xD9FF1F3A), 0.85f, 0.9f, 0.6f),
                Layer.Disc(Color(0xFFFF1F3A), 0.85f, 0.9f, 10f)),
            day = pal(0xFFC4122A, 0xFFF6F6F8, false,
                Layer.Fill(Color(0xFFF6F6F8)), Layer.Glow(Color(0xCCFF5A6E), 0.85f, 0.9f, 0.6f),
                Layer.Disc(Color(0xFFFF3A52), 0.85f, 0.9f, 10f)),
        ),
        BackgroundStyle.AYOZ to BgSpec(
            night = pal(0xFF8FD6FF, 0xFF132A3E, true,
                Layer.VGrad(cs(0xFF17324A, 0xFF0C1D2E)), Layer.Stripes(null, Color(0x22FFFFFF), 8f, 1f, 60f),
                Layer.Stripes(null, Color(0x22FFFFFF), 8f, 1f, -60f)),
            day = pal(0xFF0A5A8F, 0xFFA6CDE9, true,
                Layer.VGrad(cs(0xFFBFE0F5, 0xFF7FB4DC)), Layer.Stripes(null, Color(0x66FFFFFF), 8f, 1f, 60f),
                Layer.Stripes(null, Color(0x66FFFFFF), 8f, 1f, -60f)),
        ),
        BackgroundStyle.XAKI to BgSpec(
            night = pal(0xFFD6D48A, 0xFF2A2A15, true,
                Layer.Stripes(Color(0xFF2F2F18), Color(0xFF262612), 10f, 10f, -45f)),
            day = pal(0xFF5B5A14, 0xFFE2DFB6, true,
                Layer.Stripes(Color(0xFFE8E6C0), Color(0xFFDCD9AC), 10f, 10f, -45f)),
        ),
        BackgroundStyle.KOBALT to BgSpec(
            night = pal(0xFF9CC0FF, 0xFF0A2C7A, false,
                Layer.Fill(Color(0xFF0A2C7A)),
                Layer.Bands(cs(0x00FFFFFF, 0x44FFFFFF, 0x00FFFFFF), listOf(40f, 8f, 52f), 25f)),
            day = pal(0xFF0B3AA8, 0xFFCFE0FF, false,
                Layer.Fill(Color(0xFFCFE0FF)),
                Layer.Bands(cs(0x00FFFFFF, 0xCCFFFFFF, 0x00FFFFFF), listOf(40f, 8f, 52f), 25f)),
        ),
        BackgroundStyle.SATURN to BgSpec(
            night = pal(0xFFFFD08A, 0xFF0D0D26, false,
                Layer.Rings(Color(0xFF07071A), Color(0xFF14143A), 9f, 0.5f, 0.5f, 0.35f),
                Layer.Disc(Color(0xFFD9A35A), 0.5f, 0.5f, 40f)),
            day = pal(0xFF7A4A0A, 0xFFE7E4F5, false,
                Layer.Rings(Color(0xFFE7E4F5), Color(0xFFD9D4EE), 9f, 0.5f, 0.5f, 0.35f),
                Layer.Disc(Color(0xFFE0A050), 0.5f, 0.5f, 40f)),
        ),
        BackgroundStyle.GRAFIT to BgSpec(
            night = pal(0xFFFFC46B, 0xFF1F2227, false,
                Layer.VGrad(cs(0xFF2A2D34, 0xFF14161A)), Layer.Glow(Color(0x8CFFB347), 0.5f, 1.1f, 0.9f)),
            day = pal(0xFFA85A00, 0xFFE6E6EA, false,
                Layer.VGrad(cs(0xFFF3F3F5, 0xFFDEDEE3)), Layer.Glow(Color(0x80FFB347), 0.5f, 1.1f, 0.9f)),
        ),
        BackgroundStyle.KOL to BgSpec(
            night = pal(0xFF7FE0FF, 0xFF124A66, false,
                Layer.VGrad(cs(0xFF0B3D5E, 0xFF1F8AA8, 0xFF0B3D5E))),
            day = pal(0xFF07607F, 0xFF8CCDE0, false,
                Layer.VGrad(cs(0xFFBFE3F0, 0xFF6FC3DC, 0xFFBFE3F0))),
        ),
    )
}

/** Tanlangan uslub fonini chizadi (standart uslub uchun [glassBackground] ishlatiladi). */
fun Modifier.bgStyleBackground(style: BackgroundStyle, dark: Boolean): Modifier {
    val pal = BgSpecs.palette(style, dark) ?: return this.glassBackground(dark)
    return this.drawBehind { pal.layers.forEach { drawLayer(it) } }
}

private fun DrawScope.drawLayer(l: Layer) {
    val w = size.width
    val h = size.height
    when (l) {
        is Layer.Fill -> drawRect(l.color)
        is Layer.VGrad -> drawRect(Brush.verticalGradient(l.colors))
        is Layer.Block -> drawRect(l.color, Offset(0f, h * l.top), Size(w, h * (l.bottom - l.top)))
        is Layer.Bands -> {
            val diag = hypot(w, h)
            val total = l.weights.sum()
            rotate(l.angle, Offset(w / 2f, h / 2f)) {
                var x = w / 2f - diag / 2f
                l.colors.forEachIndexed { i, c ->
                    val bw = diag * l.weights[i] / total
                    drawRect(c, Offset(x, h / 2f - diag), Size(bw + 1f, diag * 2f))
                    x += bw
                }
            }
        }
        is Layer.Stripes -> {
            l.base?.let { drawRect(it) }
            val gap = l.gapDp.dp.toPx()
            val lw = l.widthDp.dp.toPx()
            val diag = hypot(w, h)
            rotate(l.angle, Offset(w / 2f, h / 2f)) {
                var x = w / 2f - diag / 2f
                while (x < w / 2f + diag / 2f) {
                    drawRect(l.line, Offset(x, h / 2f - diag), Size(lw, diag * 2f))
                    x += gap + lw
                }
            }
        }
        is Layer.Rings -> {
            val half = (l.periodDp.dp.toPx()) / 2f
            val center = Offset(w * l.cx, h * l.cy)
            val maxR = hypot(w, h) * 1.2f
            val n = minOf((maxR / half).toInt(), 700)
            scale(1f, l.squash, center) {
                for (i in n downTo 0) {
                    drawCircle(if (i % 2 == 0) l.a else l.b, radius = (i + 1) * half, center = center)
                }
            }
        }
        is Layer.Grid -> {
            val step = l.stepDp.dp.toPx()
            val t = 1.dp.toPx()
            var x = 0f
            while (x < w) { drawRect(l.color, Offset(x, 0f), Size(t, h)); x += step }
            var y = 0f
            while (y < h) { drawRect(l.color, Offset(0f, y), Size(w, t)); y += step }
        }
        is Layer.Dots -> {
            val dx = l.dxDp.dp.toPx()
            val dy = l.dyDp.dp.toPx()
            val r = l.rDp.dp.toPx()
            var y = l.oyDp.dp.toPx()
            while (y < h) {
                var x = l.oxDp.dp.toPx()
                while (x < w) { drawCircle(l.color, r, Offset(x, y)); x += dx }
                y += dy
            }
        }
        is Layer.Checker -> {
            val s = l.sizeDp.dp.toPx()
            drawRect(l.a)
            var row = 0
            var y = 0f
            while (y < h) {
                var col = 0
                var x = 0f
                while (x < w) {
                    if ((row + col) % 2 == 1) drawRect(l.b, Offset(x, y), Size(s, s))
                    x += s
                    col++
                }
                y += s
                row++
            }
        }
        is Layer.Glow -> drawRect(
            Brush.radialGradient(
                listOf(l.color, l.color.copy(alpha = 0f)),
                center = Offset(w * l.cx, h * l.cy),
                radius = w * l.radius,
            ),
        )
        is Layer.Disc -> drawCircle(l.color, l.rDp.dp.toPx(), Offset(w * l.cx, h * l.cy))
        is Layer.Beam -> {
            val clear = l.color.copy(alpha = 0f)
            val s = ((l.angle - l.spread) / 360f).coerceIn(0.001f, 0.98f)
            val m = (l.angle / 360f).coerceIn(s + 0.0005f, 0.99f)
            val e = ((l.angle + l.spread) / 360f).coerceIn(m + 0.0005f, 0.995f)
            drawRect(
                Brush.sweepGradient(
                    0f to clear, s to clear, m to l.color, e to clear, 1f to clear,
                    center = Offset(0f, 0f),
                ),
            )
        }
    }
}
