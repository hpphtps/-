package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.gameDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ladushki_bio_prefs"
)

data class StoredGameStats(
    val bestScore: Int = 0,
    val bestCombo: Int = 0,
    val soundEnabled: Boolean = true
)

class GamePreferencesRepository(private val context: Context) {

    private object Keys {
        val BEST_SCORE = intPreferencesKey("best_score")
        val BEST_COMBO = intPreferencesKey("best_combo")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    }

    val statsFlow: Flow<StoredGameStats> = context.gameDataStore.data.map { prefs ->
        StoredGameStats(
            bestScore = prefs[Keys.BEST_SCORE] ?: 0,
            bestCombo = prefs[Keys.BEST_COMBO] ?: 0,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true
        )
    }

    suspend fun saveHighScores(score: Int, maxCombo: Int) {
        context.gameDataStore.edit { prefs ->
            val currentBest = prefs[Keys.BEST_SCORE] ?: 0
            if (score > currentBest) {
                prefs[Keys.BEST_SCORE] = score
            }
            val currentBestCombo = prefs[Keys.BEST_COMBO] ?: 0
            if (maxCombo > currentBestCombo) {
                prefs[Keys.BEST_COMBO] = maxCombo
            }
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.gameDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }
}
