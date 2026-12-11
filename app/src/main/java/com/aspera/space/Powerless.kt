//---| Preferences/Status Storage File |---\\
package com.aspera.space

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import androidx.datastore.preferences.core.stringPreferencesKey

// Set + Forget --> PARK_ ===== set and was.

//region Keys
//// Keys ////

// Onboarding
private const val ONBOARD_BOOLEAN_FILE = "Aspera_Onboard_Storage"
private const val KEY_ONBOARDING_DONE = "onboarding_completed"

// Settings //

// UI

private val THEME_MODE = stringPreferencesKey("theme_mode")

//endregion Keys

object Park {

    object Onboarding {
//private const for eff and flp. no need tech
        // i guess this isn't exactly prefs, its just onboarding is done, or not.


        fun setCompleted(context: Context, completed: Boolean) {
            val prefsDone = context.getSharedPreferences(ONBOARD_BOOLEAN_FILE, Context.MODE_PRIVATE)
            prefsDone.edit().putBoolean(KEY_ONBOARDING_DONE, completed).apply()
        }

        fun wasCompleted(context: Context): Boolean {
            val prefsDone = context.getSharedPreferences(ONBOARD_BOOLEAN_FILE, Context.MODE_PRIVATE)
            val completionKey = prefsDone.getBoolean(KEY_ONBOARDING_DONE, false)
            println("Aspera Onboarding Completed ==-->'$completionKey'")
            return completionKey

        }

    }

    object Settings {

        object UI {

            suspend fun PostThemeMode() {


            }

            suspend fun GetThemeMode() {

            }
                enum class ThemeMode {
                    LIGHT,
                    DARK,
                    AUTO
                }

        }


    }
}