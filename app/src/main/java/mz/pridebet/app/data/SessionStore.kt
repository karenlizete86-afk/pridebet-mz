package mz.pridebet.app.data

import android.content.Context

class SessionStore(context: Context) {
    private val prefs = context.getSharedPreferences("pridebet_session", Context.MODE_PRIVATE)

    fun save(session: Session) {
        prefs.edit()
            .putString("accessToken", session.accessToken)
            .putString("refreshToken", session.refreshToken)
            .putString("phone", session.phone)
            .putString("firstName", session.firstName)
            .putString("lastName", session.lastName)
            .putString("balance", session.balance.toString())
            .apply()
    }

    fun load(): Session? {
        val token = prefs.getString("accessToken", null)?.trim().orEmpty()
        if (token.isBlank()) return null
        val balance = prefs.getString("balance", "0")?.toDoubleOrNull() ?: 0.0
        return Session(
            accessToken = token,
            refreshToken = prefs.getString("refreshToken", "").orEmpty(),
            phone = prefs.getString("phone", "").orEmpty(),
            firstName = prefs.getString("firstName", "").orEmpty(),
            lastName = prefs.getString("lastName", "").orEmpty(),
            balance = balance
        )
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}
