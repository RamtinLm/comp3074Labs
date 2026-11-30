package ca.gbc.comp3074.lab9.network

import ca.gbc.comp3074.lab9.model.User
import retrofit2.http.GET
import retrofit2.http.Path

interface JsonPlaceholderApi {

    // suspend so it runs in a coroutine and doesn't freeze the UI thread
    @GET("users")
    suspend fun getUsers(): List<User>

    // {id} gets swapped with the param, so getUser(3) -> GET /users/3
    @GET("users/{id}")
    suspend fun getUser(@Path("id") id: Int): User
}
