package mz.pridebet.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mz.pridebet.app.data.AppViewModel
import mz.pridebet.app.data.AuthUiState
import mz.pridebet.app.data.HomeUiState
import mz.pridebet.app.ui.theme.BlackBg
import mz.pridebet.app.ui.theme.BurntOrange
import mz.pridebet.app.ui.theme.BurntOrangeLight
import mz.pridebet.app.ui.theme.CardBg
import mz.pridebet.app.ui.theme.CardBg2
import mz.pridebet.app.ui.theme.ErrorRed
import mz.pridebet.app.ui.theme.Line
import mz.pridebet.app.ui.theme.MutedText
import mz.pridebet.app.ui.theme.SuccessGreen
import mz.pridebet.app.ui.theme.WhiteText
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AccountContent(viewModel: AppViewModel) {
    val session = viewModel.session
    val splashDone = viewModel.splashDone

    Surface(modifier = Modifier.fillMaxSize(), color = BlackBg) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF101010), BlackBg, Color(0xFF080808))
                    )
                )
        ) {
            BackgroundGlow()

            AnimatedContent(
                targetState = Triple(splashDone, session != null, session?.accessToken.orEmpty()),
                transitionSpec = {
                    (fadeIn(tween(450)) + slideInVertically(tween(450)) { it / 10 }) togetherWith
                        (fadeOut(tween(250)) + slideOutVertically(tween(250)) { -it / 12 })
                },
                label = "root"
            ) { (isSplashDone, isLoggedIn, _) ->
                when {
                    !isSplashDone -> SplashScreen(onFinished = { viewModel.markSplashDone() })
                    !isLoggedIn -> LoginScreen(
                        state = viewModel.authState,
                        onPhoneChange = viewModel::onPhoneChange,
                        onPasswordChange = viewModel::onPasswordChange,
                        onToggleRemember = viewModel::toggleRememberMe,
                        onLogin = viewModel::login
                    )

                    else -> HomeScreen(
                        state = viewModel.homeState,
                        onRefresh = { viewModel.refreshBalance() },
                        onLogout = { viewModel.logout() }
                    )
                }
            }
        }
    }
}

@Composable
private fun BackgroundGlow() {
    val t by rememberInfiniteTransition(label = "bg").animateFloat(
        initialValue = 0.8f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3500, easing = EaseInOutCubic), RepeatMode.Reverse),
        label = "bgScale"
    )
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(BurntOrange.copy(alpha = 0.20f), Color.Transparent),
                center = Offset(size.width * 0.85f, size.height * 0.12f),
                radius = size.minDimension * 0.55f * t
            ),
            radius = size.minDimension * 0.55f * t,
            center = Offset(size.width * 0.85f, size.height * 0.12f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(BurntOrangeLight.copy(alpha = 0.10f), Color.Transparent),
                center = Offset(size.width * 0.15f, size.height * 0.82f),
                radius = size.minDimension * 0.45f
            ),
            radius = size.minDimension * 0.45f,
            center = Offset(size.width * 0.15f, size.height * 0.82f)
        )
    }
}

