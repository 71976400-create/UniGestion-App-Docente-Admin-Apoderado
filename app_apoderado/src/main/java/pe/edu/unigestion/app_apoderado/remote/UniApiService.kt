package pe.edu.unigestion.app_apoderado.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface UniApiService {
    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    @GET("api/alumnos/{id}/inasistencias")
    suspend fun inasistencias(
        @Header("Authorization") token: String,
        @Path("id") alumnoId: String
    ): Response<List<InasistenciaResponse>>

    @GET("api/pensiones/mias")
    suspend fun pensiones(@Header("Authorization") token: String): Response<List<PensionResponse>>

    @POST("api/pensiones/{id}/qr")
    suspend fun qrPension(
        @Header("Authorization") token: String,
        @Path("id") pensionId: String
    ): Response<PagoBancoResponse>

    @GET("api/apoderado/{usuarioId}/resumen")
    suspend fun resumenApoderado(
        @Path("usuarioId") usuarioId: String
    ): Response<ApoderadoResumenDto>
}
