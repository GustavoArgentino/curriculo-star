package br.com.curriculostar.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import br.com.curriculostar.app.ui.jobs.JobsScreen
import br.com.curriculostar.app.ui.resumes.MyResumesScreen
import kotlinx.serialization.Serializable

sealed interface Route

@Serializable
data object ResumesRoute : Route

@Serializable
data object JobsRoute : Route

private data class Tab(val route: Route, val label: String, val icon: ImageVector)

private val tabs = listOf(
	Tab(ResumesRoute, "Currículos", Icons.Outlined.Description),
	Tab(JobsRoute, "Vagas", Icons.Outlined.Work),
)

@Composable
fun CurriculoStarNavHost(onSignOut: () -> Unit) {
	val navController = rememberNavController()
	val currentEntry by navController.currentBackStackEntryAsState()
	val currentDestination = currentEntry?.destination

	Scaffold(
		bottomBar = {
			NavigationBar {
				tabs.forEach { tab ->
					NavigationBarItem(
						selected = currentDestination?.hasRoute(tab.route::class) == true,
						onClick = {
							navController.navigate(tab.route) {
								popUpTo(navController.graph.findStartDestination().id) { saveState = true }
								launchSingleTop = true
								restoreState = true
							}
						},
						icon = { Icon(tab.icon, contentDescription = null) },
						label = { Text(tab.label) },
					)
				}
			}
		},
	) { spacing ->
		NavHost(
			navController = navController,
			startDestination = ResumesRoute,
			modifier = Modifier.padding(bottom = spacing.calculateBottomPadding()),
		) {
			composable<ResumesRoute> { MyResumesScreen(onSignOut = onSignOut) }
			composable<JobsRoute> { JobsScreen() }
		}
	}
}
