package pe.edu.unigestion.app_docente_admin.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface UniApiService {
    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    @POST("api/sesiones")
    suspend fun abrirSesion(
        @Header("Authorization") token: String,
        @Body body: SesionRequest
    ): Response<MensajeResponse>

    @GET("api/sesiones/{id}/qr")
    suspend fun qr(
        @Header("Authorization") token: String,
        @Path("id") sesionId: String
    ): Response<QrResponse>

    @PUT("api/sesiones/{id}/cierre")
    suspend fun cerrar(
        @Header("Authorization") token: String,
        @Path("id") sesionId: String,
        @Body body: CierreRequest
    ): Response<MensajeResponse>

    @PUT("api/justificaciones/{id}")
    suspend fun resolverJustificacion(
        @Header("Authorization") token: String,
        @Path("id") justificacionId: String,
        @Body body: ResolverJustificacionRequest
    ): Response<MensajeResponse>

    @GET("api/ml/riesgo")
    suspend fun riesgo(
        @Header("Authorization") token: String,
        @Query("curso") cursoId: String
    ): Response<List<RiesgoResponse>>

    @GET("api/analitica/academico")
    suspend fun tablero(@Header("Authorization") token: String): Response<TableroResponse>

    @GET("api/docente/resumen")
    suspend fun resumenDocente(): Response<DocenteResumenDto>

    @PUT("api/matriculas/{id}/notas")
    suspend fun actualizarNotas(
        @Path("id") matriculaId: String,
        @Body body: NotasUpdateRequest
    ): Response<MatriculaRemoteDto>

    @PUT("api/cursos/{id}")
    suspend fun actualizarCurso(
        @Path("id") cursoId: String,
        @Body body: CursoUpdateRequest
    ): Response<CursoRemoteDto>

    @POST("api/acciones-apoyo")
    suspend fun registrarAccionApoyo(@Body body: AccionApoyoRequest): Response<MensajeResponse>
}
