package cl.duoc.vitairosm.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// --- DTOs y servicio para API EXTERNA (ejemplo público de consejos/frases) ---
data class ConsejoExternoDto(
    val id: Int = 0,
    val advice: String = ""
)

data class RespuestaConsejoExterna(
    val slip: ConsejoExternoDto? = null
)

interface ApiExternaService {
    @GET("advice")
    suspend fun obtenerConsejoAleatorio(): RespuestaConsejoExterna
}

// --- DTOs y servicio para MICROSERVICIO PROPIO (Spring Boot) ---
data class RegistroRemotoDto(
    val id: Long? = null,
    val fecha: String,
    val emocion: String,
    val intensidad: Int,
    val categoria: String,
    val nota: String
)

interface MicroservicioRegistrosService {
    @GET("api/registros")
    suspend fun listarRegistros(): List<RegistroRemotoDto>

    @POST("api/registros")
    suspend fun crearRegistro(@Body registro: RegistroRemotoDto): RegistroRemotoDto

    @PUT("api/registros/{id}")
    suspend fun actualizarRegistro(
        @Path("id") id: Long,
        @Body registro: RegistroRemotoDto
    ): RegistroRemotoDto

    @DELETE("api/registros/{id}")
    suspend fun eliminarRegistro(@Path("id") id: Long)
}

object ProveedorRed {
    // API externa pública de ejemplo (Advice Slip JSON API)
    private const val URL_API_EXTERNA = "https://api.adviceslip.com/"

    // 10.0.2.2 apunta al localhost de tu PC desde el emulador Android
    private const val URL_MICROSERVICIO_LOCAL = "http://10.0.2.2:8080/"

    val apiExterna: ApiExternaService by lazy {
        Retrofit.Builder()
            .baseUrl(URL_API_EXTERNA)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiExternaService::class.java)
    }

    val microservicioRegistros: MicroservicioRegistrosService by lazy {
        Retrofit.Builder()
            .baseUrl(URL_MICROSERVICIO_LOCAL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MicroservicioRegistrosService::class.java)
    }
}