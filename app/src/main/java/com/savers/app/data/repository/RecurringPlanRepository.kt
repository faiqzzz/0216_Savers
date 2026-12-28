package com.savers.app.data.repository

import com.savers.app.data.remote.ApiEnvelope
import com.savers.app.data.remote.ApiErrorPayload
import com.savers.app.data.remote.ConfirmRecurringDepositRequest
import com.savers.app.data.remote.RecurringPlanApi
import com.savers.app.data.remote.RecurringPlanDto
import com.savers.app.data.remote.RecurringPlanMutationRequest
import com.savers.app.data.remote.SavingTargetDto
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

data class RecurringPlanItem(
    val id: String,
    val targetId: String,
    val targetTitle: String,
    val targetStatus: String,
    val targetCategoryId: String,
    val title: String,
    val amount: String,
    val frequency: String,
    val nextRunDate: String,
    val isActive: Boolean,
    val remindTime: String = "08:00",
    val anchorDay: Int? = null,
)

sealed interface RecurringPlanResult<out T> {
    data class Success<T>(val data: T) : RecurringPlanResult<T>
    data class Failure(val error: AuthFailure) : RecurringPlanResult<Nothing>
}

class RecurringPlanRepository(
    private val api: RecurringPlanApi,
    private val json: Json,
) {
    suspend fun loadPlans(query: String, frequency: String?, isActive: Boolean?): RecurringPlanResult<List<RecurringPlanItem>> =
        execute({
            api.getRecurringPlans(
                query = query.ifBlank { null },
                frequency = frequency,
                isActive = isActive,
            )
        }) { list -> list.map { it.toModel() } }

    suspend fun loadTargets(): RecurringPlanResult<List<SavingTarget>> =
        execute({ api.getTargets() }) { list -> list.map { it.toTargetModel() } }

    suspend fun createPlan(request: RecurringPlanMutationRequest): RecurringPlanResult<RecurringPlanItem> =
        execute({ api.createRecurringPlan(request) }) { it.toModel() }

    suspend fun updatePlan(id: String, request: RecurringPlanMutationRequest): RecurringPlanResult<RecurringPlanItem> =
        execute({ api.updateRecurringPlan(id, request) }) { it.toModel() }

    suspend fun deletePlan(id: String): RecurringPlanResult<Unit> =
        execute({ api.deleteRecurringPlan(id) }) {}

    suspend fun confirmDeposit(request: ConfirmRecurringDepositRequest): RecurringPlanResult<Unit> =
        execute({ api.confirmRecurringDeposit(request) }) {}

    private suspend fun <Dto, Model> execute(
        request: suspend () -> Response<ApiEnvelope<Dto>>,
        transform: (Dto) -> Model,
    ): RecurringPlanResult<Model> = try {
        val response = request()
        if (!response.isSuccessful) {
            RecurringPlanResult.Failure(parseFailure(response.code(), response.errorBody()?.string()))
        } else {
            val body = response.body()?.data
                ?: return RecurringPlanResult.Failure(AuthFailure("INVALID_RESPONSE", "Respons server tidak lengkap."))
            RecurringPlanResult.Success(transform(body))
        }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: SocketTimeoutException) {
        RecurringPlanResult.Failure(AuthFailure("NETWORK_TIMEOUT", "Koneksi ke server membutuhkan waktu terlalu lama. Silakan coba lagi."))
    } catch (_: IOException) {
        RecurringPlanResult.Failure(AuthFailure("NETWORK_ERROR", "Tidak dapat terhubung ke server. Periksa koneksi internet Anda lalu coba lagi."))
    } catch (_: SerializationException) {
        RecurringPlanResult.Failure(AuthFailure("INVALID_RESPONSE", "Format respons server tidak dapat dibaca."))
    } catch (_: Exception) {
        RecurringPlanResult.Failure(AuthFailure("UNEXPECTED_ERROR", "Terjadi kesalahan tak terduga. Silakan coba lagi."))
    }

    private fun parseFailure(status: Int, raw: String?): AuthFailure {
        val error = raw?.let { runCatching { json.decodeFromString<ApiErrorPayload>(it).error }.getOrNull() }
        return AuthFailure(
            code = error?.code ?: "HTTP_$status",
            message = error?.message ?: "Permintaan gagal. Coba lagi.",
            fields = error?.fields.orEmpty(),
        )
    }

    private fun RecurringPlanDto.toModel(): RecurringPlanItem {
        val remind = (scheduleConfig["remind_time"] as? JsonPrimitive)?.content?.takeIf { it.isNotBlank() } ?: "08:00"
        val anchor = (scheduleConfig["anchor_day"] as? JsonPrimitive)?.intOrNull
        return RecurringPlanItem(
            id = id,
            targetId = targetId,
            targetTitle = targetTitle,
            targetStatus = targetStatus,
            targetCategoryId = targetCategoryId,
            title = title,
            amount = amount,
            frequency = frequency,
            nextRunDate = nextRunDate,
            isActive = isActive,
            remindTime = remind,
            anchorDay = anchor,
        )
    }

    private fun SavingTargetDto.toTargetModel() = SavingTarget(
        id = id,
        categoryId = categoryId,
        categoryName = categoryName,
        title = title,
        targetAmount = targetAmount,
        currentAmount = currentAmount,
        remainingAmount = remainingAmount,
        progressPercentage = progressPercentage.toFloat().coerceIn(0f, 100f),
        deadline = deadline,
        status = status,
        customFields = customFields.entries.associate { (key, element) ->
            key to ((element as? JsonPrimitive)?.content ?: element.toString())
        },
    )
}
