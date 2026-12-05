package dev.georgejr.fitme.data.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import dev.georgejr.fitme.data.local.FitMeDatabase
import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.domain.model.Preferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class RoomPreferenceRepositoryTest {
    private lateinit var database: FitMeDatabase
    private lateinit var repository: RoomPreferenceRepository

    @Before
    fun setUp() {
        database = Room
            .inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), FitMeDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = RoomPreferenceRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `should pin protein and carbs by default when nothing was saved`() = runBlocking<Unit> {
        val preferences = repository.observe().first()

        assertThat(preferences.pinned).containsExactly(Nutrient.PROTEIN, Nutrient.CARBS).inOrder()
    }

    @Test
    fun `should return the saved pins`() = runBlocking<Unit> {
        repository.save(Preferences(listOf(Nutrient.SODIUM)))

        assertThat(repository.observe().first().pinned).containsExactly(Nutrient.SODIUM)
    }

    @Test
    fun `should keep a single row when preferences are saved twice`() = runBlocking<Unit> {
        repository.save(Preferences(listOf(Nutrient.SODIUM)))
        repository.save(Preferences(listOf(Nutrient.PROTEIN, Nutrient.CARBS)))

        assertThat(database.preferenceDao().get()?.pinned1).isEqualTo("PROTEIN")
        assertThat(repository.observe().first().pinned).hasSize(2)
    }

    @Test
    fun `should refuse a third pinned nutrient`() {
        assertThrows(IllegalArgumentException::class.java) {
            Preferences(listOf(Nutrient.PROTEIN, Nutrient.CARBS, Nutrient.SODIUM))
        }
    }
}
