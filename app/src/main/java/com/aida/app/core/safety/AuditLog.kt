package com.aida.app.core.safety

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Журнал событий ассистента. Все сторожа пишут сюда.
 * Файл: aida_audit.log во внутреннем хранилище приложения.
 */
object AuditLog {

    private const val FILE_NAME = "aida_audit.log"
    private var file: File? = null
    private val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

    /** Инициализация. Вызывается из CrashHandler.install первым делом. */
    fun init(ctx: Context) {
        try {
            file = File(ctx.filesDir, FILE_NAME)
        } catch (e: Exception) {
            file = null
        }
    }

    /** Записать событие. Журнал никогда не роняет приложение. */
    fun write(line: String) {
        try {
            val f = file ?: return
            f.appendText("[" + fmt.format(Date()) + "] " + line + "\n")
        } catch (e: Exception) {
            // Писать не удалось — молча пропускаем, без падений
        }
    }
}
