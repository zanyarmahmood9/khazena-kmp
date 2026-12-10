package com.khazena.khazena.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.animation.EnterTransition
import com.khazena.khazena.core.designsystem.KhazenaMotion
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.ExitTransition
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.khazena.khazena.core.designsystem.KhazenaSpacing
import com.khazena.khazena.core.designsystem.component.KhazenaComponentGallery
import com.khazena.khazena.core.designsystem.component.KhazenaIconButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaPlaceholder
import com.khazena.khazena.core.designsystem.pushExit
import com.khazena.khazena.core.designsystem.pushPopEnter
import com.khazena.khazena.core.designsystem.pushSwipePopEnter
import com.khazena.khazena.core.designsystem.pushSwipePopExit
import com.khazena.khazena.core.domain.onboarding.AppSide
import com.khazena.khazena.core.domain.onboarding.OnboardingProgress
import com.khazena.khazena.feature.business.scan.presentation.BillRoute
import com.khazena.khazena.feature.business.scan.presentation.ReceiptRoute
import com.khazena.khazena.feature.business.scan.presentation.ScanMemberRoute
import com.khazena.khazena.feature.business.scan.presentation.scanMemberGraph
import com.khazena.khazena.feature.business.services.presentation.ServiceCategoriesRoute
import com.khazena.khazena.feature.business.services.presentation.ServiceEditorRoute
import com.khazena.khazena.feature.business.services.presentation.isServiceScreen
import com.khazena.khazena.feature.business.profile.presentation.BusinessClosedRoute
import com.khazena.khazena.feature.business.profile.presentation.CloseBusinessRoute
import com.khazena.khazena.feature.business.profile.presentation.StorePhotosRoute
import com.khazena.khazena.feature.business.profile.presentation.isStoreScreen
import com.khazena.khazena.feature.business.reports.presentation.isReportScreen
import com.khazena.khazena.feature.business.reports.presentation.reportScreensGraph
import com.khazena.khazena.feature.business.profile.presentation.storeScreensGraph
import com.khazena.khazena.feature.business.services.presentation.serviceScreensGraph
import com.khazena.khazena.feature.chooseside.presentation.ChooseSideRoute
import com.khazena.khazena.feature.chooseside.presentation.chooseSideGraph
import com.khazena.khazena.feature.home.presentation.CategoriesRoute
import com.khazena.khazena.feature.home.presentation.CategoryRoute
import com.khazena.khazena.feature.home.presentation.categoryGraph
import com.khazena.khazena.feature.home.presentation.isCategoryScreen
import com.khazena.khazena.feature.onboarding.presentation.OnboardingGraphRoute
import com.khazena.khazena.feature.onboarding.presentation.onboardingGraph
import com.khazena.khazena.feature.review.presentation.WriteReviewRoute
import com.khazena.khazena.feature.review.presentation.reviewGraph
import com.khazena.khazena.feature.membership.domain.MembershipRepository
import com.khazena.khazena.feature.membership.presentation.CallToPayRoute
import com.khazena.khazena.feature.membership.presentation.InvoiceRoute
import com.khazena.khazena.feature.membership.presentation.JoinPlanRoute
import com.khazena.khazena.feature.membership.presentation.MembershipActivatedRoute
import com.khazena.khazena.feature.membership.presentation.MembershipPlansRoute
import com.khazena.khazena.feature.membership.presentation.PremiumRequiredSheet
import com.khazena.khazena.feature.membership.presentation.membershipGraph
import com.khazena.khazena.feature.notifications.domain.NotificationTarget
import com.khazena.khazena.feature.notifications.presentation.NotificationsRoute
import com.khazena.khazena.feature.notifications.presentation.notificationsGraph
import com.khazena.khazena.feature.profile.presentation.AccountDeletedRoute
import com.khazena.khazena.feature.profile.presentation.DeleteAccountRoute
import com.khazena.khazena.feature.profile.presentation.HelpRoute
import com.khazena.khazena.feature.profile.presentation.InviteRoute
import com.khazena.khazena.feature.profile.presentation.PersonalDetailsRoute
import com.khazena.khazena.feature.profile.presentation.SavedPlacesRoute
import com.khazena.khazena.feature.profile.presentation.profileScreensGraph
import com.khazena.khazena.feature.scanme.presentation.ScanMeRoute
import com.khazena.khazena.feature.scanme.presentation.scanMeGraph
import com.khazena.khazena.feature.store.presentation.StoreDetailRoute
import com.khazena.khazena.feature.store.presentation.StoreReviewsRoute
import com.khazena.khazena.feature.store.presentation.storeDetailGraph
import com.khazena.khazena.feature.wallet.presentation.OrderHistoryRoute
import com.khazena.khazena.feature.wallet.presentation.PaymentReceiptRoute
import com.khazena.khazena.feature.wallet.presentation.VisitReceiptRoute
import com.khazena.khazena.feature.wallet.presentation.walletReceiptsGraph
import khazena.core.presentation.generated.resources.back
import khazena.core.presentation.generated.resources.coming_soon
import khazena.shared.generated.resources.Res
import khazena.shared.generated.resources.sign_in
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalUriHandler
import com.khazena.khazena.core.domain.appstatus.AppStatus
import com.khazena.khazena.core.domain.appstatus.AppStatusRepository
import com.khazena.khazena.getPlatform
import kotlinx.coroutines.launch
import androidx.compose.runtime.collectAsState
import khazena.core.presentation.generated.resources.Res as CoreRes

