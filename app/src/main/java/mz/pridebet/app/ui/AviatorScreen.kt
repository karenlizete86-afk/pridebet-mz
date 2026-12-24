package mz.pridebet.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mz.pridebet.app.aviator.AviatorEvidence
import mz.pridebet.app.aviator.AviatorUiState
import mz.pridebet.app.ui.theme.*
import java.util.Locale

@Composable
fun AviatorScreen(
    state: AviatorUiState,
    loggedIn: Boolean,
    balance: Double,
    onInitialize: () -> Unit,
    onOpenAccount: () -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).testTag("aviator-screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("AVIATOR", fontWeight = FontWeight.Black, fontSize = 26.sp, color = Color(0xFFFF485F))
                Text("Interface nativa · sem WebView", color = MutedText, fontSize = 11.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("SALDO DA CONTA", color = MutedText, fontSize = 9.sp)
                Text(if (loggedIn) String.format(Locale.ROOT, "%.2f MZN", balance) else "— MZN",
                    color = WhiteText, fontWeight = FontWeight.Bold)
            }
        }
        Surface(color = Color(0xFF2A2014), shape = RoundedCornerShape(14.dp)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("JOGO AINDA NÃO OPERACIONAL", color = BurntOrangeLight, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.testTag("game-unavailable"))
                Text(AviatorEvidence.BLOCK_REASON, color = WhiteText, fontSize = 12.sp)
                Text("O WS do jackpot não será utilizado como se fosse o Aviator.", color = MutedText, fontSize = 11.sp)
            }
        }
        Box(Modifier.fillMaxWidth().height(190.dp).background(CardBg, RoundedCornerShape(20.dp))
            .border(1.dp, Line, RoundedCornerShape(20.dp)), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize().padding(18.dp)) {
                repeat(5) { i ->
                    val y = size.height * i / 4
                    drawLine(Color(0xFF262626), Offset(0f, y), Offset(size.width, y), 1f)
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Rounded.FlightTakeoff, contentDescription = null, tint = Color(0xFF70444A), modifier = Modifier.size(38.dp))
                Text("—", fontSize = 44.sp, color = WhiteText, fontWeight = FontWeight.Bold, modifier = Modifier.testTag("no-multiplier"))
                Text("Sem feed de rondas", fontSize = 12.sp, color = MutedText)
                Text("Nenhum multiplicador é simulado", fontSize = 10.sp, color = MutedText)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(if (state.initialized) "Sessão HTTP recebida · WS não conectado" else "Sessão do jogo", color = WhiteText,
                fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            if (state.providerHost != null) Text("Provedor: ${state.providerHost}", color = MutedText, fontSize = 11.sp)
            if (!loggedIn) Text("Entra na tua conta para iniciar a sessão HTTP do jogo.", color = MutedText, fontSize = 12.sp)
            Button(onClick = if (loggedIn) onInitialize else onOpenAccount,
                enabled = !state.loading,
                modifier = Modifier.fillMaxWidth().testTag("initialize-game"),
                colors = ButtonDefaults.buttonColors(containerColor = BurntOrange)) {
                if (state.loading) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = WhiteText)
                else Text(if (loggedIn) "${if (state.initialized) "Renovar" else "Iniciar"} sessão HTTP" else "Ir para login")
            }
            if (state.error != null) Text(state.error, color = ErrorRed, fontSize = 12.sp)
            Text("Iniciar sessão não faz apostas. O endereço de lançamento e os tokens não são exibidos nem abertos num navegador.",
                color = MutedText, fontSize = 10.sp)
        }
        BetPanel(1)
        BetPanel(2)
        Surface(color = CardBg, shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("Rondas · Minhas apostas · Apostas da sala", color = WhiteText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text("Sem dados confirmados. Os exemplos da captura não são um histórico ao vivo.", color = MutedText, fontSize = 12.sp)
            }
        }
        Text("Apostas apenas manuais quando existir uma integração autenticada e verificável. Sem envio automático, previsões ou repetição de apostas.",
            fontSize = 11.sp, color = MutedText, textAlign = TextAlign.Center)
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun BetPanel(index: Int) {
    var amount by rememberSaveable { mutableStateOf("") }
    var autoCashout by rememberSaveable { mutableStateOf("") }
    Surface(color = CardBg, shape = RoundedCornerShape(18.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Line)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("APOSTA $index", color = WhiteText, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text("BLOQUEADA", color = BurntOrangeLight, fontSize = 10.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = amount, onValueChange = { amount = it.take(12) }, singleLine = true,
                    label = { Text("Valor · MZN", fontSize = 11.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                OutlinedTextField(value = autoCashout, onValueChange = { autoCashout = it.take(8) }, singleLine = true,
                    label = { Text("Auto cashout · x", fontSize = 11.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {}, enabled = AviatorEvidence.CAN_SEND_BETS,
                    modifier = Modifier.weight(1f).testTag("bet-$index")) { Text("Apostar") }
                OutlinedButton(onClick = {}, enabled = AviatorEvidence.CAN_SEND_CASHOUT,
                    modifier = Modifier.weight(1f).testTag("cashout-$index")) { Text("Cashout") }
            }
            Text("Sem ligação autenticada ao jogo. Estes controlos não enviam dinheiro.", color = MutedText, fontSize = 10.sp)
        }
    }
}
