package com.example.tienda_firebase.Navegacion


import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.tienda_firebase.viewmodel.FirebaseVM
import com.example.tienda_firebase.Pantallas.HomeScreen
import com.example.tienda_firebase.Pantallas.LoginScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tienda_firebase.Pantallas.DetallesScreen
import com.example.tienda_firebase.Pantallas.RegistroScreen
import com.google.firebase.Firebase
import com.google.firebase.auth.auth


@Composable
fun GestionNavegacion(){
    val auth= Firebase.auth //instancia de firebase
    val pilaNavegacion = rememberNavBackStack(Routes.Login) //se empieza en en login

    NavDisplay(
        backStack = pilaNavegacion,
        onBack = {pilaNavegacion.removeLastOrNull()},
        entryProvider = { key ->
            when(key){
                //Pantalla Login
                is Routes.Login -> NavEntry(key) {
                    val vm: FirebaseVM= viewModel()
                    LoginScreen(
                        auth=auth, //se pasa la firebase
                        viewModel = vm, //se pasa el viewmodel
                        onLoginOk = {
                            pilaNavegacion.add(Routes.Home) //si se hace bien el login va a home
                        },
                        navegaARegistro = {
                            pilaNavegacion.add(Routes.Registro)
                        }
                    )
                }
                //Pantalla registro
                is Routes.Registro-> NavEntry(key) {
                    val vm: FirebaseVM = viewModel()
                    RegistroScreen(
                        auth=auth,
                        viewModel = vm,
                        registroOK ={
                            pilaNavegacion.add(Routes.Home)
                        },
                        onNavegaAtras = {
                            pilaNavegacion.removeLastOrNull()
                        }
                    )
                }
                // panatalla home
                is Routes.Home -> NavEntry(key){
                    val vm: FirebaseVM=viewModel()
                    HomeScreen(
                        viewModel=vm,
                        email = auth.currentUser?.email ?: "Usuario",//email que nos da el firebase
                        navegaADetalle = {idRecibido:String -> //el id del firebase=al que hemos añadido al codigo se envia aqui
                            pilaNavegacion.add(Routes.Detalles(id=idRecibido)) //y asi se mueve a la pantalla detalle
                        },
                    )
                }
                is Routes.Detalles -> NavEntry(key) {
                    val vm: FirebaseVM = viewModel()
                    val route = key as Routes.Detalles
                    val producto = vm.obtenerProductoPorId(route.id)

                    if (producto != null) {
                        DetallesScreen(
                            producto = producto,
                            viewModel = vm, // el vm para que pueda añadir al carrito
                            navegaAtras = { pilaNavegacion.removeLastOrNull() }
                        )
                    } else {
                        Text("Producto no encontrado")
                    }
                }


                else -> NavEntry(key){
                    Text("Error: Ruta no Encontrada")
                }
            }
        }
    )
}