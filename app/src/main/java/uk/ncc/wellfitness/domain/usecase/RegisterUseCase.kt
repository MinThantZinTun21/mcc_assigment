package uk.ncc.wellfitness.domain.usecase

import uk.ncc.wellfitness.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(
        name: String,
        email: String,
        password: String,
        gender: String,
        age: Int,
        weight: Double,
        height: Double,
        goal: String
    ) = repository.register(name, email, password, gender, age, weight, height, goal)
}
