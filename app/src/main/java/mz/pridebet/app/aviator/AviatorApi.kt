package mz.pridebet.app.aviator

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/** HTTP calls observed in the captures. No stored captured tokens, browser, guessed WS or betting POST. */
class AviatorApi(
    private val baseUrl: HttpUrl = "https://pridebet.co.mz/".toHttpUrl(),
    private val client: OkHttpClient = OkHttpClient.Builder()
        .retryOnConnectionFailure(false)
        .followRedirects(false)
        .followSslRedirects(false)
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .callTimeout(35, TimeUnit.SECONDS)
        .build()
) {
    private fun builder(path: String, token: String): Request.Builder {
        require(token.isNotBlank()) { "Entra na tua conta para continuar." }
        return Request.Builder()
            .url(baseUrl.resolve(path) ?: error("Endpoint inválido."))
            .header("access-token", token)
            .header("Accept", "application/json")
            .header("x-platform", "web-desktop")
            .header("Origin", "https://pridebet.co.mz")
            .header("Referer", "https://pridebet.co.mz/")
    }

    private fun execute(request: Request): JSONObject = client.newCall(request).execute().use { response ->
        if (response.code == 401) throw IOException("Sessão expirada. Entra novamente.")
        if (response.code == 403) throw IOException("Acesso recusado pelo serviço (403). Não foi contornada a proteção.")
        if (!response.isSuccessful) throw IOException("O serviço devolveu HTTP ${response.code}.")
        val body = response.body?.string().orEmpty()
        val json = try { JSONObject(body) } catch (_: Exception) {
            throw IOException("O serviço não devolveu JSON válido.")
        }
        if (json.has("statusCode") && json.optInt("statusCode") !in setOf(0, 200)) {
            throw IOException("O serviço não confirmou a operação.")
        }
        if (!json.optString("errMsg").let { it.isBlank() || it == "null" }) {
            throw IOException("O serviço recusou a operação.")
        }
        json
    }

    suspend fun game(token: String): GameDescription = withContext(Dispatchers.IO) {
        val response = execute(builder(AviatorEvidence.GAME_PATH, token).get().build())
        if (response.optString("Key") != AviatorEvidence.GAME_KEY) {
            throw IOException("O catálogo não confirmou o Aviator esperado.")
        }
        // Do not infer active rounds or a successful WS from the catalog response.
        GameDescription(available = true)
    }

    suspend fun initialize(token: String): GameLaunch = withContext(Dispatchers.IO) {
        val payload = JSONObject().put("gameKey", AviatorEvidence.GAME_KEY).toString()
        val response = execute(builder(AviatorEvidence.INIT_PATH, token)
            .post(payload.toRequestBody("application/json; charset=utf-8".toMediaType())).build())
        val url = response.optString("url").takeIf { it.isNotBlank() && it != "null" }
            ?: throw IOException("O serviço não devolveu a sessão do jogo.")
        GameLaunch.parse(url)
    }
}
