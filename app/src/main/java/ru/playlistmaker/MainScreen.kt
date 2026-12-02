package ru.playlistmaker

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MainScreen(onNavigate: (MainDestination) -> Unit) {
    Column(Modifier.fillMaxSize().background(Color(0xFF3773E8))) {
        Text(stringResource(R.string.app_name), color = Color.White, fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 20.dp, top = 24.dp, bottom = 36.dp))
        Column(Modifier.fillMaxSize().background(Color.White, RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)).padding(top = 8.dp)) {
            MainDestination.entries.forEach { destination ->
                Row(Modifier.fillMaxWidth().height(68.dp).clickable { onNavigate(destination) }.padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                    val symbol = when (destination) {
                        MainDestination.SEARCH -> "⌕"
                        MainDestination.PLAYLISTS -> "♫"
                        MainDestination.FAVORITES -> "♡"
                        MainDestination.SETTINGS -> "⚙"
                    }
                    Text(symbol, fontSize = 28.sp, color = Color(0xFF1A1B22), modifier = Modifier.width(40.dp))
                    Text(stringResource(destination.titleRes), modifier = Modifier.weight(1f), fontSize = 20.sp,
                        fontWeight = FontWeight.Medium, color = Color(0xFF1A1B22))
                    Text("›", fontSize = 30.sp, color = Color(0xFFA9ABB1))
                }
            }
        }
    }
}
