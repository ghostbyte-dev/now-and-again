package dev.ghostbyte.nowandagain.ui.theme

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SettingsButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    TopBarButton(onClick = onClick, modifier = modifier) {
        Icon(
            painter = rememberSettingsIcon(),
            contentDescription = "Open settings",
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
fun AddTaskButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    TopBarButton(onClick = onClick, modifier = modifier) {
        Icon(
            painter = rememberPlusIcon(),
            contentDescription = "Add task",
            modifier = Modifier.size(22.dp),
        )
    }
}
