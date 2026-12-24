package mz.pridebet.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel as composeViewModel
import kotlinx.coroutines.delay
import mz.pridebet.app.aviator.AviatorViewModel
import mz.pridebet.app.aviator.FloatingClock
import mz.pridebet.app.data.AppViewModel
import mz.pridebet.app.ui.theme.*
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrideBetApp(viewModel: AppViewModel) {
    var menuOpen by remember { mutableStateOf(false) }
    var aviatorOpen by rememberSaveable { mutableStateOf(false) }
    var clockVisible by rememberSaveable { mutableStateOf(false) }
    val aviator: AviatorViewModel = composeViewModel()
    val token = viewModel.session?.accessToken.orEmpty()
    // Invalidate game state immediately when account identity/session changes, including logout.
    LaunchedEffect(token) { aviator.clearSession() }
    BackHandler(enabled = aviatorOpen) { aviatorOpen = false }

    Scaffold(
        containerColor = BlackBg,
        topBar = {
            if (viewModel.splashDone) {
                TopAppBar(
                    title = { Text(if (aviatorOpen) "Aviator" else "PrideBet", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        Box {
                            IconButton(onClick = { menuOpen = true }, modifier = Modifier.testTag("main-menu")) {
                                Icon(Icons.Rounded.Menu, contentDescription = "Abrir opções")
                            }
                            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                DropdownMenuItem(text = { Text("1 - Aviator") }, onClick = {
                                    menuOpen = false; aviatorOpen = true
                                }, modifier = Modifier.testTag("menu-aviator"))
                                DropdownMenuItem(text = { Text("2 - Horário Flutuante") }, onClick = {
                                    menuOpen = false; clockVisible = !clockVisible
                                }, modifier = Modifier.testTag("menu-clock"))
                            }
                        }
                    },
                    actions = {
                        if (aviatorOpen) IconButton(onClick = { aviatorOpen = false }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar à conta")
                        }
                        Text("KOTLIN", fontSize = 10.sp, color = BurntOrangeLight, modifier = Modifier.padding(end = 16.dp))
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = BlackBg, titleContentColor = WhiteText,
                        navigationIconContentColor = WhiteText, actionIconContentColor = WhiteText)
                )
            }
        }
    ) { padding ->
        BoxWithConstraints(Modifier.fillMaxSize().padding(padding)) {
            if (aviatorOpen && viewModel.splashDone) {
                AviatorScreen(
                    state = aviator.state,
                    loggedIn = token.isNotBlank(),
                    balance = viewModel.homeState.balance,
                    onInitialize = { aviator.initialize(token) },
                    onOpenAccount = { aviatorOpen = false }
                )
            } else {
                AccountContent(viewModel)
            }
            if (clockVisible && viewModel.splashDone) {
                FloatingClockCard(maxWidth = maxWidth, maxHeight = maxHeight, onClose = { clockVisible = false })
            }
        }
    }
}

@Composable
private fun FloatingClockCard(
    maxWidth: androidx.compose.ui.unit.Dp,
    maxHeight: androidx.compose.ui.unit.Dp,
    onClose: () -> Unit
) {
    val density = LocalDensity.current
    val maxX = with(density) { (maxWidth - 192.dp).toPx() }.coerceAtLeast(0f)
    val maxY = with(density) { (maxHeight - 100.dp).toPx() }.coerceAtLeast(0f)
    var x by rememberSaveable { mutableFloatStateOf(maxX) }
    var y by rememberSaveable { mutableFloatStateOf(12f) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) { while (true) { now = System.currentTimeMillis(); delay(1000) } }

    Surface(
        modifier = Modifier
            .offset { IntOffset(FloatingClock.bound(x, maxX).roundToInt(), FloatingClock.bound(y, maxY).roundToInt()) }
            .width(192.dp).height(100.dp).testTag("floating-clock")
            .pointerInput(maxX, maxY) {
                detectDragGestures { change, delta ->
                    change.consume()
                    x = FloatingClock.bound(x + delta.x, maxX)
                    y = FloatingClock.bound(y + delta.y, maxY)
                }
            },
        color = CardBg2,
        shape = RoundedCornerShape(18.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BurntOrange),
        shadowElevation = 12.dp
    ) {
        Column(Modifier.padding(horizontal = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("MAPUTO · ARRASTAR", fontSize = 9.sp, color = BurntOrangeLight, modifier = Modifier.weight(1f))
                IconButton(onClick = onClose, modifier = Modifier.size(48.dp).testTag("close-clock")) {
                    Text("×", color = WhiteText, fontSize = 24.sp)
                }
            }
            Text(FloatingClock.format(now), fontSize = 25.sp, fontWeight = FontWeight.Bold, color = WhiteText)
            Text("Hora local · sem previsões", fontSize = 9.sp, color = MutedText)
        }
    }
}
