package skyraid.android

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.MotionEvent
import android.widget.Button
import android.widget.FrameLayout
import skyraid.awt.event.KeyEvent

class MainActivity : Activity() {
    private lateinit var game: GameView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AndroidBridge.filesDir = filesDir
        AndroidBridge.setOnExit { finish() }

        game = GameView(this)
        val root = FrameLayout(this)
        root.addView(game, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))

        // D-pad (hold to move)
        key(root, "▲", KeyEvent.VK_UP, Gravity.BOTTOM or Gravity.START, 72, 128)
        key(root, "◀", KeyEvent.VK_LEFT, Gravity.BOTTOM or Gravity.START, 4, 64)
        key(root, "▶", KeyEvent.VK_RIGHT, Gravity.BOTTOM or Gravity.START, 140, 64)
        key(root, "▼", KeyEvent.VK_DOWN, Gravity.BOTTOM or Gravity.START, 72, 4)
        key(root, "FIRE", KeyEvent.VK_SPACE, Gravity.BOTTOM or Gravity.END, 12, 28, 92)
        key(root, "BOMB", KeyEvent.VK_B, Gravity.BOTTOM or Gravity.END, 16, 130, 72)
        key(root, "PAUSE", KeyEvent.VK_P, Gravity.TOP or Gravity.END, 8, 8, 72)
        key(root, "MENU", KeyEvent.VK_ESCAPE, Gravity.TOP or Gravity.START, 8, 8, 72)
        key(root, "MUTE", KeyEvent.VK_M, Gravity.TOP or Gravity.CENTER_HORIZONTAL, 0, 8, 72)
        key(root, "QUIT", KeyEvent.VK_Q, Gravity.TOP or Gravity.END, 88, 8, 72)

        setContentView(root)
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun key(root: FrameLayout, label: String, code: Int, gravity: Int,
                    x: Int, y: Int, size: Int = 64) {
        val b = Button(this)
        b.text = label
        b.setTextColor(Color.WHITE)
        b.setBackgroundColor(0x663A4A80)
        b.alpha = 0.85f
        b.setOnTouchListener { _, e ->
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> game.input.keyDown(code)
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> game.input.keyUp(code)
            }
            true
        }
        val lp = FrameLayout.LayoutParams(dp(size), dp(size), gravity)
        if (gravity and Gravity.END == Gravity.END) lp.marginEnd = dp(x) else lp.marginStart = dp(x)
        if (gravity and Gravity.TOP == Gravity.TOP) lp.topMargin = dp(y) else lp.bottomMargin = dp(y)
        root.addView(b, lp)
    }

    override fun onPause() {
        super.onPause()
        if (::game.isInitialized) game.stop()
    }
}
