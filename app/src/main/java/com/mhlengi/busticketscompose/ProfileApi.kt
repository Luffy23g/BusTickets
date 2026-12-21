package com.mhlengi.busticketscompose

import retrofit2.http.GET
import retrofit2.http.Path

data class ProfileDto(val id: Int, val name: String, val email: String)

interface ProfileApi {
    @GET("users/{id}")
    suspend fun getProfile(@Path("id") id: Int): ProfileDto
}