@Composable
private fun SplashScreen(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(2200)
        onFinished()
    }
    val infinite = rememberInfiniteTransition(label = "splash")
    val pulse by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(1200, easing = EaseInOutCubic), RepeatMode.Reverse),
        label = "pulse"
    )
    val loader by infinite.animateFloat(
        initialValue = -220f,
        targetValue = 420f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart),
        label = "loader"
    )
    val alpha by animateFloatAsState(targetValue = 1f, animationSpec = tween(700), label = "salpha")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .alpha(alpha),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size((170 * pulse).dp)
                        .background(
                            Brush.radialGradient(
                                listOf(BurntOrange.copy(alpha = 0.25f), Color.Transparent)
                            ),
                            CircleShape
                        )
                )
                Box(
                    modifier = Modifier
                        .size(98.dp)
                        .clip(RoundedCornerShape(30.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF242424), Color(0xFF121212))))
                        .border(1.dp, Color(0xFF3A3A3A), RoundedCornerShape(30.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    FlameLogo(size = 46.dp)
                }
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = buildAnnotatedString {
                    append("Pride")
                    withStyle(SpanStyle(color = BurntOrangeLight)) { append("Bet") }
                },
                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 42.sp),
                color = WhiteText
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "APOSTA COM CONFIANCA",
                color = MutedText,
                fontSize = 12.sp,
                letterSpacing = 2.sp
            )
            Spacer(Modifier.height(28.dp))
            Box(
                modifier = Modifier
                    .width(170.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(Color(0xFF232323))
            ) {
                Box(
                    modifier = Modifier
                        .offset(x = loader.dp)
                        .width(70.dp)
                        .height(4.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Transparent, BurntOrangeLight, Color.Transparent)
                            )
                        )
                )
            }
            Spacer(Modifier.height(18.dp))
            Text("A preparar a tua sessao...", color = Color(0xFF8F8881), fontSize = 12.sp)
        }

        Text(
            text = "MOCAMBIQUE  -  100% KOTLIN",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 10.dp),
            color = Color(0xFF7F7871),
            fontSize = 10.sp,
            letterSpacing = 1.5.sp
        )
    }
}

@Composable
private fun FlameLogo(size: Dp, tint: Color = BurntOrangeLight) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.52f, h * 0.06f)
            cubicTo(w * 0.52f, h * 0.06f, w * 0.30f, h * 0.28f, w * 0.30f, h * 0.48f)
            cubicTo(w * 0.30f, h * 0.58f, w * 0.34f, h * 0.66f, w * 0.42f, h * 0.72f)
            cubicTo(w * 0.40f, h * 0.66f, w * 0.42f, h * 0.58f, w * 0.47f, h * 0.49f)
            cubicTo(w * 0.52f, h * 0.40f, w * 0.60f, h * 0.34f, w * 0.60f, h * 0.34f)
            cubicTo(w * 0.60f, h * 0.34f, w * 0.58f, h * 0.44f, w * 0.64f, h * 0.52f)
            cubicTo(w * 0.70f, h * 0.61f, w * 0.78f, h * 0.66f, w * 0.78f, h * 0.76f)
            cubicTo(w * 0.78f, h * 0.88f, w * 0.67f, h * 0.96f, w * 0.52f, h * 0.96f)
            cubicTo(w * 0.36f, h * 0.96f, w * 0.23f, h * 0.84f, w * 0.23f, h * 0.69f)
            cubicTo(w * 0.23f, h * 0.60f, w * 0.27f, h * 0.52f, w * 0.32f, h * 0.46f)
            cubicTo(w * 0.24f, h * 0.54f, w * 0.18f, h * 0.66f, w * 0.18f, h * 0.78f)
            cubicTo(w * 0.18f, h * 0.98f, w * 0.36f, h * 1.10f, w * 0.58f, h * 1.10f)
            cubicTo(w * 0.76f, h * 1.10f, w * 0.92f, h * 0.96f, w * 0.92f, h * 0.76f)
            cubicTo(w * 0.92f, h * 0.56f, w * 0.76f, h * 0.42f, w * 0.69f, h * 0.30f)
            cubicTo(w * 0.65f, h * 0.22f, w * 0.66f, h * 0.14f, w * 0.66f, h * 0.14f)
            cubicTo(w * 0.66f, h * 0.14f, w * 0.60f, h * 0.12f, w * 0.52f, h * 0.06f)
            close()
        }
        drawPath(path = path, brush = Brush.linearGradient(listOf(Color(0xFFFFB06A), tint)))
        drawPath(path = path, color = Color(0x33FFB06A), style = Stroke(width = w * 0.02f))
    }
}

