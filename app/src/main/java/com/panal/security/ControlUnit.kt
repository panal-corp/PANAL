package com.panal.security

import com.panal.model.Usuario
import java.security.MessageDigest
import java.security.SecureRandom

object ControlUnit {
    var usuarioActual: Usuario? = null
        private set

    fun iniciarSesion(usuario: Usuario) {
        usuarioActual = usuario
    }

    fun cerrarSesion() {
        usuarioActual = null
    }

    fun esAdministrador(): Boolean =
        usuarioActual?.rol.equals("Administrador", ignoreCase = true)

    fun generarHashConSalt(passwordPlano: String): String {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
            .joinToString("") { "%02x".format(it) }
        return "$salt:${sha256("$salt:$passwordPlano")}"
    }

    fun verificarPassword(passwordPlano: String, almacenado: String): Boolean {
        val partes = almacenado.split(":")
        if (partes.size != 2) return sha256(passwordPlano) == almacenado
        return sha256("${partes[0]}:$passwordPlano") == partes[1]
    }

    fun sha256(texto: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(texto.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
}