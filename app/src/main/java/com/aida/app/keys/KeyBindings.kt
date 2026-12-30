package com.aida.app.keys

import com.aida.app.core.AidaCommand
import com.aida.app.core.CommandBus

/**
 * Привязки кнопок руля к командам ассистента.
 * Коды кнопок пока условные — будут уточнены после замеров на реальном
 * ГУ через мост GInputBridge (следующий этап проекта).
 */
object KeyBindings {

    const val KEY_NEXT = 101
    const val KEY_PLAY_PAUSE = 102

    /** Обработка нажатия кнопки руля: код -> команда -> CommandBus. */
    fun onKey(keyCode: Int) {
        val cmd: AidaCommand? = when (keyCode) {
            KEY_NEXT -> AidaCommand.NextTrack
            KEY_PLAY_PAUSE -> AidaCommand.PlayPause
            else -> null
        }
        if (cmd != null) CommandBus.execute(cmd)
    }
}