@Composable
private fun LoginScreen(
    state: AuthUiState,
    onPhoneChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onToggleRemember: () -> Unit,
    onLogin: () -> Unit
) {
    var showPassword by remember { mutableStateOf(false) }
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 22.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(26.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardBg2)
                    .border(1.dp, Line, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) { FlameLogo(size = 20.dp) }
            Spacer(Modifier.width(10.dp))
            Text(
                text = buildAnnotatedString {
                    append("Pride")
                    withStyle(SpanStyle(color = BurntOrangeLight)) { append("Bet") }
                },
                style = MaterialTheme.typography.titleLarge,
                color = WhiteText
            )
        }

        Spacer(Modifier.height(34.dp))
        Text(
            "Bem-vindo de volta",
            style = MaterialTheme.typography.headlineMedium,
            color = WhiteText,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Entra na tua conta para veres o saldo em tempo real.",
            style = MaterialTheme.typography.bodyMedium,
            color = MutedText,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(26.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xCC151515)),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Line)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("Numero de telefone", color = WhiteText, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = state.phone,
                    onValueChange = onPhoneChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("84 XXX XXXX", color = Color(0xFF7E7771)) },
                    leadingIcon = { Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = BurntOrangeLight) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
                    shape = RoundedCornerShape(16.dp),
                    colors = textFieldColors()
                )

                Spacer(Modifier.height(14.dp))
                Text("Senha", color = WhiteText, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = state.password,
                    onValueChange = onPasswordChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("********", color = Color(0xFF7E7771)) },
                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = BurntOrangeLight) },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (showPassword) "Ocultar senha" else "Mostrar senha",
                                tint = MutedText
                            )
                        }
                    },
                    singleLine = true,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { onLogin() }),
                    shape = RoundedCornerShape(16.dp),
                    colors = textFieldColors()
                )

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onToggleRemember) {
                        val dot = if (state.rememberMe) "*" else "o"
                        Text("$dot Lembrar-me", color = if (state.rememberMe) BurntOrangeLight else MutedText, fontSize = 12.sp)
                    }
                    Text("Acesso seguro", color = MutedText, fontSize = 12.sp)
                }

                if (!state.error.isNullOrBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ErrorRed.copy(alpha = 0.10f))
                            .border(1.dp, ErrorRed.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Text(state.error, color = Color(0xFFFFC7C1), fontSize = 12.sp, lineHeight = 17.sp)
                    }
                }

                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = onLogin,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    enabled = !state.isLoading,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BurntOrange,
                        contentColor = Color(0xFF140D08),
                        disabledContainerColor = BurntOrange.copy(alpha = 0.45f),
                        disabledContentColor = Color(0xFF2A1A10)
                    )
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = Color(0xFF140D08)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("A entrar...", fontWeight = FontWeight.Bold)
                    } else {
                        Text("Entrar", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF121212))
                .border(1.dp, Color(0xFF232323), RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(BurntOrange.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = BurntOrangeLight, modifier = Modifier.size(14.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text("Login nativo", color = WhiteText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(2.dp))
                Text(
                    "Sem WebView. A app faz login direto na API e atualiza o saldo automaticamente.",
                    color = MutedText,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            }
        }

        Spacer(Modifier.height(28.dp))
        Text(
            "Dica: se o login falhar por protecao da rede, tenta novamente.",
            color = Color(0xFF8E8882),
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            lineHeight = 16.sp
        )
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun HomeScreen(
    state: HomeUiState,
    onRefresh: () -> Unit,
    onLogout: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "live")
    val livePulse by infinite.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = EaseInOutCubic), RepeatMode.Reverse),
        label = "livePulse"
    )
    val glow by infinite.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(2200, easing = EaseInOutCubic), RepeatMode.Reverse),
        label = "glow"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Spacer(Modifier.height(18.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF2A2A2A), Color(0xFF171717))))
                        .border(1.dp, Line, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = state.displayName.trim().firstOrNull()?.uppercase() ?: "P",
                        color = BurntOrangeLight,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Bem-vindo,", color = MutedText, fontSize = 12.sp)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = state.displayName.ifBlank { "Jogador" },
                        color = WhiteText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            IconButton(
                onClick = onLogout,
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF141414))
                    .border(1.dp, Line, RoundedCornerShape(14.dp))
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = "Sair",
                    tint = MutedText
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF313131))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(Color(0xFF1D1D1D), Color(0xFF121212))))
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 30.dp, y = (-30).dp)
                        .size((170 * glow).dp)
                        .background(
                            Brush.radialGradient(
                                listOf(BurntOrange.copy(alpha = 0.28f), Color.Transparent)
                            ),
                            CircleShape
                        )
                )

                Column(modifier = Modifier.padding(22.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Saldo disponivel", color = MutedText, fontSize = 13.sp)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(SuccessGreen.copy(alpha = 0.10f))
                                .border(1.dp, SuccessGreen.copy(alpha = 0.18f), RoundedCornerShape(99.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .alpha(livePulse)
                                    .background(SuccessGreen, CircleShape)
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = if (state.isLive) "AO VIVO" else "A ATUALIZAR",
                                color = Color(0xFFBDECC3),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.8.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(18.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = formatMzn(state.balance),
                            color = WhiteText,
                            fontSize = 42.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 44.sp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "MT",
                            color = Color(0xFFD8D0C9),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }

                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatUpdatedAt(state.lastUpdatedMillis),
                            color = MutedText,
                            fontSize = 11.sp
                        )
                        Text(
                            text = if (state.isRefreshing) "Atualizando..." else "Sessao ativa",
                            color = if (state.isRefreshing) BurntOrangeLight else SuccessGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        if (!state.error.isNullOrBlank()) {
            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(ErrorRed.copy(alpha = 0.10f))
                    .border(1.dp, ErrorRed.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Text(state.error, color = Color(0xFFFFC7C1), fontSize = 12.sp, lineHeight = 17.sp)
            }
        }

        Spacer(Modifier.height(18.dp))
        Button(
            onClick = onRefresh,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled = !state.isRefreshing,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF181818),
                contentColor = WhiteText,
                disabledContainerColor = Color(0xFF141414),
                disabledContentColor = MutedText
            ),
            border = androidx.compose.foundation.BorderStroke(1.dp, Line)
        ) {
            if (state.isRefreshing) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = BurntOrangeLight)
            } else {
                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = BurntOrangeLight)
            }
            Spacer(Modifier.width(10.dp))
            Text(if (state.isRefreshing) "Atualizando saldo..." else "Atualizar saldo", fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131313)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF252525))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("Conta segura", color = WhiteText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Text(
                    "O teu saldo e atualizado automaticamente a cada poucos segundos enquanto a sessao estiver ativa.",
                    color = MutedText,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
                Spacer(Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(BurntOrange.copy(alpha = 0.08f))
                        .border(1.dp, BurntOrange.copy(alpha = 0.18f), RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "Telefone: ${maskPhone(state.phone)}",
                        color = Color(0xFFEBDDD2),
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(26.dp))
        Text(
            text = "PrideBet  -  sessao nativa segura",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            color = Color(0xFF7D7771),
            fontSize = 11.sp
        )
        Spacer(Modifier.height(10.dp))
    }
}

private fun formatMzn(value: Double): String {
    val nf = NumberFormat.getNumberInstance(Locale("pt", "MZ"))
    nf.minimumFractionDigits = 2
    nf.maximumFractionDigits = 2
    return nf.format(value)
}

private fun formatUpdatedAt(lastUpdatedMillis: Long?): String {
    if (lastUpdatedMillis == null) return "Aguardando atualizacao..."
    val fmt = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    return "Atualizado as ${fmt.format(Date(lastUpdatedMillis))}"
}

private fun maskPhone(phone: String): String {
    val digits = phone.filter { it.isDigit() }
    if (digits.length < 6) return phone.ifBlank { "--" }
    val tail = digits.takeLast(4)
    return "**** **** $tail"
}

@Composable
private fun textFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = WhiteText,
    unfocusedTextColor = WhiteText,
    focusedContainerColor = Color(0xFF121212),
    unfocusedContainerColor = Color(0xFF121212),
    focusedBorderColor = BurntOrange,
    unfocusedBorderColor = Color(0xFF313131),
    cursorColor = BurntOrangeLight,
    focusedLeadingIconColor = BurntOrangeLight,
    unfocusedLeadingIconColor = BurntOrangeLight,
    focusedPlaceholderColor = Color(0xFF7E7771),
    unfocusedPlaceholderColor = Color(0xFF7E7771)
)
