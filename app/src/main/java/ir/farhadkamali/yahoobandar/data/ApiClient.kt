package ir.farhadkamali.yahoobandar.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Shared HTTP client for the Yahoo bandar PHP API.
 * Its suspend functions perform network work on Dispatchers.IO.
 */
object ApiClient {
    private const val BASE_URL = "https://farhadkamalii.ir/api/"
    private val jsonType = "application/json; charset=utf-8".toMediaType()

    private val http = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    data class ApiResult(
        val httpCode: Int,
        val success: Boolean,
        val message: String,
        val body: JSONObject
    )

    suspend fun register(
        username: String,
        email: String,
        password: String,
        confirmPassword: String
    ): ApiResult = post(
        "register.php",
        JSONObject()
            .put("username", username)
            .put("email", email)
            .put("password", password)
            .put("confirm_password", confirmPassword)
    )

    suspend fun verifyEmail(email: String, code: String): ApiResult = post(
        "verify_email.php",
        JSONObject().put("email", email).put("code", code)
    )

    suspend fun login(login: String, password: String, deviceName: String? = null): ApiResult {
        val payload = JSONObject()
            .put("login", login)
            .put("password", password)
        if (!deviceName.isNullOrBlank()) payload.put("device_name", deviceName)
        return post("login.php", payload)
    }

    suspend fun get(path: String, token: String? = null): ApiResult =
        request(path, "GET", null, token)

    suspend fun post(path: String, payload: JSONObject, token: String? = null): ApiResult =
        request(path, "POST", payload, token)

    private suspend fun request(
        path: String,
        method: String,
        payload: JSONObject?,
        token: String?
    ): ApiResult = withContext(Dispatchers.IO) {
        require(path.isNotBlank() && !path.startsWith("/") && !path.contains("..")) {
            "Invalid API path"
        }

        val builder = Request.Builder()
            .url(BASE_URL + path)
            .header("Accept", "application/json")

        if (method == "POST") {
            builder.post((payload ?: JSONObject()).toString().toRequestBody(jsonType))
        } else {
            builder.get()
        }

        if (!token.isNullOrBlank()) {
            builder.header("Authorization", "Bearer $token")
        }

        try {
            http.newCall(builder.build()).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                val json = try {
                    JSONObject(raw)
                } catch (_: Exception) {
                    JSONObject()
                }
                val success = response.isSuccessful && json.optBoolean("success", false)
                ApiResult(
                    httpCode = response.code,
                    success = success,
                    message = json.optString(
                        "message",
                        if (response.isSuccessful) "Unexpected server response" else "Server error (" + response.code + ")"
                    ),
                    body = json
                )
            }
        } catch (e: IOException) {
            throw IOException("Could not connect to the server. Check your internet connection.", e)
        }
    }
}
