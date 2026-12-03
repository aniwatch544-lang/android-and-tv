package com.anilili.ui.home

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.anilili.data.AppGraph
import com.anilili.data.auth.AccountService
import com.anilili.data.library.HistoryEntry
import com.anilili.data.library.LibraryStore
import com.anilili.data.model.Media
import com.anilili.data.settings.GlassSection
import com.anilili.data.settings.SettingsStore
import com.anilili.diagnostics.DiagnosticTrigger
import com.anilili.diagnostics.DiagnosticsLog
import com.anilili.diagnostics.DiagnosticsShareManager
import com.anilili.ui.UiState
import com.anilili.ui.adaptive.CaptionedCardShape
import com.anilili.ui.adaptive.LocalAppDeviceProfile
import com.anilili.ui.adaptive.OnTvRefreshRequest
import com.anilili.ui.adaptive.TvFocusTarget
import com.anilili.ui.adaptive.TvRefreshRequest
import com.anilili.ui.adaptive.focusFill
import com.anilili.ui.adaptive.focusHighlight
import com.anilili.ui.adaptive.rememberFocusFill
import com.anilili.ui.components.AnililiWordmark
import com.anilili.ui.components.AnimeCard
import com.anilili.ui.components.AppChromeListBottomGap
import com.anilili.ui.components.CardCornerAction
import com.anilili.ui.components.ContinueWatchingActionsDialog
import com.anilili.ui.components.ErrorBox
import com.anilili.ui.components.LoadingBox
import com.anilili.ui.components.LocalAppChromeBottomInset
import com.anilili.ui.components.PullRefreshContainer
import com.anilili.ui.components.ScrollAwareTopBar
import com.anilili.ui.components.SeriesLogo
import com.anilili.ui.components.ShrinkingTitle
import com.anilili.ui.components.TvTopNavigationHeight
import com.anilili.ui.components.backdropBlur
import com.anilili.ui.components.backdropBlurAvailable
import com.anilili.ui.components.chromeFade
import com.anilili.ui.components.glassEnabled
import com.anilili.ui.components.wideHeroArtwork
import com.anilili.ui.dialogs.MidnightConfirmDialog
import com.anilili.ui.search.SearchViewModel
import com.anilili.ui.theme.appCanvas
import com.anilili.ui.theme.appCanvasFade
import com.anilili.ui.theme.canvasColor
import com.anilili.ui.tour.RegisterTourScroller
import com.anilili.ui.tour.StartWhatsNewTourWhenSettled
import com.anilili.ui.tour.TourTarget
import com.anilili.ui.tour.tourTarget
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val HERO_AUTO_ADVANCE_MS = 7_000L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onAnimeClick: (Int) -> Unit,
    onWatchNow: (Int) -> Unit,
    onResume: (HistoryEntry) -> Unit,
    onOpenDetails: (HistoryEntry) -> Unit,
    onSearchClick: () -> Unit,
    onScheduleClick: () -> Unit,
    onGenreClick: (String?) -> Unit,
    onNotificationsClick: () -> Unit,
    tvPrimaryFocusTarget: TvFocusTarget? = null,
    /** Raised by a hold on the television's Home tab; a phone refreshes by pulling instead. */
    tvRefreshRequest: TvRefreshRequest? = null,
    modifier: Modifier = Modifier,
    vm: HomeViewModel = viewModel(),
) {
    OnTvRefreshRequest(tvRefreshRequest) { vm.refresh() }
    val state by vm.state.collectAsState()
    val isRefreshing by vm.isRefreshing.collectAsState()
    val loadingMore by vm.loadingMore.collectAsState()
    val exhausted by vm.exhausted.collectAsState()
    val personal by vm.personal.collectAsState()
    // The ViewModel's copy, not the store's: Home is where a title whose next episode is still a day
    // away steps aside, and the two screens that draw this row take it from here.
    val history by vm.continueWatching.collectAsState()
    val device = LocalAppDeviceProfile.current
    val storedLayout by SettingsStore.homeLayout.collectAsState()
    val layout = remember(storedLayout, device.isTv) { HomeLayout.decode(storedLayout, device.isTv) }
    var arranging by rememberSaveable { mutableStateOf(false) }
    if (arranging) HomeLayoutDialog(onDismiss = { arranging = false })
    val context = LocalContext.current
    val diagnosticsScope = rememberCoroutineScope()
    var slowStartup by remember { mutableStateOf(false) }
    var diagnosticsMessage by remember { mutableStateOf<String?>(null) }

    // Continue Watching lives on this screen, and the account was only consulted in
    // MainActivity.onStart — so a device left running showed progress from the moment it was
    // last launched. Finish an episode on the phone and the television, still foregrounded on
    // Home, kept offering the episode before it until the app was restarted. Coming back to Home
    // is the moment the viewer expects the row to be current. The 30s throttle inside the store
    // absorbs both the repeat at cold start and any rapid tab-switching.
    LaunchedEffect(Unit) { LibraryStore.refreshRemoteLibrary() }

    LaunchedEffect(state) {
        slowStartup = false
        diagnosticsMessage = null
        if (state is UiState.Loading) {
            delay(10_000)
            slowStartup = true
            DiagnosticsLog.event("Home still loading after 10 seconds")
        }
    }

    if (device.isTv) {
        when (val s = state) {
            is UiState.Loading -> {
                if (slowStartup) {
                    StartupStillLoading(
                        message = diagnosticsMessage,
                        onRetry = { vm.load(force = true) },
                        onShareDiagnostics = {
                            diagnosticsScope.launch {
                                diagnosticsMessage = "Preparing diagnostics…"
                                diagnosticsMessage = DiagnosticsShareManager
                                    .share(context, DiagnosticTrigger.SLOW_START)
                                    .userMessage()
                            }
                        },
                        modifier = modifier.padding(top = TvTopNavigationHeight),
                    )
                } else {
                    LoadingBox(modifier.padding(top = TvTopNavigationHeight))
                }
            }
            is UiState.Error -> ErrorBox(
                s.failure,
                vm::load,
                modifier.padding(top = TvTopNavigationHeight),
            )
            is UiState.Success -> PullRefreshContainer(
                isRefreshing = isRefreshing,
                onRefresh = vm::refresh,
                modifier = modifier.fillMaxSize(),
                // This box spans the window so rows pass under the bar, which puts its top edge
                // *behind* the navigation. Left at zero the spinner is drawn up there, hidden, and
                // a hold on the Home tab looks like it did nothing at all.
                indicatorTopPadding = TvTopNavigationHeight,
            ) {
                TvHomeContent(
                    data = s.data,
                    personal = personal,
                    layout = layout,
                    history = history,
                    onAnimeClick = onAnimeClick,
                    onResume = onResume,
                    onOpenDetails = onOpenDetails,
                    loadingMore = loadingMore,
                    onLoadMore = vm::loadMore,
                    primaryActionFocusTarget = tvPrimaryFocusTarget,
                )
            }
        }
        return
    }

    // The chrome only gets to be a bare gradient while the spotlight is what lies beneath it. The
    // hero carries its own scrim and is dark where the wordmark sits; a poster grid is not, and the
    // first version of this had the mark landing on One Piece's sky with a score badge showing
    // through it. Held here rather than inside the bar because the list it watches lives further
    // down the tree than the scaffold slot that draws it.
    val homeListState = rememberLazyListState()
    val hasSpotlight = (state as? UiState.Success)?.data?.spotlight?.isNotEmpty() == true
    // What the header and its genre pills frost: the feed that scrolls under them. Null with Home's
    // glass switched off, which takes the recording away along with the blur.
    val homeGlass = glassEnabled(GlassSection.HOME)
    val homeBackdrop = if (homeGlass) remember { HazeState() } else null
    val chromeOverHero by remember(hasSpotlight) {
        derivedStateOf { hasSpotlight && homeListState.firstVisibleItemIndex == 0 }
    }

    Scaffold(
        modifier = modifier.appCanvas(),
        containerColor = canvasColor(),
        topBar = {
            ScrollAwareTopBar {
                HomeTopChrome(
                    showWordmark = !device.useNavigationRail,
                    overHero = chromeOverHero,
                    onNotificationsClick = onNotificationsClick,
                    onSearchClick = onSearchClick,
                    onScheduleClick = onScheduleClick,
                    onGenreClick = onGenreClick,
                    backdrop = homeBackdrop,
                )
            }
        },
    ) { padding ->
        when (val s = state) {
            is UiState.Loading -> {
                if (slowStartup) {
                    StartupStillLoading(
                        message = diagnosticsMessage,
                        onRetry = { vm.load(force = true) },
                        onShareDiagnostics = {
                            diagnosticsScope.launch {
                                diagnosticsMessage = "Preparing diagnostics…"
                                diagnosticsMessage = DiagnosticsShareManager
                                    .share(context, DiagnosticTrigger.SLOW_START)
                                    .userMessage()
                            }
                        },
                        modifier = Modifier.padding(padding),
                    )
                } else {
                    LoadingBox(Modifier.padding(padding))
                }
            }
            is UiState.Error -> ErrorBox(s.failure, vm::load, Modifier.padding(padding))
            // The grid fills the window and reserves the chrome as scroll padding, so rows pass
            // under the bars as they retreat instead of being shunted about by them.
            is UiState.Success -> PullRefreshContainer(
                isRefreshing = isRefreshing,
                onRefresh = vm::refresh,
                modifier = Modifier.fillMaxSize().then(if (homeBackdrop != null) Modifier.hazeSource(homeBackdrop) else Modifier),
                // This box spans the window so rows scroll under the bars; without this the
                // spinner would sit behind the header where nobody can see it.
                indicatorTopPadding = padding.calculateTopPadding(),
            ) {
                HomeContent(
                    data = s.data,
                    personal = personal,
                    layout = layout,
                    onArrange = { arranging = true },
                    onLoadMore = vm::loadMore,
                    loadingMore = loadingMore,
                    exhausted = exhausted,
                    history = history,
                    onAnimeClick = onAnimeClick,
                    onResume = onResume,
                    onOpenDetails = onOpenDetails,
                    listState = homeListState,
                    contentPadding = padding,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTopChrome(
    showWordmark: Boolean,
    overHero: Boolean,
    onNotificationsClick: () -> Unit,
    onSearchClick: () -> Unit,
    onScheduleClick: () -> Unit,
    onGenreClick: (String?) -> Unit,
    backdrop: HazeState? = null,
) {
    Column(Modifier.fillMaxWidth().chromeFade(overHero, backdrop)) {
        TopAppBar(
            title = {
                if (showWordmark) {
                    AnililiWordmark(modifier = Modifier.height(38.dp))
                }
            },
            actions = {
                val unread by com.anilili.data.reminder.NotificationCenter.unread.collectAsState()
                val controlFocus1 = rememberFocusFill()
                IconButton(
                    colors = controlFocus1.iconButtonColors(IconButtonDefaults.iconButtonColors()),
                    onClick = onNotificationsClick,
                    modifier = Modifier.focusFill(controlFocus1, CircleShape),
                ) {
                    androidx.compose.material3.BadgedBox(
                        badge = {
                            if (unread > 0) {
                                androidx.compose.material3.Badge {
                                    Text(if (unread > 99) "99+" else unread.toString())
                                }
                            }
                        },
                    ) {
                        Icon(
                            Icons.Default.Notifications,
                            contentDescription = if (unread > 0) "Notifications, $unread unread" else "Notifications",
                        )
                    }
                }
                val controlFocus2 = rememberFocusFill()
                IconButton(
                    colors = controlFocus2.iconButtonColors(IconButtonDefaults.iconButtonColors()),
                    onClick = onScheduleClick,
                    modifier = Modifier.focusFill(controlFocus2, CircleShape),
                ) {
                    Icon(Icons.Default.DateRange, contentDescription = "Airing schedule")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
        )
        GenrePillRow(
            onGenreClick = onGenreClick,
            backdrop = backdrop,
            modifier = Modifier.padding(bottom = 12.dp),
        )
    }
}

@Composable
private fun StartupStillLoading(
    message: String?,
    onRetry: () -> Unit,
    onShareDiagnostics: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CircularProgressIndicator(
                modifier = Modifier.size(44.dp),
                strokeWidth = 3.dp,
            )
            Text(
                "Still loading",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "If the screen stays blank, send diagnostics from here.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val controlFocus3 = rememberFocusFill()
                TextButton(
                    colors = controlFocus3.buttonColors(ButtonDefaults.textButtonColors()),
                    onClick = onRetry,
                    modifier = Modifier.focusFill(controlFocus3, RoundedCornerShape(20.dp)),
                ) {
                    Text("Retry")
                }
                val controlFocus4 = rememberFocusFill()
                Button(
                    colors = controlFocus4.buttonColors(ButtonDefaults.buttonColors()),
                    onClick = onShareDiagnostics,
                    modifier = Modifier.focusFill(controlFocus4, RoundedCornerShape(20.dp)),
                ) {
                    Text("Send diagnostics")
                }
            }
            message?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun HomeContent(
    data: HomeData,
    personal: PersonalRows,
    layout: HomeLayout,
    onArrange: () -> Unit,
    onLoadMore: (HomeSection) -> Unit,
    loadingMore: Set<HomeSection>,
    exhausted: Set<HomeSection>,
    history: List<HistoryEntry>,
    onAnimeClick: (Int) -> Unit,
    onResume: (HistoryEntry) -> Unit,
    onOpenDetails: (HistoryEntry) -> Unit,
    listState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    val device = LocalAppDeviceProfile.current
    val chromeBottomInset = LocalAppChromeBottomInset.current
    val continueFocusRequester = remember { FocusRequester() }
    val showContinue = HomeRow.CONTINUE in layout.visible && history.isNotEmpty()
    var expandedRail by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(data, history.size) {
        DiagnosticsLog.event(
            "HomeContent rendered spotlight=${data.spotlight.size} history=${history.size}",
        )
    }
    val gridSpacing = if (device.isTv) 16.dp else 9.dp

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val available = maxWidth - device.pagePadding * 2f
        val columns = if (device.isTv) 7 else device.posterColumns
        val cardWidth = if (device.isTv) {
            device.posterWidth
        } else {
            minOf(device.posterWidth, available / 2.2f)
        }

        val spotlight = data.spotlight.take(6)
        val topOverlay = contentPadding.calculateTopPadding()

        val drawnKeys = remember(layout, showContinue, personal, data) {
            HomeRow.entries.associateWith { row ->
                when (row) {
                    HomeRow.CONTINUE -> "continue".takeIf { showContinue }
                    HomeRow.FOR_YOU -> "for-you".takeIf { personal.forYou.isNotEmpty() }
                    HomeRow.BECAUSE -> personal.because?.seed?.let { "because-${it.id}" }
                    else -> row.catalogSection?.takeIf { data.section(it).isNotEmpty() }?.name
                }
            }
        }
        val drag = rememberHomeRowDragState(
            listState = listState,
            keyToRow = drawnKeys.entries.mapNotNull { (row, key) -> key?.let { it to row } }.toMap(),
            topInset = topOverlay,
            bottomInset = contentPadding.calculateBottomPadding() + chromeBottomInset,
        )
        val shown = drag.order ?: layout
        val drawnRows = shown.visible.filter { drawnKeys[it] != null }

        StartWhatsNewTourWhenSettled()
        val tourTopPx = with(LocalDensity.current) { (topOverlay + 12.dp).roundToPx() }
        RegisterTourScroller { target ->
            val row = when (target) {
                TourTarget.FOR_YOU -> HomeRow.FOR_YOU
                TourTarget.BECAUSE -> HomeRow.BECAUSE
                TourTarget.ROW_HANDLE -> drawnRows.firstOrNull()
                else -> null
            }
            val at = row?.let(drawnRows::indexOf)?.takeIf { it >= 0 } ?: return@RegisterTourScroller
            listState.animateScrollToItem(1 + at, -tourTopPx)
        }

        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = if (spotlight.isEmpty()) topOverlay else 0.dp,
                    bottom = contentPadding.calculateBottomPadding() + chromeBottomInset +
                        AppChromeListBottomGap,
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    HeroPager(
                        items = spotlight,
                        onAnimeClick = onAnimeClick,
                        topInset = topOverlay,
                        onMoveDown = if (showContinue) {
                            { runCatching { continueFocusRequester.requestFocus() }.isSuccess }
                        } else {
                            null
                        },
                    )
                }
                drawnRows.forEach { row ->
                    val key = drawnKeys.getValue(row)!!
                    item(key = key) {
                        val handle = Modifier.homeRowDragHandle(drag, row, key, layout, drawnRows)
                            .then(if (row == drawnRows.first()) Modifier.tourTarget(TourTarget.ROW_HANDLE) else Modifier)
                        Box(
                            Modifier
                                .then(
                                    when (row) {
                                        HomeRow.FOR_YOU -> Modifier.tourTarget(TourTarget.FOR_YOU)
                                        HomeRow.BECAUSE -> Modifier.tourTarget(TourTarget.BECAUSE)
                                        else -> Modifier
                                    },
                                )
                                .animateItem(
                                    fadeInSpec = null,
                                    placementSpec = if (drag.active && !drag.isLifted(row)) {
                                        spring(stiffness = Spring.StiffnessMediumLow)
                                    } else {
                                        null
                                    },
                                    fadeOutSpec = null,
                                )
                                .homeRowDragItem(drag, row),
                        ) {
                            when (row) {
                                HomeRow.CONTINUE -> ContinueRail(
                                    history.take(12),
                                    onResume,
                                    onOpenDetails,
                                    continueFocusRequester,
                                    dragHandle = handle,
                                )
                                HomeRow.FOR_YOU -> MediaRail(
                                    title = row.label(isTv = false),
                                    media = personal.forYou,
                                    onAnimeClick = onAnimeClick,
                                    cardWidth = cardWidth,
                                    dragHandle = handle,
                                )
                                HomeRow.BECAUSE -> personal.because?.let { because ->
                                    MediaRail(
                                        title = "Because you watched ${because.seed?.title?.preferred.orEmpty()}",
                                        media = because.items,
                                        onAnimeClick = onAnimeClick,
                                        cardWidth = cardWidth,
                                        dragHandle = handle,
                                    )
                                }
                                else -> row.catalogSection?.let { section ->
                                    MediaRail(
                                        title = row.label(isTv = false),
                                        media = data.section(section),
                                        onAnimeClick = onAnimeClick,
                                        cardWidth = cardWidth,
                                        isExpanded = expandedRail == section.name,
                                        onToggleExpand = {
                                            expandedRail = section.name.takeIf { it != expandedRail }
                                        },
                                        isLoadingMore = section in loadingMore,
                                        onLoadMore = { onLoadMore(section) }.takeIf { section !in exhausted },
                                        columns = columns,
                                        gridSpacing = gridSpacing,
                                        dragHandle = handle,
                                    )
                                }
                            }
                        }
                    }
                }
                item(key = "arrange-home") {
                    Box(Modifier.fillMaxWidth().padding(top = 4.dp), contentAlignment = Alignment.Center) {
                        val arrangeFocus = rememberFocusFill()
                        TextButton(
                            colors = arrangeFocus.buttonColors(ButtonDefaults.textButtonColors()),
                            onClick = onArrange,
                            modifier = Modifier.focusFill(arrangeFocus, RoundedCornerShape(50)),
                        ) {
                            Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Arrange Home")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GenrePillRow(
    onGenreClick: (String?) -> Unit,
    modifier: Modifier = Modifier,
    backdrop: HazeState? = null,
) {
    val device = LocalAppDeviceProfile.current
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = device.pagePadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "all") {
            GenrePill(label = "All", highlighted = true, onClick = { onGenreClick(null) })
        }
        items(SearchViewModel.DEFAULT_GENRES, key = { it }) { genre ->
            GenrePill(label = genre, highlighted = false, onClick = { onGenreClick(genre) }, backdrop = backdrop)
        }
    }
}

@Composable
private fun GenrePill(
    label: String,
    highlighted: Boolean,
    onClick: () -> Unit,
    backdrop: HazeState? = null,
) {
    val shape = RoundedCornerShape(50)
    val frosted = !highlighted && backdrop != null && backdropBlurAvailable
    val fillFocus1 = rememberFocusFill()
    Text(
        label,
        style = MaterialTheme.typography.labelLarge,
        color = fillFocus1.content(
            if (highlighted) MaterialTheme.colorScheme.onPrimary else Color.White.copy(alpha = .92f),
        ),
        fontWeight = if (highlighted) FontWeight.Bold else FontWeight.SemiBold,
        modifier = Modifier
            .focusFill(fillFocus1, shape)
            .clip(shape)
            .then(if (frosted) Modifier.backdropBlur(backdrop, tint = Color.Black.copy(alpha = .30f)) else Modifier)
            .background(
                fillFocus1.background(
                    when {
                        highlighted -> MaterialTheme.colorScheme.primary
                        frosted -> Color.Transparent
                        else -> Color.Black.copy(alpha = .52f)
                    },
                ),
            )
            .border(
                1.dp,
                if (highlighted) Color.Transparent else Color.White.copy(alpha = .18f),
                shape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    )
}

@Composable
private fun HeroPager(
    items: List<Media>,
    onAnimeClick: (Int) -> Unit,
    onMoveDown: (() -> Boolean)?,
    topInset: Dp = 0.dp,
) {
    if (items.isEmpty()) return
    val device = LocalAppDeviceProfile.current
    val pagerState = rememberPagerState(pageCount = { items.size })
    val heroIds = items.map(Media::id)
    var tvPage by remember(heroIds) { mutableIntStateOf(0) }
    var tvHeroHasFocus by remember(heroIds) { mutableStateOf(false) }
    val safeTvPage = tvPage.coerceIn(0, items.lastIndex)
    val pagerIsDragged by pagerState.interactionSource.collectIsDraggedAsState()
    val heroHeight = topInset + when {
        device.isTv -> 420.dp
        device.isExpanded -> 360.dp
        device.isTablet -> 320.dp
        else -> 334.dp
    }
    if (device.isTv) {
        LaunchedEffect(heroIds, safeTvPage, tvHeroHasFocus) {
            if (items.size <= 1 || tvHeroHasFocus) return@LaunchedEffect
            delay(HERO_AUTO_ADVANCE_MS)
            tvPage = nextHeroPage(safeTvPage, items.size)
        }
    } else {
        LaunchedEffect(heroIds, pagerState.settledPage, pagerIsDragged) {
            if (items.size <= 1 || pagerIsDragged) return@LaunchedEffect
            delay(HERO_AUTO_ADVANCE_MS)
            pagerState.animateScrollToPage(nextHeroPage(pagerState.settledPage, items.size))
        }
    }
    val showSeriesLogos by SettingsStore.showSeriesLogos.collectAsState()
    val heroLogos = remember { mutableStateMapOf<Int, String?>() }
    LaunchedEffect(heroIds, showSeriesLogos) {
        if (!showSeriesLogos) return@LaunchedEffect
        items
            .filter { it.id !in heroLogos }
            .forEach { heroLogos[it.id] = AppGraph.repository.seriesLogo(it.id) }
    }
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = if (device.isTv) device.pagePadding else 0.dp)
            .height(heroHeight)
            .clip(if (device.isTv) RoundedCornerShape(18.dp) else RoundedCornerShape(0.dp)),
    ) {
        if (device.isTv) {
            val page = safeTvPage
            HeroCard(
                media = items[page],
                logo = heroLogos[items[page].id],
                pageIndex = page,
                pageCount = items.size,
                onAnimeClick = onAnimeClick,
                canGoPrevious = page > 0,
                canGoNext = page < items.lastIndex,
                navigationInProgress = false,
                onPrevious = { tvPage = (page - 1).coerceAtLeast(0) },
                onNext = { tvPage = (page + 1).coerceAtMost(items.lastIndex) },
                onMoveDown = onMoveDown,
                topInset = topInset,
                onFocusChanged = { tvHeroHasFocus = it },
            )
        } else {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                beyondViewportPageCount = 1,
                key = { page -> items[page].id },
            ) { page ->
                HeroCard(
                    media = items[page],
                    logo = heroLogos[items[page].id],
                    pageIndex = page,
                    pageCount = items.size,
                    onAnimeClick = onAnimeClick,
                    canGoPrevious = page > 0,
                    canGoNext = page < items.lastIndex,
                    navigationInProgress = false,
                    onPrevious = {},
                    onNext = {},
                    onMoveDown = onMoveDown,
                    topInset = topInset,
                )
            }
        }
        Row(
            Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            repeat(items.size) { i ->
                Box(
                    Modifier
                        .height(5.dp)
                        .width(if (i == if (device.isTv) safeTvPage else pagerState.currentPage) 18.dp else 5.dp)
                        .clip(CircleShape)
                        .background(
                            if (i == if (device.isTv) safeTvPage else pagerState.currentPage) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                Color.White.copy(.4f)
                            },
                        ),
                )
            }
        }
    }
}

@Composable
private fun HeroCard(
    media: Media,
    logo: String?,
    pageIndex: Int,
    pageCount: Int,
    onAnimeClick: (Int) -> Unit,
    canGoPrevious: Boolean,
    canGoNext: Boolean,
    navigationInProgress: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onMoveDown: (() -> Boolean)?,
    topInset: Dp = 0.dp,
    onFocusChanged: (Boolean) -> Unit = {},
) {
    val device = LocalAppDeviceProfile.current
    val focusManager = LocalFocusManager.current
    val heroArt = if (glassEnabled(GlassSection.HOME)) remember { HazeState() } else null
    val libraryEntries by LibraryStore.entries.collectAsState()
    val isInMyList = remember(libraryEntries, media.id) {
        libraryEntries.any { it.anilistId == media.id }
    }
    val accentRed = Color(0xFFE52D38)

    Box(
        Modifier
            .fillMaxSize()
            .onFocusChanged { if (device.isTv) onFocusChanged(it.isFocused) }
            .onPreviewKeyEvent { event ->
                if (!device.isTv || event.type != KeyEventType.KeyDown) {
                    return@onPreviewKeyEvent false
                }
                when (event.key) {
                    Key.DirectionLeft ->
                        if (event.nativeKeyEvent.repeatCount > 0 || navigationInProgress) {
                            true
                        } else if (canGoPrevious) {
                            onPrevious()
                            true
                        } else {
                            false
                        }
                    Key.DirectionRight ->
                        if (event.nativeKeyEvent.repeatCount > 0 || navigationInProgress) {
                            true
                        } else if (canGoNext) {
                            onNext()
                            true
                        } else {
                            false
                        }
                    Key.DirectionDown ->
                        onMoveDown?.invoke() == true || focusManager.moveFocus(FocusDirection.Down)
                    else -> false
                }
            }
            .clickable(
                onClickLabel = "Open details for ${media.title.preferred}",
                role = Role.Button,
            ) { onAnimeClick(media.id) },
    ) {
        Box(Modifier.fillMaxSize().then(if (heroArt != null) Modifier.hazeSource(heroArt) else Modifier)) {
            HeroBackdrop(media, topInset)
            Box(
                Modifier.fillMaxSize().appCanvasFade { canvas ->
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(.35f),
                        0.45f to Color.Black.copy(.15f),
                        0.75f to canvas.copy(alpha = .82f),
                        1f to canvas,
                    )
                },
            )
        }

        Column(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(if (device.isExpanded) 0.72f else 0.94f)
                .padding(horizontal = device.pagePadding)
                .padding(bottom = 26.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            SeriesLogo(
                url = logo,
                contentDescription = media.title.preferred,
                alignment = Alignment.CenterStart,
                modifier = Modifier
                    .fillMaxWidth(if (device.isExpanded) 0.55f else 0.75f)
                    .height(if (device.isTv || device.isExpanded) 78.dp else 56.dp),
            ) {
                ShrinkingTitle(
                    text = media.title.preferred,
                    style = (
                        if (device.isTv || device.isExpanded) {
                            MaterialTheme.typography.displaySmall
                        } else {
                            MaterialTheme.typography.headlineSmall
                        }
                    ).copy(
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Start,
                        lineHeight = if (device.isTv || device.isExpanded) 42.sp else 30.sp,
                    ),
                    color = Color.White,
                    maxLines = 2,
                )
            }

            val genreLabel = media.genres.take(4).joinToString(", ")
            if (genreLabel.isNotBlank()) {
                Text(
                    text = genreLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }

            Row(
                modifier = Modifier.padding(top = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(
                    onClick = { onAnimeClick(media.id) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentRed,
                        contentColor = Color.White,
                    ),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 22.dp, vertical = 10.dp),
                    modifier = Modifier.height(40.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Play",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                OutlinedButton(
                    onClick = {
                        LibraryStore.toggleLibraryEntry(media)
                    },
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.Black.copy(alpha = 0.35f),
                        contentColor = Color.White,
                    ),
                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.85f)),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                    modifier = Modifier.height(40.dp),
                ) {
                    Icon(
                        imageVector = if (isInMyList) Icons.Default.Check else Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isInMyList) "Added" else "My List",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
    }
}

private const val HERO_BANNER_ASPECT = 3f

private val HERO_BANNER_FADE = Brush.verticalGradient(
    0f to Color.Transparent,
    0.09f to Color.Black,
    0.80f to Color.Black,
    1f to Color.Transparent,
)

@Composable
private fun HeroBackdrop(media: Media, topInset: Dp, modifier: Modifier = Modifier) {
    val device = LocalAppDeviceProfile.current
    val cover = media.coverImage.best
    if (!device.isTv && !device.isTablet && !device.isExpanded && cover != null) {
        AsyncImage(
            model = cover,
            contentDescription = null,
            modifier = modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alignment = Alignment.Center,
        )
        return
    }
    val banner = media.wideHeroArtwork()
    if (banner == null) {
        AsyncImage(
            model = cover,
            contentDescription = null,
            modifier = modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
        )
        return
    }
    Box(modifier.fillMaxSize().clipToBounds()) {
        HeroAmbientFill(banner, width = 480, height = 270)
        AsyncImage(
            model = banner,
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = topInset)
                .fillMaxWidth()
                .aspectRatio(HERO_BANNER_ASPECT)
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .drawWithContent {
                    drawContent()
                    drawRect(brush = HERO_BANNER_FADE, blendMode = BlendMode.DstIn)
                },
            contentScale = ContentScale.Crop,
        )
    }
}

@Composable
private fun HeroAmbientFill(url: String, width: Int, height: Int) {
    val context = LocalContext.current
    val request = remember(url, width, height) {
        ImageRequest.Builder(context)
            .data(url)
            .size(width, height)
            .crossfade(false)
            .build()
    }
    AsyncImage(
        model = request,
        contentDescription = null,
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = 1.14f
                scaleY = 1.14f
            }
            .blur(36.dp),
        contentScale = ContentScale.Crop,
    )
}

@Composable
private fun HeroPill(
    modifier: Modifier = Modifier,
    backdrop: HazeState? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val frosted = backdrop != null && backdropBlurAvailable
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .backdropBlur(backdrop, tint = Color.Black.copy(alpha = .22f), radius = 12.dp)
            .background(Color.Black.copy(if (frosted) 0f else .42f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

internal fun nextHeroPage(currentPage: Int, pageCount: Int): Int =
    if (pageCount <= 1) 0 else (currentPage.coerceIn(0, pageCount - 1) + 1) % pageCount

internal fun slideHeroPage(currentPage: Int, pageCount: Int, step: Int): Int =
    if (pageCount <= 1) {
        0
    } else {
        val from = currentPage.coerceIn(0, pageCount - 1)
        (((from + step) % pageCount) + pageCount) % pageCount
    }

@Composable
private fun RailTitle(title: String, dragHandle: Modifier?, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.then(if (dragHandle != null) Modifier.heightIn(min = 40.dp).then(dragHandle) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = if (dragHandle != null) Modifier.weight(1f) else Modifier,
        )
        if (dragHandle != null) {
            Icon(
                Icons.Default.DragHandle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .7f),
                modifier = Modifier.padding(horizontal = 8.dp).size(22.dp),
            )
        }
    }
}

@Composable
private fun MediaRail(
    title: String,
    media: List<Media>,
    onAnimeClick: (Int) -> Unit,
    cardWidth: Dp,
    isExpanded: Boolean = false,
    onToggleExpand: (() -> Unit)? = null,
    isLoadingMore: Boolean = false,
    onLoadMore: (() -> Unit)? = null,
    columns: Int = 3,
    gridSpacing: Dp = 9.dp,
    dragHandle: Modifier? = null,
) {
    val device = LocalAppDeviceProfile.current
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = device.pagePadding),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RailTitle(title, dragHandle, Modifier.weight(1f))
            if (onToggleExpand != null) {
                val controlFocus6 = rememberFocusFill()
                TextButton(
                    colors = controlFocus6.buttonColors(ButtonDefaults.textButtonColors()),
                    onClick = onToggleExpand,
                    modifier = Modifier.focusFill(controlFocus6, RoundedCornerShape(50)),
                ) {
                    Icon(
                        if (isExpanded) Icons.AutoMirrored.Filled.ViewList else Icons.Default.GridView,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (isExpanded) "Carousel" else "Expand")
                }
            }
        }
        if (isExpanded) {
            val cardRows = media.chunked(columns)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(gridSpacing),
            ) {
                cardRows.forEach { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = device.pagePadding),
                        horizontalArrangement = Arrangement.spacedBy(gridSpacing),
                    ) {
                        row.forEach { item ->
                            AnimeCard(
                                media = item,
                                onClick = { onAnimeClick(item.id) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(columns - row.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
                if (onLoadMore != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        val controlFocus7 = rememberFocusFill()
                        OutlinedButton(
                            colors = controlFocus7.buttonColors(ButtonDefaults.outlinedButtonColors()),
                            onClick = onLoadMore,
                            enabled = !isLoadingMore,
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.focusFill(controlFocus7, RoundedCornerShape(20.dp)),
                        ) {
                            if (isLoadingMore) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                )
                                Spacer(Modifier.width(8.dp))
                            }
                            Text(
                                if (isLoadingMore) "Loading…" else "Load More $title",
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        } else {
            LazyRow(
                modifier = Modifier.focusGroup(),
                contentPadding = PaddingValues(horizontal = device.pagePadding, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(if (device.isTv) 18.dp else 10.dp),
            ) {
                items(media, key = { it.id }) { item ->
                    AnimeCard(
                        media = item,
                        onClick = { onAnimeClick(item.id) },
                        modifier = Modifier.width(cardWidth),
                    )
                }
                if (onLoadMore != null) {
                    item {
                        val fillFocus1 = rememberFocusFill()
                        Box(
                            modifier = Modifier
                                .height(cardWidth * 1.4f)
                                .width(cardWidth * 0.85f)
                                .focusFill(fillFocus1, RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp))
                                .background(fillFocus1.background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)))
                                .clickable(enabled = !isLoadingMore) { onLoadMore() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                if (isLoadingMore) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        strokeWidth = 2.dp,
                                    )
                                } else {
                                    Icon(
                                        Icons.Default.PlayArrow,
                                        contentDescription = "Load More",
                                        tint = fillFocus1.content(MaterialTheme.colorScheme.primary),
                                    )
                                }
                                Text(
                                    if (isLoadingMore) "Loading…" else "Load More",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = fillFocus1.content(MaterialTheme.colorScheme.primary),
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun rememberContinueRailState(
    leadId: Int?,
    state: LazyListState = rememberLazyListState(),
): LazyListState {
    var shownLead by remember { mutableStateOf(leadId) }
    val latestLead by androidx.compose.runtime.rememberUpdatedState(leadId)
    LaunchedEffect(leadId) {
        val previous = shownLead
        shownLead = leadId
        if (previous == null || previous == latestLead) return@LaunchedEffect
        val atStart = state.firstVisibleItemScrollOffset == 0 &&
            (state.firstVisibleItemIndex == 0 ||
                state.layoutInfo.visibleItemsInfo.firstOrNull()?.key == previous)
        if (atStart) state.scrollToItem(0)
    }
    return state
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ContinueRail(
    history: List<HistoryEntry>,
    onResume: (HistoryEntry) -> Unit,
    onOpenDetails: (HistoryEntry) -> Unit,
    firstItemFocusRequester: FocusRequester,
    dragHandle: Modifier? = null,
) {
    val device = LocalAppDeviceProfile.current
    val homeGlass = glassEnabled(GlassSection.HOME)
    var managedEntry by remember { mutableStateOf<HistoryEntry?>(null) }
    managedEntry?.let { entry ->
        ContinueWatchingActionsDialog(
            entry = entry,
            onDismiss = { managedEntry = null },
            onOpenDetails = { onOpenDetails(entry) },
        )
    }
    var removingEntry by remember { mutableStateOf<HistoryEntry?>(null) }
    removingEntry?.let { entry ->
        MidnightConfirmDialog(
            kicker = "Continue watching",
            title = "Remove ${entry.title}?",
            body = AccountService.active?.let {
                "It comes off this row only. Your ${it.label} list stays as it is."
            } ?: "It comes off this row only.",
            confirmText = "Remove",
            onConfirm = {
                removingEntry = null
                LibraryStore.removeHistory(entry.anilistId)
            },
            onDismiss = { removingEntry = null },
        )
    }
    val cardWidth = when {
        device.isTv -> 240.dp
        device.isExpanded -> 220.dp
        device.isTablet -> 200.dp
        else -> 174.dp
    }
    Column {
        RailTitle(
            "Continue Watching",
            dragHandle,
            Modifier.fillMaxWidth().padding(horizontal = device.pagePadding),
        )
        Text(
            "Long-press a title to move it on your anime list",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = device.pagePadding, vertical = 2.dp),
        )
        LazyRow(
            state = rememberContinueRailState(history.firstOrNull()?.anilistId),
            modifier = Modifier.focusGroup(),
            contentPadding = PaddingValues(horizontal = device.pagePadding, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(if (device.isTv) 18.dp else 10.dp),
        ) {
            itemsIndexed(history, key = { _, item -> item.anilistId }) { index, entry ->
                Column(
                    Modifier
                        .width(cardWidth)
                        .then(if (index == 0) Modifier.focusRequester(firstItemFocusRequester) else Modifier)
                        .focusHighlight(CaptionedCardShape)
                        .combinedClickable(
                            onClickLabel = "Resume ${entry.title}",
                            onLongClickLabel = "Manage Continue Watching",
                            onClick = { onResume(entry) },
                            onLongClick = { managedEntry = entry },
                        ),
                ) {
                    Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.surfaceVariant)) {
                        val thumbnail = if (homeGlass) remember { HazeState() } else null
                        Box(Modifier.fillMaxSize().then(if (thumbnail != null) Modifier.hazeSource(thumbnail) else Modifier)) {
                            AsyncImage(model = entry.cover, contentDescription = "Resume ${entry.title}", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                            Box(Modifier.fillMaxSize().background(Color.Black.copy(.3f)))
                        }
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.align(Alignment.Center))
                        Row(
                            Modifier.align(Alignment.TopStart).fillMaxWidth().padding(5.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            CardCornerAction(
                                icon = Icons.Default.Info,
                                contentDescription = "Details for ${entry.title}",
                                onClick = { onOpenDetails(entry) },
                                backdrop = thumbnail,
                            )
                            CardCornerAction(
                                icon = Icons.Default.Close,
                                contentDescription = "Remove ${entry.title} from Continue Watching",
                                onClick = { removingEntry = entry },
                                backdrop = thumbnail,
                            )
                        }
                        Box(Modifier.align(Alignment.BottomStart).fillMaxWidth().height(4.dp).background(Color.White.copy(.25f))) {
                            Box(Modifier.fillMaxWidth(entry.progressFraction.coerceAtLeast(.03f)).height(4.dp).background(MaterialTheme.colorScheme.primary))
                        }
                    }
                    Text(entry.title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 6.dp))
                    Text("Episode ${entry.episodeLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
