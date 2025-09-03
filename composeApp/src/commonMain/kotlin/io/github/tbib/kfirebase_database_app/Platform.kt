package io.github.tbib.kfirebase_database_app

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform