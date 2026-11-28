package de.jendit.smartmirror.ui.composables

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import de.jendit.smartmirror.data.time.TimeProvider
import de.jendit.smartmirror.ui.theme.SmartMirrorTheme
import de.jendit.smartmirror.viewmodel.DateTimeViewModel
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun DateAndTime(modifier: Modifier = Modifier, viewModel: DateTimeViewModel) {
    val currentTime by viewModel.currentTime.collectAsState()
    val currentDay by viewModel.currentDay.collectAsState()
    val currentDate by viewModel.currentDate.collectAsState()

    val displayStyle = LocalWidgetDisplayStyle.current
    val scale = displayStyle.scaleFactor
    val horizAlign = displayStyle.horizontalAlignment(defaultAlignment = Alignment.End)
    val textAlign = displayStyle.textAlign(defaultTextAlign = TextAlign.End)

    Box {
        Column(
            modifier = modifier,
            horizontalAlignment = horizAlign
        ) {
            Text(
                text = currentTime,
                textAlign = textAlign,
                style = TextStyle(
                    fontSize = (48f * scale).sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            )
            Text(
                text = currentDay,
                textAlign = textAlign,
                style = TextStyle(
                    fontSize = (20f * scale).sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            )
            Text(
                text = currentDate,
                textAlign = textAlign,
                style = TextStyle(
                    fontSize = (20f * scale).sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    }
}

@Preview(uiMode = UI_MODE_NIGHT_YES, showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun DateAndTimePreview() {
    val mockTimeProvider = object : TimeProvider {
        override fun getCurrentDateTime(): LocalDateTime {
            return LocalDateTime.now()
        }

        override fun getCurrentDateTimeFormatted(pattern: String): String {
            val now = getCurrentDateTime()
            val formatter = DateTimeFormatter.ofPattern(pattern, Locale.getDefault())
            return now.format(formatter)
        }
    }
    val dateAndTimeViewModel = DateTimeViewModel(mockTimeProvider)

    SmartMirrorTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            DateAndTime(modifier = Modifier, dateAndTimeViewModel)
        }
    }
}
