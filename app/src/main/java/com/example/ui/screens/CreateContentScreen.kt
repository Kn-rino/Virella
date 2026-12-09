package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ContentType
import com.example.model.PlatformOption
import com.example.model.ToneOption
import com.example.ui.components.GlassCard
import com.example.ui.components.PurplePrimaryButton
import com.example.ui.theme.BorderGlow
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PurpleContainer
import com.example.ui.theme.PurpleLight
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.PurpleSoft
import com.example.ui.theme.RoseError
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AiUiState
import com.example.viewmodel.ViralIAUiState
import kotlinx.coroutines.delay

@Composable
fun CreateContentScreen(
    uiState: ViralIAUiState,
    onUpdateInputs: (
        businessName: String?,
        whatYouSell: String?,
        targetAudience: String?,
        tone: ToneOption?,
        platform: PlatformOption?,
        contentType: ContentType?
    ) -> Unit,
    onGenerateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 1120.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Crear Contenido",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Cuéntale a la IA sobre tu negocio y obtén texto natural listo para publicar.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 760.dp
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        StudioFormCard(
                            uiState = uiState,
                            onUpdateInputs = onUpdateInputs,
                            onGenerateClick = onGenerateClick,
                            modifier = Modifier.weight(1f)
                        )
                        StudioResultCard(
                            uiState = uiState,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                        StudioFormCard(
                            uiState = uiState,
                            onUpdateInputs = onUpdateInputs,
                            onGenerateClick = onGenerateClick,
                            modifier = Modifier.fillMaxWidth()
                        )
                        StudioResultCard(
                            uiState = uiState,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudioFormCard(
    uiState: ViralIAUiState,
    onUpdateInputs: (String?, String?, String?, ToneOption?, PlatformOption?, ContentType?) -> Unit,
    onGenerateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = PurpleLight,
        unfocusedBorderColor = BorderSubtle,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedLabelColor = PurpleLight,
        unfocusedLabelColor = TextMuted
    )

    GlassCard(modifier = modifier) {
        Text(
            text = "Formato",
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ContentType.entries.forEach { type ->
                val selected = uiState.selectedContentType == type
                FilterChip(
                    selected = selected,
                    onClick = { onUpdateInputs(null, null, null, null, null, type) },
                    label = { Text(type.title) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PurplePrimary,
                        selectedLabelColor = TextPrimary,
                        containerColor = SurfaceElevated,
                        labelColor = TextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = BorderSubtle,
                        selectedBorderColor = PurpleLight
                    ),
                    modifier = Modifier.testTag("format_chip_${type.id}")
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = uiState.studioBusinessName,
            onValueChange = { onUpdateInputs(it, null, null, null, null, null) },
            label = { Text("Nombre de mi negocio") },
            placeholder = { Text("Ej: Dulce Sabor RD") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth().testTag("studio_business_name_input")
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = uiState.studioWhatYouSell,
            onValueChange = { onUpdateInputs(null, it, null, null, null, null) },
            label = { Text("Qué vendo") },
            placeholder = { Text("Ej: Bizcochos artesanales y mesas de dulces") },
            minLines = 2,
            maxLines = 4,
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth().testTag("studio_what_you_sell_input")
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = uiState.studioTargetAudience,
            onValueChange = { onUpdateInputs(null, null, it, null, null, null) },
            label = { Text("A quién le vendo") },
            placeholder = { Text("Ej: Mamás jóvenes y organizadores de cumpleaños en Santo Domingo") },
            minLines = 2,
            maxLines = 3,
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth().testTag("studio_target_audience_input")
        )

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Tono",
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ToneOption.entries.forEach { tone ->
                val selected = uiState.selectedTone == tone
                FilterChip(
                    selected = selected,
                    onClick = { onUpdateInputs(null, null, null, tone, null, null) },
                    label = { Text(tone.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PurplePrimary,
                        selectedLabelColor = TextPrimary,
                        containerColor = SurfaceElevated,
                        labelColor = TextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = BorderSubtle,
                        selectedBorderColor = PurpleLight
                    ),
                    modifier = Modifier.testTag("tone_chip_${tone.name.lowercase()}")
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Plataforma",
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PlatformOption.entries.forEach { platform ->
                val selected = uiState.selectedPlatform == platform
                FilterChip(
                    selected = selected,
                    onClick = { onUpdateInputs(null, null, null, null, platform, null) },
                    label = { Text(platform.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PurplePrimary,
                        selectedLabelColor = TextPrimary,
                        containerColor = SurfaceElevated,
                        labelColor = TextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = BorderSubtle,
                        selectedBorderColor = PurpleLight
                    ),
                    modifier = Modifier.testTag("platform_chip_${platform.name.lowercase()}")
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        val isGenerating = uiState.aiState is AiUiState.Loading || uiState.aiState is AiUiState.Streaming
        PurplePrimaryButton(
            text = if (isGenerating) "Creando magia con IA..." else "Generar con IA",
            onClick = onGenerateClick,
            enabled = !isGenerating,
            testTag = "generate_ai_button",
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun StudioResultCard(
    uiState: ViralIAUiState,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800)
            copied = false
        }
    }

    val generatedText = when (val state = uiState.aiState) {
        is AiUiState.Streaming -> state.text
        is AiUiState.Success -> state.text
        else -> ""
    }

    GlassCard(
        modifier = modifier.heightIn(min = 340.dp),
        highlighted = generatedText.isNotBlank()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = PurpleLight,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Resultado IA",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            if (generatedText.isNotBlank()) {
                OutlinedButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(generatedText))
                        copied = true
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (copied) EmeraldSuccess else BorderGlow),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("copy_result_button")
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Rounded.Check else Icons.Outlined.ContentCopy,
                        contentDescription = "Copiar resultado",
                        tint = if (copied) EmeraldSuccess else PurpleLight,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (copied) "¡Copiado!" else "Copiar",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (copied) EmeraldSuccess else PurpleSoft
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        when (val aiState = uiState.aiState) {
            AiUiState.Idle -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 240.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceElevated.copy(alpha = 0.55f))
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = PurpleLight,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = "Tu contenido aparecerá aquí",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Completa los datos de tu negocio y pulsa \"Generar con IA\" para crear un texto natural en español de RD y LATAM.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            AiUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 240.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = PurpleLight)
                        Text(
                            text = "Escribiendo contenido persuasivo...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }

            is AiUiState.Streaming -> {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = aiState.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            is AiUiState.Success -> {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = aiState.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (aiState.savedToCloud) {
                        "Guardado automáticamente en Mis Creaciones (Supabase)"
                    } else {
                        "Agregado a Mis Creaciones en esta sesión"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldSuccess
                )
            }

            is AiUiState.Error -> {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = RoseError.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, RoseError.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = aiState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = RoseError,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}
