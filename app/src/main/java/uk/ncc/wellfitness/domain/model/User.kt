package uk.ncc.wellfitness.domain.model

data class User(
    val id: Int,
    val name: String,
    val email: String,
    val gender: String,
    val age: Int,
    val weight: Double,
    val height: Double,
    val goal: String
)
