package com.example

import com.example.data.model.CountryCityDirectory
import com.example.data.repository.ZmaroRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun directory_covers_195_countries_and_resolves_nearest_city() {
        assertTrue(CountryCityDirectory.globalCities195.size >= 195)
        val batu = CountryCityDirectory.findNearestCity(-7.8671, 112.5239)
        assertEquals("Batu", batu.city)
        val tokyo = CountryCityDirectory.findNearestCity(35.6762, 139.6503)
        assertEquals("Tokyo", tokyo.city)
    }

    @Test
    fun reaction_parser_handles_valid_and_empty_summaries() {
        assertTrue(ZmaroRepository.parseReactions("").isEmpty())
        val parsed = ZmaroRepository.parseReactions("🔥:3,🙌:2,invalid")
        assertEquals(3, parsed["🔥"])
        assertEquals(2, parsed["🙌"])
    }
}
