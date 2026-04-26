package uk.ncc.wellfitness.domain.model

data class UserProfile(
    val id: Int,
    val name: String,
    val email: String,
    val gender: String,
    val age: Int,
    val weight: Double,
    val height: Double,
    val goal: String,
    val createdAt: String
)
