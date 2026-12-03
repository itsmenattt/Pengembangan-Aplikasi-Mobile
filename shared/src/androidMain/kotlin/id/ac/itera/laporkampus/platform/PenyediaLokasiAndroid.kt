package id.ac.itera.laporkampus.platform

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.core.content.ContextCompat

/** Implementasi [PenyediaLokasi] Android memakai [LocationManager] setelah memeriksa izin lokasi. */
class PenyediaLokasiAndroid(private val context: Context) : PenyediaLokasi {
    @SuppressLint("MissingPermission")
    override suspend fun sekarang(): Koordinat? {
        val adaFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        val adaCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        if (!adaFine && !adaCoarse) return null

        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val gps = if (adaFine) manager.getLastKnownLocation(LocationManager.GPS_PROVIDER) else null
        val net = manager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
        val terpilih = gps ?: net ?: return null
        return Koordinat(terpilih.latitude, terpilih.longitude)
    }
}
