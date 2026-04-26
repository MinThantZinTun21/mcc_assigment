package uk.ncc.wellfitness.data.remote.api

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import uk.ncc.wellfitness.data.remote.dto.ApiEnvelopeDto
import uk.ncc.wellfitness.data.remote.dto.LoginRequestDto
import uk.ncc.wellfitness.data.remote.dto.RegisterRequestDto
import uk.ncc.wellfitness.data.remote.dto.SaveHealthInfoRequestDto

interface WellFitnessApiService {
    @POST("register.php")
    suspend fun register(@Body body: RegisterRequestDto): ApiEnvelopeDto

    @POST("login.php")
    suspend fun login(@Body body: LoginRequestDto): ApiEnvelopeDto

    @POST("save_health_info.php")
    suspend fun saveHealthInfo(@Body body: SaveHealthInfoRequestDto): ApiEnvelopeDto

    @GET("profile.php")
    suspend fun getProfile(@Query("user_id") userId: Int): ApiEnvelopeDto
}