@Serializable
data object CustomerRoute

@Serializable
data object BusinessRoute

@Serializable
data object SignInRoute

@Serializable
data object GalleryRoute

@Composable
internal fun AppNavHost(
    navController: NavHostController,
    isSignedIn: Boolean,
    isDebug: Boolean,
    onboarding: () -> OnboardingProgress?,
    onIntroCompleted: () -> Unit,
    onSideEntered: (AppSide) -> Unit,
) {
    var showAccountSheet by rememberSaveable { mutableStateOf(false) }
    var sideSwitched by remember { mutableStateOf(false) }
    val requireAccount: (() -> Unit) -> Unit = { action -> if (isSignedIn) action() else showAccountSheet = true }
    val membership = koinInject<MembershipRepository>()
    val isPremium by membership.isActive.collectAsState(initial = true)
    var showPremiumSheet by rememberSaveable { mutableStateOf(false) }
    val appStatus = koinInject<AppStatusRepository>()
    val status by appStatus.status.collectAsState()
    var updateLater by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current
    LaunchedEffect(appStatus) { appStatus.check() }
    // Scan Me needs an account and then Premium; without Premium the 07 sheet offers plans or an invite code instead.
    val openScanMe: () -> Unit = { requireAccount { if (isPremium) navController.navigateOnce(ScanMeRoute) else showPremiumSheet = true } }
    val openPlans: () -> Unit = { requireAccount { navController.navigateOnce(MembershipPlansRoute) } }

    // Every pop here is the push slide in reverse. composable() can't set a back-swipe transition per screen, so
    // without these the swipe falls back to the library's shrink-and-fade, which no screen uses.
    NavHost(
        navController,
        startDestination = OnboardingGraphRoute,
        predictivePopEnterTransition = { pushSwipePopEnter() },
        predictivePopExitTransition = { pushSwipePopExit() },
    ) {
        onboardingGraph(
            navController = navController,
            resumeRoute = { onboarding().resumeRoute() },
            onFinished = {
                onIntroCompleted()
                navController.navigateOnce(ChooseSideRoute) { popUpTo<OnboardingGraphRoute> { inclusive = true } }
            },
        )
        chooseSideGraph(
            onContinueAsCustomer = {
                onSideEntered(AppSide.Customer)
                navController.navigateOnce(CustomerRoute) { popUpTo<ChooseSideRoute> { inclusive = true } }
            },
            onContinueAsBusiness = {
                // Saved only once the account check passes, so a blocked business choice isn't remembered.
                requireAccount {
                    onSideEntered(AppSide.Business)
                    navController.navigateOnce(BusinessRoute) { popUpTo<ChooseSideRoute> { inclusive = true } }
                }
            },
            onSignIn = { navController.navigateOnce(SignInRoute) },
        )
        // Switching sides: the new shell fades in over the old one, which stays fully opaque underneath until
        // the fade ends, so the window background never flashes through and the shared header looks still.
        composable<CustomerRoute>(
            enterTransition = { if (initialState.destination.hasRoute<BusinessRoute>()) sideSwitchEnter() else null },
            exitTransition = {
                when {
                    targetState.destination.hasRoute<BusinessRoute>() -> sideSwitchExit()
                    targetState.destination.isPushedOverTabs() -> pushExit()
                    else -> null
                }
            },
            popEnterTransition = { if (initialState.destination.isPushedOverTabs()) pushPopEnter() else null },
        ) { entry ->
            CustomerShell(
                savedStateHandle = entry.savedStateHandle,
                onScanMe = openScanMe,
                onSwitchToBusiness = {
                    requireAccount {
                        onSideEntered(AppSide.Business)
                        sideSwitched = true
                        navController.navigateOnce(BusinessRoute) { popUpTo<CustomerRoute> { inclusive = true } }
                    }
                },
                onSignIn = { navController.navigateOnce(SignInRoute) },
                onOpenGallery = if (isDebug) {
                    { navController.navigateOnce(GalleryRoute) }
                } else {
                    null
                },
                onOpenCategories = { navController.navigateOnce(CategoriesRoute) },
                onOpenCategory = { navController.navigateOnce(CategoryRoute(it)) },
                onOpenStore = { navController.navigateOnce(StoreDetailRoute(it)) },
                onOpenVisit = { navController.navigateOnce(VisitReceiptRoute(it)) },
                onOpenPayment = { navController.navigateOnce(PaymentReceiptRoute(it)) },
                onOpenNotifications = { navController.navigateOnce(NotificationsRoute) },
                onOpenPersonalDetails = { navController.navigateOnce(PersonalDetailsRoute) },
                onOpenDeleteAccount = { navController.navigateOnce(DeleteAccountRoute) },
                onOpenOrderHistory = { navController.navigateOnce(OrderHistoryRoute) },
                onOpenHelp = { navController.navigateOnce(HelpRoute) },
                onOpenInvite = { navController.navigateOnce(InviteRoute) },
                onOpenPlans = openPlans,
                onOpenSavedPlaces = { navController.navigateOnce(SavedPlacesRoute) },
                onDemoAppStatus = if (isDebug) appStatus::showNextDemoStatus else null,
                switchedIn = sideSwitched,
            )
        }
        composable<BusinessRoute>(
            enterTransition = { if (initialState.destination.hasRoute<CustomerRoute>()) sideSwitchEnter() else null },
            exitTransition = {
                when {
                    targetState.destination.hasRoute<CustomerRoute>() -> sideSwitchExit()
                    targetState.destination.isServiceScreen() || targetState.destination.isStoreScreen() || targetState.destination.isReportScreen() ||
                        targetState.destination.hasRoute<HelpRoute>() -> pushExit()
                    else -> null
                }
            },
            popEnterTransition = {
                val from = initialState.destination
                if (from.isServiceScreen() || from.isStoreScreen() || from.isReportScreen() || from.hasRoute<HelpRoute>()) pushPopEnter() else null
            },
        ) { entry ->
            BusinessShell(
                savedStateHandle = entry.savedStateHandle,
                onScanMember = { navController.navigateOnce(ScanMemberRoute()) },
                onEnterCode = { navController.navigateOnce(ScanMemberRoute(enterCode = true)) },
                onSwitchToPersonal = {
                    onSideEntered(AppSide.Customer)
                    sideSwitched = true
                    navController.navigateOnce(CustomerRoute) { popUpTo<BusinessRoute> { inclusive = true } }
                },
                onOpenNotifications = { navController.navigateOnce(NotificationsRoute) },
                onAddService = { navController.navigateOnce(ServiceEditorRoute()) },
                onEditService = { navController.navigateOnce(ServiceEditorRoute(it)) },
                onManageCategories = { navController.navigateOnce(ServiceCategoriesRoute) },
                onOpenStoreScreen = { navController.navigateOnce(it) },
                onOpenReportScreen = { navController.navigateOnce(it) },
                onOpenHelp = { navController.navigateOnce(HelpRoute) },
                canSwitchDemoStage = isDebug,
                switchedIn = sideSwitched,
            )
        }
        storeScreensGraph(
            onBack = navController::navigateUpOnce,
            onOpenPhotos = { navController.navigateOnce(StorePhotosRoute) },
            onClosed = { navController.navigateOnce(BusinessClosedRoute) { popUpTo<CloseBusinessRoute> { inclusive = true } } },
            onGoToPersonal = {
                onSideEntered(AppSide.Customer)
                navController.navigateOnce(CustomerRoute) { popUpTo<BusinessRoute> { inclusive = true } }
            },
        )
        reportScreensGraph(
            onBack = navController::navigateUpOnce,
            onEditService = { navController.navigateOnce(ServiceEditorRoute(it)) },
            onContactSupport = { navController.navigateOnce(HelpRoute) },
        )
        serviceScreensGraph(
            onBack = navController::navigateUpOnce,
            onManageCategories = { navController.navigateOnce(ServiceCategoriesRoute) },
        )
        scanMeGraph(
            onBack = navController::navigateUpOnce,
            onReviewVisit = { storeId, rating -> navController.navigateOnce(WriteReviewRoute(storeId, rating)) },
            onRenew = { navController.navigateOnce(MembershipPlansRoute) { popUpTo<ScanMeRoute> { inclusive = true } } },
        )
        membershipGraph(
            onBack = navController::navigateUpOnce,
            onOpenInvoice = { navController.navigateOnce(InvoiceRoute(it)) },
            onOpenJoin = { navController.navigateOnce(JoinPlanRoute) },
            onInvoiceSubmitted = { navController.navigateOnce(CallToPayRoute) { popUpTo<MembershipPlansRoute> { inclusive = true } } },
            onActivated = { navController.navigateOnce(MembershipActivatedRoute) { popUpTo<CustomerRoute> { inclusive = false } } },
            onBackToWallet = { navController.popBackStack<CustomerRoute>(inclusive = false) },
            onShowQr = { navController.navigateOnce(ScanMeRoute) { popUpTo<CustomerRoute> { inclusive = false } } },
            onStartExploring = { navController.popBackStack<CustomerRoute>(inclusive = false) },
        )
        categoryGraph(
            onBack = navController::navigateUpOnce,
            onOpenCategory = { navController.navigateOnce(CategoryRoute(it)) },
            onOpenStore = { navController.navigateOnce(StoreDetailRoute(it)) },
        )
        storeDetailGraph(
            onBack = navController::navigateUpOnce,
            onScanMe = openScanMe,
            onWriteReview = { requireAccount { navController.navigateOnce(WriteReviewRoute(it)) } },
            onShowAllReviews = { navController.navigateOnce(it) },
        )
        reviewGraph(
            onClose = navController::navigateUpOnce,
            // From a store, that store is underneath on its Reviews tab; from Scan Me, open the store's full list instead.
            onSeeAllReviews = { storeId ->
                if (navController.previousBackStackEntry?.destination?.hasRoute<StoreDetailRoute>() == true) {
                    navController.navigateUpOnce()
                } else {
                    navController.navigateOnce(StoreReviewsRoute(storeId)) { popUpTo<WriteReviewRoute> { inclusive = true } }
                }
            },
            onBackToHome = { navController.popBackStack<CustomerRoute>(inclusive = false) },
        )
        scanMemberGraph(
            onBack = navController::navigateUpOnce,
            onOpenBill = { navController.navigateOnce(BillRoute(it)) },
            // The receipt replaces the scan and the bill, so closing it lands back on the business tabs.
            onOpenReceipt = { navController.navigateOnce(ReceiptRoute(it)) { popUpTo<ScanMemberRoute> { inclusive = true } } },
            onAddService = { navController.navigateOnce(ServiceEditorRoute()) },
            onScanNext = { navController.navigateOnce(ScanMemberRoute()) { popUpTo<BusinessRoute> { inclusive = false } } },
            onBackHome = {
                navController.getBackStackEntry<BusinessRoute>().savedStateHandle.requestTab(0)
                navController.popBackStack<BusinessRoute>(inclusive = false)
            },
        )
        profileScreensGraph(
            onBack = navController::navigateUpOnce,
            onAccountDeleted = { firstName ->
                navController.navigateOnce(AccountDeletedRoute(firstName)) { popUpTo<DeleteAccountRoute> { inclusive = true } }
            },
            onLoggedOut = { navController.popBackStack<CustomerRoute>(inclusive = false) },
            onDone = { navController.popBackStack<CustomerRoute>(inclusive = false) },
            onOpenStore = { navController.navigateOnce(StoreDetailRoute(it)) },
            onExplore = { navController.popBackStack<CustomerRoute>(inclusive = false) },
        )
        notificationsGraph(
            onBack = navController::navigateUpOnce,
            onExplore = { navController.popBackStack<CustomerRoute>(inclusive = false) },
            onOpenTarget = { target ->
                when (target) {
                    is NotificationTarget.RateVisit -> requireAccount { navController.navigateOnce(WriteReviewRoute(target.storeId)) }
                    is NotificationTarget.VisitReceipt -> navController.navigateOnce(VisitReceiptRoute(target.visitId))
                    is NotificationTarget.Store -> navController.navigateOnce(StoreDetailRoute(target.storeId))
                    is NotificationTarget.PaymentReceipt -> navController.navigateOnce(PaymentReceiptRoute(target.paymentId))
                }
            },
        )
        walletReceiptsGraph(
            onBack = navController::navigateUpOnce,
            onRateVisit = { storeId -> requireAccount { navController.navigateOnce(WriteReviewRoute(storeId)) } },
            onOpenVisit = { navController.navigateOnce(VisitReceiptRoute(it)) },
        )
        composable<SignInRoute> { SignInStub(onBack = navController::navigateUpOnce) }
        if (isDebug) {
            composable<GalleryRoute> { KhazenaComponentGallery() }
        }
    }

    if (showPremiumSheet) {
        PremiumRequiredSheet(
            onSeePlans = {
                showPremiumSheet = false
                navController.navigateOnce(MembershipPlansRoute)
            },
            onInviteCode = {
                showPremiumSheet = false
                navController.navigateOnce(JoinPlanRoute)
            },
            onDismiss = { showPremiumSheet = false },
        )
    }

    when (val current = status) {
        AppStatus.Ok -> Unit
        is AppStatus.UpdateAvailable -> if (!updateLater) {
            UpdateAvailableSheet(APP_VERSION, current.latestVersion, onUpdate = { runCatching { uriHandler.openUri(storeLink()) } }, onLater = { updateLater = true })
        }
        is AppStatus.UpdateRequired -> UpdateRequiredScreen(APP_VERSION, current.latestVersion) { runCatching { uriHandler.openUri(storeLink()) } }
        is AppStatus.Maintenance -> MaintenanceScreen(current.backAt) { scope.launch { appStatus.check() } }
        AppStatus.Unavailable -> SomethingWentWrongScreen(
            onClose = { scope.launch { appStatus.check() } },
            onGoHome = {
                scope.launch { appStatus.check() }
                navController.popBackStack<CustomerRoute>(inclusive = false)
            },
        )
    }

    if (showAccountSheet) {
        AccountRequiredSheet(
            onDismiss = { showAccountSheet = false },
            onSignIn = {
                showAccountSheet = false
                navController.navigateOnce(SignInRoute)
            },
        )
    }
}

