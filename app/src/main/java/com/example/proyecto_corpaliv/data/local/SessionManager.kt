package com.example.proyecto_corpaliv.data.local

import android.content.Context
import android.content.SharedPreferences

object SessionManager {

    private const val PREFS = "corpaliv_auth"
    private const val KEY_TOKEN = "jwt_token"
    private const val KEY_ROL = "rol_sesion"
    private const val KEY_CORREO = "correo_sesion"

    @Volatile
    private var prefs: SharedPreferences? = null

    @Synchronized
    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        }
    }

    val token: String? get() = prefs?.getString(KEY_TOKEN, null)
    val rol: String? get() = prefs?.getString(KEY_ROL, null)
    val correo: String? get() = prefs?.getString(KEY_CORREO, null)

    val haySesion: Boolean get() = !token.isNullOrBlank()

    fun guardar(token: String, rol: String?, correo: String) {
        prefs?.edit()
            ?.putString(KEY_TOKEN, token)
            ?.putString(KEY_ROL, rol)
            ?.putString(KEY_CORREO, correo)
            ?.apply()
    }

    fun actualizarRol(rol: String?) {
        prefs?.edit()?.putString(KEY_ROL, rol)?.apply()
    }

    fun limpiar() {
        prefs?.edit()?.clear()?.apply()
    }
}