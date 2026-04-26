package uk.ncc.wellfitness.data.remote.dto

import com.google.gson.annotations.SerializedName

data class RegisterRequestDto(
    val name: String,
    val email: String,
    val password: String,
    val gender: String,
    val age: Int,
    val weight: Double,
    val height: Double,
    val goal: String
)

data class LoginRequestDto(
    val email: String,
    val password: String
)

data class LoginDataDto(
    @SerializedName("user") val user: UserDto?
)

data class RegisterDataDto(
    @SerializedName("user_id") val userId: Int?,
    val name: String?,
    val email: String?
)

data class UserDto(
    val id: Int,
    val name: String,
    val email: String,
    val gender: String,
    val age: Int,
    val weight: String,
    val height: String,
    val goal: String
)
