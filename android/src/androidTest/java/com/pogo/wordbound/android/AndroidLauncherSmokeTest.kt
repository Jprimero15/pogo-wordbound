package com.pogo.wordbound.android

import android.graphics.Bitmap
import android.os.SystemClock
import android.view.MotionEvent
import android.view.PixelCopy
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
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
    fun launcherRendersMenuAndBeginAdventureTouchOpensBattle() {
        ActivityScenario.launch(AndroidLauncher::class.java).use { scenario ->
            // Wait for the asynchronous LibGDX startup instead of assuming a fixed
            // device speed. Surface a startup error immediately when one is detected.
            var startupScreen = "Starting"
            val startupDeadline = SystemClock.uptimeMillis() + 20_000
            while (SystemClock.uptimeMillis() < startupDeadline) {
                scenario.onActivity { activity ->
                    assertFalse("Launcher unexpectedly finished", activity.isFinishing)
                    startupScreen = activity.game.activeScreenName
                }
                if (startupScreen != "Starting") break
                Thread.sleep(100)
            }
            assertEquals(
                "LibGDX failed to reach the main menu (last screen: $startupScreen)",
                "MainMenuScreen",
                startupScreen
            )

            val frameResult = AtomicInteger(Int.MIN_VALUE)
            val frameLatch = CountDownLatch(1)
            lateinit var bitmap: Bitmap
            lateinit var activitySize: Pair<Int, Int>

            scenario.onActivity { activity ->
                assertFalse("Launcher unexpectedly finished", activity.isFinishing)
                assertEquals(
                    "LibGDX did not reach the main menu; startup may be stuck or failed",
                    "MainMenuScreen",
                    activity.game.activeScreenName
                )
                val view = activity.window.decorView
                assertTrue("Launcher has no laid-out content", view.width > 0 && view.height > 0)
                activitySize = view.width to view.height
                bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
                PixelCopy.request(
                    activity.window,
                    bitmap,
                    { result ->
                        frameResult.set(result)
                        frameLatch.countDown()
                    },
                    android.os.Handler(android.os.Looper.getMainLooper())
                )
            }

            assertTrue("Timed out waiting for a rendered Android window", frameLatch.await(8, TimeUnit.SECONDS))
            assertEquals("Android window could not be copied", PixelCopy.SUCCESS, frameResult.get())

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
                "Main menu looks blank or failed to render (sampled colors: ${sampledColors.size})",
                sampledColors.size > 20
            )
            bitmap.recycle()

            // Tap the center of BEGIN ADVENTURE (world x=240, y=284) through Android input.
            val (width, height) = activitySize
            val viewportHeight = minOf(height.toFloat(), width * 854f / 480f)
            val viewportTop = (height - viewportHeight) / 2f
            val tapX = width / 2f
            val tapY = viewportTop + viewportHeight * (1f - 284f / 854f)
            val instrumentation = InstrumentationRegistry.getInstrumentation()
            val downTime = SystemClock.uptimeMillis()
            val down = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, tapX, tapY, 0)
            val up = MotionEvent.obtain(downTime, downTime + 80, MotionEvent.ACTION_UP, tapX, tapY, 0)
            try {
                assertTrue("Android rejected touch-down event", instrumentation.uiAutomation.injectInputEvent(down, true))
                assertTrue("Android rejected touch-up event", instrumentation.uiAutomation.injectInputEvent(up, true))
            } finally {
                down.recycle()
                up.recycle()
            }

            // The click should travel through Android -> LibGDX -> Scene2D -> game transition.
            val deadline = SystemClock.uptimeMillis() + 8_000
            var activeScreen = "unknown"
            while (SystemClock.uptimeMillis() < deadline) {
                scenario.onActivity { activity -> activeScreen = activity.game.activeScreenName }
                if (activeScreen == "BattleScreen") break
                Thread.sleep(100)
            }
            assertEquals(
                "Main menu rendered but its BEGIN ADVENTURE button did not open the battle screen",
                "BattleScreen",
                activeScreen
            )

            // Allow at least one complete battle frame. This catches failures thrown
            // during BattleScreen.render(), not just constructor/transition failures.
            Thread.sleep(500)
            val battleFrameResult = AtomicInteger(Int.MIN_VALUE)
            val battleFrameLatch = CountDownLatch(1)
            lateinit var battleBitmap: Bitmap
            scenario.onActivity { activity ->
                assertEquals(
                    "Battle screen crashed immediately after transition",
                    "BattleScreen",
                    activity.game.activeScreenName
                )
                val view = activity.window.decorView
                battleBitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
                PixelCopy.request(
                    activity.window,
                    battleBitmap,
                    { result ->
                        battleFrameResult.set(result)
                        battleFrameLatch.countDown()
                    },
                    android.os.Handler(android.os.Looper.getMainLooper())
                )
            }
            assertTrue(
                "Timed out waiting for the battle screen to render",
                battleFrameLatch.await(8, TimeUnit.SECONDS)
            )
            assertEquals(
                "Android could not copy the battle screen",
                PixelCopy.SUCCESS,
                battleFrameResult.get()
            )
            val battleColors = HashSet<Int>()
            val battleStepX = (battleBitmap.width / 48).coerceAtLeast(1)
            val battleStepY = (battleBitmap.height / 48).coerceAtLeast(1)
            var battleY = 0
            while (battleY < battleBitmap.height) {
                var battleX = 0
                while (battleX < battleBitmap.width) {
                    battleColors.add(battleBitmap.getPixel(battleX, battleY))
                    battleX += battleStepX
                }
                battleY += battleStepY
            }
            battleBitmap.recycle()
            assertTrue(
                "Battle screen appears blank or failed to render (sampled colors: ${battleColors.size})",
                battleColors.size > 20
            )
            scenario.onActivity { activity ->
                assertEquals(
                    "Battle screen left after its first rendered frame",
                    "BattleScreen",
                    activity.game.activeScreenName
                )
            }
        }
    }
}
