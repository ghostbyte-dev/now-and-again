package dev.ghostbyte.nowandagain.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.ghostbyte.nowandagain.generated.resources.Res
import dev.ghostbyte.nowandagain.generated.resources.cd_open_website
import dev.ghostbyte.nowandagain.generated.resources.footer_credit
import dev.ghostbyte.nowandagain.ui.theme.PinkBackground
import dev.ghostbyte.nowandagain.ui.theme.rememberCowIcon
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppFooter(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom,
    ) {
        Image(
            painter = rememberCowIcon(),
            contentDescription = null,
            alignment = Alignment.BottomCenter,
            modifier = Modifier.height(72.dp),
        )
        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
        )
        Spacer(Modifier.height(12.dp))

        val uriHandler = LocalUriHandler.current

        Text(
            stringResource(Res.string.footer_credit),
            style = MaterialTheme.typography.labelSmall,
            letterSpacing = 0.6.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier
                .clip(MaterialTheme.shapes.small)
                .clickable(onClickLabel = stringResource(Res.string.cd_open_website)) {
                    try {
                        uriHandler.openUri("https://ghostbyte.dev")
                    } catch (_: Exception) {
                    }
                }
                .padding(horizontal = 12.dp, vertical = 8.dp),
        )
    }
}
