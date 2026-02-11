package com.example.tienda_firebase.Pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tienda_firebase.modelo.Producto
import com.example.tienda_firebase.viewmodel.FirebaseVM
import com.example.tienda_firebase.R
import androidx.compose.foundation.lazy.items


@Composable
fun HomeScreen(viewModel: FirebaseVM = viewModel(), email: String = "Usuario", navegaADetalle: (String) -> Unit){
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->

        val productos by viewModel.productos.collectAsState()
        var idSeleccionado by remember { mutableStateOf("") }
        var nombre by remember {mutableStateOf("")}
        var precio by remember { mutableStateOf("") }
        var urlImagen by remember { mutableStateOf("") }
        var descripcion by remember { mutableStateOf("") }

        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text(
                text = "Bienvenido ${email}",
                style = MaterialTheme.typography.headlineMedium, //Usamos 'tertiary' porque ahí se guardan las 'letras'
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                    Column(Modifier.padding(8.dp)) {
                        OutlinedTextField(
                            value = nombre,
                            onValueChange = { nombre = it },
                            label = { Text("Nombre") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = precio,
                            onValueChange = { precio = it },
                            label = { Text("Precio") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = urlImagen,
                            onValueChange = { urlImagen = it },
                            label = { Text("URL Imagen") },
                            modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(
                            value = descripcion,
                            onValueChange = { descripcion = it },
                            label = { Text("Descripcion") },
                            modifier = Modifier.fillMaxWidth())

                        //boton añadir producto
                        Button(
                            onClick ={
                                if (idSeleccionado.isEmpty()){ //si esta vacio
                                    viewModel.añadirProducto(nombre,precio,urlImagen,descripcion)
                                    nombre=""
                                    precio=""
                                    urlImagen=""
                                    descripcion=""
                                }else { //estoy editando
                                    viewModel.editarProducto(
                                        idSeleccionado,
                                        nombre,
                                        precio,
                                        urlImagen,
                                        descripcion
                                    )
                                    //vaciamos el id para que el próximo sea nuevo
                                    idSeleccionado = ""
                                }
                                // Limpiamos SIEMPRE al terminar, sea añadir o editar
                                nombre = ""; precio = ""; urlImagen = ""; descripcion = ""
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if(idSeleccionado.isEmpty())"Añadir Producto" else "Confirmar Edicion")
                        }
                    }
            }
            Spacer(modifier = Modifier.height(16.dp))

                //listar Productos
            LazyColumn(modifier = Modifier.weight(1f)) {
                    items(productos){prod -> //por cada producto
                        ProdItemCard( //la card o tarjeta
                            producto =prod,
                            onUpdate ={
                                //los datos se pasan de nuevo a los cuadros de escritura
                                idSeleccionado=prod.id //para que recuerde el id del producto que voy a editar
                                nombre = prod.nombre
                                precio = prod.precio
                                descripcion = prod.descripcion
                                urlImagen = prod.urlImagen
                               },
                            onDelete ={viewModel.eliminarProducto(prod.id)}, //se puede borrar
                            navegaADetalle = {navegaADetalle(prod.id)} //se ven los detalles del producto
                        )

                    }
            }
        }

    }

}


//esta es la funcion que se repite para cada card= cada producto (con su diseño y llamado a funciones)
@Composable
fun ProdItemCard(producto: Producto, onUpdate: () -> Unit, onDelete: () -> Unit, navegaADetalle: (String) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = producto.nombre, style = MaterialTheme.typography.titleMedium)
                Text(text = "${producto.precio}€", style = MaterialTheme.typography.bodySmall)
            }
            Row {
                IconButton(
                    onClick = {onUpdate()}
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.lapiz), //mi vector personalizado
                        contentDescription = "Editar",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(
                    onClick = {onDelete()}
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.papelera), //mi vector personalizado
                        contentDescription = "Eliminar",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(
                    onClick = {navegaADetalle (producto.id)}
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.lupa), //mi vector personalizado
                        contentDescription = "Ver detalle",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

        }

    }
}

