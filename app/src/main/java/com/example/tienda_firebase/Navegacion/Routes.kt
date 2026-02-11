package com.example.tienda_firebase.Navegacion

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable;


@Serializable
sealed class Routes: NavKey {

    @Serializable
    data object Login:Routes()

    @Serializable
    data object Registro: Routes()

    @Serializable
    data object Home: Routes()

    @Serializable
    data class Detalles(val id: String): Routes()

}