@Composable
private fun SignInStub(onBack: () -> Unit) = Box {
    KhazenaPlaceholder(stringResource(Res.string.sign_in), stringResource(CoreRes.string.coming_soon))
    KhazenaIconButton(
        KhazenaIcons.ArrowLeft,
        stringResource(CoreRes.string.back),
        onBack,
        Modifier.statusBarsPadding().padding(KhazenaSpacing.screenMargin),
    )
}

// shortcut: kept in step with androidApp versionName by hand, like Profile's footer, until a shared build-config exists.
private const val APP_VERSION = "1.0"

// shortcut: the App Store link has no app id until the listing exists.
private fun storeLink(): String =
    if (getPlatform().name.startsWith("Android")) "https://play.google.com/store/apps/details?id=com.khazena.khazena" else "https://apps.apple.com/app/khazena"

// Screens pushed over the customer tabs slide in iOS-style, and Home drifts underneath them.
private fun sideSwitchEnter(): EnterTransition = fadeIn(tween(SIDE_SWITCH_MILLIS, easing = KhazenaMotion.EmphasizedDecelerate))

// Held opaque for the whole fade, then dropped in one frame once the new side covers it.
private fun sideSwitchExit(): ExitTransition = fadeOut(tween(durationMillis = 1, delayMillis = SIDE_SWITCH_MILLIS))

private const val SIDE_SWITCH_MILLIS = 380

private fun NavDestination.isPushedOverTabs(): Boolean = isCategoryScreen() || hasRoute<StoreDetailRoute>() || hasRoute<WriteReviewRoute>() ||
    hasRoute<VisitReceiptRoute>() || hasRoute<PaymentReceiptRoute>() || hasRoute<NotificationsRoute>() ||
    hasRoute<PersonalDetailsRoute>() || hasRoute<DeleteAccountRoute>() || hasRoute<AccountDeletedRoute>() ||
    hasRoute<OrderHistoryRoute>() || hasRoute<HelpRoute>() || hasRoute<InviteRoute>() ||
    hasRoute<MembershipPlansRoute>() || hasRoute<InvoiceRoute>() || hasRoute<CallToPayRoute>() || hasRoute<JoinPlanRoute>() ||
    hasRoute<MembershipActivatedRoute>() || hasRoute<SavedPlacesRoute>()
