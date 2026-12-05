package dev.georgejr.fitme.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import dev.georgejr.fitme.R
import dev.georgejr.fitme.core.AppContainer
import dev.georgejr.fitme.ui.goals.GoalsScreen
import dev.georgejr.fitme.ui.goals.GoalsViewModel
import dev.georgejr.fitme.ui.home.HomeScreen
import dev.georgejr.fitme.ui.home.HomeViewModel
import dev.georgejr.fitme.ui.nutrients.NutrientDetailScreen

@Composable
fun FitMeNavHost(
    container: AppContainer,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    val goalsViewModelFactory = viewModelFactory {
        initializer {
            GoalsViewModel(goalRepository = container.goalRepository)
        }
    }
    val homeViewModelFactory = viewModelFactory {
        initializer {
            HomeViewModel(
                mealRepository = container.mealRepository,
                goalRepository = container.goalRepository,
                preferenceRepository = container.preferenceRepository,
            )
        }
    }

    NavHost(
        navController = navController,
        startDestination = HomeRoute,
        modifier = modifier,
    ) {
        composable<HomeRoute> {
            val viewModel: HomeViewModel = viewModel(factory = homeViewModelFactory)
            val state by viewModel.state.collectAsStateWithLifecycle()
            HomeScreen(
                state = state,
                onOpenNutrients = { navController.navigate(NutrientDetailRoute) },
                onNewMeal = { navController.navigate(AddMealRoute) },
                onSetGoals = { navController.navigate(GoalsRoute) },
                onViewMeal = { navController.navigate(ComingSoonRoute(title = "Ver refeição")) },
                onEditMeal = { navController.navigate(ComingSoonRoute(title = "Editar refeição")) },
                onDeleteMeal = { navController.navigate(ComingSoonRoute(title = "Excluir refeição")) },
            )
        }
        composable<NutrientDetailRoute> {
            val viewModel: HomeViewModel = viewModel(factory = homeViewModelFactory)
            val state by viewModel.state.collectAsStateWithLifecycle()
            NutrientDetailScreen(
                state = state,
                onBack = { navController.popBackStack() },
            )
        }
        composable<AddMealRoute> {
            ComingSoonScreen(
                title = stringResource(R.string.home_new_meal),
                onBack = { navController.popBackStack() },
            )
        }
        composable<GoalsRoute> {
            val viewModel: GoalsViewModel = viewModel(factory = goalsViewModelFactory)
            val state by viewModel.state.collectAsStateWithLifecycle()
            LaunchedEffect(viewModel) {
                viewModel.saved.collect { navController.popBackStack() }
            }
            GoalsScreen(
                state = state,
                onValueChange = viewModel::onValueChange,
                onSave = viewModel::save,
                onBack = { navController.popBackStack() },
            )
        }
        composable<ComingSoonRoute> { entry ->
            ComingSoonScreen(
                title = entry.toRoute<ComingSoonRoute>().title,
                onBack = { navController.popBackStack() },
            )
        }
    }
}

@Composable
private fun ComingSoonScreen(
    title: String,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = title, style = MaterialTheme.typography.titleLarge)
        Text(
            text = stringResource(R.string.coming_soon),
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
        )
        TextButton(onClick = onBack, modifier = Modifier.padding(top = 16.dp)) {
            Text(text = stringResource(R.string.back))
        }
    }
}
