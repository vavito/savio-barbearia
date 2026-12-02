package br.com.saviobarbearia.agenda.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import br.com.saviobarbearia.BuildConfig
import br.com.saviobarbearia.R
import br.com.saviobarbearia.core.ui.theme.BarbeariaSpacing
import br.com.saviobarbearia.core.ui.theme.MotionTokens
import br.com.saviobarbearia.diagnostics.ui.CedarPreviewButton
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.launch

private enum class Tab(val title: String, val icon: Int, val accessibilityLabel: String = title) {
    Today("Hoje", R.drawable.nav_home),
    Agenda("Agenda", R.drawable.nav_calendar),
    Alerts("Avisos", R.drawable.nav_settings, "Configurações de avisos"),
}
private data class Appointment(val name: String, val time: String, val service: String, val status: String) {
    val free get() = status == "Livre"
    val cancelled get() = status == "Cancelado"
}
private val appointments = listOf(
    Appointment("Pedro", "14:30", "Corte", "Confirmado"),
    Appointment("Lucas", "15:00", "Corte e barba", "Confirmado"),
    Appointment("Horário livre", "15:30", "Disponível para marcação", "Livre"),
    Appointment("Rafael", "16:00", "Atendimento cancelado", "Cancelado"),
)
private val sampleDay = LocalDate.of(2026, 11, 18)
private val dateFormat = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.forLanguageTag("pt-BR"))
private val LocalReducedMotion = compositionLocalOf { false }

@OptIn(ExperimentalSharedTransitionApi::class)
private data class AppointmentMotion(
    val shared: SharedTransitionScope,
    val visibility: AnimatedVisibilityScope,
    val origin: Tab,
    val returning: Boolean,
)

