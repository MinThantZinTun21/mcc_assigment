package uk.ncc.wellfitness.domain.repository

import uk.ncc.wellfitness.core.common.Resource
import uk.ncc.wellfitness.domain.model.User

interface AuthRepository {
    suspend fun login(email: String, password: String): Resource<User>
    suspend fun register(
        name: String,
        email: String,
        password: String,
        gender: String,
        age: Int,
        weight: Double,
        height: Double,
        goal: String
    ): Resource<User>
}
