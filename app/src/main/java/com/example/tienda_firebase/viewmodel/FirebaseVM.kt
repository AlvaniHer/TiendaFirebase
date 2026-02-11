package com.example.tienda_firebase.viewmodel


import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.tienda_firebase.modelo.Producto
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FirebaseVM: ViewModel(){
    //boolean para el error
    private val _emailError = MutableStateFlow(false)
    val emailError = _emailError.asStateFlow()

    private val db= Firebase.firestore //estado para el firestore
    private val productosCollection=db.collection("productos")
    private val _productos= MutableStateFlow <List<Producto>>(emptyList()) //Es el "almacen" donde se guardan los datos reales, como son mutables, solo este archivo puede modificar su contenido
    val productos: StateFlow<List<Producto>> = _productos.asStateFlow() //Solo lectura, la pantalla puede ver los datos, pero no puede cambiarlos directamente


    fun validaremail(email: String){
        //si el email no tiene @ no es un correo
        if (email.isEmpty()) {
            _emailError.value = false // Si está vacío, no grites todavía
        } else {
            _emailError.value = !email.contains("@")
        }

    }
    fun registrarUsuario(
        auth: FirebaseAuth,
        email: String,
        password: String,
        confPassword: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        // Validamos primero: ¿Son iguales las contraseñas?
        if (password != confPassword) {
            onFailure("Las contraseñas no coinciden")
            return
        }
        // Validamos: ¿Es muy corta?
        if (password.length < 6) {
            onFailure("La contraseña debe tener al menos 6 caracteres")
            return
        }
        //si esta bien
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onSuccess()
                } else {
                    onFailure(task.exception?.message ?: "Error desconocido")
                }
            }
    }
    init {
        obtenerProductos()
    }
    private fun obtenerProductos() {
        //escucha cambios en tiempo real
        productosCollection.addSnapshotListener{ snapshot, error -> //mira la coleccion de productos contantemente
            if(error != null){//si falla
                return@addSnapshotListener //se para el codigo
            }
            if(snapshot != null){ //si no hay error
                val productosList=snapshot.documents.mapNotNull{ doc -> //recupera los datos de firebase (doc (uno a uno)) y los convierte al modelo producto
                    val  producto =doc.toObject(Producto::class.java) //el producto se convierte en el modelo producto
                    producto?.id=doc.id //id generado automaticamente por firebase, lo pegamos en nuestra app
                    producto //ya esta hecho
                }
                _productos.value=productosList //pasa a la lista de productos
            }

        }
    }
    // Función para el boton de añadir producto
    fun añadirProducto(nombre:String, precio: String, urlImagen:String,descripcion:String) {
        val producto= Producto(nombre=nombre, precio=precio, urlImagen = urlImagen, descripcion = descripcion  )
        productosCollection.add(producto)
            .addOnFailureListener { e ->
                Log.e("Error Firebase", "Error al guardar: ${e.message}",e)
            }
            .addOnSuccessListener {  }
            .addOnCompleteListener {  }
    }
    fun eliminarProducto(productoId: String) {
       productosCollection.document(productoId)
           .delete()
           .addOnSuccessListener {
               Log.i("Firebase", "Borrado correcto")
           }
           .addOnFailureListener { e ->
               Log.e("Error Firebase", "Error al eliminar: ${e.message}", e)
           }
    }
    fun editarProducto(productoId: String, nuevonombre:String,nuevoprecio:String, nuevaurl:String, nuevadescripcion:String ){
        val datosActualizados=mutableMapOf<String,Any>()

        if(nuevonombre.isNotBlank()){
            datosActualizados["nombre"]=nuevonombre
        }
        if(nuevoprecio.isNotBlank()){
            datosActualizados["precio"]=nuevoprecio
        }
        if(nuevaurl.isNotBlank()){
            datosActualizados["urlImagen"]=nuevaurl
        }
        if(nuevadescripcion.isNotBlank()){
            datosActualizados["descripcion"]=nuevadescripcion
        }
        //si esta vacio avisamos y no seguimos
        if (datosActualizados.isEmpty()) {
            Log.w("Firebase", "No hay datos para actualizar. Revisa los campos de texto.")
            return
        }
        productosCollection.document(productoId)
            .update(datosActualizados)
            .addOnSuccessListener {
                Log.i("Firebase","Borrado correcto")
            }
            .addOnFailureListener { e ->
                Log.e("Error Firebase","Error al actualizar: ${e.message}",e)
            }
    }

    //función para la pantalla de detalles
    fun obtenerProductoPorId(id: String): Producto? {
        return _productos.value.find{ it.id == id }
    }
}


