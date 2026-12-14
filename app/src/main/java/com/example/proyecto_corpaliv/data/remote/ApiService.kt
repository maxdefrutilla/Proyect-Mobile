package com.example.proyecto_corpaliv.data.remote

import com.example.proyecto_corpaliv.data.remote.dto.ForgotPasswordRequest
import com.example.proyecto_corpaliv.data.remote.dto.ForgotPasswordResponse
import com.example.proyecto_corpaliv.data.remote.dto.MeResponse
import com.example.proyecto_corpaliv.data.remote.dto.PostulacionDto
import com.example.proyecto_corpaliv.data.remote.dto.RegisterRequest
import com.example.proyecto_corpaliv.data.remote.dto.ResetPasswordRequest
import com.example.proyecto_corpaliv.data.remote.dto.ResetPasswordResponse
import com.example.proyecto_corpaliv.data.remote.dto.LoginRequest
import com.example.proyecto_corpaliv.data.remote.dto.LoginResponse
import com.example.proyecto_corpaliv.data.remote.dto.ProductoDto
import com.example.proyecto_corpaliv.data.remote.dto.RegisterResponse
import com.example.proyecto_corpaliv.data.remote.dto.SolicitudDto
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // --- Solicitudes de alianza (alianza-service) ---

    @GET("api/solicitudes")
    suspend fun getSolicitudes(): Response<List<SolicitudDto>>

    @GET("api/solicitudes/{id}")
    suspend fun getSolicitud(@Path("id") id: Long): Response<SolicitudDto>

    @POST("api/solicitudes")
    suspend fun crearSolicitud(@Body solicitud: SolicitudDto): Response<SolicitudDto>

    @PUT("api/solicitudes/{id}")
    suspend fun actualizarSolicitud(
        @Path("id") id: Long,
        @Body solicitud: SolicitudDto
    ): Response<SolicitudDto>

    @DELETE("api/solicitudes/{id}")
    suspend fun eliminarSolicitud(@Path("id") id: Long): Response<ResponseBody>

    // --- Postulaciones de comunidad (alianza-service) ---

    @GET("api/postulaciones")
    suspend fun getPostulaciones(): Response<List<PostulacionDto>>

    @GET("api/postulaciones/{id}")
    suspend fun getPostulacion(@Path("id") id: Long): Response<PostulacionDto>

    @POST("api/postulaciones")
    suspend fun crearPostulacion(@Body postulacion: PostulacionDto): Response<PostulacionDto>

    @PUT("api/postulaciones/{id}")
    suspend fun actualizarPostulacion(
        @Path("id") id: Long,
        @Body cambios: Map<String, String>
    ): Response<PostulacionDto>

    // --- Catálogo de productos (catalogo-service) ---

    @GET("api/productos")
    suspend fun getProductos(
        @Query("soloActivos") soloActivos: Boolean = false
    ): Response<List<ProductoDto>>

    @GET("api/productos/{id}")
    suspend fun getProducto(@Path("id") id: Long): Response<ProductoDto>

    @POST("api/productos")
    suspend fun crearProducto(@Body producto: ProductoDto): Response<ProductoDto>

    @PUT("api/productos/{id}")
    suspend fun actualizarProducto(
        @Path("id") id: Long,
        @Body producto: ProductoDto
    ): Response<ProductoDto>

    @DELETE("api/productos/{id}")
    suspend fun eliminarProducto(@Path("id") id: Long): Response<ResponseBody>

    // --- Autenticación (auth-service) ---

    @POST("auth/login")
    suspend fun login(@Body credenciales: LoginRequest): Response<LoginResponse>

    @POST("auth/register")
    suspend fun register(@Body datos: RegisterRequest): Response<RegisterResponse>

    @GET("auth/me")
    suspend fun me(): Response<MeResponse>

    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body datos: ForgotPasswordRequest): Response<ForgotPasswordResponse>

    @POST("auth/reset-password")
    suspend fun resetPassword(@Body datos: ResetPasswordRequest): Response<ResetPasswordResponse>
}
