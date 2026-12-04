package pe.edu.unigestion.app_docente_admin.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val BASE_URL = "https://unigestion-api-node-neon-render.onrender.com/"

    val api: UniApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(UniApiService::class.java)
    }
}
