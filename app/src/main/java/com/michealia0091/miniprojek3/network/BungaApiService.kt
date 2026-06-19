package com.michealia0091.miniprojek3.network

import com.michealia0091.miniprojek3.model.Bunga
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

private const val BASE_URL =
    "https://6a33d6c68248ee962fa48432.mockapi.io/"

private val moshi = Moshi.Builder()
    .add(KotlinJsonAdapterFactory())
    .build()

private val retrofit = Retrofit.Builder()
    .baseUrl(BASE_URL)
    .addConverterFactory(MoshiConverterFactory.create(moshi))
    .build()

interface BungaApiService {

    @GET("Bunga")
    suspend fun getBunga(): List<Bunga>

    @POST("Bunga")
    suspend fun postBunga(
        @Body bunga: Bunga
    ): Bunga

    @PUT("Bunga/{id}")
    suspend fun updateBunga(
        @Path("id") id: String,
        @Body bunga: Bunga
    ): Bunga

    @DELETE("Bunga/{id}")
    suspend fun deleteBunga(
        @Path("id") id: String
    )
}

object BungaApi {
    val service: BungaApiService by lazy {
        retrofit.create(BungaApiService::class.java)
    }
}

enum class ApiStatus {
    LOADING,
    SUCCESS,
    FAILED
}