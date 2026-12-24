package mz.pridebet.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

class PrideBetApi(
    private val client: OkHttpClient = defaultClient()
) {
    companion object {
        const val BASE_URL = "https://pridebet.co.mz/api/v1/pt"
        private val JSON = "application/json; charset=utf-8".toMediaType()

        fun defaultClient(): OkHttpClient {
            return OkHttpClient.Builder()
                .connectTimeout(20, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .writeTimeout(20, TimeUnit.SECONDS)
                .followRedirects(true)
                .followSslRedirects(true)
                .build()
        }
    }

    suspend fun login(phoneDigits: String, password: String): Result<Session> = withContext(Dispatchers.IO) {
        runCatching {
            val phone = normalizePhone(phoneDigits)
            val payload = JSONObject()
                .put("password", password)
                .put("phone", phone)
                .toString()

            val request = Request.Builder()
                .url("$BASE_URL/auth/login")
                .post(payload.toRequestBody(JSON))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .header("x-platform", "web-desktop")
                .header("Origin", "https://pridebet.co.mz")
                .header("Referer", "https://pridebet.co.mz/login")
                .header("User-Agent", mobileUserAgent())
                .build()

            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (body.contains("Just a moment", ignoreCase = true) || body.contains("cf-chl", ignoreCase = true)) {
                    throw IOException("Cloudflare bloqueou o pedido. Tenta novamente em alguns instantes.")
                }
                if (!response.isSuccessful) {
                    throw IOException(parseApiError(body).ifBlank { "Falha no login (${response.code})" })
                }

                val json = JSONObject(body)
                val token = json.optString("accessToken")
                if (token.isBlank()) {
                    throw IOException(parseApiError(body).ifBlank { "Resposta de login inválida." })
                }

                val user = json.optJSONObject("user")
                Session(
                    accessToken = token,
                    refreshToken = json.optString("refreshToken"),
                    phone = user?.optString("phone").orEmpty().ifBlank { phone },
                    firstName = user?.optString("firstName").orEmpty(),
                    lastName = user?.optString("lastName").orEmpty(),
                    balance = user?.optDouble("balance", 0.0) ?: 0.0
                )
            }
        }
    }

    suspend fun getUser(accessToken: String): Result<UserDto> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("$BASE_URL/user/get")
                .get()
                .header("Accept", "application/json")
                .header("access-token", accessToken)
                .header("x-platform", "web-desktop")
                .header("Origin", "https://pridebet.co.mz")
                .header("Referer", "https://pridebet.co.mz/")
                .header("User-Agent", mobileUserAgent())
                .build()

            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (body.contains("Just a moment", ignoreCase = true) || body.contains("cf-chl", ignoreCase = true)) {
                    throw IOException("Cloudflare bloqueou o pedido ao atualizar saldo.")
                }
                if (!response.isSuccessful) {
                    throw IOException(parseApiError(body).ifBlank { "Falha ao obter saldo (${response.code})" })
                }

                val json = JSONObject(body)
                val user = json.optJSONObject("user") ?: throw IOException("Resposta de utilizador inválida.")
                UserDto(
                    id = if (user.has("id")) user.optLong("id") else null,
                    userName = user.optString("userName", "").ifBlank { null },
                    firstName = user.optString("firstName", ""),
                    lastName = user.optString("lastName", ""),
                    phone = user.optString("phone", ""),
                    balance = user.optDouble("balance", 0.0),
                    operatorID = if (user.has("operatorID")) user.optInt("operatorID") else null,
                    network = if (user.has("network")) user.optInt("network") else null,
                    hasCashback = if (user.has("hasCashback")) user.optBoolean("hasCashback") else null,
                    cashbackAmount = if (user.has("cashbackAmount")) user.optDouble("cashbackAmount") else null,
                    lastDeposit = if (user.has("lastDeposit")) user.optDouble("lastDeposit") else null,
                    registrationDate = user.optString("registrationDate", "").ifBlank { null }
                )
            }
        }
    }

    private fun normalizePhone(input: String): String {
        val digits = input.filter { it.isDigit() }
        return when {
            digits.startsWith("258") && digits.length >= 12 -> digits.take(12)
            digits.length == 9 -> "258$digits"
            digits.length == 12 -> digits
            else -> digits
        }
    }

    private fun parseApiError(body: String): String {
        if (body.isBlank()) return ""
        return try {
            val json = JSONObject(body)
            listOf("errMsg", "msg", "message", "error")
                .firstNotNullOfOrNull { key -> json.optString(key).takeIf { it.isNotBlank() && it != "null" } }
                .orEmpty()
        } catch (_: Exception) {
            ""
        }
    }

    private fun mobileUserAgent(): String {
        return "Mozilla/5.0 (Linux; Android 14; Pixel 8 Build/UQ1A.240205.002) " +
            "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/139.0.0.0 Mobile Safari/537.36"
    }
}
