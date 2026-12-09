package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ContentType
import com.example.model.SubscriptionPlan
import com.example.ui.components.CreationListCard
import com.example.ui.components.GlassCard
import com.example.ui.components.PurplePrimaryButton
import com.example.ui.components.ViralIABrandBadge
import com.example.ui.theme.BorderGlow
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.PurpleContainer
import com.example.ui.theme.PurpleLight
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.PurpleSoft
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.ViralIAUiState

@Composable
fun DashboardScreen(
    uiState: ViralIAUiState,
    onSelectTool: (ContentType) -> Unit,
    onViewAllCreations: () -> Unit,
    onDeleteCreation: (com.example.model.CreationItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val recentCreations = uiState.creations.take(4)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Column(
                modifier = Modifier.widthIn(max = 1040.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ViralIABrandBadge(plan = uiState.currentPlan)
                    QuotaPill(
                        plan = uiState.currentPlan,
                        used = uiState.creationsUsed
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Hola, ¿Qué creamos hoy?",
                        style = MaterialTheme.typography.displayMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    val subtitle = if (uiState.businessProfile.businessName.isNotBlank()) {
                        "Listo para impulsar a ${uiState.businessProfile.businessName} en redes."
                    } else {
                        "Elige una herramienta y genera contenido persuasivo en segundos."
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary
                    )
                }
            }
        }

        // 4 Grandes Tarjetas
        item {
            BoxWithConstraints(
                modifier = Modifier.widthIn(max = 1040.dp).fillMaxWidth()
            ) {
                val isWide = maxWidth >= 820.dp
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ContentType.entries.forEach { type ->
                            DashboardToolCard(
                                contentType = type,
                                icon = iconForContentType(type),
                                accent = accentForContentType(type),
                                onClick = { onSelectTool(type) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            DashboardToolCard(
                                contentType = ContentType.POST,
                                icon = iconForContentType(ContentType.POST),
                                accent = accentForContentType(ContentType.POST),
                                onClick = { onSelectTool(ContentType.POST) },
                                modifier = Modifier.weight(1f)
                            )
                            DashboardToolCard(
                                contentType = ContentType.REEL,
                                icon = iconForContentType(ContentType.REEL),
                                accent = accentForContentType(ContentType.REEL),
                                onClick = { onSelectTool(ContentType.REEL) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            DashboardToolCard(
                                contentType = ContentType.AD,
                                icon = iconForContentType(ContentType.AD),
                                accent = accentForContentType(ContentType.AD),
                                onClick = { onSelectTool(ContentType.AD) },
                                modifier = Modifier.weight(1f)
                            )
                            DashboardToolCard(
                                contentType = ContentType.CALENDAR,
                                icon = iconForContentType(ContentType.CALENDAR),
                                accent = accentForContentType(ContentType.CALENDAR),
                                onClick = { onSelectTool(ContentType.CALENDAR) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Mis últimas creaciones header
        item {
            Row(
                modifier = Modifier.widthIn(max = 1040.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Mis últimas creaciones",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                if (uiState.creations.isNotEmpty()) {
                    TextButton(onClick = onViewAllCreations) {
                        Text(
                            text = "Ver todas",
                            color = PurpleLight,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        if (recentCreations.isEmpty()) {
            item {
                GlassCard(
                    modifier = Modifier.widthIn(max = 1040.dp).fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(PurpleContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                tint = PurpleLight
                            )
                        }
                        Text(
                            text = "Todavía no hay creaciones guardadas",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Toca cualquiera de las 4 herramientas arriba para generar tu primer post, guión o anuncio viral.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        PurplePrimaryButton(
                            text = "Crear mi primer contenido",
                            onClick = { onSelectTool(ContentType.POST) }
                        )
                    }
                }
            }
        } else {
            items(recentCreations, key = { it.id }) { creation ->
                CreationListCard(
                    item = creation,
                    onDelete = { onDeleteCreation(creation) },
                    modifier = Modifier.widthIn(max = 1040.dp).fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun DashboardToolCard(
    contentType: ContentType,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .height(172.dp)
            .testTag("tool_card_${contentType.id}"),
        shape = RoundedCornerShape(22.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, BorderSubtle),
        tonalElevation = 2.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.16f),
                            Color.Transparent
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(accent.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = contentType.title,
                            tint = accent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = contentType.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = contentType.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2
                    )
                }
            }
        }
    }
}

@Composable
private fun QuotaPill(
    plan: SubscriptionPlan,
    used: Int
) {
    val label = if (plan == SubscriptionPlan.PRO) {
        "$used creaciones • Ilimitado"
    } else {
        "$used / ${plan.monthlyLimit} usadas"
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = PurpleContainer,
        border = BorderStroke(1.dp, BorderGlow)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = PurpleSoft,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

private fun iconForContentType(type: ContentType): ImageVector = when (type) {
    ContentType.POST -> Icons.Rounded.EditNote
    ContentType.REEL -> Icons.Rounded.Movie
    ContentType.AD -> Icons.Rounded.Campaign
    ContentType.CALENDAR -> Icons.Rounded.CalendarMonth
}

private fun accentForContentType(type: ContentType): Color = when (type) {
    ContentType.POST -> PurpleLight
    ContentType.REEL -> Color(0xFFC084FC)
    ContentType.AD -> Color(0xFF818CF8)
    ContentType.CALENDAR -> Color(0xFF34D399)
}
