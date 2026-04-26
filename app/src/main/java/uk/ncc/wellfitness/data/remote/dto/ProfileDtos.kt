package uk.ncc.wellfitness.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ProfileDataDto(
    @SerializedName("user") val user: ProfileUserDto?
)

data class ProfileUserDto(
    val id: Int,
    val name: String,
    val email: String,
    val gender: String,
    val age: Int,
    val weight: String,
    val height: String,
    val goal: String,
    @SerializedName("created_at") val createdAt: String
)
