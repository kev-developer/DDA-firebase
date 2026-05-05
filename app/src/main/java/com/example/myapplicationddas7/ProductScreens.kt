package com.example.myapplicationddas7

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(onNavigateToAdd: () -> Unit) {
    val db = FirebaseFirestore.getInstance()
    var products by remember { mutableStateOf<List<Product>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        db.collection("productos")
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    isLoading = false
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    products = snapshot.toObjects(Product::class.java)
                }
                isLoading = false
            }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Lista de Productos") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToAdd) {
                Text("+")
            }
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
                items(products) { product ->
                    ListItem(
                        headlineContent = { Text(product.nombre) },
                        supportingContent = { Text("Código: ${product.codigo} | Stock: ${product.stock}") }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductScreen(onNavigateBack: () -> Unit) {
    val db = FirebaseFirestore.getInstance()
    var nombre by remember { mutableStateOf("") }
    var codigo by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Agregar Producto") }) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = codigo,
                onValueChange = { codigo = it },
                label = { Text("Código") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = stock,
                onValueChange = { stock = it },
                label = { Text("Stock") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    isSaving = true
                    val product = Product(
                        nombre = nombre,
                        codigo = codigo,
                        stock = stock.toIntOrNull() ?: 0
                    )
                    db.collection("productos")
                        .add(product)
                        .addOnSuccessListener {
                            isSaving = false
                            onNavigateBack()
                        }
                        .addOnFailureListener {
                            isSaving = false
                        }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSaving && nombre.isNotEmpty() && codigo.isNotEmpty()
            ) {
                if (isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("Guardar Producto")
                }
            }
        }
    }
}
