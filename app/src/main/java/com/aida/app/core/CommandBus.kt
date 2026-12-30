package com.aida.app.core

import com.aida.app.core.safety.SafeMode
import com.aida.app.core.safety.SafetyGuard
import kotlin.reflect.KClass

/**
 * Реестр команд и исполнителей. Команды регистрируются в AppInit,
 * исполнение идёт через execute с проверками SafeMode и SafetyGuard.
 */
object CommandBus {

    private val handlers = mutableMapOf<KClass<out AidaCommand>, (AidaCommand) -> Unit>()

    /** Зарегистрировать исполнителя для типа команды. */
    fun register(cls: KClass<out AidaCommand>, handler: (AidaCommand) -> Unit) {
        handlers[cls] = handler
    }

    /** Исполнить команду с полной цепочкой проверок. */
    fun execute(cmd: AidaCommand) {
        // 1. SafeMode: в ограниченном режиме команды не выполняются
        if (SafeMode.isActive()) {
            UiNavigator.toast(msg = "A.I.D.A. в безопасном режиме: команда не выполнена")
            return
        }

        // 2. SafetyGuard: опасные команды требуют подтверждения водителя
        if (SafetyGuard.isDangerous(cmd)) {
            UiNavigator.toast(msg = "Опасная команда — требуется подтверждение водителя")
            return
        }

        // 3. Исполнитель
        val handler = handlers[cmd::class]
        if (handler == null) {
            UiNavigator.toast(msg = "A.I.D.A.: команда не зарегистрирована")
            return
        }
        handler(cmd)
    }
}
