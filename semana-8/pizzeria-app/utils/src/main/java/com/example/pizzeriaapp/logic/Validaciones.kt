
package com.example.pizzeriaapp.logic

// Validación de correos electrónicos mediante Regex.
fun correoEsValido(correo: String): Boolean {
    val patron = Regex(
        "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    )
    return patron.matches(correo.trim())
}

// Valida y normaliza un correo.
fun validarCorreo(correo: String): String {
    require(correoEsValido(correo)) {
        "Correo inválido. Ejemplo: nombre@dominio.com"
    }
    return correo.trim().lowercase()
}

// Formato original: +XX (XXX) XXX-XXXX.
// También se aceptan móviles chilenos de 11 dígitos con código de país.
fun formatearTelefono(telefono: String): String? {
    if (telefono.any { it !in '0'..'9' && it !in "+ ()-." }) return null
    val digitos = telefono.filter { it in '0'..'9' }
    if (digitos.length == 11 && digitos.startsWith("569")) {
        return "+56 9 ${digitos.substring(3, 7)} ${digitos.substring(7)}"
    }

    if (!Regex("^\\d{12}$").matches(digitos)) {
        return null
    }

    val pais = digitos.substring(0, 2)
    val area = digitos.substring(2, 5)
    val central = digitos.substring(5, 8)
    val numero = digitos.substring(8, 12)

    return "+$pais ($area) $central-$numero"
}

fun validarTelefono(telefono: String): String {
    return formatearTelefono(telefono)
        ?: throw IllegalArgumentException(
            "Teléfono inválido. Ejemplo: +56 9 1234 5678"
        )
}

// Rango utilizado en la Semana 3.
fun cantidadPermitida(cantidad: Int): Boolean {
    return cantidad in 1..100
}

// Conversión segura para entradas desde Android.
fun registrarCantidad(texto: String): Int? {
    val cantidad = texto.toIntOrNull()
    return cantidad?.takeIf { cantidadPermitida(it) }
}
