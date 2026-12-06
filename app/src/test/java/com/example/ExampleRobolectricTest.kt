package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.CountryCityDirectory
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
    fun `app name matches zmaro`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("zmaro", appName)
    }

    @Test
    fun `directory covers 195 countries and resolves Batu nearest coordinates`() {
        assertTrue(CountryCityDirectory.globalCities195.size >= 195)
        val nearest = CountryCityDirectory.findNearestCity(-7.8671, 112.5239)
        assertEquals("Batu", nearest.city)
    }
}
