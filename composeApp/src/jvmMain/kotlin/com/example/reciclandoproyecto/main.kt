package com.example.reciclandoproyecto

import App
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Aprender Palabras (PC Version)"
    ) {
        // ¡Llamamos a la MISMA App compartida!
        App()
    }
}