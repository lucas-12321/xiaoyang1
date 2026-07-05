package com.flowapproval.app.data.repository

import com.flowapproval.app.data.model.Workflow
import com.flowapproval.app.data.model.WorkflowStatus
import com.google.gson.Gson
import com.google.gson.JsonParser
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class WorkflowRepository {

    private val client = OkHttpClient()
    private val gson = Gson()
    private val jsonType = MediaType.parse("application/json; charset=utf-8")

    // Supabase 返回 ISO 8601 格式时间字符串
    private val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    private fun authHeaders(): Map<String, String> {
        val headers = mutableMapOf("apikey" to SupabaseConfig.anonKey)
        SupabaseConfig.accessToken?.let { headers["Authorization"] = "Bearer $it" }
        return headers
    }

    private fun buildRequest(url: String): Request.Builder {
        val builder = Request.Builder().url(url)
        authHeaders().forEach { (k, v) -> builder.addHeader(k, v) }
        return builder
    }

    suspend fun createWorkflow(workflow: Workflow): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val bodyMap = mapOf(
                    "title" to workflow.title,
                    "description" to workflow.description,
                    "creator_id" to workflow.creatorId,
                    "creator_name" to workflow.creatorName,
                    "approver_id" to workflow.approverId,
                    "approver_name" to workflow.approverName,
                    "status" to WorkflowStatus.PENDING.value
                )
                val body = RequestBody.create(jsonType, gson.toJson(bodyMap))
                val req = buildRequest("${SupabaseConfig.supabaseUrl}/rest/v1/workflows")
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Prefer", "return=representation")
                    .post(body)
                    .build()
                val resp = client.newCall(req).execute()
                val respBody = resp.body()?.string() ?: throw Exception("服务器无响应")

                if (!resp.isSuccessful) throw Exception("创建失败")

                // 返回的是数组，取第一个
                val listType = object : TypeToken<List<WorkflowDto>>() {}.type
                val results: List<WorkflowDto> = gson.fromJson(respBody, listType)
                Result.success(results.firstOrNull()?.id ?: "")
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun getMyRequests(userId: String): List<Workflow> {
        return withContext(Dispatchers.IO) {
            try {
                val url = "${SupabaseConfig.supabaseUrl}/rest/v1/workflows" +
                    "?select=*" +
                    "&creator_id=eq.$userId" +
                    "&order=created_at.desc"
                val req = buildRequest(url).get().build()
                val resp = client.newCall(req).execute()
                val body = resp.body()?.string() ?: return@withContext emptyList()

                if (!resp.isSuccessful) return@withContext emptyList()

                parseList(body)
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    suspend fun getPendingApprovals(approverId: String): List<Workflow> {
        return withContext(Dispatchers.IO) {
            try {
                val url = "${SupabaseConfig.supabaseUrl}/rest/v1/workflows" +
                    "?select=*" +
                    "&approver_id=eq.$approverId" +
                    "&status=eq.${WorkflowStatus.PENDING.value}" +
                    "&order=created_at.desc"
                val req = buildRequest(url).get().build()
                val resp = client.newCall(req).execute()
                val body = resp.body()?.string() ?: return@withContext emptyList()

                if (!resp.isSuccessful) return@withContext emptyList()

                parseList(body)
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    suspend fun getApprovedOrRejectedByMe(approverId: String): List<Workflow> {
        return withContext(Dispatchers.IO) {
            try {
                val url = "${SupabaseConfig.supabaseUrl}/rest/v1/workflows" +
                    "?select=*" +
                    "&approver_id=eq.$approverId" +
                    "&status=in.(approved,rejected)" +
                    "&order=updated_at.desc"
                val req = buildRequest(url).get().build()
                val resp = client.newCall(req).execute()
                val body = resp.body()?.string() ?: return@withContext emptyList()

                if (!resp.isSuccessful) return@withContext emptyList()

                parseList(body)
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    suspend fun getWorkflowById(workflowId: String): Workflow? {
        return withContext(Dispatchers.IO) {
            try {
                val url = "${SupabaseConfig.supabaseUrl}/rest/v1/workflows" +
                    "?select=*" +
                    "&id=eq.$workflowId"
                val req = buildRequest(url).get().build()
                val resp = client.newCall(req).execute()
                val body = resp.body()?.string() ?: return@withContext null

                if (!resp.isSuccessful) return@withContext null

                val list = parseList(body)
                list.firstOrNull()
            } catch (e: Exception) {
                null
            }
        }
    }

    suspend fun approveWorkflow(workflowId: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val bodyMap = mapOf(
                    "status" to WorkflowStatus.APPROVED.value,
                    "approved_at" to Date().toISO()
                )
                val body = RequestBody.create(jsonType, gson.toJson(bodyMap))
                val url = "${SupabaseConfig.supabaseUrl}/rest/v1/workflows?id=eq.$workflowId"
                val req = buildRequest(url)
                    .addHeader("Content-Type", "application/json")
                    .patch(body)
                    .build()
                val resp = client.newCall(req).execute()

                if (!resp.isSuccessful) {
                    val err = resp.body()?.string() ?: "操作失败"
                    throw Exception(err)
                }

                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun rejectWorkflow(workflowId: String, reason: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val bodyMap = mapOf(
                    "status" to WorkflowStatus.REJECTED.value,
                    "rejected_at" to Date().toISO(),
                    "reject_reason" to reason
                )
                val body = RequestBody.create(jsonType, gson.toJson(bodyMap))
                val url = "${SupabaseConfig.supabaseUrl}/rest/v1/workflows?id=eq.$workflowId"
                val req = buildRequest(url)
                    .addHeader("Content-Type", "application/json")
                    .patch(body)
                    .build()
                val resp = client.newCall(req).execute()

                if (!resp.isSuccessful) {
                    val err = resp.body()?.string() ?: "操作失败"
                    throw Exception(err)
                }

                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    private fun parseList(body: String): List<Workflow> {
        val listType = object : TypeToken<List<WorkflowDto>>() {}.type
        val items: List<WorkflowDto> = gson.fromJson(body, listType)
        return items.map { it.toWorkflow() }
    }

    private data class WorkflowDto(
        val id: String = "",
        val title: String? = null,
        val description: String? = null,
        val creator_id: String? = null,
        val creator_name: String? = null,
        val approver_id: String? = null,
        val approver_name: String? = null,
        val status: String? = null,
        val created_at: String? = null,
        val updated_at: String? = null,
        val approved_at: String? = null,
        val rejected_at: String? = null,
        val reject_reason: String? = null
    ) {
        fun toWorkflow(): Workflow {
            return Workflow(
                id = id,
                title = title ?: "",
                description = description ?: "",
                creatorId = creator_id ?: "",
                creatorName = creator_name ?: "",
                approverId = approver_id ?: "",
                approverName = approver_name ?: "",
                status = WorkflowStatus.fromValue(status ?: "pending"),
                createdAt = created_at?.let { parseISO(it) },
                updatedAt = updated_at?.let { parseISO(it) },
                approvedAt = approved_at?.let { parseISO(it) },
                rejectedAt = rejected_at?.let { parseISO(it) },
                rejectReason = reject_reason?.takeIf { it.isNotBlank() }
            )
        }
    }

    private fun Date.toISO(): String = isoFormat.format(this).replace("+0000", "Z")

    companion object {
        private val isoParser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }

        private fun parseISO(s: String): Date? {
            val clean = s.take(19) // "2024-01-15T10:30:00" → 截掉毫秒和时区
            return try { isoParser.parse(clean) } catch (e: Exception) { null }
        }
    }
}
