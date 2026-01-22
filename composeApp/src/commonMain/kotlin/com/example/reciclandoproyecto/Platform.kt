package com.example.reciclandoproyecto

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform