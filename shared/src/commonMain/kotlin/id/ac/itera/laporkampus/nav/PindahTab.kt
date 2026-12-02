package id.ac.itera.laporkampus.nav

import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController

/** Berpindah tab dengan membersihkan tumpukan antar-tab sambil menyimpan dan memulihkan state tiap tab. */
fun pindahTab(nav: NavHostController, rute: Any) {
    nav.navigate(rute) {
        popUpTo(nav.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
