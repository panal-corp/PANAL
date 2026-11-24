package com.panal.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.panal.model.*
import com.panal.security.ControlUnit
import java.text.SimpleDateFormat
import java.util.*

class PanalDatabase(context: Context) : SQLiteOpenHelper(context, "panal_pos.db", null, 1) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE usuarios (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre_completo TEXT NOT NULL,
                username TEXT NOT NULL UNIQUE,
                password_hash TEXT NOT NULL,
                rol TEXT NOT NULL CHECK(rol IN ('Administrador', 'Empleado'))
            );
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE productos (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT NOT NULL,
                categoria TEXT NOT NULL,
                precio REAL NOT NULL CHECK(precio >= 0),
                stock INTEGER NOT NULL CHECK(stock >= 0),
                stock_minimo INTEGER NOT NULL DEFAULT 12
            );
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE ventas (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                usuario_id INTEGER NOT NULL,
                fecha_iso TEXT NOT NULL,
                dia_semana TEXT NOT NULL,
                total REAL NOT NULL,
                FOREIGN KEY(usuario_id) REFERENCES usuarios(id)
            );
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE detalle_venta (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                venta_id INTEGER NOT NULL,
                producto_id INTEGER NOT NULL,
                cantidad INTEGER NOT NULL,
                precio_unitario REAL NOT NULL,
                FOREIGN KEY(venta_id) REFERENCES ventas(id) ON DELETE CASCADE,
                FOREIGN KEY(producto_id) REFERENCES productos(id)
            );
        """.trimIndent())

        poblarDatosIniciales(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS detalle_venta")
        db.execSQL("DROP TABLE IF EXISTS ventas")
        db.execSQL("DROP TABLE IF EXISTS productos")
        db.execSQL("DROP TABLE IF EXISTS usuarios")
        onCreate(db)
    }

    private fun poblarDatosIniciales(db: SQLiteDatabase) {
        val passDefault = ControlUnit.generarHashConSalt("1234")
        db.execSQL(
            "INSERT INTO usuarios (nombre_completo, username, password_hash, rol) VALUES (?, ?, ?, ?)",
            arrayOf("Regina Puertas", "regina", passDefault, "Administrador")
        )
        db.execSQL(
            "INSERT INTO usuarios (nombre_completo, username, password_hash, rol) VALUES (?, ?, ?, ?)",
            arrayOf("Empleado 1", "empleado1", passDefault, "Empleado")
        )

        val catalogo = listOf(
            arrayOf<Any>("Sabritas 45 g", "Snacks", 18.0, 50, 12),
            arrayOf<Any>("Coca-Cola 600 ml", "Bebidas", 20.0, 30, 12),
            arrayOf<Any>("Galletas Oreo", "Snacks", 22.0, 20, 12),
            arrayOf<Any>("Agua 1 L", "Bebidas", 15.0, 10, 12),
            arrayOf<Any>("Leche 1 L", "Abarrotes", 17.0, 15, 12),
            arrayOf<Any>("Pan Bimbo", "Abarrotes", 22.0, 25, 12),
            arrayOf<Any>("Cloro 1 L", "Limpieza", 16.0, 8, 12)
        )
        catalogo.forEach {
            db.execSQL("INSERT INTO productos (nombre, categoria, precio, stock, stock_minimo) VALUES (?, ?, ?, ?, ?)", it)
        }

        val ventasSemana = listOf(
            "L" to 1850.0, "M" to 2100.0, "X" to 1950.0,
            "J" to 2400.0, "V" to 3150.0, "S" to 2600.0, "D" to 2850.0
        )
        ventasSemana.forEach { (dia, total) ->
            db.execSQL("INSERT INTO ventas (usuario_id, fecha_iso, dia_semana, total) VALUES (1, '2026-11-24', ?, ?)", arrayOf<Any >(dia, total))
        }
        db.execSQL("INSERT INTO detalle_venta (venta_id, producto_id, cantidad, precio_unitario) VALUES (1, 1, 45, 18.0)")
        db.execSQL("INSERT INTO detalle_venta (venta_id, producto_id, cantidad, precio_unitario) VALUES (1, 2, 38, 20.0)")
        db.execSQL("INSERT INTO detalle_venta (venta_id, producto_id, cantidad, precio_unitario) VALUES (1, 4, 29, 15.0)")
    }

    fun autenticar(username: String, passwordPlano: String): Usuario? {
        readableDatabase.rawQuery(
            "SELECT id, nombre_completo, username, password_hash, rol FROM usuarios WHERE username = ?",
            arrayOf(username.trim())
        ).use { c ->
            if (c.moveToFirst()) {
                val hash = c.getString(3)
                if (ControlUnit.verificarPassword(passwordPlano, hash)) {
                    return Usuario(c.getInt(0), c.getString(1), c.getString(2), hash, c.getString(4))
                }
            }
        }
        return null
    }

    fun obtenerUsuarios(): List<Usuario> {
        val lista = mutableListOf<Usuario>()
        readableDatabase.rawQuery("SELECT id, nombre_completo, username, password_hash, rol FROM usuarios ORDER BY id ASC", null).use { c ->
            while (c.moveToNext()) {
                lista.add(Usuario(c.getInt(0), c.getString(1), c.getString(2), c.getString(3), c.getString(4)))
            }
        }
        return lista
    }

    fun registrarUsuario(nombre: String, username: String, passwordPlano: String, rol: String): Boolean = try {
        val cv = ContentValues().apply {
            put("nombre_completo", nombre.trim())
            put("username", username.trim())
            put("password_hash", ControlUnit.generarHashConSalt(passwordPlano))
            put("rol", rol)
        }
        writableDatabase.insertOrThrow("usuarios", null, cv) > 0
    } catch (_: Exception) {
        false
    }

    fun eliminarUsuario(id: Int) {
        writableDatabase.delete("usuarios", "id = ?", arrayOf(id.toString()))
    }

    fun obtenerProductos(busqueda: String = "", filtro: String = "Todos"): List<Producto> {
        val lista = mutableListOf<Producto>()
        val args = mutableListOf<String>()
        val where = StringBuilder("WHERE 1=1 ")

        if (busqueda.isNotBlank()) {
            where.append("AND nombre LIKE ? ")
            args.add("%${busqueda.trim()}%")
        }
        when (filtro) {
            "Con stock" -> where.append("AND stock >= stock_minimo ")
            "Poco stock" -> where.append("AND stock < stock_minimo ")
            "Todos" -> Unit
            else -> {
                where.append("AND categoria = ? ")
                args.add(filtro)
            }
        }

        readableDatabase.rawQuery(
            "SELECT id, nombre, categoria, precio, stock, stock_minimo FROM productos $where ORDER BY nombre ASC",
            args.toTypedArray()
        ).use { c ->
            while (c.moveToNext()) {
                lista.add(Producto(c.getInt(0), c.getString(1), c.getString(2), c.getDouble(3), c.getInt(4), c.getInt(5)))
            }
        }
        return lista
    }

    fun agregarProducto(nombre: String, categoria: String, precio: Double, stock: Int): Boolean {
        val cv = ContentValues().apply {
            put("nombre", nombre.trim())
            put("categoria", categoria)
            put("precio", precio)
            put("stock", stock)
            put("stock_minimo", 12)
        }
        return writableDatabase.insert("productos", null, cv) > 0
    }

    fun registrarVenta(usuarioId: Int, carrito: List<ItemCarrito>): Boolean {
        if (carrito.isEmpty()) return false
        val db = writableDatabase
        db.beginTransaction()
        return try {
            val total = carrito.sumOf { it.subtotal }
            val fechaIso = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
            val dias = arrayOf("D", "L", "M", "X", "J", "V", "S")
            val diaActual = dias[Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - 1]

            val ventaId = db.insertOrThrow("ventas", null, ContentValues().apply {
                put("usuario_id", usuarioId)
                put("fecha_iso", fechaIso)
                put("dia_semana", diaActual)
                put("total", total)
            })

            for (item in carrito) {
                db.insertOrThrow("detalle_venta", null, ContentValues().apply {
                    put("venta_id", ventaId)
                    put("producto_id", item.producto.id)
                    put("cantidad", item.cantidad)
                    put("precio_unitario", item.producto.precio)
                })
                db.execSQL(
                    "UPDATE productos SET stock = MAX(0, stock - ?) WHERE id = ?",
                    arrayOf(item.cantidad, item.producto.id)
                )
            }
            db.setTransactionSuccessful()
            true
        } catch (_: Exception) {
            false
        } finally {
            db.endTransaction()
        }
    }

    fun obtenerTotalVentas(): Double {
        readableDatabase.rawQuery("SELECT COALESCE(SUM(total), 0) FROM ventas", null).use { c ->
            return if (c.moveToFirst()) c.getDouble(0) else 0.0
        }
    }

    fun obtenerVentasPorDia(): List<VentaDiaria> {
        val orden = listOf("L", "M", "X", "J", "V", "S", "D")
        val mapa = orden.associateWith { 0f }.toMutableMap()
        readableDatabase.rawQuery("SELECT dia_semana, SUM(total) FROM ventas GROUP BY dia_semana", null).use { c ->
            while (c.moveToNext()) {
                val d = c.getString(0)
                if (mapa.containsKey(d)) mapa[d] = c.getFloat(1)
            }
        }
        return orden.map { VentaDiaria(it, mapa[it] ?: 0f) }
    }

    fun obtenerTopProductos(): List<ProductoVendido> {
        val lista = mutableListOf<ProductoVendido>()
        readableDatabase.rawQuery("""
            SELECT p.nombre, SUM(dv.cantidad) AS u, SUM(dv.cantidad * dv.precio_unitario) AS ing
            FROM detalle_venta dv
            JOIN productos p ON p.id = dv.producto_id
            GROUP BY p.id
            ORDER BY u DESC
            LIMIT 5
        """.trimIndent(), null).use { c ->
            while (c.moveToNext()) {
                lista.add(ProductoVendido(c.getString(0), c.getInt(1), c.getDouble(2)))
            }
        }
        return lista
    }
}