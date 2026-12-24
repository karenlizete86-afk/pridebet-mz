package mz.pridebet.app.aviator

import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.util.concurrent.TimeUnit

class AviatorApiTest {
    private lateinit var server: MockWebServer
    private lateinit var api: AviatorApi
    @Before fun setup() { server = MockWebServer(); server.start(); api = AviatorApi(baseUrl = server.url("/")) }
    @After fun stop() { server.shutdown() }
    @Test fun catalogUsesObservedPathAndCurrentToken() = runBlocking {
        server.enqueue(MockResponse().setBody("{\"Key\":\"Aviator-10\",\"Name\":\"Aviator\"}"))
        assertTrue(api.game("test-session-only").available)
        val request = server.takeRequest(2, TimeUnit.SECONDS)!!
        assertEquals("GET", request.method)
        assertEquals(AviatorEvidence.GAME_PATH, request.path)
        assertEquals("test-session-only", request.getHeader("access-token"))
        assertEquals("web-desktop", request.getHeader("x-platform"))
    }
    @Test fun initUsesObservedBodyWithoutBets() = runBlocking {
        server.enqueue(MockResponse().setBody("{\"statusCode\":200,\"url\":\"https://launch.spribegaming.com/aviator?token=fake\"}"))
        assertEquals("launch.spribegaming.com", api.initialize("test-session-only").providerHost)
        val request = server.takeRequest(2, TimeUnit.SECONDS)!!
        assertEquals("POST", request.method)
        assertEquals(AviatorEvidence.INIT_PATH, request.path)
        assertEquals("{\"gameKey\":\"Aviator-10\"}", request.body.readUtf8())
        assertEquals(1, server.requestCount)
    }
    @Test fun missingTokenNeverCallsNetwork() = runBlocking {
        assertTrue(runCatching { api.initialize("") }.isFailure)
        assertEquals(0, server.requestCount)
    }
    @Test fun unauthorizedIsFailure() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(401))
        assertTrue(runCatching { api.initialize("test-session-only") }.isFailure)
    }
    @Test fun refusedResponseDoesNotLeakBackendSecrets() = runBlocking {
        server.enqueue(MockResponse().setBody("{\"errMsg\":\"private-value-not-for-ui\"}"))
        val error = runCatching { api.initialize("test-session-only") }.exceptionOrNull()!!
        assertFalse(error.message.orEmpty().contains("private-value-not-for-ui"))
    }
    @Test fun refusesRedirectInsteadOfForwardingToken() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(302).addHeader("Location", server.url("/untrusted")))
        assertTrue(runCatching { api.initialize("test-session-only") }.isFailure)
        assertEquals(1, server.requestCount)
    }
    @Test fun unrecognizedGameIsFailure() = runBlocking {
        server.enqueue(MockResponse().setBody("{\"Key\":\"Other-1\"}"))
        assertTrue(runCatching { api.game("test-session-only") }.isFailure)
    }
    @Test fun challengeHtmlIsNotAValidSession() = runBlocking {
        server.enqueue(MockResponse().setBody("<html>challenge</html>"))
        assertTrue(runCatching { api.initialize("test-session-only") }.isFailure)
    }
    @Test fun missingLaunchUrlIsFailure() = runBlocking {
        server.enqueue(MockResponse().setBody("{\"statusCode\":200}"))
        assertTrue(runCatching { api.initialize("test-session-only") }.isFailure)
    }
    @Test fun neverConnectsToJackpotAsAviator() = runBlocking {
        server.enqueue(MockResponse().setBody("{\"url\":\"https://api.engagd.tech/wsjackpot\"}"))
        assertTrue(runCatching { api.initialize("test-session-only") }.isFailure)
        assertEquals(1, server.requestCount)
    }
}
