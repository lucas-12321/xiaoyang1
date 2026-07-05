package com.flowapproval.app.data.repository

import com.flowapproval.app.data.model.User
import com.google.gson.Gson
import com.google.gson.JsonParser
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody

class AuthRepository {

    private val client = OkHttpClient()
    private val gson = Gson()
    private val jsonType = MediaType.parse("application/json; charset=utf-8")

    val currentUser: User?
        get() = _currentUser

    private var _currentUser: User? = null

    suspend fun login(username: String, password: String): Result<User> {
        val email = usernameToEmail(username)
        return withContext(Dispatchers.IO) {
            try {
                withTimeout(30_000) {
                    val bodyMap = mapOf("email" to email, "password" to password)
                    val body = RequestBody.create(jsonType, gson.toJson(bodyMap))
                    val req = Request.Builder()
                        .url("${SupabaseConfig.supabaseUrl}/auth/v1/token?grant_type=password")
                        .addHeader("apikey", SupabaseConfig.anonKey)
                        .addHeader("Content-Type", "application/json")
                        .post(body)
                        .build()
                    val resp = client.newCall(req).execute()
                    val respBody = resp.body()?.string() ?: throw Exception("服务器无响应")

                    if (!resp.isSuccessful) {
                        val msg = parseError(respBody) ?: resp.message() ?: "登录失败"
                        throw Exception(msg)
                    }

                    val json = JsonParser.parseString(respBody).asJsonObject
                    SupabaseConfig.accessToken = json.get("access_token").asString
                    val userJson = json.getAsJsonObject("user")
                    val user = User(
                        uid = userJson.get("id").asString,
                        email = userJson.get("email")?.asString ?: email,
                        displayName = userJson.getAsJsonObject("user_metadata")
                            ?.get("display_name")?.asString ?: ""
                    )
                    _currentUser = user
                    Result.success(user)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    private fun usernameToEmail(username: String): String {
        val clean = username.trim().replace(Regex("[^a-zA-Z0-9._%+-]"), "")
            .ifBlank { "user${username.trim().hashCode().toUInt()}" }
        return "$clean@example.com"
    }

    suspend fun register(username: String, password: String, displayName: String): Result<User> {
        val email = usernameToEmail(username)
        return withContext(Dispatchers.IO) {
            try {
                withTimeout(30_000) {
                    // 1. 注册
                    val signupBody = mapOf(
                        "email" to email,
                        "password" to password,
                        "data" to mapOf("display_name" to displayName, "username" to username)
                    )
                    val req = Request.Builder()
                        .url("${SupabaseConfig.supabaseUrl}/auth/v1/signup")
                        .addHeader("apikey", SupabaseConfig.anonKey)
                        .addHeader("Content-Type", "application/json")
                        .post(RequestBody.create(jsonType, gson.toJson(signupBody)))
                        .build()
                    val resp = client.newCall(req).execute()
                    val respBody = resp.body()?.string() ?: throw Exception("服务器无响应")

                    if (!resp.isSuccessful) {
                        val msg = parseError(respBody) ?: resp.message() ?: "注册失败"
                        throw Exception(msg)
                    }

                    // 2. 注册成功 → 自动登录获取 token
                    val loginBody = RequestBody.create(
                        jsonType,
                        gson.toJson(mapOf("email" to email, "password" to password))
                    )
                    val loginReq = Request.Builder()
                        .url("${SupabaseConfig.supabaseUrl}/auth/v1/token?grant_type=password")
                        .addHeader("apikey", SupabaseConfig.anonKey)
                        .addHeader("Content-Type", "application/json")
                        .post(loginBody)
                        .build()
                    val loginResp = client.newCall(loginReq).execute()
                    val loginRespBody = loginResp.body()?.string() ?: throw Exception("登录失败")

                    if (!loginResp.isSuccessful) {
                        throw Exception("注册成功但自动登录失败，请手动登录")
                    }

                    val loginJson = JsonParser.parseString(loginRespBody).asJsonObject
                    SupabaseConfig.accessToken = loginJson.get("access_token").asString
                    val userJson = loginJson.getAsJsonObject("user")
                    val user = User(
                        uid = userJson.get("id").asString,
                        email = email,
                        displayName = displayName
                    )
                    _currentUser = user
                    Result.success(user)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun updateDisplayName(newName: String): Result<User> {
        return withContext(Dispatchers.IO) {
            try {
                val token = SupabaseConfig.accessToken ?: throw Exception("未登录")
                val bodyMap = mapOf("data" to mapOf("display_name" to newName))
                val req = Request.Builder()
                    .url("${SupabaseConfig.supabaseUrl}/auth/v1/user")
                    .addHeader("apikey", SupabaseConfig.anonKey)
                    .addHeader("Authorization", "Bearer $token")
                    .addHeader("Content-Type", "application/json")
                    .put(RequestBody.create(jsonType, gson.toJson(bodyMap)))
                    .build()
                val resp = client.newCall(req).execute()
                val respBody = resp.body()?.string() ?: throw Exception("服务器无响应")

                if (!resp.isSuccessful) {
                    val msg = parseError(respBody) ?: resp.message() ?: "更新失败"
                    throw Exception(msg)
                }

                val json = JsonParser.parseString(respBody).asJsonObject
                val user = User(
                    uid = json.get("id").asString,
                    email = json.get("email")?.asString ?: "",
                    displayName = json.getAsJsonObject("user_metadata")
                        ?.get("display_name")?.asString ?: newName
                )
                _currentUser = user
                Result.success(user)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    fun logout() {
        _currentUser = null
        SupabaseConfig.accessToken = null
    }

    suspend fun getAllUsers(): List<User> {
        return withContext(Dispatchers.IO) {
            try {
                val token = SupabaseConfig.accessToken ?: return@withContext emptyList()
                val req = Request.Builder()
                    .url("${SupabaseConfig.supabaseUrl}/rest/v1/profiles?select=*")
                    .addHeader("apikey", SupabaseConfig.anonKey)
                    .addHeader("Authorization", "Bearer $token")
                    .get()
                    .build()
                val resp = client.newCall(req).execute()
                val body = resp.body()?.string() ?: return@withContext emptyList()

                if (!resp.isSuccessful) return@withContext emptyList()

                val listType = object : TypeToken<List<ProfileDto>>() {}.type
                val profiles: List<ProfileDto> = gson.fromJson(body, listType)
                val currentId = _currentUser?.uid
                profiles
                    .filter { it.id != currentId }
                    .map { User(uid = it.id, email = it.email ?: "", displayName = it.display_name ?: "") }
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    private fun parseError(body: String): String? {
        return try {
            val json = JsonParser.parseString(body).asJsonObject
            json.get("msg")?.asString ?: json.get("error_description")?.asString
        } catch (e: Exception) {
            null
        }
    }

    private data class ProfileDto(
        val id: String = "",
        val email: String? = null,
        val display_name: String? = null
    )
}
