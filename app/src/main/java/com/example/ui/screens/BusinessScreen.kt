package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ToneOption
import com.example.ui.components.GlassCard
import com.example.ui.components.PurplePrimaryButton
import com.example.ui.components.SupabaseSetupBanner
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PurpleLight
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.ViralIAUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BusinessScreen(
    uiState: ViralIAUiState,
    onSaveBusiness: (name: String, whatYouSell: String, city: String, style: String, audience: String) -> Unit,
    onClearFeedback: () -> Unit,
    modifier: Modifier = Modifier
) {
    var businessName by remember(uiState.businessProfile.businessName) {
        mutableStateOf(uiState.businessProfile.businessName)
    }
    var whatYouSell by remember(uiState.businessProfile.whatYouSell) {
        mutableStateOf(uiState.businessProfile.whatYouSell)
    }
    var city by remember(uiState.businessProfile.city) {
        mutableStateOf(uiState.businessProfile.city)
    }
    var communicationStyle by remember(uiState.businessProfile.communicationStyle) {
        mutableStateOf(uiState.businessProfile.communicationStyle.ifBlank { ToneOption.DOMINICANO.label })
    }
    var targetAudience by remember(uiState.businessProfile.targetAudience) {
        mutableStateOf(uiState.businessProfile.targetAudience)
    }

    LaunchedEffect(uiState.businessProfile) {
        if (businessName.isBlank()) businessName = uiState.businessProfile.businessName
        if (whatYouSell.isBlank()) whatYouSell = uiState.businessProfile.whatYouSell
        if (city.isBlank()) city = uiState.businessProfile.city
        if (targetAudience.isBlank()) targetAudience = uiState.businessProfile.targetAudience
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = PurpleLight,
        unfocusedBorderColor = BorderSubtle,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedLabelColor = PurpleLight,
        unfocusedLabelColor = TextMuted
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 700.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Mi Negocio",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Guarda la identidad de tu marca para que ViralIA pre-llene tus creaciones automáticamente.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            if (!uiState.isSupabaseConfigured) {
                SupabaseSetupBanner()
            }

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = businessName,
                    onValueChange = { businessName = it; onClearFeedback() },
                    label = { Text("Nombre del negocio") },
                    placeholder = { Text("Ej: Café ColinaRD") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth().testTag("business_name_input")
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = whatYouSell,
                    onValueChange = { whatYouSell = it; onClearFeedback() },
                    label = { Text("Qué vende") },
                    placeholder = { Text("Ej: Café orgánico de Jarabacoa y desayunos saludables") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth().testTag("business_what_you_sell_input")
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it; onClearFeedback() },
                    label = { Text("Ciudad") },
                    placeholder = { Text("Ej: Santo Domingo, Santiago, Medellín, CDMX") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth().testTag("business_city_input")
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = targetAudience,
                    onValueChange = { targetAudience = it; onClearFeedback() },
                    label = { Text("Público ideal (opcional)") },
                    placeholder = { Text("Ej: Profesionales y amantes del café artesanal") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth().testTag("business_audience_input")
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Estilo de comunicación",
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
                        val selected = communicationStyle.equals(tone.label, ignoreCase = true)
                        FilterChip(
                            selected = selected,
                            onClick = { communicationStyle = tone.label; onClearFeedback() },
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
                            modifier = Modifier.testTag("business_style_${tone.name.lowercase()}")
                        )
                    }
                }

                if (!uiState.businessFeedback.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldSuccess.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = uiState.businessFeedback,
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldSuccess,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                PurplePrimaryButton(
                    text = if (uiState.isSavingBusiness) "Guardando..." else "Guardar",
                    onClick = {
                        onSaveBusiness(businessName, whatYouSell, city, communicationStyle, targetAudience)
                    },
                    enabled = !uiState.isSavingBusiness,
                    testTag = "save_business_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
