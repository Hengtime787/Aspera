//---| Preferences/Status Storage File |---\\
package com.aspera.space

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
// Datastore Init \\
private val Context.dataStore by preferencesDataStore(name = "user_prefs")

//region Keys
//// Keys ////

// Onboarding

object PrefKeys {
     val THEME_MODE = stringPreferencesKey("theme_mode")

     val ONBOARDING_DONE = booleanPreferencesKey("onboarding_is_completed")
}
//endregion Keys

object Park {

    inline fun <reified T : Enum<T>> getEnum(value: String?, default: T): T {

        if (value == null) return default

        return runCatching {
            enumValueOf<T>(value)
        }.getOrElse { exception ->
            println("DataStore failed to parse enum value as String. Value = $value. Falling back to default of $default.")
            default
        }
    }

    suspend fun <T> storePref(context: Context, key: Preferences.Key<T>, value: T) {
        context.dataStore.edit {
            prefs ->
            prefs[key] = value
        }
    }

    fun <T> flowPref(context: Context = AppContext.get, key: Preferences.Key<T>, defaultValue: T): Flow<T> {
        return context.dataStore.data.map { preferences ->
            preferences[key]?: defaultValue
        }
    }
   /**Sets defaults into dataStore if they are not already there.*/
    suspend fun initDefaults(context: Context = AppContext.get) {
        context.dataStore.edit { prefs ->
            if (prefs[PrefKeys.THEME_MODE] == null) {
                prefs[PrefKeys.THEME_MODE] = UI.ThemeMode.AUTO.name
            }


            if (prefs[PrefKeys.ONBOARDING_DONE] == null) {
                prefs[PrefKeys.ONBOARDING_DONE] = false
            }

        }
    }

    object Onboarding {
//private const for eff and flp. no need tech
        // i guess this isn't exactly prefs, its just onboarding is done, or not.

        data class OnboardingState(
            val onboardingIsCompleted: Boolean
        )

        fun flowGetUserOnboardingState(context: Context): Flow<OnboardingState> {
            return context.dataStore.data.map { prefs ->
                // no need for enum transformation here bc it is ideally stored as a boolean.
                OnboardingState(
                    onboardingIsCompleted = prefs[PrefKeys.ONBOARDING_DONE] ?: false
                )
            }
        }


    }

//region FlowDataClass

    object UI {

        data class UserPrefs(
            val themeMode: ThemeMode
        )

        enum class ThemeMode {
            LIGHT,
            DARK,
            AUTO
        }

    }
//endregion FlowDataClass

    //region Flows
    fun flowGetUserUIPrefs(context: Context): Flow<UI.UserPrefs> {
        return context.dataStore.data.map { prefs ->
            UI.UserPrefs(
                themeMode = getEnum(prefs[PrefKeys.THEME_MODE], UI.ThemeMode.AUTO)
            )
        }
    }
}



//endregion Flows
