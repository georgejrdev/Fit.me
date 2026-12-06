package dev.georgejr.fitme.data.local

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class SchemaExportTest {
    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        FitMeDatabase::class.java,
    )

    @Test
    fun `should open schema v1 when the exported schema is on the test classpath`() {
        val database = helper.createDatabase(FitMeDatabase.NAME, 1)

        database.close()
    }
}
