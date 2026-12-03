package id.ac.itera.laporkampus.data

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/** Membuat satu instance HttpClient untuk seluruh aplikasi memakai engine platform aktif. */
fun buatClient(
    abaikanKunciAsing: Boolean = true,
    timeoutMs: Long = 10_000,
): HttpClient = HttpClient {
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = abaikanKunciAsing })
    }
    install(HttpTimeout) {
        requestTimeoutMillis = timeoutMs
    }
    expectSuccess = true
}
