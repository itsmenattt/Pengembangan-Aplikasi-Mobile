package id.ac.itera.laporkampus

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform