package id.ac.itera.laporkampus.platform

import android.annotation.SuppressLint
import android.content.Context
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import id.ac.itera.laporkampus.shared.R

private const val KANAL_STATUS_ID = "status"

/** Mendaftarkan channel notifikasi status laporan satu kali saat aplikasi Android dimulai. */
fun buatKanalNotifikasi(context: Context) {
    val kanal = NotificationChannelCompat.Builder(
        KANAL_STATUS_ID,
        NotificationManagerCompat.IMPORTANCE_DEFAULT,
    ).setName("Status laporan").build()
    NotificationManagerCompat.from(context).createNotificationChannel(kanal)
}

/** Implementasi [Pemberitahu] Android menggunakan [NotificationManagerCompat] dan channel `status`. */
class PemberitahuAndroid(private val context: Context) : Pemberitahu {
    @SuppressLint("MissingPermission")
    override fun tampilkan(judul: String, isi: String) {
        val nm = NotificationManagerCompat.from(context)
        if (!nm.areNotificationsEnabled()) return
        val notif = NotificationCompat.Builder(context, KANAL_STATUS_ID)
            .setSmallIcon(R.drawable.ic_lapor)
            .setContentTitle(judul)
            .setContentText(isi)
            .setAutoCancel(true)
            .build()
        nm.notify(judul.hashCode(), notif)
    }
}
