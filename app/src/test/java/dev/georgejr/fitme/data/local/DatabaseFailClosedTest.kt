package dev.georgejr.fitme.data.local

import android.app.Application
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import dev.georgejr.fitme.core.AppContainer
import org.junit.After
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.io.File

/**
 * AC-24: a database that cannot be opened (a newer schema without a migration) fails closed and
 * leaves the file untouched. This is the "database unchanged" half of the acceptance criterion;
 * [dev.georgejr.fitme.MainActivityErrorTest] covers the error screen.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], application = Application::class)
class DatabaseFailClosedTest {
    private lateinit var context: Context
    private lateinit var file: File

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        file = context.getDatabasePath(FitMeDatabase.NAME)
        file.parentFile?.mkdirs()
        file.delete()
    }

    @After
    fun tearDown() {
        file.delete()
    }

    @Test
    fun `a newer schema version fails closed and keeps the existing rows`() {
        SQLiteDatabase.openOrCreateDatabase(file, null).use { database ->
            database.execSQL("CREATE TABLE sentinel (value TEXT NOT NULL)")
            database.execSQL("INSERT INTO sentinel (value) VALUES ('keep me')")
            database.execSQL("PRAGMA user_version = 2")
        }

        val database = Room
            .databaseBuilder(context, FitMeDatabase::class.java, FitMeDatabase.NAME)
            .build()

        assertThrows(IllegalStateException::class.java) {
            database.openHelper.writableDatabase
        }
        database.close()

        SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY).use { reopened ->
            assertThat(reopened.version).isEqualTo(2)
            reopened.rawQuery("SELECT value FROM sentinel", null).use { cursor ->
                assertThat(cursor.moveToFirst()).isTrue()
                assertThat(cursor.getString(0)).isEqualTo("keep me")
            }
        }
    }

    @Test
    fun `the container surfaces the failed open instead of a later crash`() {
        SQLiteDatabase.openOrCreateDatabase(file, null).use { database ->
            database.execSQL("PRAGMA user_version = 2")
        }

        assertThrows(IllegalStateException::class.java) {
            AppContainer(
                context,
                databaseFactory = {
                    Room.databaseBuilder(it, FitMeDatabase::class.java, FitMeDatabase.NAME).build()
                },
            )
        }
    }
}
