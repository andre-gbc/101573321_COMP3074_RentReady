package ca.gbc.comp3074.antoine_andre.rentready

import android.content.Context

// Small helper around SharedPreferences.
// It stores the user's name and email, plus the Home list/grid choice,
// so they are still there after the app is closed.
object Prefs {

    private const val FILE_NAME = "rentready_prefs"
    private const val KEY_NAME = "name"
    private const val KEY_EMAIL = "email"
    private const val KEY_GRID = "grid"

    private fun prefs(context: Context) =
        context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    // A saved name means the user has already signed in on this device.
    fun isLoggedIn(context: Context): Boolean = getName(context).isNotBlank()

    fun getName(context: Context): String =
        prefs(context).getString(KEY_NAME, "") ?: ""

    fun getEmail(context: Context): String =
        prefs(context).getString(KEY_EMAIL, "") ?: ""

    fun saveUser(context: Context, name: String, email: String) {
        prefs(context).edit()
            .putString(KEY_NAME, name)
            .putString(KEY_EMAIL, email)
            .apply()
    }

    // Logging out only removes the account details, not the grid choice.
    fun logout(context: Context) {
        prefs(context).edit()
            .remove(KEY_NAME)
            .remove(KEY_EMAIL)
            .apply()
    }

    fun isGrid(context: Context): Boolean =
        prefs(context).getBoolean(KEY_GRID, false)

    fun setGrid(context: Context, grid: Boolean) {
        prefs(context).edit().putBoolean(KEY_GRID, grid).apply()
    }
}
