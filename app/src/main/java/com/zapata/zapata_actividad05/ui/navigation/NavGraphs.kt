package com.zapata.zapata_actividad05.ui.navigation


import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.zapata.zapata_actividad05.ui.CursoViewModel
import com.zapata.zapata_actividad05.ui.screens.FormScreen
import com.zapata.zapata_actividad05.ui.screens.ListScreen

object Routes {
    const val LIST = "list"
    const val FORM = "form"
}

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val vm: CursoViewModel = viewModel()

    NavHost(navController = navController, startDestination = Routes.LIST) {
        composable(Routes.LIST) {
            ListScreen(
                vm = vm,
                onAdd = {
                    vm.resetForm()
                    navController.navigate(Routes.FORM)
                },
                onEdit = { id ->
                    vm.loadForEdit(id)
                    navController.navigate(Routes.FORM + "/$id")
                }
            )
        }
        composable(
            route = Routes.FORM + "/{id}",
            arguments = listOf(navArgument("id") {
                type = NavType.IntType
                defaultValue = -1
            })
        ) { backStackEntry ->
            FormScreen(
                vm = vm,
                onBack = { navController.popBackStack() }
            )
        }
        // Allow direct access to form without id
        composable(Routes.FORM) {
            FormScreen(vm = vm, onBack = { navController.popBackStack() })
        }
    }
}
