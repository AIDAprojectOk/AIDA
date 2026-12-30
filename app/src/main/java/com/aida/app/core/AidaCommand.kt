package com.aida.app.core

/**
 * Все команды ассистента. У каждой команды — свои поля.
 * ВАЖНО: в исполнителях CommandBus лямбда получает базовый тип
 * AidaCommand, поэтому перед доступом к полям — явное приведение,
 * например: val c = cmd as AidaCommand.ClimateSet
 */
sealed class AidaCommand {

    /** Мультимедиа: следующий трек. */
    object NextTrack : AidaCommand()

    /** Мультимедиа: пауза / воспроизведение. */
    object PlayPause : AidaCommand()

    /** Климат-контроль: целевая температура в градусах. */
    data class ClimateSet(val temp: Int) : AidaCommand()

    /** Подогрев сидений: уровень от 0 (выкл) до 3. */
    data class SeatHeat(val level: Int) : AidaCommand()
}
