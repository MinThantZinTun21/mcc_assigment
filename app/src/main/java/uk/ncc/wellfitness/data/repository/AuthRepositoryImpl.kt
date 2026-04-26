package uk.ncc.wellfitness.data.repository

import uk.ncc.wellfitness.core.common.Resource
import uk.ncc.wellfitness.data.mapper.toDomain
import uk.ncc.wellfitness.data.remote.api.WellFitnessApiService
import uk.ncc.wellfitness.data.remote.dto.LoginDataDto
import uk.ncc.wellfitness.data.remote.dto.LoginRequestDto
import uk.ncc.wellfitness.data.remote.dto.RegisterDataDto
import uk.ncc.wellfitness.data.remote.dto.RegisterRequestDto
import uk.ncc.wellfitness.data.remote.dto.parseDataOrNull
import uk.ncc.wellfitness.domain.model.User
import uk.ncc.wellfitness.domain.repository.AuthRepository
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val api: WellFitnessApiService
) : AuthRepository {
    override suspend fun login(email: String, password: String): Resource<User> = runCatching {
        val response = api.login(LoginRequestDto(email, password))
        val data = response.parseDataOrNull<LoginDataDto>()
        if (response.status && data?.user != null) {
            Resource.Success(data.user.toDomain())
        } else {
            Resource.Error(response.message)
        }
    }.getOrElse { Resource.Error(it.message ?: "Login failed") }

    override suspend fun register(
        name: String,
        email: String,
        password: String,
        gender: String,
        age: Int,
        weight: Double,
        height: Double,
        goal: String
    ): Resource<User> = runCatching {
        val response = api.register(
            RegisterRequestDto(name, email, password, gender, age, weight, height, goal)
        )
        val data = response.parseDataOrNull<RegisterDataDto>()
        if (response.status && data?.userId != null) {
            Resource.Success(
                User(
                    id = data.userId,
                    name = data.name.orEmpty(),
                    email = data.email.orEmpty(),
                    gender = gender,
                    age = age,
                    weight = weight,
                    height = height,
                    goal = goal
                )
            )
        } else {
            Resource.Error(response.message)
        }
    }.getOrElse { Resource.Error(it.message ?: "Registration failed") }
}
