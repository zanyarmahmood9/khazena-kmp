package com.khazena.khazena.navigation

import org.koin.compose.koinInject
import com.khazena.khazena.core.domain.merchant.MerchantStage
import com.khazena.khazena.core.domain.merchant.MerchantRepository
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.Composable
import androidx.lifecycle.SavedStateHandle
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.feature.business.home.presentation.BusinessHomeRoute
import com.khazena.khazena.feature.business.home.presentation.businessHomeGraph
import com.khazena.khazena.feature.business.profile.presentation.CloseBusinessRoute
import com.khazena.khazena.feature.business.profile.presentation.StoreAgreementRoute
import com.khazena.khazena.feature.business.profile.presentation.StoreDetailsRoute
import com.khazena.khazena.feature.business.profile.presentation.StoreDocumentsRoute
import com.khazena.khazena.feature.business.profile.presentation.StoreHoursRoute
import com.khazena.khazena.feature.business.profile.presentation.StoreOfferRoute
import com.khazena.khazena.feature.business.profile.presentation.StoreRoute
import com.khazena.khazena.feature.business.profile.presentation.storeGraph
import com.khazena.khazena.feature.business.reports.presentation.PriceReportRoute
import com.khazena.khazena.feature.business.reports.presentation.ReportReviewsRoute
import com.khazena.khazena.feature.business.reports.presentation.ReportsRoute
import com.khazena.khazena.feature.business.reports.presentation.reportsGraph
import com.khazena.khazena.feature.business.services.presentation.ServicesRoute
import com.khazena.khazena.feature.business.services.presentation.servicesGraph
import com.khazena.khazena.feature.home.presentation.HomeRoute
import com.khazena.khazena.feature.home.presentation.homeGraph
import com.khazena.khazena.feature.profile.presentation.ProfileRoute
import com.khazena.khazena.feature.profile.presentation.profileGraph
import com.khazena.khazena.feature.search.presentation.SearchRoute
import com.khazena.khazena.feature.search.presentation.searchGraph
import com.khazena.khazena.feature.wallet.presentation.WalletRoute
import com.khazena.khazena.feature.wallet.presentation.walletGraph
import khazena.core.presentation.generated.resources.Res
import khazena.core.presentation.generated.resources.tab_home
import khazena.core.presentation.generated.resources.tab_profile
import khazena.core.presentation.generated.resources.tab_reports
import khazena.core.presentation.generated.resources.tab_scan_me
import khazena.core.presentation.generated.resources.tab_scan_member
import khazena.core.presentation.generated.resources.tab_search
import khazena.core.presentation.generated.resources.tab_services
import khazena.core.presentation.generated.resources.tab_store
import khazena.core.presentation.generated.resources.tab_wallet
import org.jetbrains.compose.resources.stringResource

private val customerTabs = listOf(
    ShellTab(HomeRoute, Res.string.tab_home, KhazenaIcons.TabHome, KhazenaIcons.TabHomeOn),
    ShellTab(SearchRoute, Res.string.tab_search, KhazenaIcons.TabSearch, KhazenaIcons.TabSearchOn),
    ShellTab(WalletRoute, Res.string.tab_wallet, KhazenaIcons.TabWallet, KhazenaIcons.TabWalletOn),
    ShellTab(ProfileRoute, Res.string.tab_profile, KhazenaIcons.TabProfile, KhazenaIcons.TabProfileOn),
)

private val businessTabs = listOf(
    ShellTab(BusinessHomeRoute, Res.string.tab_home, KhazenaIcons.TabHome, KhazenaIcons.TabHomeOn),
    ShellTab(ServicesRoute, Res.string.tab_services, KhazenaIcons.TabServices, KhazenaIcons.TabServicesOn),
    ShellTab(ReportsRoute, Res.string.tab_reports, KhazenaIcons.TabReports, KhazenaIcons.TabReportsOn),
    ShellTab(StoreRoute, Res.string.tab_store, KhazenaIcons.TabStore, KhazenaIcons.TabStoreOn),
)