@OptIn(ExperimentalSharedTransitionApi::class)
private val LocalAppointmentMotion = compositionLocalOf<AppointmentMotion?> { null }

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun appointmentMotion(entry: Appointment, field: String): Modifier {
    val motion = LocalAppointmentMotion.current ?: return Modifier
    if (LocalReducedMotion.current || entry.free) return Modifier
    return with(motion.shared) {
        Modifier.sharedBounds(
            sharedContentState = rememberSharedContentState(Triple(motion.origin, entry.time, field)),
            animatedVisibilityScope = motion.visibility,
            boundsTransform = { _, _ ->
                if (motion.returning) tween(MotionTokens.Back, easing = MotionTokens.Exit)
                else tween(MotionTokens.Medium, easing = MotionTokens.Enter)
            },
        )
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun AgendaPrototype(onDiagnostics: () -> Unit) {
    var tab by rememberSaveable { mutableStateOf(Tab.Today) }
    var selected by rememberSaveable { mutableIntStateOf(-1) }
    var day by rememberSaveable { mutableLongStateOf(sampleDay.toEpochDay()) }
    var reduced by rememberSaveable { mutableStateOf(false) }
    val page = if (selected >= 0) selected + Tab.entries.size else tab.ordinal
    val stateHolder = rememberSaveableStateHolder()
    val slideOffset = with(LocalDensity.current) { 8.dp.roundToPx() }
    BackHandler(selected >= 0 || tab != Tab.Today) {
        if (selected >= 0) selected = -1 else tab = Tab.Today
    }
    CompositionLocalProvider(LocalReducedMotion provides reduced) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                Surface {
                    BoxWithConstraints(
                        Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars).padding(8.dp),
                    ) {
                    val gap = 4.dp
                    val tabWidth = (maxWidth - gap * (Tab.entries.size - 1)) / Tab.entries.size
                    if (!reduced) {
                        val indicatorOffset by animateDpAsState(
                            (tabWidth + gap) * tab.ordinal, MotionTokens.softSpring(), label = "Posição da aba",
                        )
                        Box(
                            Modifier.offset(x = indicatorOffset).width(tabWidth).height(48.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.medium),
                        )
                    }
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Tab.entries.forEach { item ->
                            val active = item == tab
                            val background by animateColorAsState(
                                if (active) MaterialTheme.colorScheme.primaryContainer else androidx.compose.ui.graphics.Color.Transparent,
                                animationSpec = MotionTokens.fade(MotionTokens.Medium),
                                label = "Indicador da aba",
                            )
                            val tint by animateColorAsState(
                                if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                animationSpec = MotionTokens.fade(MotionTokens.Instant),
                                label = "Cor do ícone",
                            )
                            Box(
                                Modifier.weight(1f).heightIn(min = 48.dp)
                                    .clip(MaterialTheme.shapes.medium).then(if (reduced) Modifier.background(background) else Modifier)
                                    .selectable(active, role = Role.Tab, onClick = { tab = item; selected = -1 }),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(painterResource(item.icon), item.accessibilityLabel, Modifier.size(22.dp), tint = tint)
                            }
                        }
                    }
                    }
                }
            },
        ) { padding ->
            SharedTransitionLayout(Modifier.padding(padding).fillMaxSize()) {
            val sharedScope = this
            AnimatedContent(
                targetState = page,
                modifier = Modifier.fillMaxSize(),
                label = "Navegação",
                transitionSpec = {
                    val intoDetail = targetState >= Tab.entries.size
                    val outOfDetail = initialState >= Tab.entries.size
                    when {
                        intoDetail || outOfDetail -> {
                            val duration = if (outOfDetail) MotionTokens.Back else MotionTokens.Medium
                            val curve = if (outOfDetail) MotionTokens.Exit else MotionTokens.Enter
                            if (reduced) fadeIn(tween(duration, easing = curve)) togetherWith fadeOut(tween(duration, easing = curve))
                            else if (outOfDetail) {
                                (fadeIn(tween(duration, easing = curve)) + slideInHorizontally(tween(duration, easing = curve)) { -it / 5 }) togetherWith
                                    slideOutHorizontally(tween(duration, easing = curve)) { it }
                            } else {
                                slideInHorizontally(tween(duration, easing = curve)) { it } togetherWith
                                    (fadeOut(tween(duration, easing = curve)) + slideOutHorizontally(tween(duration, easing = curve)) { -it / 5 })
                            }
                        }
                        else -> {
                            val entry = tween<Float>(MotionTokens.Short, MotionTokens.Instant, MotionTokens.Enter)
                            val fade = fadeIn(entry)
                            (if (reduced) fade else fade + slideInVertically(
                                tween(MotionTokens.Short, MotionTokens.Instant, MotionTokens.Enter),
                            ) { slideOffset }) togetherWith fadeOut(tween(MotionTokens.Instant, easing = MotionTokens.Exit))
                        }
                    }
                },
            ) { route ->
                stateHolder.SaveableStateProvider(route) {
                    val origin = Tab.entries.getOrNull(route) ?: tab
                    val motion = AppointmentMotion(sharedScope, this, origin, selected < 0)
                    CompositionLocalProvider(LocalAppointmentMotion provides motion) {
                    Column(
                        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
                            .verticalScroll(rememberScrollState()).padding(horizontal = BarbeariaSpacing.screenHorizontal)
                            .padding(top = 8.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(BarbeariaSpacing.section),
                    ) {
                        when (route) {
                            Tab.Today.ordinal -> TodayScreen({ selected = it }, { tab = Tab.Agenda })
                            Tab.Agenda.ordinal -> AgendaScreen(LocalDate.ofEpochDay(day), { day = it.toEpochDay() }, { selected = it })
                            Tab.Alerts.ordinal -> AlertsScreen(reduced, { reduced = it }, onDiagnostics)
                            else -> DetailScreen(appointments[route - Tab.entries.size], tab.title) { selected = -1 }
                        }
                    }
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun Header(title: String, logo: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().heightIn(min = 76.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("SÁVIO  /  BARBEARIA", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold,
                color = colors.onSurfaceVariant)
            Text(title, style = MaterialTheme.typography.headlineMedium)
        }
        if (logo) Image(painterResource(R.drawable.ic_savio_brand_mark), "Logo Sávio Barbearia",
            Modifier.size(56.dp), contentScale = ContentScale.Fit)
    }
}

@Composable
private fun Panel(modifier: Modifier = Modifier, color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.surface,
                  padding: Dp = 12.dp, content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, color = color) {
        Column(Modifier.padding(padding), content = content)
    }
}

@Composable
private fun Modifier.reveal(offset: Dp, index: Int = 0): Modifier {
    val reduced = LocalReducedMotion.current
    val density = LocalDensity.current
    var ready by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { ready = true }
    val progress by animateFloatAsState(
        if (ready) 1f else 0f,
        tween(MotionTokens.Short, index * MotionTokens.Stagger, MotionTokens.Standard),
        label = "Entrada de conteúdo",
    )
    return graphicsLayer {
        alpha = progress
        translationY = if (reduced) 0f else with(density) { offset.toPx() } * (1f - progress)
    }
}

@Composable
private fun Modifier.pressAction(scale: Float, onClick: () -> Unit): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val reduced = LocalReducedMotion.current
    val progress by animateFloatAsState(
        if (pressed) 1f else 0f,
        if (pressed || reduced) MotionTokens.fade(if (pressed) MotionTokens.Instant else MotionTokens.Medium)
        else MotionTokens.softSpring(), label = "Toque",
    )
    return graphicsLayer {
        if (reduced) alpha = 1f - 0.15f * progress
        else { scaleX = 1f + (scale - 1f) * progress; scaleY = scaleX }
    }.clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick)
}

@Composable
private fun TodayScreen(onDetail: (Int) -> Unit, onAgenda: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Header("Hoje", logo = true)
    Text(sampleDay.format(dateFormat).uppercase(), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
    Panel(
        Modifier.clip(MaterialTheme.shapes.medium).pressAction(MotionTokens.CardPressedScale) { onDetail(0) },
        color = colors.primary, padding = 22.dp,
    ) {
        Text("PRÓXIMO  /  CONFIRMADO", color = colors.onPrimary, style = MaterialTheme.typography.labelSmall)
        Spacer(Modifier.height(7.dp))
        Text("Pedro", appointmentMotion(appointments[0], "name"), color = colors.onPrimary, fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Text("14:30", appointmentMotion(appointments[0], "time"), color = colors.onPrimary, fontSize = 64.sp, lineHeight = 80.sp, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Corte · 30 min", Modifier.weight(1f), color = colors.onPrimary)
            Surface(color = colors.surface, shape = RoundedCornerShape(100.dp)) {
                Text("Em 15 min", Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    color = colors.primary, style = MaterialTheme.typography.labelSmall)
            }
        }
        Spacer(Modifier.height(7.dp))
        Text("Ver detalhes  →", color = colors.onPrimary, style = MaterialTheme.typography.labelLarge)
    }
    DismissibleCancellation {
    Column(verticalArrangement = Arrangement.spacedBy(BarbeariaSpacing.section)) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text("A seguir", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        Text("Ver agenda →", Modifier.clickable(onClick = onAgenda).padding(vertical = 8.dp),
            style = MaterialTheme.typography.labelLarge, color = colors.primary)
    }
    Panel {
        appointments.drop(1).forEachIndexed { index, entry ->
            if (index > 0) HorizontalDivider()
            Box(Modifier.reveal(12.dp, index)) {
                AppointmentRow(entry, compact = true, onClick = { onDetail(index + 1) })
            }
        }
    }
    }
    }
}

private const val SampleCancellationId = "sample-cancellation-2026-11-18-1408"
private const val DismissDistanceFraction = 0.35f
private const val DismissVelocityDpPerSecond = 1000f

@Composable
private fun DismissibleCancellation(following: @Composable () -> Unit) {
    val reduced = LocalReducedMotion.current
    val context = LocalContext.current
    val view = LocalView.current
    val velocityThreshold = with(LocalDensity.current) { DismissVelocityDpPerSecond.dp.toPx() }
    val preferences = remember(context) { context.getSharedPreferences("dismissed_notices", 0) }
    val colors = MaterialTheme.colorScheme
    var visible by remember { mutableStateOf(!preferences.getBoolean(SampleCancellationId, false)) }
    var busy by remember { mutableStateOf(false) }
    var width by remember { mutableIntStateOf(0) }
    var distance by remember { mutableFloatStateOf(0f) }
    var opacity by remember { mutableFloatStateOf(1f) }
    val followingAlpha = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    fun dismiss(): Boolean {
        if (busy || !visible) return false
        busy = true
        preferences.edit().putBoolean(SampleCancellationId, true).apply()
        scope.launch {
            val startX = distance
            val startAlpha = opacity
            Animatable(0f).animateTo(1f, tween(MotionTokens.Short, easing = MotionTokens.Exit)) {
                if (!reduced) distance = startX + (width * 1.15f - startX) * value
                opacity = startAlpha * (1f - value)
            }
            if (reduced) {
                followingAlpha.animateTo(0f, MotionTokens.fade(MotionTokens.Instant))
                visible = false
                followingAlpha.animateTo(1f, MotionTokens.fade(MotionTokens.Instant))
            } else {
                visible = false
            }
            view.announceForAccessibility("Aviso removido")
        }
        return true
    }

    Column(Modifier.fillMaxWidth().clipToBounds()) {
        AnimatedVisibility(
            visible = visible,
            enter = EnterTransition.None,
            exit = if (reduced) ExitTransition.None else shrinkVertically(MotionTokens.fade(MotionTokens.Short)),
        ) {
            Column {
                Panel(
                    Modifier.onSizeChanged { width = it.width }
                        .graphicsLayer {
                            translationX = if (reduced) 0f else distance
                            alpha = opacity
                        }
                        .semantics {
                            if (!busy) customActions = listOf(CustomAccessibilityAction("Limpar aviso", ::dismiss))
                        }
                        .draggable(
                            state = rememberDraggableState { delta ->
                                distance = (distance + delta).coerceIn(0f, width.toFloat())
                            },
                            orientation = Orientation.Horizontal,
                            enabled = !busy,
                            onDragStopped = { velocity ->
                                if (distance > 0 && (distance >= width * DismissDistanceFraction || velocity >= velocityThreshold)) {
                                    dismiss()
                                } else if (distance > 0) {
                                    busy = true
                                    if (reduced) distance = 0f
                                    else Animatable(distance).animateTo(0f, MotionTokens.softSpring()) { distance = value }
                                    busy = false
                                }
                            },
                        ),
                    color = colors.errorContainer,
                ) {
                    Text("CANCELAMENTO • 14:08", style = MaterialTheme.typography.labelSmall, color = colors.onErrorContainer)
                    Text("Rafael, às 16:00, cancelou o atendimento.", color = colors.onErrorContainer)
                }
                Spacer(Modifier.height(BarbeariaSpacing.section))
            }
        }
        Box(Modifier.graphicsLayer { alpha = followingAlpha.value }) { following() }
    }
}

@Composable
private fun AppointmentRow(entry: Appointment, compact: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val click = if (entry.free) Modifier else Modifier.pressAction(MotionTokens.CardPressedScale, onClick)
    Row(click.fillMaxWidth().heightIn(min = if (compact) 52.dp else 56.dp).padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(entry.time, Modifier.widthIn(min = 62.dp).then(appointmentMotion(entry, "time")), fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
        Column(Modifier.weight(1f)) {
            Text(entry.name, appointmentMotion(entry, "name"), fontWeight = FontWeight.SemiBold)
            Text(if (compact && entry.status == "Confirmado") "${entry.service} · Confirmado" else entry.service,
                style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            if (!compact) Text(entry.status, style = MaterialTheme.typography.bodySmall,
                color = if (entry.cancelled) colors.error else colors.primary)
        }
        if (!entry.free) Text("›", color = colors.primary, fontSize = 26.sp)
    }
}

@Composable
private fun AgendaScreen(day: LocalDate, onDay: (LocalDate) -> Unit, onDetail: (Int) -> Unit) {
    Header("Agenda")
    val colors = MaterialTheme.colorScheme
    val monday = day.minusDays(day.dayOfWeek.value.toLong() - 1)
    val month = day.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("pt-BR")))
    Panel {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(month.replaceFirstChar { it.uppercase() }, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = { onDay(day.minusWeeks(1)) }) { Text("‹") }
            TextButton(onClick = { onDay(day.plusWeeks(1)) }) { Text("›") }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf("Seg", "Ter", "Qua", "Qui", "Sex").forEachIndexed { i, label ->
                val date = monday.plusDays(i.toLong())
                val active = date == day
                val color by animateColorAsState(
                    if (active) colors.primary else colors.surface,
                    animationSpec = MotionTokens.fade(MotionTokens.Instant), label = "Dia selecionado",
                )
                Column(Modifier.weight(1f).clip(MaterialTheme.shapes.small).background(color)
                    .selectable(active, role = Role.Tab) { onDay(date) }.padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(label, color = if (active) colors.onPrimary else colors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                    Text(date.dayOfMonth.toString(), color = if (active) colors.onPrimary else colors.onSurface,
                        fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
    Text(day.format(dateFormat).replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.titleMedium)
    val reduced = LocalReducedMotion.current
    val slideOffset = with(LocalDensity.current) { 8.dp.roundToPx() }
    AnimatedContent(day, label = "Atendimentos do dia", transitionSpec = {
        val fade = fadeIn(tween(MotionTokens.Short, MotionTokens.Instant, MotionTokens.Standard))
        (if (reduced) fade else fade + slideInVertically(tween(MotionTokens.Short, MotionTokens.Instant, MotionTokens.Standard)) { slideOffset }) togetherWith
            fadeOut(MotionTokens.fade(MotionTokens.Instant))
    }) { date ->
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (date == sampleDay) appointments.forEachIndexed { i, entry ->
                Panel(Modifier.reveal(12.dp, i)) { AppointmentRow(entry, compact = false, onClick = { onDetail(i) }) }
            } else Panel { Text("Sem atendimentos de exemplo para este dia.") }
        }
    }
    if (day == sampleDay) Text("Atualizada às 14:15 • horários em 24 horas",
        style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
}

@Composable
private fun DetailScreen(entry: Appointment, origin: String, onBack: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Text("‹  $origin", Modifier.clickable(onClick = onBack).padding(vertical = 12.dp),
        color = colors.primary, style = MaterialTheme.typography.labelLarge)
    Text("Atendimento", style = MaterialTheme.typography.headlineMedium)
    Panel(padding = 20.dp) {
        Surface(color = if (entry.cancelled) colors.errorContainer else colors.primaryContainer, shape = RoundedCornerShape(100.dp)) {
            Text(entry.status, Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                color = if (entry.cancelled) colors.onErrorContainer else colors.primary, style = MaterialTheme.typography.labelSmall)
        }
        Spacer(Modifier.height(8.dp))
        Text(entry.name, appointmentMotion(entry, "name"), fontSize = 34.sp, lineHeight = 46.sp, fontWeight = FontWeight.Bold)
        Text(entry.service, style = MaterialTheme.typography.bodyLarge, color = colors.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(entry.time, appointmentMotion(entry, "time"), fontSize = 44.sp, lineHeight = 59.sp, fontWeight = FontWeight.Bold)
            if (entry == appointments[0]) Text("Em 15 min", color = colors.primary, style = MaterialTheme.typography.labelLarge)
        }
    }
    Panel(padding = 16.dp) {
        val end = java.time.LocalTime.parse(entry.time).plusMinutes(30)
        listOf("DATA" to sampleDay.format(dateFormat).replaceFirstChar { it.uppercase() },
            "HORÁRIO" to "${entry.time}–$end · 30 min", "SITUAÇÃO" to entry.status).forEachIndexed { i, (label, value) ->
            if (i > 0) HorizontalDivider(Modifier.padding(vertical = 8.dp))
            Text(label, color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
            Text(value)
        }
    }
    Text("AÇÕES FUTURAS", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.weight(1f)) { Text("Reagendar") }
        OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.weight(1f)) { Text("Cancelar") }
    }
}

@Composable
private fun AlertsScreen(reduced: Boolean, onReduced: (Boolean) -> Unit, onDiagnostics: () -> Unit) {
    var newBookings by rememberSaveable { mutableStateOf(true) }
    var cancellations by rememberSaveable { mutableStateOf(true) }
    var reminders by rememberSaveable { mutableStateOf(true) }
    var advance by rememberSaveable { mutableStateOf(true) }
    val colors = MaterialTheme.colorScheme
    Header("Avisos por voz")
    Text("Português brasileiro • voz Cedar", color = colors.onSurfaceVariant)
    Panel(padding = 14.dp) {
        AlertSwitch("Novas marcações", "Ao entrar um novo atendimento", newBookings) { newBookings = it }
        HorizontalDivider()
        AlertSwitch("Cancelamentos", "Quando o cliente cancelar", cancellations) { cancellations = it }
        HorizontalDivider()
        AlertSwitch("Lembretes", "Antes de cada atendimento", reminders) { reminders = it }
    }
    Text("ANTECEDÊNCIA DO LEMBRETE", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
    Panel(Modifier.clip(MaterialTheme.shapes.medium).selectable(advance && reminders, enabled = reminders,
        role = Role.Checkbox) { advance = !advance }) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("5 minutos antes", Modifier.weight(1f))
            if (advance && reminders) Text("Selecionado ✓", color = colors.primary, style = MaterialTheme.typography.labelSmall)
        }
    }
    var position by remember { mutableIntStateOf(-1) }
    CedarPreviewButton(modifier = Modifier.fillMaxWidth(), label = "Ouvir teste", filled = true,
        onPlaybackPosition = { position = it })
    Panel {
        Text("PRÉVIA DO AVISO", color = colors.primary, style = MaterialTheme.typography.labelSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
            MotionTokens.CedarNotePositions.forEach { start ->
                val elapsed = position - start
                val progress = when (elapsed) {
                    in 0 until MotionTokens.Instant -> MotionTokens.Standard.transform(elapsed.toFloat() / MotionTokens.Instant)
                    in MotionTokens.Instant until MotionTokens.Short -> 1f - MotionTokens.Standard.transform((elapsed - MotionTokens.Instant).toFloat() / MotionTokens.Instant)
                    else -> 0f
                }
                Text("♪", Modifier.graphicsLayer {
                    if (reduced) alpha = 0.6f + 0.4f * progress
                    else { scaleX = 1f + (MotionTokens.VoiceNoteScale - 1f) * progress; scaleY = scaleX }
                }, color = colors.primary, style = MaterialTheme.typography.labelLarge)
            }
            Text("→ pausa curta → fala", style = MaterialTheme.typography.labelLarge)
        }
        val speechAlpha by animateFloatAsState(
            if (position < 0 || position >= MotionTokens.CedarSpeechPosition) 1f else 0.6f,
            MotionTokens.fade(MotionTokens.Short), label = "Destaque da fala",
        )
        Text("“Faala jogador. Seu próximo cliente é o Pedro. O corte está marcado para as duas e meia da tarde.”",
            Modifier.graphicsLayer { alpha = speechAlpha })
    }
    if (BuildConfig.DEBUG) {
        AlertSwitch("Movimento reduzido", "Usar transições por opacidade", reduced, onReduced)
        TextButton(onClick = onDiagnostics) { Text("Diagnóstico do aparelho") }
    }
}

@Composable
private fun AlertSwitch(title: String, description: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 54.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

