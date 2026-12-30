package com.aida.app.core.safety

import com.aida.app.core.UiNavigator

/**
 * SafeMode: режим ограничения функций ассистента после сбоев
 * и подвисаний. Переводится в него по сигналу CrashHandler
 * (падения) и ScreenGuard (подвисания отрисовки).
 */
object SafeMode {

    /** Сколько падений подряд до активации SafeMode. */
    const val CRASH_LIMIT = 3

    /** Окно наблюдения падений: миллисекунды (5 минут). */
    const val WINDOW_MS = 5 * 60 * 1000L

    /** Сколько подвисаний подряд до активации SafeMode. */
    const val FREEZE_LIMIT = 3

    private val fallTimes = mutableListOf<Long>()
    private var freezes = 0
    private var active = false

    /** SafeMode включён — команды ограничены. */
    fun isActive(): Boolean = active

    /** Активация ограниченного режима. */
    fun enter() {
        if (active) return
        active = true
        AuditLog.write("SAFEMODE: активирован — выполнение команд ограничено")
    }

    /** Сброс состояния (например, после перезапуска приложения). */
    fun reset() {
        fallTimes.clear()
        freezes = 0
        if (active) {
            AuditLog.write("SAFEMODE: сброшен")
            active = false
        }
    }

    /** Сигнал от CrashHandler: очередное падение. */
    fun notifyCrash() {
        val now = System.currentTimeMillis()
        // Убираем падения, которые старше окна наблюдения
        fallTimes.removeAll { now - it > WINDOW_MS }
        fallTimes.add(now)
        AuditLog.write("SAFEMODE: зафиксировано падение " + fallTimes.size + " из " + CRASH_LIMIT)
        if (fallTimes.size >= CRASH_LIMIT) enter()
    }

    /** Сигнал от ScreenGuard: серия подвисаний интерфейса. */
    fun notifyFreeze(count: Int) {
        if (count >= FREEZE_LIMIT) {
            freezes = count
            if (!active) {
                AuditLog.write("SAFEMODE: " + count + " подвисаний подряд — включаю SafeMode")
                UiNavigator.toast(msg = "A.I.D.A.: интерфейс нестабилен, включаю безопасный режим")
            }
            enter()
        }
    }
}
