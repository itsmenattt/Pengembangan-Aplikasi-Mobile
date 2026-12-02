package id.ac.itera.laporkampus.nav

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

/** Representasi satu item tab pada NavigationBar LaporKampus. */
data class Tab(
    val rute: Any,
    val label: String,
    val ikon: ImageVector,
)

/** Tiga tab utama yang tampil di menu bawah aplikasi. */
val daftarTab = listOf(
    Tab(RuteBeranda, "Beranda", Icons.Default.Home),
    Tab(RuteAsisten, "Asisten", Icons.Default.Info),
    Tab(RuteProfil, "Profil", Icons.Default.Person),
)
