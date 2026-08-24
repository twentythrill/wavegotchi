package com.wavegotchi.app.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wavegotchi.app.R
import com.wavegotchi.app.data.WifiScanRecord
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun WavegotchiApp(
    uiState: WavegotchiUiState,
    onMainScreenDoubleTap: () -> Unit,
    onListScreenDoubleTap: () -> Unit,
) {
    KeepScreenAwake()

    val pixelFont = remember { FontFamily(Font(R.font.better_vcr_25_09)) }

    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            background = Color.Black,
            surface = Color.Black,
            onBackground = Color.White,
            onSurface = Color.White,
        ),
        typography = MaterialTheme.typography.copy(
            bodyLarge = TextStyle(fontFamily = pixelFont, fontSize = 14.sp, color = Color.White),
            bodyMedium = TextStyle(fontFamily = pixelFont, fontSize = 11.sp, color = Color.White),
            headlineLarge = TextStyle(fontFamily = pixelFont, fontSize = 40.sp, color = Color.White),
            headlineSmall = TextStyle(fontFamily = pixelFont, fontSize = 14.sp, color = Color.White),
            labelMedium = TextStyle(fontFamily = pixelFont, fontSize = 10.sp, color = Color.White),
        ),
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Black,
        ) {
            if (uiState.isListVisible) {
                WifiListScreen(
                    records = uiState.records,
                    onDoubleTap = onListScreenDoubleTap,
                )
            } else {
                MainScreen(
                    uiState = uiState,
                    onDoubleTap = onMainScreenDoubleTap,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MainScreen(
    uiState: WavegotchiUiState,
    onDoubleTap: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .combinedClickable(
                onClick = {},
                onDoubleClick = { onDoubleTap() },
            )
            .padding(horizontal = 20.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = uiState.currentFace.mood,
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = uiState.currentFace.kaomoji,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 40.sp,
                    lineHeight = 44.sp,
                    fontWeight = FontWeight.Normal,
                ),
                textAlign = TextAlign.Center,
                color = Color.White,
                softWrap = false,
                maxLines = 1,
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = uiState.statusLine,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = Color.White,
                modifier = Modifier.fillMaxWidth(),
                maxLines = 2,
                overflow = TextOverflow.Clip,
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Today: ${uiState.todayCount}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                    maxLines = 1,
                )
                Text(
                    text = "Total: ${uiState.totalCount}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                    maxLines = 1,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun WifiListScreen(
    records: List<WifiScanRecord>,
    onDoubleTap: () -> Unit,
) {
    val formatter = remember {
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .combinedClickable(
                onClick = {},
                onDoubleClick = { onDoubleTap() },
            )
            .padding(horizontal = 18.dp, vertical = 12.dp),
    ) {
        Text(
            text = "Saved SSIDs",
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(records, key = { it.id }) { record ->
                WifiRecordRow(
                    record = record,
                    formatter = formatter,
                )
            }
        }
    }
}

@Composable
private fun WifiRecordRow(
    record: WifiScanRecord,
    formatter: DateTimeFormatter,
) {
    val timestamp = remember(record.discoveredAtEpochMillis) {
        formatter.format(
            Instant.ofEpochMilli(record.discoveredAtEpochMillis)
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime(),
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black),
    ) {
        Text(
            text = record.ssid,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = timestamp,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.72f),
        )
    }
}
