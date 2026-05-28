package com.example.braindump.di

import android.content.Context
import com.example.braindump.BuildConfig
import com.example.braindump.data.remote.CategorizeApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.Cache
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val BASE_URL = "https://6g9fxsp7qhfq3t2m6szzn5merzs8w2xd.app.specular.dev/"
    private const val CACHE_SIZE_BYTES = 10L * 1024 * 1024 // 10MB

    @Provides
    @Singleton
    fun provideOkHttpClient(@ApplicationContext context: Context): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
            else HttpLoggingInterceptor.Level.NONE
        }

        val apiKey: Interceptor = Interceptor { chain ->
            val request = chain.request().newBuilder()
                .header("X-API-Key", BuildConfig.BACKEND_API_KEY)
                .build()
            chain.proceed(request)
        }

        val cacheDir = File(context.cacheDir, "http_cache")
        return OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .callTimeout(60, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .cache(Cache(cacheDir, CACHE_SIZE_BYTES))
            .addInterceptor(apiKey)
            .addInterceptor(logging)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideCategorizeApiService(retrofit: Retrofit): CategorizeApiService {
        return retrofit.create(CategorizeApiService::class.java)
    }
}
