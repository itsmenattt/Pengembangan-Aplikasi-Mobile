package id.ac.itera.laporkampus.data

import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ServerResponseException

/** Menerjemahkan exception Ktor/jaringan menjadi kalimat yang dimengerti pengguna. */
fun pesanUntuk(e: Throwable): String = when (e) {
    is HttpRequestTimeoutException -> "Server terlalu lama menjawab. Coba lagi."
    is ClientRequestException -> if (e.response.status.value == 404) {
        "Laporan tidak ditemukan."
    } else {
        "Permintaan ditolak server."
    }
    is ServerResponseException -> "Server sedang bermasalah. Coba lagi nanti."
    else -> "Tidak bisa terhubung. Periksa internet."
}
