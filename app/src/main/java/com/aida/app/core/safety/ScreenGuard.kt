package com.aida.app.core.safety

import android.os.Handler
import android.os.Looper
import android.view.Choreographer

/**
 * Экранный сторож: защита от подвисания интерфейса (черный экран).
 * Следит за кадрами Choreographer: если кадры перестают идти дольше
 * допустимой тишины — пишет событие в AuditLog и сигналит SafeMode.
 */
object ScreenGuard {

    /** Сколько миллисекунд без кадров считаем подвисанием. */
    private const val MAX_SILENCE_MS = 5000L
    private const val CHECK_INTERVAL_MS = 1000L

    /** Сколько подвисаний подряд нужно для перевода в SafeMode. */
    private const val FREEZE_LIMIT = 3

    private val mainHandler = Handler(Looper.getMainLooper())
    private var lastFrameTime = 0L
    private var running = false
    private var freezes = 0

    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!running) return
            lastFrameTime = System.currentTimeMillis()
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    private val checker = object : Runnable {
        override fun run() {
            if (!running) return
            val silence = System.currentTimeMillis() - lastFrameTime
            if (silence > MAX_SILENCE_MS) {
                freezes++
                AuditLog.write(
                    "SCREENGUARD: нет кадров " + silence + " мс — подозрение на черный экран " +
                        "(серия " + freezes + ")"
                )
                SafeMode.notifyFreeze(freezes)
                // Сбрасываем точку отсчёта, чтобы не спамить каждую секунду
                lastFrameTime = System.currentTimeMillis()
            }
            mainHandler.postDelayed(this, CHECK_INTERVAL_MS)
        }
    }

    fun start() {
        if (running) return
        running = true
        freezes = 0
        lastFrameTime = System.currentTimeMillis()
        Choreographer.getInstance().postFrameCallback(frameCallback)
        mainHandler.postDelayed(checker, CHECK_INTERVAL_MS)
        AuditLog.write("SCREENGUARD: запущен, порог " + MAX_SILENCE_MS + " мс")
    }

    fun stop() {
        running = false
        Choreographer.getInstance().removeFrameCallback(frameCallback)
        mainHandler.removeCallbacks(checker)
        AuditLog.write("SCREENGUARD: остановлен, подвисаний за сессию: " + freezes)
    }
}
