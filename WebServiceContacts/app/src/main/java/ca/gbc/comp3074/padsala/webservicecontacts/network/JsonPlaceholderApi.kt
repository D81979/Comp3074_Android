package ca.gbc.comp3074.padsala.webservicecontacts.network

import ca.gbc.comp3074.padsala.webservicecontacts.model.User
import retrofit2.http.GET
import retrofit2.http.Path

interface JsonPlaceholderApi {

    // Get all contacts for the list screen
    @GET("users")
    suspend fun getUsers(): List<User>

    // Get one contact for the details screen
    @GET("users/{id}")
    suspend fun getUser(@Path("id") id: Int): User
}