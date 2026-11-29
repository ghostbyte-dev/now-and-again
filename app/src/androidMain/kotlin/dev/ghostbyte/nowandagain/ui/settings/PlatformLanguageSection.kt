package dev.ghostbyte.nowandagain.ui.settings

import android.os.Build
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.ghostbyte.nowandagain.data.AppLanguage

@Composable
actual fun PlatformLanguageSection() {
    if (Build.VERSION.SDK_INT >= 33) {
        SectionLabel("Language")
        val context = LocalContext.current
        var language by remember { mutableStateOf(AppLanguage.current(context)) }
        val options = listOf(
            null to "System",
            "en" to "English",
            "de" to "Deutsch",
        )

        SingleChoiceSegmentedButtonRow(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            options.forEachIndexed { index, (tag, label) ->
                SegmentedButton(
                    selected = language == tag,
                    onClick = {
                        language = tag
                        AppLanguage.set(context, tag)
                    },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = options.size,
                        baseShape = MaterialTheme.shapes.small,
                    ),
                    icon = {},
                ) { Text(label) }
            }
        }
    }
}
