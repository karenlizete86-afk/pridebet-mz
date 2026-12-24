package mz.pridebet.app.aviator

import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Only capabilities established by the supplied captures are represented as usable. */
object AviatorEvidence {
    const val GAME_KEY = "Aviator-10"
    const val GAME_PATH = "/api/v1/pt/Games/Get/Aviator-10"
    const val INIT_PATH = "/api/v1/BetFounders/Init"
    const val BLOCK_REASON = "Faltam o endereço e a autenticação do WebSocket Aviator e o comando de cashout."
    const val CAN_SEND_BETS = false
    const val CAN_SEND_CASHOUT = false
    // api.engagd.tech/wsjackpot is a different service, NOT the game socket.
}

data class GameDescription(val available: Boolean, val name: String = "Aviator")

/** Session material stays outside UI state and is never rendered or logged. */
class GameLaunch private constructor(val providerHost: String, private val sessionUrl: String) {
    override fun toString() = "GameLaunch(providerHost=$providerHost, credentials=REDACTED)"

    companion object {
        fun parse(url: String): GameLaunch {
            val uri = try { java.net.URI(url) } catch (_: Exception) {
                throw IllegalArgumentException("Endereço do provedor inválido.")
            }
            val host = uri.host?.lowercase(Locale.ROOT).orEmpty()
            require(uri.scheme == "https" && uri.userInfo == null &&
                (uri.port == -1 || uri.port == 443) &&
                (host == "spribegaming.com" || host.endsWith(".spribegaming.com"))) {
                "Endereço do provedor não reconhecido; ligação bloqueada."
            }
            return GameLaunch(host, url)
        }
    }
}

/** Fail-closed: captured examples are NOT sufficient to authenticate, place or settle real bets. */
class ManualBetGate {
    fun requestBet(amount: String): String {
        val parsed = try { BigDecimal(amount.replace(',', '.')) } catch (_: NumberFormatException) { null }
        if (parsed == null || parsed <= BigDecimal.ZERO || parsed.scale() > 2) {
            return "Insere um valor positivo em MZN, com até duas casas decimais."
        }
        return AviatorEvidence.BLOCK_REASON
    }
    fun requestCashout(): String = AviatorEvidence.BLOCK_REASON
}

object FloatingClock {
    fun format(nowMillis: Long): String = SimpleDateFormat("HH:mm:ss", Locale.ROOT).apply {
        timeZone = TimeZone.getTimeZone("Africa/Maputo")
    }.format(Date(nowMillis))

    fun bound(position: Float, maximum: Float): Float = position.coerceIn(0f, maximum.coerceAtLeast(0f))
}
