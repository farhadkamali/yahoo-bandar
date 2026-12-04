package ir.farhadkamali.yahoobandar.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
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

    suspend fun logout(token: String): ApiResult =
        post("logout.php", JSONObject(), token)

    suspend fun get(path: String, token: String? = null): ApiResult =
        request(path, "GET", null, token)

    suspend fun post(path: String, payload: JSONObject, token: String? = null): ApiResult =
        request(path, "POST", payload, token)

    suspend fun uploadMedia(
        context: Context,
        uri: Uri,
        conversationId: Long,
        token: String,
        displayName: String
    ): ApiResult = withContext(Dispatchers.IO) {
        require(conversationId > 0) { "Invalid conversation" }
        require(token.isNotBlank()) { "Login required" }
        val resolver = context.contentResolver
        val mime = resolver.getType(uri) ?: "application/octet-stream"
        val allowed = mime.startsWith("image/") || mime.startsWith("audio/") ||
            mime == "application/pdf" || mime == "text/plain" ||
            mime == "application/msword" ||
            mime == "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
        require(allowed) { "This file type is not supported" }
        val bytes = resolver.openInputStream(uri)?.use { input ->
            val output = java.io.ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            var total = 0
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                total += count
                require(total <= 10 * 1024 * 1024) { "File must be 10 MB or smaller" }
                output.write(buffer, 0, count)
            }
            output.toByteArray()
        } ?: throw IOException("Could not read selected file")
        val safeName = displayName.substringAfterLast('/').substringAfterLast('\\').take(120).ifBlank { "attachment" }
        val part = MultipartBody.Part.createFormData(
            "file", safeName, bytes.toRequestBody(mime.toMediaType())
        )
        val body = MultipartBody.Builder().setType(MultipartBody.FORM)
            .addFormDataPart("conversation_id", conversationId.toString())
            .addPart(part)
            .build()
        val request = Request.Builder()
            .url(BASE_URL + "upload_media.php")
            .header("Accept", "application/json")
            .header("Authorization", "Bearer $token")
            .post(body)
            .build()
        http.newCall(request).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            val json = try { JSONObject(raw) } catch (_: Exception) { JSONObject() }
            ApiResult(
                response.code,
                response.isSuccessful && json.optBoolean("success", false),
                json.optString("message", if (response.isSuccessful) "Unexpected server response" else "Server error (" + response.code + ")"),
                json
            )
        }
    }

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
