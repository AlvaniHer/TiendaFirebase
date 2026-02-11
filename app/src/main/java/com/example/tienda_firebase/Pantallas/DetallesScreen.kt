package com.example.tienda_firebase.Pantallas



import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.tienda_firebase.modelo.Producto
import com.example.tienda_firebase.viewmodel.FirebaseVM

@Composable
fun DetallesScreen(producto: Producto, viewModel: FirebaseVM= viewModel(), navegaAtras:() -> Unit ){ //parametros: recibe funciones (en gestion de navegacion),estas se hacen cuando se pulsa el boton
    Scaffold(containerColor = MaterialTheme.colorScheme.background) {paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            // IMAGEN
            AsyncImage(
                model = producto.urlImagen, // Asegúrate de que se llame así en tu clase Producto
                contentDescription = "Imagen de ${producto.nombre}",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                contentScale = ContentScale.Crop
            )
            //contenedor de informacion
            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center, //alinea el contenido en el centro vertical de la pantalla
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween, // Separa los elementos al máximo
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    //contenido del texto
                    Text(
                        text = producto.nombre,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Text(
                        text = "${producto.precio}€",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
                //texto de descripcion
                Text(
                    text = producto.descripcion,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.secondary,
                )
                // Empujamos los botones hacia abajo
                Spacer(modifier = Modifier.weight(1f))

                //botones
                TextButton(
                    onClick = navegaAtras,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Atrás",color=MaterialTheme.colorScheme.secondary)
                }
            }
        }
    }
}