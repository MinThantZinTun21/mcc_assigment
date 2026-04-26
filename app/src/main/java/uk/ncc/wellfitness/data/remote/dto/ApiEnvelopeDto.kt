package uk.ncc.wellfitness.data.remote.dto

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.google.gson.JsonElement

data class ApiEnvelopeDto(
    @SerializedName("status") val status: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: JsonElement?
)

inline fun <reified T> ApiEnvelopeDto.parseDataOrNull(gson: Gson = Gson()): T? {
    val parsed = runCatching {
        data?.let { gson.fromJson(it, T::class.java) }
    }.getOrNull()
    return parsed
}
