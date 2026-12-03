package id.ac.itera.laporkampus.platform

import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNUserNotificationCenter

/** Implementasi iOS untuk [Pemberitahu] menggunakan [UNUserNotificationCenter]. */
class PemberitahuIos : Pemberitahu {
    override fun tampilkan(judul: String, isi: String) {
        val center = UNUserNotificationCenter.currentNotificationCenter()
        center.requestAuthorizationWithOptions(
            UNAuthorizationOptionAlert or UNAuthorizationOptionSound,
        ) { granted, _ ->
            if (!granted) return@requestAuthorizationWithOptions
            val konten = UNMutableNotificationContent().apply {
                setTitle(judul)
                setBody(isi)
            }
            val request = UNNotificationRequest.requestWithIdentifier(
                identifier = "status_${judul.hashCode()}",
                content = konten,
                trigger = null,
            )
            center.addNotificationRequest(request, withCompletionHandler = null)
        }
    }
}
