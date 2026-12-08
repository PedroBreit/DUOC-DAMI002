package com.example.pizzeriaapp

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.ui.theme.*

@Composable
fun PantallaInventario(e: RegistroEstado, cantidad: (String, String) -> Unit, reponer: (String) -> Unit, volver: () -> Unit) {
    Encabezado("Gestionar inventario", volver)
    Text("Existencias y reposición", color = TextoSecundario)
    e.stock.forEach { (ingrediente, actual) ->
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = SuperficieOscura)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(ingrediente, color = TextoPrincipal); Text("Stock: $actual", color = TextoSecundario) }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = e.cantidades[ingrediente].orEmpty(), onValueChange = { cantidad(ingrediente, it) }, label = { Text("Cantidad") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    Button(onClick = { reponer(ingrediente) }, enabled = e.reposicionValida[ingrediente] == true) { Text("Reponer") }
                }
            }
        }
    }
}
