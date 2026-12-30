package com.aida.app.core

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.widget.Toast

/**
 * Тосты и навигация. Единая точка вывода сообщений пользователю.
 */
object UiNavigator {

    private var appContext: Context? = null

    /** Вызывается один раз из MainActivity.onCreate. */
    fun init(ctx: Context) {
        appContext = ctx.applicationContext
    }

    /** Показать всплывающее сообщение. */
    fun toast(msg: String) {
        val ctx = appContext ?: return
        try {
            Handler(Looper.getMainLooper()).post {
                Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            // Тост не должен ронять приложение
        }
    }
}
