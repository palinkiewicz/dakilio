package pl.dakil.dakilio.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import pl.dakil.dakilio.core.designsystem.R

@Composable
fun AppIcon(modifier: Modifier = Modifier) {
    // The launcher shows the central 72 dp of each 108 dp adaptive icon layer.
    Image(
        painterResource(R.drawable.ic_launcher_foreground),
        contentDescription = null,
        modifier = modifier.clip(CircleShape).background(colorResource(R.color.ic_launcher_background)).scale(108f / 72f),
    )
}
