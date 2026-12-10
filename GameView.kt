package skyraid.android

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.util.AttributeSet
import android.view.SurfaceHolder
import android.view.SurfaceView
import skyraid.awt.Graphics2D
import skyraid.core.Config
import skyraid.core.Input
import skyraid.states.GameStateManager

/**
 * Android replacement for the Swing GamePanel.
 * Same fixed 60 Hz update; drawing goes through the Graphics2D adapter.
 */
class GameView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : SurfaceView(context, attrs), Runnable {

    val input = Input()
    private val states = GameStateManager(input)
    @Volatile private var running = false
    private var thread: Thread? = null

    private val callback = object : SurfaceHolder.Callback {
        override fun surfaceCreated(holder: SurfaceHolder) = start()
        override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {}
        override fun surfaceDestroyed(holder: SurfaceHolder) = stop()
    }

    init {
        holder.addCallback(callback)
    }

    fun start() {
        if (running) return
        running = true
        thread = Thread(this, "GameLoop").also { it.start() }
    }

    fun stop() {
        running = false
        try { thread?.join(500) } catch (_: InterruptedException) { }
        thread = null
    }

    override fun run() {
        val step = 1.0 / Config.UPDATES_PER_SECOND
        var last = System.nanoTime()
        var acc = 0.0
        while (running) {
            val now = System.nanoTime()
            acc += (now - last) / 1_000_000_000.0
            last = now
            if (acc > 0.25) acc = 0.25
            var updated = false
            while (acc >= step) {
                synchronized(states) { states.update(step) }
                input.endFrame()
                acc -= step
                updated = true
            }
            if (updated) drawFrame()
            try { Thread.sleep(1) } catch (_: InterruptedException) { running = false }
        }
    }

    private fun drawFrame() {
        val canvas: Canvas = holder.lockCanvas() ?: return
        try {
            canvas.drawColor(Color.BLACK)
            val scale = minOf(canvas.width / Config.WIDTH.toFloat(), canvas.height / Config.HEIGHT.toFloat())
            val ox = (canvas.width - Config.WIDTH * scale) / 2f
            val oy = (canvas.height - Config.HEIGHT * scale) / 2f
            canvas.save()
            canvas.translate(ox, oy)
            canvas.scale(scale, scale)
            canvas.clipRect(0f, 0f, Config.WIDTH.toFloat(), Config.HEIGHT.toFloat())
            synchronized(states) { states.render(Graphics2D(canvas)) }
            canvas.restore()
        } finally {
            holder.unlockCanvasAndPost(canvas)
        }
    }
}
