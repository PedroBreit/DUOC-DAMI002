package com.example.pizzeriaapp

import android.content.Context
import android.util.AtomicFile
import com.example.pizzeriaapp.domain.*
import com.example.pizzeriaapp.logic.GestionPizzeria
import com.example.pizzeriaapp.logic.OperacionesPizzeria
import com.example.pizzeriaapp.logic.RepositorioPizzeria
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileNotFoundException
import java.time.LocalDate

internal data class DatosPizzeria(
    val clientes: List<Cliente>,
    val pedidos: List<Pedido>,
    val stock: Map<String, Int>,
    val repartidores: List<RepartidorInfoGuardado>
)

internal data class RepartidorInfoGuardado(
    val nombre: String,
    val contacto: String,
    val distancia: Double,
    val pedido: Int?
)

internal data class FilaExportacion(val numero: Int, val estado: String, val total: Int)

internal class PizzeriaStorage(context: Context, nombre: String = "pizzeria-v1.json") {
    private val archivo = AtomicFile(File(context.filesDir, nombre))
    private val legado = context.getSharedPreferences("pizzeria_semana8", Context.MODE_PRIVATE)

    @Synchronized
    fun leer(): DatosPizzeria? {
        val contenido = try {
            archivo.readFully().toString(Charsets.UTF_8)
        } catch (_: FileNotFoundException) {
            return null
        }
        return decodificar(JSONObject(contenido))
    }

    @Synchronized
    fun guardar(datos: DatosPizzeria) {
        val bytes = codificar(datos).toString().toByteArray(Charsets.UTF_8)
        val stream = archivo.startWrite()
        try {
            stream.write(bytes)
            archivo.finishWrite(stream)
        } catch (error: Exception) {
            archivo.failWrite(stream)
            throw error
        }
        // AtomicFile reports some finalization errors in Logcat.
        check(archivo.readFully().contentEquals(bytes)) { "La escritura no se completó." }
    }

    fun historico(): List<FilaExportacion> =
        JSONArray(legado.getString("pedidos_resumen", "[]")).objetos {
            FilaExportacion(getInt("numero"), getString("estado"), getInt("total"))
        }

    fun exportar(): List<FilaExportacion> {
        val actuales = leer()?.pedidos.orEmpty().map {
            FilaExportacion(it.numero, it.estado.etiqueta, it.calcularTotal().total)
        }
        return (actuales + historico()).distinctBy { it.numero }.sortedByDescending { it.numero }
    }
}

internal fun datosIniciales() = DatosPizzeria(
    clientes = listOf(
        Cliente("Ana Pérez", "+56 (912) 345-6789", "ana@example.com"),
        Cliente("Luis Soto", "+56 (912) 111-2222", "luis@example.com")
    ),
    pedidos = emptyList(),
    stock = GestionPizzeria.STOCK_INICIAL,
    repartidores = OperacionesPizzeria(RepositorioPizzeria()).repartidoresActuales().map {
        RepartidorInfoGuardado(it.nombre, it.contacto, it.distanciaKm, it.numeroPedido)
    }
)

private fun codificar(datos: DatosPizzeria): JSONObject = JSONObject().apply {
    put("version", 1)
    put("clientes", JSONArray(datos.clientes.map { it.json() }))
    put("stock", JSONObject(datos.stock))
    put("pedidos", JSONArray(datos.pedidos.map { pedido ->
        JSONObject().apply {
            put("numero", pedido.numero)
            put("cliente", pedido.cliente.json())
            put("fecha", pedido.fecha.toString())
            put("estado", pedido.estado.name)
            put("notas", pedido.notas ?: JSONObject.NULL)
            put("productos", JSONArray(pedido.productos.map { producto ->
                JSONObject().apply {
                    put("nombre", producto.nombre)
                    put("precio", producto.precio)
                    put("categoria", producto.categoria)
                    put("ingredientes", JSONObject(producto.ingredientes))
                    put("promocionable", esPromocionable(producto))
                }
            }))
        }
    }))
    put("repartidores", JSONArray(datos.repartidores.map {
        JSONObject().apply {
            put("nombre", it.nombre)
            put("contacto", it.contacto)
            put("distancia", it.distancia)
            put("pedido", it.pedido ?: JSONObject.NULL)
        }
    }))
}

private fun decodificar(json: JSONObject): DatosPizzeria {
    check(json.getInt("version") == 1) { "Versión de almacenamiento desconocida." }
    return DatosPizzeria(
        clientes = json.getJSONArray("clientes").objetos { cliente() },
        pedidos = json.getJSONArray("pedidos").objetos {
            val productos = getJSONArray("productos").objetos {
                val ingredientes = getJSONObject("ingredientes").cantidades()
                if (getBoolean("promocionable")) {
                    PizzaPromocionable(getString("nombre"), getInt("precio"), ingredientes)
                } else {
                    Producto(getString("nombre"), getInt("precio"), ingredientes, getString("categoria"))
                }
            }
            Pedido(
                getInt("numero"), getJSONObject("cliente").cliente(), productos,
                if (isNull("notas")) null else getString("notas"),
                LocalDate.parse(getString("fecha")), EstadoPedido.valueOf(getString("estado"))
            )
        },
        stock = json.getJSONObject("stock").cantidades(),
        repartidores = json.getJSONArray("repartidores").objetos {
            RepartidorInfoGuardado(
                getString("nombre"), getString("contacto"), getDouble("distancia"),
                if (isNull("pedido")) null else getInt("pedido")
            )
        }
    )
}

private fun Cliente.json(): JSONObject = JSONObject()
    .put("nombre", nombre).put("contacto", contacto).put("correo", correo)

private fun JSONObject.cliente() = Cliente(getString("nombre"), getString("contacto"), getString("correo"))
private fun JSONObject.cantidades() = keys().asSequence().associateWith(::getInt)
private fun <T> JSONArray.objetos(convertir: JSONObject.() -> T): List<T> =
    List(length()) { getJSONObject(it).convertir() }
