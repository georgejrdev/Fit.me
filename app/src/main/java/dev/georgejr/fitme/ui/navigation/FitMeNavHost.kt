package dev.georgejr.fitme.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import dev.georgejr.fitme.R
import dev.georgejr.fitme.core.AppContainer
import dev.georgejr.fitme.ui.common.FitMeBottomBar
import dev.georgejr.fitme.ui.common.FitMeTab
import dev.georgejr.fitme.ui.common.FitMeTopBar
import dev.georgejr.fitme.ui.food.FoodFormScreen
import dev.georgejr.fitme.ui.food.FoodFormViewModel
import dev.georgejr.fitme.ui.goals.GoalsScreen
import dev.georgejr.fitme.ui.goals.GoalsViewModel
import dev.georgejr.fitme.ui.home.HomeScreen
import dev.georgejr.fitme.ui.home.HomeViewModel
import dev.georgejr.fitme.ui.meal.MealEditScreen
import dev.georgejr.fitme.ui.meal.MealEditViewModel
import dev.georgejr.fitme.ui.meal.MealViewScreen
import dev.georgejr.fitme.ui.meal.MealViewViewModel
import dev.georgejr.fitme.ui.nutrients.NutrientDetailScreen
import dev.georgejr.fitme.ui.theme.Paper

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

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentTab = if (backStackEntry?.destination?.route?.contains("GoalsRoute") == true) {
        FitMeTab.Goals
    } else {
        FitMeTab.Home
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Paper,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { FitMeTopBar() },
        bottomBar = {
            FitMeBottomBar(
                current = currentTab,
                onHome = {
                    navController.navigate(HomeRoute) {
                        popUpTo(HomeRoute) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onGoals = {
                    navController.navigate(GoalsRoute) {
                        popUpTo(HomeRoute) { inclusive = false }
                        launchSingleTop = true
                    }
                },
            )
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HomeRoute,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable<HomeRoute> {
                val viewModel: HomeViewModel = viewModel(factory = homeViewModelFactory)
                val state by viewModel.state.collectAsStateWithLifecycle()
                // SPEC D36: a process left open overnight must not keep showing yesterday.
                val lifecycleOwner = LocalLifecycleOwner.current
                DisposableEffect(lifecycleOwner, viewModel) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            viewModel.refreshDate()
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }
                HomeScreen(
                    state = state,
                    onOpenNutrients = { navController.navigate(NutrientDetailRoute) },
                    onNewMeal = { navController.navigate(AddMealRoute) },
                    onViewMeal = { mealId -> navController.navigate(ViewMealRoute(mealId)) },
                    onEditMeal = { mealId -> navController.navigate(EditMealRoute(mealId)) },
                    onDeleteMeal = viewModel::deleteMeal,
                )
            }
            composable<NutrientDetailRoute> {
                val viewModel: HomeViewModel = viewModel(factory = homeViewModelFactory)
                val state by viewModel.state.collectAsStateWithLifecycle()
                NutrientDetailScreen(
                    state = state,
                    onTogglePin = viewModel::togglePin,
                    onBack = { navController.popBackStack() },
                    pinLimitEvents = viewModel.pinLimit,
                )
            }
            composable<AddMealRoute> {
                val viewModel: MealEditViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer {
                            MealEditViewModel(
                                mealId = null,
                                mealRepository = container.mealRepository,
                                foodRepository = container.foodRepository,
                            )
                        }
                    },
                )
                val state by viewModel.state.collectAsStateWithLifecycle()
                LaunchedEffect(viewModel) {
                    viewModel.saved.collect { navController.popBackStack() }
                }
                LaunchedEffect(Unit) {
                    viewModel.reloadIfClean()
                }
                MealEditScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                    onTypeChange = viewModel::onTypeChange,
                    onAddFood = viewModel::openPicker,
                    onRemoveItem = viewModel::removeItem,
                    onSave = viewModel::save,
                    onClosePicker = viewModel::closePicker,
                    onQueryChange = viewModel::onQueryChange,
                    onFoodClick = viewModel::onFoodClick,
                    onQuantityChange = viewModel::onQuantityChange,
                    onAddSelected = viewModel::addSelectedFood,
                    onCreateFood = { navController.navigate(AddFoodRoute) },
                    onEditFood = { foodId -> navController.navigate(EditFoodRoute(foodId)) },
                )
            }
            composable<EditMealRoute> { entry ->
                val mealId = entry.toRoute<EditMealRoute>().mealId
                val viewModel: MealEditViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer {
                            MealEditViewModel(
                                mealId = mealId,
                                mealRepository = container.mealRepository,
                                foodRepository = container.foodRepository,
                            )
                        }
                    },
                )
                val state by viewModel.state.collectAsStateWithLifecycle()
                LaunchedEffect(viewModel) {
                    viewModel.saved.collect { navController.popBackStack() }
                }
                LaunchedEffect(Unit) {
                    viewModel.reloadIfClean()
                }
                MealEditScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                    onTypeChange = viewModel::onTypeChange,
                    onAddFood = viewModel::openPicker,
                    onRemoveItem = viewModel::removeItem,
                    onSave = viewModel::save,
                    onClosePicker = viewModel::closePicker,
                    onQueryChange = viewModel::onQueryChange,
                    onFoodClick = viewModel::onFoodClick,
                    onQuantityChange = viewModel::onQuantityChange,
                    onAddSelected = viewModel::addSelectedFood,
                    onCreateFood = { navController.navigate(AddFoodRoute) },
                    onEditFood = { foodId -> navController.navigate(EditFoodRoute(foodId)) },
                )
            }
            composable<ViewMealRoute> { entry ->
                val mealId = entry.toRoute<ViewMealRoute>().mealId
                val viewModel: MealViewViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer {
                            MealViewViewModel(mealId = mealId, mealRepository = container.mealRepository)
                        }
                    },
                )
                val state by viewModel.state.collectAsStateWithLifecycle()
                MealViewScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                )
            }
            composable<AddFoodRoute> {
                val viewModel: FoodFormViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer {
                            FoodFormViewModel(foodId = null, foodRepository = container.foodRepository)
                        }
                    },
                )
                val state by viewModel.state.collectAsStateWithLifecycle()
                LaunchedEffect(viewModel) {
                    viewModel.saved.collect { navController.popBackStack() }
                }
                FoodFormScreen(
                    state = state,
                    onNameChange = viewModel::onNameChange,
                    onBrandChange = viewModel::onBrandChange,
                    onReferenceQuantityChange = viewModel::onReferenceQuantityChange,
                    onUnitChange = viewModel::onUnitChange,
                    onNutrientChange = viewModel::onNutrientChange,
                    onSave = viewModel::save,
                    onArchive = viewModel::onArchiveClick,
                    onBack = { navController.popBackStack() },
                    onConfirmDuplicate = viewModel::onConfirmDuplicate,
                    onDismissDuplicate = viewModel::onDismissDuplicate,
                    onConfirmRefresh = viewModel::onConfirmRefresh,
                    onDeclineRefresh = viewModel::onDeclineRefresh,
                    onConfirmArchive = viewModel::onConfirmArchive,
                    onDismissArchive = viewModel::onDismissArchive,
                )
            }
            composable<EditFoodRoute> { entry ->
                val foodId = entry.toRoute<EditFoodRoute>().foodId
                val viewModel: FoodFormViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer {
                            FoodFormViewModel(
                                foodId = foodId,
                                foodRepository = container.foodRepository,
                            )
                        }
                    },
                )
                val state by viewModel.state.collectAsStateWithLifecycle()
                LaunchedEffect(viewModel) {
                    viewModel.saved.collect { navController.popBackStack() }
                }
                FoodFormScreen(
                    state = state,
                    onNameChange = viewModel::onNameChange,
                    onBrandChange = viewModel::onBrandChange,
                    onReferenceQuantityChange = viewModel::onReferenceQuantityChange,
                    onUnitChange = viewModel::onUnitChange,
                    onNutrientChange = viewModel::onNutrientChange,
                    onSave = viewModel::save,
                    onArchive = viewModel::onArchiveClick,
                    onBack = { navController.popBackStack() },
                    onConfirmDuplicate = viewModel::onConfirmDuplicate,
                    onDismissDuplicate = viewModel::onDismissDuplicate,
                    onConfirmRefresh = viewModel::onConfirmRefresh,
                    onDeclineRefresh = viewModel::onDeclineRefresh,
                    onConfirmArchive = viewModel::onConfirmArchive,
                    onDismissArchive = viewModel::onDismissArchive,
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
