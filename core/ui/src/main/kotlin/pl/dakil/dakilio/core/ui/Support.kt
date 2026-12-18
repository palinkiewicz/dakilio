package pl.dakil.dakilio.core.ui

import android.content.res.Configuration
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import pl.dakil.dakilio.core.designsystem.component.AppIcon
import pl.dakil.dakilio.core.designsystem.component.entrance
import pl.dakil.dakilio.core.designsystem.component.segmentedItemColors
import pl.dakil.dakilio.core.designsystem.icon.DakilioIcon
import pl.dakil.dakilio.core.designsystem.icon.DakilioSymbols
import pl.dakil.dakilio.core.designsystem.theme.DakilioTheme

private const val GITHUB = "https://github.com/palinkiewicz/dakilio"
private const val KOFI = "https://ko-fi.com/palinkiewicz"

@Composable
private fun linkOpener(): (String) -> Unit {
    val handler = LocalUriHandler.current
    val context = LocalContext.current
    return { url ->
        try {
            handler.openUri(url)
        } catch (_: IllegalArgumentException) {
            Toast.makeText(context, R.string.ui_link_failed, Toast.LENGTH_SHORT).show()
        }
    }
}

@Composable
fun AboutDakilio(version: String, modifier: Modifier = Modifier) {
    val open = linkOpener()
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            listOf(GITHUB, KOFI).forEachIndexed { index, url ->
                val star = url == GITHUB
                SegmentedListItem(
                    onClick = { open(url) },
                    shapes = ListItemDefaults.segmentedShapes(index, 2),
                    colors = segmentedItemColors(),
                    leadingContent = {
                        DakilioIcon(
                            if (star) DakilioSymbols.Star else DakilioSymbols.Favorite,
                            contentDescription = null,
                            filled = true,
                            tint = if (star) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                        )
                    },
                    trailingContent = { DakilioIcon(DakilioSymbols.OpenInNew, null) },
                ) { Text(stringResource(if (star) R.string.ui_star_github else R.string.ui_donate_kofi)) }
            }
        }
        FlowRow(
            modifier = Modifier.padding(top = 8.dp),
            horizontalArrangement = Arrangement.Center,
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = { open("https://github.com/palinkiewicz") }) { Text("palinkiewicz") }
            Text(stringResource(R.string.ui_author_separator), color = MaterialTheme.colorScheme.onSurfaceVariant)
            TextButton(onClick = { open("https://github.com/creeper82") }) { Text("creeper82") }
        }
        Text(
            stringResource(R.string.ui_version_license, version),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun SupportDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        SupportCard(onDismiss)
    }
}

@Composable
private fun SupportCard(onDismiss: () -> Unit) {
    val open = linkOpener()
    Surface(
        modifier = Modifier.widthIn(max = 400.dp).fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val icon = Modifier.size(72.dp)
            AppIcon(if (LocalInspectionMode.current) icon else icon.entrance())
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.ui_like_it), style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
            Text(
                stringResource(R.string.ui_thanks),
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            val button = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            Button(onClick = { onDismiss(); open(GITHUB) }, modifier = button) {
                DakilioIcon(DakilioSymbols.Star, null, Modifier.size(20.dp), filled = true)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.ui_star))
            }
            Spacer(Modifier.height(8.dp))
            FilledTonalButton(onClick = { onDismiss(); open(KOFI) }, modifier = button) {
                DakilioIcon(DakilioSymbols.Favorite, null, Modifier.size(20.dp), filled = true)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.ui_donate))
            }
            Spacer(Modifier.height(4.dp))
            TextButton(onClick = onDismiss, modifier = button) { Text(stringResource(R.string.ui_skip)) }
        }
    }
}

@Preview(widthDp = 320)
@Preview(widthDp = 320, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(widthDp = 320, locale = "pl", fontScale = 1.4f)
@Composable
private fun SupportPreview() {
    DakilioTheme(dynamicColor = false) { SupportCard {} }
}
