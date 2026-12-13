package uz.vohid.vport

import org.junit.Assert.assertTrue
import org.junit.Test
import uz.vohid.vport.data.BackgroundStyle
import uz.vohid.vport.ui.BgSpecs
import uz.vohid.vport.ui.theme.contrastRatio
import uz.vohid.vport.ui.theme.onAccentFor

class ContrastTest {
    @Test
    fun everyBackgroundStyle_meetsTextContrast() {
        val bad = mutableListOf<String>()
        for (style in BackgroundStyle.entries) {
            for (dark in listOf(true, false)) {
                val pal = BgSpecs.palette(style, dark) ?: continue
                if (contrastRatio(pal.accent, pal.surface) < 4.5f) bad += "$style dark=$dark accent"
                if (contrastRatio(onAccentFor(pal.accent), pal.accent) < 4.5f) bad += "$style dark=$dark onAccent"
            }
        }
        assertTrue(bad.toString(), bad.isEmpty())
    }
}
