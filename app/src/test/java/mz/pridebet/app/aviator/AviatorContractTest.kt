package mz.pridebet.app.aviator

import org.junit.Assert.*
import org.junit.Test

class AviatorContractTest {
    @Test fun capturedGameKeyIsFixed() = assertEquals("Aviator-10", AviatorEvidence.GAME_KEY)
    @Test fun betsAreBlockedWithoutVerifiedSocket() = assertFalse(AviatorEvidence.CAN_SEND_BETS)
    @Test fun cashoutIsBlockedWithoutVerifiedSocket() = assertFalse(AviatorEvidence.CAN_SEND_CASHOUT)
    @Test fun launchAcceptsCapturedProvider() = assertEquals("launch.spribegaming.com", GameLaunch.parse("https://launch.spribegaming.com/aviator?token=fake-only").providerHost)
    @Test fun launchStringDoesNotLeakCredentials() = assertFalse(GameLaunch.parse("https://launch.spribegaming.com/aviator?token=fake-only").toString().contains("fake-only"))
    @Test(expected = IllegalArgumentException::class) fun rejectsPlainHttp() { GameLaunch.parse("http://launch.spribegaming.com/aviator") }
    @Test(expected = IllegalArgumentException::class) fun rejectsWrongProvider() { GameLaunch.parse("https://example.test/aviator") }
    @Test(expected = IllegalArgumentException::class) fun rejectsSuffixImpersonation() { GameLaunch.parse("https://launch.spribegaming.com.example.test/aviator") }
    @Test(expected = IllegalArgumentException::class) fun rejectsEmbeddedUserInfo() { GameLaunch.parse("https://user:password@launch.spribegaming.com/aviator") }
    @Test(expected = IllegalArgumentException::class) fun rejectsNonstandardPort() { GameLaunch.parse("https://launch.spribegaming.com:444/aviator") }
    @Test fun manualAmountValidationRejectsZero() = assertTrue(ManualBetGate().requestBet("0").contains("positivo"))
    @Test fun manualAmountValidationRejectsInvalid() = assertTrue(ManualBetGate().requestBet("NaN").contains("positivo"))
    @Test fun manualAmountValidationRejectsNegative() = assertTrue(ManualBetGate().requestBet("-5").contains("positivo"))
    @Test fun manualAmountValidationRejectsExcessPrecision() = assertTrue(ManualBetGate().requestBet("1.234").contains("decimais"))
    @Test fun validManualAmountDoesNotEnableBet() = assertEquals(AviatorEvidence.BLOCK_REASON, ManualBetGate().requestBet("1,50"))
    @Test fun cashoutDoesNotInferExistingBet() = assertEquals(AviatorEvidence.BLOCK_REASON, ManualBetGate().requestCashout())
    @Test fun maputoClockUsesUtcPlusTwo() = assertEquals("02:00:00", FloatingClock.format(0L))
    @Test fun clockBoundsClampNegative() = assertEquals(0f, FloatingClock.bound(-20f, 100f), 0f)
    @Test fun clockBoundsClampOverflow() = assertEquals(100f, FloatingClock.bound(300f, 100f), 0f)
    @Test fun clockBoundsWorkOnTinyViewport() = assertEquals(0f, FloatingClock.bound(30f, -100f), 0f)
}
