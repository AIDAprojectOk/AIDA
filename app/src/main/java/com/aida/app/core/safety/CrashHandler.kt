package com.aida.app.core.safety

import android.content.Context

/**
 * Сторож краха: успевает записать в журнал причину падения
 * ДО самого краха, затем передаёт сигнал в SafeMode.
 */
object CrashHandler {

    fun install(ctx: Context) {
        // Журнал инициализируется первым — до любых записей
        AuditLog.init(ctx)

        val default = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                AuditLog.write(
                    "CRASH: поток " + thread.name + " упал: " +
                        throwable.javaClass.simpleName + " — " + throwable.message
                )
                SafeMode.notifyCrash()
            } catch (e: Exception) {
                // Обработчик краха не должен падать повторно
            }
            // Отдаём крах системе, как и было бы без нас
            default?.uncaughtException(thread, throwable)
        }
        AuditLog.write("CRASHHANDLER: установлен")
    }
}
