package com.aida.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aida.app.core.AidaCommand
import com.aida.app.core.CommandBus
import com.aida.app.core.UiNavigator
import com.aida.app.core.safety.SafeMode
import com.aida.app.core.safety.ScreenGuard

/**
 * Вход в приложение. Экран на Compose: статус SafeMode
 * и кнопки-тесты команд (мосты к ГУ добавляются позже).
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        UiNavigator.init(this)
        AppInit.init(this)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AidaScreen()
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Останавливаем сторож отрисовки вместе с активностью
        ScreenGuard.stop()
    }
}

@Composable
fun AidaScreen() {
    var safeModeActive by remember { mutableStateOf(SafeMode.isActive()) }
    var lastEvent by remember { mutableStateOf("Готов к работе") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("A.I.D.A.", style = MaterialTheme.typography.headlineMedium)

        Text(
            text = if (safeModeActive) "SafeMode: активен — команды ограничены"
                   else "SafeMode: не активен",
            style = MaterialTheme.typography.bodyMedium
        )

        Text(
            text = "Последнее действие: " + lastEvent,
            style = MaterialTheme.typography.bodySmall
        )

        Button(onClick = {
            CommandBus.execute(AidaCommand.NextTrack)
            safeModeActive = SafeMode.isActive()
            lastEvent = "Следующий трек"
        }) { Text("Следующий трек") }

        Button(onClick = {
            CommandBus.execute(AidaCommand.PlayPause)
            safeModeActive = SafeMode.isActive()
            lastEvent = "Пауза / Играть"
        }) { Text("Пауза / Играть") }

        Button(onClick = {
            CommandBus.execute(AidaCommand.ClimateSet(temp = 21))
            safeModeActive = SafeMode.isActive()
            lastEvent = "Климат: 21 градус"
        }) { Text("Климат: 21 градус") }

        Button(onClick = {
            CommandBus.execute(AidaCommand.SeatHeat(level = 2))
            safeModeActive = SafeMode.isActive()
            lastEvent = "Подогрев: уровень 2"
        }) { Text("Подогрев: уровень 2") }
    }
}
