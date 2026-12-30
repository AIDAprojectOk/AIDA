package com.aida.app.core.safety

import com.aida.app.core.AidaCommand
import kotlin.reflect.KClass

/**
 * Привратник опасных команд: то, что может повлиять на движение
 * или настройки автомобиля, требует подтверждения водителя.
 * Список расширяется по мере появления мостов к штатным сервисам ГУ.
 */
object SafetyGuard {

    private val dangerous = mutableSetOf<KClass<out AidaCommand>>()

    /** Зарегистрировать тип команды как опасный. */
    fun registerDangerous(cls: KClass<out AidaCommand>) {
        dangerous.add(cls)
    }

    /** Опасна ли команда. */
    fun isDangerous(cmd: AidaCommand): Boolean = cmd::class in dangerous
}
