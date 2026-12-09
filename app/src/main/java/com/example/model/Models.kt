package com.example.model

enum class ContentType(
    val id: String,
    val title: String,
    val subtitle: String,
    val promptInstruction: String
) {
    POST(
        id = "post",
        title = "Crear Post",
        subtitle = "Copy atractivo con hook y llamado a la acción",
        promptInstruction = "Redacta un post completo para redes sociales con un hook inicial poderoso, cuerpo persuasivo, llamado a la acción claro y hashtags relevantes."
    ),
    REEL(
        id = "reel",
        title = "Guión para Reel",
        subtitle = "Gancho de 3 segundos, escenas y cierre viral",
        promptInstruction = "Crea un guión dinámico para video corto (Reel/TikTok) dividido en: Gancho (0-3s), Desarrollo con indicaciones visuales y de texto en pantalla, y Cierre con CTA."
    ),
    AD(
        id = "ad",
        title = "Anuncio que Vende",
        subtitle = "Estructura AIDA enfocada en conversiones",
        promptInstruction = "Escribe un anuncio de alta conversión usando estructura AIDA (Atención, Interés, Deseo, Acción), destacando beneficios reales, oferta irresistible y CTA directo a WhatsApp o DM."
    ),
    CALENDAR(
        id = "calendar",
        title = "Calendario de 7 días",
        subtitle = "Plan semanal completo listo para publicar",
        promptInstruction = "Genera un calendario de contenido estratégico de 7 días (Lunes a Domingo). Para cada día incluye: formato sugerido, tema/idea, hook principal y copy breve listo para publicar."
    );

    companion object {
        fun fromId(id: String?): ContentType =
            entries.firstOrNull { it.id == id } ?: POST
    }
}

enum class ToneOption(val label: String, val styleHint: String) {
    DIVERTIDO("Divertido", "alegre, cercano, ingenioso y con humor sano"),
    PROFESIONAL("Profesional", "claro, confiable, experto y orientado a resultados"),
    DOMINICANO("Dominicano", "auténtico español dominicano natural, cálido y cercano de calle pero respetuoso (sin exagerar ni sonar forzado o robotizado; usando expresiones naturales como 'klk', 'mi gente', 'de una vez', 'duro', 'pa' que sepas' solo cuando fluyan)"),
    ELEGANTE("Elegante", "sofisticado, aspiracional, pulido y exclusivo")
}

enum class PlatformOption(val label: String) {
    INSTAGRAM("Instagram"),
    FACEBOOK("Facebook"),
    TIKTOK("TikTok"),
    WHATSAPP("WhatsApp")
}

enum class SubscriptionPlan(
    val id: String,
    val displayName: String,
    val priceLabel: String,
    val monthlyLimit: Int,
    val limitLabel: String,
    val features: List<String>
) {
    FREE(
        id = "free",
        displayName = "Gratis",
        priceLabel = "$0",
        monthlyLimit = 5,
        limitLabel = "5 creaciones / mes",
        features = listOf(
            "5 creaciones con IA al mes",
            "Todos los tonos y plataformas",
            "Copiado rápido en un toque"
        )
    ),
    ENTREPRENEUR(
        id = "entrepreneur",
        displayName = "Emprendedor",
        priceLabel = "$5",
        monthlyLimit = 50,
        limitLabel = "50 creaciones / mes",
        features = listOf(
            "50 creaciones con IA al mes",
            "Perfil de negocio sincronizado",
            "Guiones de Reels y Anuncios AIDA",
            "Historial completo en la nube"
        )
    ),
    PRO(
        id = "pro",
        displayName = "Pro",
        priceLabel = "$10",
        monthlyLimit = Int.MAX_VALUE,
        limitLabel = "Ilimitado",
        features = listOf(
            "Creaciones ilimitadas con IA",
            "Calendarios semanales de 7 días",
            "Prioridad de velocidad IA",
            "Sincronización total con Supabase"
        )
    );

    companion object {
        fun fromId(id: String?): SubscriptionPlan =
            entries.firstOrNull { it.id == id } ?: FREE
    }
}

data class BusinessProfile(
    val id: String? = null,
    val userId: String? = null,
    val businessName: String = "",
    val whatYouSell: String = "",
    val targetAudience: String = "",
    val city: String = "",
    val communicationStyle: String = ToneOption.DOMINICANO.label
)

data class CreationItem(
    val id: String,
    val userId: String? = null,
    val contentType: ContentType,
    val businessName: String,
    val platform: PlatformOption,
    val tone: ToneOption,
    val generatedText: String,
    val createdAt: String
)

data class SupabaseSession(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val email: String
)
