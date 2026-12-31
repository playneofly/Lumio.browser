package com.lumio.browser.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lumio.browser.ui.components.VortexGridBackground
import com.lumio.browser.ui.components.VortexLogoMark
import com.lumio.browser.ui.components.VortexParticleDrift
import com.lumio.browser.ui.i18n.LocalVortexStrings
import com.lumio.browser.ui.theme.LocalVortexEffects
import com.lumio.browser.ui.theme.LocalVortexPalette
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    val palette = LocalVortexPalette.current
    val strings = LocalVortexStrings.current
    val effects = LocalVortexEffects.current
    val alphaAnim = remember { Animatable(if (effects.effectsEnabled) 0f else 1f) }
    val scaleAnim = remember { Animatable(if (effects.effectsEnabled) 0.72f else 1f) }

    LaunchedEffect(Unit) {
        if (!effects.effectsEnabled) {
            delay(250)
            onFinished()
            return@LaunchedEffect
        }
        alphaAnim.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
        scaleAnim.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
        delay(950)
        onFinished()
    }

    VortexGridBackground {
        VortexParticleDrift()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = alphaAnim.value
                    scaleX = scaleAnim.value
                    scaleY = scaleAnim.value
                },
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            VortexLogoMark(
                modifier = Modifier.size(164.dp),
                spinning = true
            )
            Spacer(modifier = Modifier.height(22.dp))
            Text(
                text = strings.appName.uppercase(),
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = strings.splashSubtitle,
                style = MaterialTheme.typography.labelLarge,
                color = palette.accent
            )
        }
    }
}
