package com.aida.app

import android.content.Context
import com.aida.app.core.AidaCommand
import com.aida.app.core.CommandBus
import com.aida.app.core.UiNavigator
import com.aida.app.core.safety.AuditLog
import com.aida.app.core.safety.CrashHandler
import com.aida.app.core.safety.SafeMode
import com.aida.app.core.safety.ScreenGuard

/**
 * Инициализация ассистента при старте приложения.
 * Порядок обязателен: сначала CrashHandler, потом ScreenGuard,
 * потом регистрация команд.
 */
object AppInit {

    fun init(ctx: Context) {
        // 1. Сторож краха: должен встать первым (внутри — инициализация журнала)
        CrashHandler.install(ctx)
        AuditLog.write("APPINIT: инициализация начата")

        // 2. ScreenGuard: сторож отрисовки — первый рубеж защиты от черного экрана
        ScreenGuard.start()

        // 3. Регистрация команд. Лямбды получают базовый тип AidaCommand,
        //    поэтому перед доступом к полям — явное приведение.
        val bus = CommandBus

        bus.register(cls = AidaCommand.NextTrack::class) {
            UiNavigator.toast(msg = "A.I.D.A.: следующий трек")
        }

        bus.register(cls = AidaCommand.PlayPause::class) {
            UiNavigator.toast(msg = "A.I.D.A.: пауза / воспроизведение")
        }

        bus.register(cls = AidaCommand.ClimateSet::class) {
            UiNavigator.toast(msg = "Климат: " + (it as AidaCommand.ClimateSet).temp)
        }

        bus.register(cls = AidaCommand.SeatHeat::class) {
            UiNavigator.toast(msg = "Подогрев: уровень " + (it as AidaCommand.SeatHeat).level)
        }

        AuditLog.write("APPINIT: команды зарегистрированы, SafeMode активен: " + SafeMode.isActive())
    }
}
