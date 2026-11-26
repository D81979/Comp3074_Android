package ca.gbc.comp3074.padsala.webservicecontacts.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {
    // Keep the slash at the end of the base URL
    private const val BASE_URL = "https://jsonplaceholder.typicode.com/"

    // Set up the API the first time the app needs it
    val api: JsonPlaceholderApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(JsonPlaceholderApi::class.java)
    }
}