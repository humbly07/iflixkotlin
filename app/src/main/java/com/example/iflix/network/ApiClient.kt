package com.example.iflix.network

import android.content.Context
import android.content.pm.ApplicationInfo
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    // When using emulator, 10.0.2.2 maps to host machine. Adjust if using a device.
    private const val BASE_URL = "http://10.0.2.2/iflix/api/"

    fun create(context: Context): retrofit2.Retrofit {
        val isDebug = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        val logging = HttpLoggingInterceptor().apply {
            level = if (isDebug) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
        }

        val clientBuilder = OkHttpClient.Builder()
            .addInterceptor(logging)

        // Add auth interceptor that reads token from SharedPreferences
        clientBuilder.addInterceptor(AuthInterceptor(context))

        val client = clientBuilder.build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}
