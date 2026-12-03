package id.ac.itera.laporkampus.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

// Endpoint publik JSONPlaceholder tanpa garis miring di akhir.
const val BASE_URL = "https://jsonplaceholder.typicode.com"

/** Klien REST API LaporKampus untuk operasi GET semua, GET satu, dan POST laporan baru. */
class LaporanApi(private val client: HttpClient) {
    suspend fun semua(): List<LaporanDto> =
        client.get("$BASE_URL/posts").body()

    suspend fun ambil(id: Int): LaporanDto =
        client.get("$BASE_URL/posts/$id").body()

    suspend fun kirim(baru: LaporanBaruDto): LaporanDto =
        client.post("$BASE_URL/posts") {
            contentType(ContentType.Application.Json)
            setBody(baru)
        }.body()
}
