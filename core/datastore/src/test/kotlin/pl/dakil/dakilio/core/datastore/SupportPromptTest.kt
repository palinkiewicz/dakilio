package pl.dakil.dakilio.core.datastore

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SupportPromptTest {
    @get:Rule val folder = TemporaryFolder()

    private suspend fun session(block: suspend SettingsDataSource.() -> Unit) {
        val job = Job()
        val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(job + Dispatchers.IO)) {
            File(folder.root, "settings.preferences_pb")
        }
        try {
            SettingsDataSource(store).block()
        } finally {
            job.cancelAndJoin()
        }
    }

    @Test
    fun tenthOpenIsDueAndOnlyOneCallerCanClaimIt() = runBlocking {
        session {
            repeat(9) { assertFalse(recordAppOpen()) }
            assertFalse(claimSupportPrompt())
            assertTrue(recordAppOpen())
            val claims = List(3) { async { claimSupportPrompt() } }.awaitAll()
            assertEquals(1, claims.count { it })
        }
        session {
            assertFalse(recordAppOpen())
            assertFalse(claimSupportPrompt())
        }
    }

    @Test
    fun deferredPromptSurvivesRestart() = runBlocking {
        session { repeat(10) { recordAppOpen() } }
        session {
            assertTrue(recordAppOpen())
            assertTrue(claimSupportPrompt())
            assertFalse(recordAppOpen())
        }
    }
}