@Composable
internal fun CustomerShell(
    savedStateHandle: SavedStateHandle,
    onScanMe: () -> Unit,
    onSwitchToBusiness: () -> Unit,
    onSignIn: () -> Unit,
    onOpenGallery: (() -> Unit)?,
    onOpenCategories: () -> Unit,
    onOpenCategory: (String) -> Unit,
    onOpenStore: (String) -> Unit,
    onOpenVisit: (String) -> Unit,
    onOpenPayment: (String) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenPersonalDetails: () -> Unit,
    onOpenDeleteAccount: () -> Unit,
    onOpenOrderHistory: () -> Unit,
    onOpenHelp: () -> Unit,
    onOpenInvite: () -> Unit,
    onOpenPlans: () -> Unit,
    onOpenSavedPlaces: () -> Unit,
    onDemoAppStatus: (() -> Unit)?,
    switchedIn: Boolean,
) = TabShell(
    tabs = customerTabs,
    switchedIn = switchedIn,
    savedStateHandle = savedStateHandle,
    actionIcon = KhazenaIcons.TabScan,
    actionLabel = stringResource(Res.string.tab_scan_me),
    onAction = onScanMe,
) { selectTab ->
    homeGraph(
        onSwitchAccount = onSwitchToBusiness,
        onOpenSearch = { selectTab(customerTabs.indexOfFirst { it.route == SearchRoute }) },
        onOpenWallet = { selectTab(customerTabs.indexOfFirst { it.route == WalletRoute }) },
        onScanMe = onScanMe,
        onOpenCategories = onOpenCategories,
        onOpenCategory = onOpenCategory,
        onOpenStore = onOpenStore,
        onOpenNotifications = onOpenNotifications,
    )
    searchGraph(onOpenStore = onOpenStore, onOpenCategory = onOpenCategory, onOpenCategories = onOpenCategories)
    walletGraph(
        onScanMe = onScanMe,
        onOpenVisit = onOpenVisit,
        onOpenPayment = onOpenPayment,
        onOpenNotifications = onOpenNotifications,
        onOpenPlans = onOpenPlans,
        onOpenOrderHistory = onOpenOrderHistory,
    )
    profileGraph(
        onSignIn = onSignIn,
        onOpenGallery = onOpenGallery,
        onOpenPersonalDetails = onOpenPersonalDetails,
        onOpenDeleteAccount = onOpenDeleteAccount,
        onOpenWallet = { selectTab(customerTabs.indexOfFirst { it.route == WalletRoute }) },
        onJoinAsMerchant = onSwitchToBusiness,
        onOpenOrderHistory = onOpenOrderHistory,
        onOpenHelp = onOpenHelp,
        onOpenInvite = onOpenInvite,
        onOpenSavedPlaces = onOpenSavedPlaces,
        onDemoAppStatus = onDemoAppStatus,
    )
}

@Composable
internal fun BusinessShell(
    savedStateHandle: SavedStateHandle,
    onScanMember: () -> Unit,
    onEnterCode: () -> Unit,
    onSwitchToPersonal: () -> Unit,
    onOpenNotifications: () -> Unit,
    onAddService: () -> Unit,
    onEditService: (String) -> Unit,
    onManageCategories: () -> Unit,
    onOpenStoreScreen: (Any) -> Unit,
    onOpenReportScreen: (Any) -> Unit,
    onOpenHelp: () -> Unit,
    canSwitchDemoStage: Boolean,
    switchedIn: Boolean,
) {
    val stage by koinInject<MerchantRepository>().stage.collectAsState()
    TabShell(
        tabs = businessTabs,
        switchedIn = switchedIn,
        savedStateHandle = savedStateHandle,
        actionIcon = KhazenaIcons.TabScan,
        actionLabel = stringResource(Res.string.tab_scan_member),
        onAction = onScanMember,
        // Members can't be scanned until the store is approved (B01a).
        actionEnabled = stage != MerchantStage.InReview,
    ) { selectTab ->
        businessHomeGraph(
            onSwitchAccount = onSwitchToPersonal,
            onScanMember = onScanMember,
            onEnterCode = onEnterCode,
            onOpenNotifications = onOpenNotifications,
            onOpenServices = { selectTab(businessTabs.indexOfFirst { it.route == ServicesRoute }) },
            onOpenReports = { selectTab(businessTabs.indexOfFirst { it.route == ReportsRoute }) },
            onOpenStore = { selectTab(businessTabs.indexOfFirst { it.route == StoreRoute }) },
            canSwitchDemoStage = canSwitchDemoStage,
        )
        servicesGraph(onAddService = onAddService, onEditService = onEditService, onManageCategories = onManageCategories)
        reportsGraph(
            onOpenReviews = { onOpenReportScreen(ReportReviewsRoute) },
            onOpenPriceReport = { onOpenReportScreen(PriceReportRoute(it)) },
            onScanMember = onScanMember,
            onEditService = onEditService,
        )
        storeGraph(
            onOpenDetails = { onOpenStoreScreen(StoreDetailsRoute) },
            onOpenHours = { onOpenStoreScreen(StoreHoursRoute) },
            onOpenOffer = { onOpenStoreScreen(StoreOfferRoute) },
            onOpenDocuments = { onOpenStoreScreen(StoreDocumentsRoute) },
            onOpenAgreement = { onOpenStoreScreen(StoreAgreementRoute) },
            onOpenHelp = onOpenHelp,
            onSwitchToPersonal = onSwitchToPersonal,
            onCloseBusiness = { onOpenStoreScreen(CloseBusinessRoute) },
        )
    }
}
