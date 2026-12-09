package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.ViralAiRepository
import com.example.model.ContentType
import com.example.model.PlatformOption
import com.example.model.SubscriptionPlan
import com.example.model.ToneOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("ViralIA", appName)
    }

    @Test
    fun `prompt includes Dominican tone and business details`() {
        val repo = ViralAiRepository()
        val prompt = repo.buildPrompt(
            contentType = ContentType.REEL,
            businessName = "Café Colina",
            whatYouSell = "Café artesanal de Jarabacoa",
            targetAudience = "Amantes del buen café en Santo Domingo",
            tone = ToneOption.DOMINICANO,
            platform = PlatformOption.INSTAGRAM,
            city = "Santo Domingo"
        )
        assertTrue(prompt.contains("Café Colina"))
        assertTrue(prompt.contains("Dominicano"))
        assertTrue(prompt.contains("Instagram"))
        assertTrue(prompt.contains("Santo Domingo"))
    }

    @Test
    fun `subscription plans match expected limits`() {
        assertEquals(5, SubscriptionPlan.FREE.monthlyLimit)
        assertEquals(50, SubscriptionPlan.ENTREPRENEUR.monthlyLimit)
        assertEquals(Int.MAX_VALUE, SubscriptionPlan.PRO.monthlyLimit)
    }
}
