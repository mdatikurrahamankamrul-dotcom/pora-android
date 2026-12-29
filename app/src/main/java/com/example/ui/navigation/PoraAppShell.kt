package com.example.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import coil.compose.AsyncImage
import com.example.AppContainer
import com.example.R
import com.example.core.design.BengaliStrings
import com.example.core.design.EnglishStrings
import com.example.core.design.LocalPoraStrings
import com.example.core.design.poraStrings
import com.example.domain.model.AppLanguage
import com.example.domain.model.EducationCategory
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserProfileState
import com.example.feature.books.BookLibraryScreen
import com.example.feature.books.BookLibraryViewModel
import com.example.feature.classes.ClassSelectionScreen
import com.example.feature.downloads.DownloadsScreen
import com.example.feature.downloads.DownloadsViewModel
import com.example.feature.home.HomeScreen
import com.example.feature.home.HomeViewModel
import com.example.feature.info.InformationScreen
import com.example.feature.profile.ProfileScreen
import com.example.feature.profile.ProfileViewModel
import com.example.feature.reader.PdfReaderScreen
import com.example.feature.reader.PdfReaderViewModel
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.PoraDisplayFont
import com.example.ui.theme.PoraTheme
import com.example.ui.theme.SoftGold
import kotlinx.coroutines.delay

private data class TopLevelDestination(
    val route: Any,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
)

