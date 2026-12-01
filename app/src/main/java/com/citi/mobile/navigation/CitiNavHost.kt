package com.citi.mobile.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.citi.mobile.data.MockBank
import com.citi.mobile.feature.account.AccountDetailScreen
import com.citi.mobile.feature.card.CardControlsScreen
import com.citi.mobile.feature.deposit.DepositScreen
import com.citi.mobile.feature.home.HomeScreen
import com.citi.mobile.feature.profile.ProfileScreen
import com.citi.mobile.feature.signin.SignInScreen
import com.citi.mobile.feature.spending.SpendingScreen
import com.citi.mobile.feature.transfer.TransferScreen
import com.citi.mobile.feature.verify.VerifyScreen
import com.citi.mobile.ui.components.BottomTab

@Composable
fun CitiNavHost(navController: NavHostController = rememberNavController()) {
    fun backToHome() {
        navController.popBackStack(Routes.HOME, inclusive = false)
    }

    fun selectTab(tab: BottomTab) {
        when (tab) {
            BottomTab.HOME -> navController.navigate(Routes.HOME) {
                popUpTo(Routes.HOME) { inclusive = true }
                launchSingleTop = true
            }
            BottomTab.PAY -> navController.navigate(Routes.transfer())
            BottomTab.INSIGHTS -> navController.navigate(Routes.SPENDING)
            BottomTab.PROFILE -> navController.navigate(Routes.PROFILE) {
                popUpTo(Routes.HOME)
                launchSingleTop = true
            }
        }
    }

    NavHost(navController = navController, startDestination = Routes.SIGN_IN) {
        composable(Routes.SIGN_IN) {
            SignInScreen(onSignIn = { navController.navigate(Routes.VERIFY) })
        }
        composable(Routes.VERIFY) {
            VerifyScreen(
                onBack = { navController.popBackStack() },
                onVerified = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.SIGN_IN) { inclusive = true }
                    }
                },
            )
        }
        composable(Routes.HOME) {
            HomeScreen(
                onOpenAccount = { id ->
                    if (id == MockBank.CARD_ID) navController.navigate(Routes.CARD)
                    else navController.navigate(Routes.account(id))
                },
                onTransfer = { navController.navigate(Routes.transfer()) },
                onPayBills = { navController.navigate(Routes.transfer(MockBank.CARD_ID)) },
                onDeposit = { navController.navigate(Routes.DEPOSIT) },
                onInsights = { navController.navigate(Routes.SPENDING) },
                onTabSelected = ::selectTab,
            )
        }
        composable(
            Routes.ACCOUNT,
            arguments = listOf(navArgument("accountId") { type = NavType.StringType }),
        ) { entry ->
            AccountDetailScreen(
                accountId = entry.arguments?.getString("accountId") ?: MockBank.CHECKING_ID,
                onBack = { navController.popBackStack() },
            )
        }
        composable(Routes.SPENDING) {
            SpendingScreen(onBack = { navController.popBackStack() })
        }
        composable(
            Routes.TRANSFER,
            arguments = listOf(navArgument("payeeId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            }),
        ) { entry ->
            TransferScreen(
                initialPayeeId = entry.arguments?.getString("payeeId"),
                onClose = { navController.popBackStack() },
                onDone = ::backToHome,
            )
        }
        composable(Routes.CARD) {
            CardControlsScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.DEPOSIT) {
            DepositScreen(
                onClose = { navController.popBackStack() },
                onDone = ::backToHome,
            )
        }
        composable(Routes.PROFILE) {
            ProfileScreen(
                onTabSelected = ::selectTab,
                onSignOut = {
                    navController.navigate(Routes.SIGN_IN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
            )
        }
    }
}
