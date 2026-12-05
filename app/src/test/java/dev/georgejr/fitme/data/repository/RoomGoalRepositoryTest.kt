package dev.georgejr.fitme.data.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import dev.georgejr.fitme.data.local.FitMeDatabase
import dev.georgejr.fitme.domain.model.Nutrients
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class RoomGoalRepositoryTest {
    private lateinit var database: FitMeDatabase
    private lateinit var repository: RoomGoalRepository

    @Before
    fun setUp() {
        database = Room
            .inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), FitMeDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = RoomGoalRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `should return null when no goal was ever saved`() = runBlocking<Unit> {
        assertThat(repository.goalFor(DATE)).isNull()
        assertThat(repository.observeGoals().first()).isEmpty()
    }

    @Test
    fun `should return the saved goal for the same day`() = runBlocking<Unit> {
        repository.save(Nutrients(kcal = 2000.0), DATE)

        val goal = repository.goalFor(DATE)

        assertThat(goal?.nutrients?.kcal).isWithin(1e-9).of(2000.0)
    }

    @Test
    fun `should apply the most recent goal when dates are versioned`() = runBlocking<Unit> {
        repository.save(Nutrients(kcal = 1900.0), DATE.minusDays(10))
        repository.save(Nutrients(kcal = 2000.0), DATE)

        assertThat(repository.goalFor(DATE)?.nutrients?.kcal).isWithin(1e-9).of(2000.0)
        assertThat(repository.goalFor(DATE.minusDays(1))?.nutrients?.kcal).isWithin(1e-9).of(1900.0)
        assertThat(repository.goalFor(DATE.minusDays(11))).isNull()
    }

    @Test
    fun `should replace the goal of the same date instead of duplicating it`() = runBlocking<Unit> {
        repository.save(Nutrients(kcal = 2000.0), DATE)
        repository.save(Nutrients(kcal = 2100.0), DATE)

        assertThat(repository.observeGoals().first()).hasSize(1)
        assertThat(repository.goalFor(DATE)?.nutrients?.kcal).isWithin(1e-9).of(2100.0)
    }

    @Test
    fun `should refuse negative goals`() {
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { repository.save(Nutrients(kcal = -1.0), DATE) }
        }
    }

    private companion object {
        val DATE: LocalDate = LocalDate.parse("2026-12-04")
    }
}
