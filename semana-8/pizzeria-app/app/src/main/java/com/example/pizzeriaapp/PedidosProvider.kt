package com.example.pizzeriaapp

import android.content.ContentProvider
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import java.io.FileNotFoundException

/** Contrato de lectura de pedidos sin datos de contacto. */
class PedidosProvider : ContentProvider() {
    private val storage get() = (requireNotNull(context).applicationContext as PizzeriaApplication).storage

    override fun onCreate() = true

    override fun getType(uri: Uri): String? = when (matcher.match(uri)) {
        LISTADO -> "vnd.android.cursor.dir/vnd.$AUTHORITY.pedido"
        CSV -> "text/csv"
        else -> null
    }

    override fun query(
        uri: Uri, projection: Array<out String>?, selection: String?,
        selectionArgs: Array<out String>?, sortOrder: String?
    ): Cursor {
        val ruta = matcher.match(uri)
        require(ruta == LISTADO || ruta == CSV) { "URI no soportada." }
        require(selection == null && selectionArgs == null && sortOrder == null) {
            "El listado no admite selección ni orden personalizado."
        }
        if (ruta == CSV) {
            val columnas = projection?.toList() ?: listOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE)
            return MatrixCursor(columnas.toTypedArray()).apply {
                addRow(columnas.map {
                    when (it) {
                        OpenableColumns.DISPLAY_NAME -> "pedidos.csv"
                        OpenableColumns.SIZE -> null // Exportación generada al abrir el stream.
                        else -> null
                    }
                })
            }
        }
        val columnas = projection?.toList() ?: COLUMNAS
        require(columnas.all { it in COLUMNAS }) { "Proyección no permitida." }
        return MatrixCursor(columnas.toTypedArray()).apply {
            storage.exportar().forEach { fila ->
                val valores = mapOf("_id" to fila.numero, "numero" to fila.numero, "estado" to fila.estado, "total" to fila.total)
                addRow(columnas.map(valores::getValue))
            }
            setNotificationUri(requireNotNull(context).contentResolver, uri)
        }
    }

    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
        if (matcher.match(uri) != CSV || mode != "r") throw FileNotFoundException("Solo lectura de pedidos.csv.")
        val filas = storage.exportar()
        return openPipeHelper(uri, "text/csv", Bundle.EMPTY, filas) { salida, _, _, _, datos ->
            ParcelFileDescriptor.AutoCloseOutputStream(salida).bufferedWriter(Charsets.UTF_8).use { writer ->
                writer.appendLine("numero,estado,total")
                datos.orEmpty().forEach { writer.appendLine("${it.numero},${it.estado},${it.total}") }
            }
        }
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri = throw UnsupportedOperationException("Solo lectura.")
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int =
        throw UnsupportedOperationException("Solo lectura.")
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int =
        throw UnsupportedOperationException("Solo lectura.")

    companion object {
        const val AUTHORITY = "com.example.pizzeriaapp.pedidos"
        val CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY/pedidos")
        val CSV_URI: Uri = Uri.parse("content://$AUTHORITY/pedidos.csv")
        private const val LISTADO = 1
        private const val CSV = 2
        private val COLUMNAS = listOf("_id", "numero", "estado", "total")
        private val matcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(AUTHORITY, "pedidos", LISTADO)
            addURI(AUTHORITY, "pedidos.csv", CSV)
        }
    }
}
