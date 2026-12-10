package com.godson.skim

import android.content.Context
import androidx.room.Room
import com.godson.skim.data.SavedRepository
import com.godson.skim.data.local.MIGRATION_1_2
import com.godson.skim.data.local.SkimDatabase
import com.godson.skim.data.remote.FeedApi
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/** Manual constructor injection: built once in [SkimApplication], read from there. */
class AppContainer(context: Context) {
    val database: SkimDatabase =
        Room.databaseBuilder(context, SkimDatabase::class.java, "skim.db").addMigrations(MIGRATION_1_2).build()

    val savedRepository = SavedRepository(database.savedItemDao())

    // The publishable key is not a JWT: send it as `apikey` only, never as a Bearer token.
    private val http = OkHttpClient.Builder()
        .addInterceptor { chain ->
            chain.proceed(chain.request().newBuilder().header("apikey", BuildConfig.SUPABASE_KEY).build())
        }
        .build()

    val feedApi: FeedApi = Retrofit.Builder()
        .baseUrl("${BuildConfig.SUPABASE_URL}/rest/v1/")
        .client(http)
        .addConverterFactory(Json { ignoreUnknownKeys = true }.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(FeedApi::class.java)
}
