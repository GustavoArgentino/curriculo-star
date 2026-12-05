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
import androidx.navigation.toRoute
import br.com.curriculostar.app.ui.jobs.JobsScreen
import br.com.curriculostar.app.ui.resumes.MyResumesScreen
import br.com.curriculostar.app.ui.resumes.ResumeEditorScreen
import kotlinx.serialization.Serializable

sealed interface Route

@Serializable
data object ResumesRoute : Route

@Serializable
data object JobsRoute : Route

@Serializable
data class ResumeEditorRoute(val resumeId: String? = null) : Route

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
	val inATab = tabs.any { currentDestination?.hasRoute(it.route::class) == true }

	Scaffold(
		bottomBar = {
			if (inATab) {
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
			}
		},
	) { spacing ->
		NavHost(
			navController = navController,
			startDestination = ResumesRoute,
			modifier = Modifier.padding(bottom = spacing.calculateBottomPadding()),
		) {
			composable<ResumesRoute> {
				MyResumesScreen(
					onSignOut = onSignOut,
					onCreate = { navController.navigate(ResumeEditorRoute()) },
					onEdit = { id -> navController.navigate(ResumeEditorRoute(id)) },
				)
			}
			composable<ResumeEditorRoute> { entry ->
				ResumeEditorScreen(
					resumeId = entry.toRoute<ResumeEditorRoute>().resumeId,
					onBack = {
						if (navController.currentDestination?.hasRoute(ResumeEditorRoute::class) == true) {
							navController.popBackStack()
						}
					},
				)
			}
			composable<JobsRoute> { JobsScreen() }
		}
	}
}