@Composable
fun PoraAppRoot(appContainer: AppContainer) {
    val profile by appContainer.textbookRepository.userProfileFlow
        .collectAsStateWithLifecycle(initialValue = UserProfileState())

    val strings = if (profile.preferredLanguage == AppLanguage.BENGALI) {
        BengaliStrings
    } else {
        EnglishStrings
    }

    val isDarkTheme = when (profile.themeMode) {
        ThemeMode.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    var showSplash by rememberSaveable { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(1300)
        showSplash = false
    }

    PoraTheme(darkTheme = isDarkTheme) {
        CompositionLocalProvider(LocalPoraStrings provides strings) {
            Box(modifier = Modifier.fillMaxSize()) {
                PoraNavigationShell(appContainer = appContainer)

                AnimatedVisibility(
                    visible = showSplash,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    PoraSplashScreen(
                        onSkip = { showSplash = false },
                    )
                }
            }
        }
    }
}

@Composable
private fun PoraSplashScreen(onSkip: () -> Unit) {
    val strings = poraStrings()
    val previewGlowPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_splash_glow_book)
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(EmeraldPrimary, EmeraldDark, EmeraldDeep),
                ),
            )
            .clickable { onSkip() }
            .statusBarsPadding()
            .padding(24.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    painter = painterResource(R.drawable.ic_pora_logo_fg),
                    contentDescription = "PORA Logo",
                    modifier = Modifier
                        .size(132.dp)
                        .clip(RoundedCornerShape(28.dp)),
                    contentScale = ContentScale.Crop,
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "PORA",
                    fontFamily = PoraDisplayFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 42.sp,
                    color = Color.White,
                    letterSpacing = 2.sp,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = strings.taglineBn,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = strings.taglineEn,
                    style = MaterialTheme.typography.titleMedium,
                    color = SoftGold,
                    fontWeight = FontWeight.Bold,
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(),
            ) {
                AsyncImage(
                    model = R.drawable.img_splash_glow_book,
                    contentDescription = null,
                    placeholder = previewGlowPainter,
                    error = previewGlowPainter,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(20.dp)),
                    contentScale = ContentScale.Crop,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = strings.splashSubtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.92f),
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun PoraNavigationShell(appContainer: AppContainer) {
    val navController = rememberNavController()
    val strings = poraStrings()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val isPdfReaderActive = currentDestination?.hasRoute<PdfReaderRoute>() == true
    val isTopLevel = currentDestination?.let { dest ->
        dest.hasRoute<HomeRoute>() ||
            dest.hasRoute<BooksRoute>() ||
            dest.hasRoute<DownloadsRoute>() ||
            dest.hasRoute<InfoRoute>() ||
            dest.hasRoute<ProfileRoute>()
    } ?: true

    val navItems = listOf(
        TopLevelDestination(
            route = HomeRoute,
            label = strings.navHome,
            selectedIcon = Icons.Filled.Home,
            unselectedIcon = Icons.Outlined.Home,
            tag = "nav_home",
        ),
        TopLevelDestination(
            route = BooksRoute(),
            label = strings.navBooks,
            selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
            unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
            tag = "nav_books",
        ),
        TopLevelDestination(
            route = DownloadsRoute,
            label = strings.navDownloads,
            selectedIcon = Icons.Filled.CloudDownload,
            unselectedIcon = Icons.Outlined.CloudDownload,
            tag = "nav_downloads",
        ),
        TopLevelDestination(
            route = InfoRoute,
            label = strings.navInfo,
            selectedIcon = Icons.Filled.Info,
            unselectedIcon = Icons.Outlined.Info,
            tag = "nav_info",
        ),
        TopLevelDestination(
            route = ProfileRoute,
            label = strings.navProfile,
            selectedIcon = Icons.Filled.Person,
            unselectedIcon = Icons.Outlined.Person,
            tag = "nav_profile",
        ),
    )

    fun navigateTopLevel(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (!useNavigationRail && isTopLevel && !isPdfReaderActive) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp,
                    ) {
                        navItems.forEach { item ->
                            val selected = when (item.route) {
                                is HomeRoute -> currentDestination?.hasRoute<HomeRoute>() == true
                                is BooksRoute -> currentDestination?.hasRoute<BooksRoute>() == true
                                is DownloadsRoute -> currentDestination?.hasRoute<DownloadsRoute>() == true
                                is InfoRoute -> currentDestination?.hasRoute<InfoRoute>() == true
                                is ProfileRoute -> currentDestination?.hasRoute<ProfileRoute>() == true
                                else -> false
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        maxLines = 1,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = EmeraldPrimary,
                                    selectedTextColor = EmeraldPrimary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                ),
                                modifier = Modifier.testTag(item.tag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useNavigationRail && !isPdfReaderActive) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        navItems.forEach { item ->
                            val selected = when (item.route) {
                                is HomeRoute -> currentDestination?.hasRoute<HomeRoute>() == true
                                is BooksRoute -> currentDestination?.hasRoute<BooksRoute>() == true
                                is DownloadsRoute -> currentDestination?.hasRoute<DownloadsRoute>() == true
                                is InfoRoute -> currentDestination?.hasRoute<InfoRoute>() == true
                                is ProfileRoute -> currentDestination?.hasRoute<ProfileRoute>() == true
                                else -> false
                            }
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label,
                                    )
                                },
                                label = { Text(item.label) },
                                modifier = Modifier.testTag("${item.tag}_rail"),
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = HomeRoute,
                    modifier = Modifier.weight(1f),
                ) {
                    composable<HomeRoute> {
                        val vm: HomeViewModel = viewModel(
                            factory = HomeViewModel.factory(
                                appContainer.textbookRepository,
                                appContainer.downloadRepository,
                            ),
                        )
                        HomeScreen(
                            viewModel = vm,
                            onOpenSearch = { navigateTopLevel(BooksRoute()) },
                            onSelectCategory = { cat ->
                                navController.navigate(ClassSelectionRoute(cat.id))
                            },
                            onOpenBookReader = { bookId ->
                                navController.navigate(PdfReaderRoute(bookId))
                            },
                            onOpenDownloadsTab = { navigateTopLevel(DownloadsRoute) },
                            onOpenLibraryPopular = { navigateTopLevel(BooksRoute()) },
                        )
                    }

                    composable<ClassSelectionRoute> { entry ->
                        val args = entry.toRoute<ClassSelectionRoute>()
                        val category = EducationCategory.fromId(args.categoryId)
                        ClassSelectionScreen(
                            category = category,
                            bookCountForClass = { cls ->
                                appContainer.textbookRepository.getClassBookCount(category, cls)
                            },
                            onBack = { navController.popBackStack() },
                            onSelectClass = { cls ->
                                navController.navigate(BooksRoute(category.id, cls))
                            },
                        )
                    }

                    composable<BooksRoute> { entry ->
                        val args = entry.toRoute<BooksRoute>()
                        val initialCategory = args.categoryId?.let { EducationCategory.fromId(it) }
                        val vm: BookLibraryViewModel = viewModel(
                            factory = BookLibraryViewModel.factory(
                                textbookRepo = appContainer.textbookRepository,
                                downloadRepo = appContainer.downloadRepository,
                                initialCategory = initialCategory,
                                initialClass = args.classLevel,
                            ),
                        )
                        LaunchedEffect(args.categoryId, args.classLevel) {
                            if (args.categoryId != null || args.classLevel != null) {
                                vm.setInitialScope(initialCategory, args.classLevel)
                            }
                        }
                        BookLibraryScreen(
                            viewModel = vm,
                            showBackButton = args.classLevel != null || args.categoryId != null,
                            onBack = { navController.popBackStack() },
                            onOpenReader = { bookId ->
                                navController.navigate(PdfReaderRoute(bookId))
                            },
                        )
                    }

                    composable<DownloadsRoute> {
                        val vm: DownloadsViewModel = viewModel(
                            factory = DownloadsViewModel.factory(
                                appContainer.textbookRepository,
                                appContainer.downloadRepository,
                            ),
                        )
                        DownloadsScreen(
                            viewModel = vm,
                            onOpenReader = { bookId ->
                                navController.navigate(PdfReaderRoute(bookId))
                            },
                            onBrowseBooks = { navigateTopLevel(BooksRoute()) },
                        )
                    }

                    composable<InfoRoute> {
                        InformationScreen(textbookRepo = appContainer.textbookRepository)
                    }

                    composable<ProfileRoute> {
                        val vm: ProfileViewModel = viewModel(
                            factory = ProfileViewModel.factory(
                                appContainer.textbookRepository,
                                appContainer.downloadRepository,
                            ),
                        )
                        ProfileScreen(
                            viewModel = vm,
                            onOpenReader = { bookId ->
                                navController.navigate(PdfReaderRoute(bookId))
                            },
                            onOpenDownloads = { navigateTopLevel(DownloadsRoute) },
                        )
                    }

                    composable<PdfReaderRoute> { entry ->
                        val args = entry.toRoute<PdfReaderRoute>()
                        val vm: PdfReaderViewModel = viewModel(
                            factory = PdfReaderViewModel.factory(
                                bookId = args.bookId,
                                textbookRepo = appContainer.textbookRepository,
                            ),
                        )
                        PdfReaderScreen(
                            viewModel = vm,
                            onBack = { navController.popBackStack() },
                        )
                    }
                }
            }
        }
    }
}
