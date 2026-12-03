package id.ac.itera.laporkampus.platform

import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents

/** Implementasi iOS untuk [PenyediaLokasi] menggunakan [CLLocationManager]. */
class PenyediaLokasiIos : PenyediaLokasi {
    @OptIn(ExperimentalForeignApi::class)
    override suspend fun sekarang(): Koordinat? {
        val status = CLLocationManager.authorizationStatus()
        if (status != kCLAuthorizationStatusAuthorizedWhenInUse &&
            status != kCLAuthorizationStatusAuthorizedAlways
        ) {
            return null
        }
        val loc = CLLocationManager().location ?: return null
        return loc.coordinate.useContents { Koordinat(latitude, longitude) }
    }
}
