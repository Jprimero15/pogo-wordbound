package com.pogo.wordbound.android

import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.view.PixelCopy
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.core.app.ActivityScenario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

@RunWith(AndroidJUnit4::class)
class AndroidLauncherSmokeTest {

    @Test
    fun launcherOpensAndRendersARealGameFrame() {
        ActivityScenario.launch(AndroidLauncher::class.java).use { scenario ->
            // Allow LibGDX to finish create(), load its offline dictionary, and draw several frames.
            Thread.sleep(2_500)

            val frame = AtomicInteger(Int.MIN_VALUE)
            val latch = CountDownLatch(1)
            lateinit var bitmap: Bitmap

            scenario.onActivity { activity ->
                assertFalse("Launcher unexpectedly finished", activity.isFinishing)
                val view = activity.window.decorView
                assertTrue("Launcher has no laid-out content", view.width > 0 && view.height > 0)
                bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
                PixelCopy.request(
                    activity.window,
                    bitmap,
                    { result ->
                        frame.set(result)
                        latch.countDown()
                    },
                    Handler(Looper.getMainLooper())
                )
            }

            assertTrue("Timed out waiting for a rendered Android window", latch.await(8, TimeUnit.SECONDS))
            assertEquals("Android window could not be copied (possible rendering/surface failure)",
                PixelCopy.SUCCESS, frame.get())

            // A blank/white/black window has almost no sampled color variety. The game menu
            // uses a drawn background, hero, typography, and buttons, so it should exceed this.
            val sampledColors = HashSet<Int>()
            val stepX = (bitmap.width / 48).coerceAtLeast(1)
            val stepY = (bitmap.height / 48).coerceAtLeast(1)
            var y = 0
            while (y < bitmap.height) {
                var x = 0
                while (x < bitmap.width) {
                    sampledColors.add(bitmap.getPixel(x, y))
                    x += stepX
                }
                y += stepY
            }
            assertTrue(
                "Game window appears blank or did not render its menu (sampled colors: ${sampledColors.size})",
                sampledColors.size > 20
            )
            bitmap.recycle()
        }
    }
}
