package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.SubscriptionPlan
import com.example.ui.components.GlassCard
import com.example.ui.components.PurplePrimaryButton
import com.example.ui.components.ViralIABrandBadge
import com.example.ui.theme.BorderGlow
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PurpleContainer
import com.example.ui.theme.PurpleLight
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.PurpleSoft
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun LandingScreen(
    onStartFree: () -> Unit,
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF150E29),
                        ObsidianBg,
                        ObsidianBg
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 1040.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(32.dp)
            ) {
                // Top Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ViralIABrandBadge()
                    TextButton(
                        onClick = onLoginClick,
                        modifier = Modifier.testTag("landing_login_button")
                    ) {
                        Text(
                            text = "Iniciar sesión",
                            color = PurpleLight,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Hero Section (Responsive 2-pane on wide, stacked on mobile)
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val isWide = maxWidth >= 760.dp
                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(28.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HeroCopyBlock(
                                onStartFree = onStartFree,
                                onLoginClick = onLoginClick,
                                modifier = Modifier.weight(1.1f)
                            )
                            HeroVisualShowcase(modifier = Modifier.weight(0.9f))
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            HeroCopyBlock(
                                onStartFree = onStartFree,
                                onLoginClick = onLoginClick,
                                centered = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            HeroVisualShowcase(modifier = Modifier.fillMaxWidth())
                        }
                    }
                }

                // Cómo funciona en 3 pasos
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Cómo funciona en 3 pasos",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val isWide = maxWidth >= 700.dp
                        if (isWide) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                StepCard(
                                    stepNumber = "01",
                                    icon = Icons.Rounded.Storefront,
                                    title = "Describe tu negocio",
                                    description = "Ingresa qué vendes, a quién le hablas y tu ciudad en RD o LATAM.",
                                    modifier = Modifier.weight(1f)
                                )
                                StepCard(
                                    stepNumber = "02",
                                    icon = Icons.Rounded.Tune,
                                    title = "Elige formato y tono",
                                    description = "Post, Reel, Anuncio o Calendario con tono Dominicano, Divertido o Pro.",
                                    modifier = Modifier.weight(1f)
                                )
                                StepCard(
                                    stepNumber = "03",
                                    icon = Icons.Rounded.ContentCopy,
                                    title = "Copia y vende",
                                    description = "Recibe tu contenido en segundos, cópialo en un toque y publícalo hoy.",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                StepCard(
                                    stepNumber = "01",
                                    icon = Icons.Rounded.Storefront,
                                    title = "Describe tu negocio",
                                    description = "Ingresa qué vendes, a quién le hablas y tu ciudad en RD o LATAM."
                                )
                                StepCard(
                                    stepNumber = "02",
                                    icon = Icons.Rounded.Tune,
                                    title = "Elige formato y tono",
                                    description = "Post, Reel, Anuncio o Calendario con tono Dominicano, Divertido o Pro."
                                )
                                StepCard(
                                    stepNumber = "03",
                                    icon = Icons.Rounded.ContentCopy,
                                    title = "Copia y vende",
                                    description = "Recibe tu contenido en segundos, cópialo en un toque y publícalo hoy."
                                )
                            }
                        }
                    }
                }

                // 3 Planes Section
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Planes simples para emprendedores",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val isWide = maxWidth >= 700.dp
                        if (isWide) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                SubscriptionPlan.entries.forEach { plan ->
                                    LandingPlanCard(
                                        plan = plan,
                                        isFeatured = plan == SubscriptionPlan.ENTREPRENEUR,
                                        onSelect = onStartFree,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                SubscriptionPlan.entries.forEach { plan ->
                                    LandingPlanCard(
                                        plan = plan,
                                        isFeatured = plan == SubscriptionPlan.ENTREPRENEUR,
                                        onSelect = onStartFree,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun HeroCopyBlock(
    onStartFree: () -> Unit,
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier,
    centered: Boolean = false
) {
    val alignment = if (centered) Alignment.CenterHorizontally else Alignment.Start
    val textAlign = if (centered) TextAlign.Center else TextAlign.Start

    Column(
        modifier = modifier,
        horizontalAlignment = alignment,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = PurpleContainer,
            border = BorderStroke(1.dp, BorderGlow)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = PurpleLight,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Hecho para RD y Latinoamérica",
                    style = MaterialTheme.typography.labelMedium,
                    color = PurpleSoft,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Text(
            text = "Crea. Publica. Crece.",
            style = MaterialTheme.typography.displayLarge,
            color = TextPrimary,
            textAlign = textAlign
        )

        Text(
            text = "Crea contenido que vende en 30 segundos con IA",
            style = MaterialTheme.typography.titleLarge,
            color = TextSecondary,
            fontWeight = FontWeight.Normal,
            textAlign = textAlign
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PurplePrimaryButton(
                text = "Empezar Gratis",
                onClick = onStartFree,
                testTag = "landing_start_free_button"
            )
            OutlinedButton(
                onClick = onLoginClick,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.height(52.dp)
            ) {
                Text(
                    text = "Entrar",
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun HeroVisualShowcase(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = SurfaceCard,
        border = BorderStroke(1.5.dp, BorderGlow)
    ) {
        Box {
            Image(
                painter = painterResource(id = R.drawable.viralia_hero_banner_1796617141877),
                contentDescription = "Ilustración de contenido viral con IA",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(24.dp))
            )
        }
    }
}

@Composable
private fun StepCard(
    stepNumber: String,
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PurpleContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = PurpleLight,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = stepNumber,
                style = MaterialTheme.typography.titleLarge,
                color = PurplePrimary.copy(alpha = 0.7f),
                fontWeight = FontWeight.ExtraBold
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
    }
}

@Composable
private fun LandingPlanCard(
    plan: SubscriptionPlan,
    isFeatured: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        highlighted = isFeatured
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = plan.displayName,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            if (isFeatured) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = PurplePrimary
                ) {
                    Text(
                        text = "Popular",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = plan.priceLabel,
                style = MaterialTheme.typography.displayMedium,
                color = PurpleLight,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "/ mes",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }
        Text(
            text = plan.limitLabel,
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
        )

        plan.features.forEach { feature ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = EmeraldSuccess,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = feature,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        if (isFeatured) {
            PurplePrimaryButton(
                text = "Elegir ${plan.displayName}",
                onClick = onSelect,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            OutlinedButton(
                onClick = onSelect,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text(
                    text = "Empezar con ${plan.displayName}",
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
