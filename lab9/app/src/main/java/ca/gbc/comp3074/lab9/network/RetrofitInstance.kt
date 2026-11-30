package ca.gbc.comp3074.lab9.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {

    // has to end with / or Retrofit throws
    private const val BASE_URL = "https://jsonplaceholder.typicode.com/"

    // lazy = only built the first time api is used, then reused
    val api: JsonPlaceholderApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(JsonPlaceholderApi::class.java)
    }
}
