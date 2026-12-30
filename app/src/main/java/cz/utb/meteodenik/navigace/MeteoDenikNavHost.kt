package cz.utb.meteodenik.navigace

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cz.utb.meteodenik.ui.mesta.MestaViewModel
import cz.utb.meteodenik.ui.mesta.SeznamMestObrazovka
import cz.utb.meteodenik.ui.detail.DetailObrazovka

@Composable
fun MeteoDenikNavHost() {
    val navController = rememberNavController()

    val mestaViewModel: MestaViewModel = viewModel()
    val uiState by mestaViewModel.uiState.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = Seznam
    ) {
        composable<Seznam> {
            SeznamMestObrazovka(
                onMestoKliknuto = { id ->
                    navController.navigate(Detail(mestoId = id)) {
                        launchSingleTop = true
                    }
                },
                mestaViewModel = mestaViewModel
            )
        }

        composable<Detail> { backStackEntry ->
            DetailObrazovka(
                onZpet = {
                    navController.popBackStack()
                }
            )
        }
    }
}
