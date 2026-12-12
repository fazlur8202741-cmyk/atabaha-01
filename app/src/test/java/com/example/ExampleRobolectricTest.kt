package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.importer.ImportValidator
import com.example.data.importer.ParsedImportTable
import com.example.data.importer.VoterField
import com.example.util.BengaliTextUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context matches app name`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Atabaha Ward 2 Voter Search", appName)
    }

    @Test
    fun `bengali and english digits match seamlessly`() {
        assertTrue(BengaliTextUtils.containsNormalized("১০২৪", "1024"))
        assertTrue(BengaliTextUtils.containsNormalized("1024", "১০"))
        assertEquals("পুরুষ", BengaliTextUtils.normalizeGender("Male"))
        assertEquals("মহিলা", BengaliTextUtils.normalizeGender("মহিলা"))
    }

    @Test
    fun `import validator blocks nid column and detects duplicates`() {
        val headers = listOf("ক্রমিক", "ভোটারের নাম", "ভোটার নম্বর", "NID", "গ্রাম", "লিঙ্গ")
        val mappings = ImportValidator.autoDetectMappings(headers)
        assertEquals(VoterField.SERIAL_NUMBER, mappings[0])
        assertEquals(VoterField.VOTER_NAME, mappings[1])
        assertEquals(VoterField.VOTER_NUMBER, mappings[2])
        assertEquals(VoterField.IGNORE, mappings[3])
        assertEquals(VoterField.VILLAGE, mappings[4])
        assertEquals(VoterField.GENDER, mappings[5])

        val table = ParsedImportTable(
            fileName = "test.csv",
            fileFormat = "CSV",
            headers = headers,
            rows = listOf(
                listOf("১", "পরীক্ষামূলক ভোটার ১", "V-001", "1990123456", "আতাবহ", "পুরুষ"),
                listOf("২", "পরীক্ষামূলক ভোটার ১", "V-001", "1990123456", "আতাবহ", "পুরুষ"),
                listOf("৩", "", "V-002", "1990654321", "আতাবহ", "মহিলা")
            )
        )
        val preview = ImportValidator.validateAndBuildPreview(
            table = table,
            mappings = mappings,
            existingDedupeKeys = emptySet(),
            sourceLabel = "Test Source"
        )
        assertEquals(1, preview.validVoters.size)
        assertEquals(1, preview.duplicateInFileCount)
        assertEquals(1, preview.errors.size)
        assertFalse(preview.blockedSensitiveColumns.isEmpty())
    }
}
