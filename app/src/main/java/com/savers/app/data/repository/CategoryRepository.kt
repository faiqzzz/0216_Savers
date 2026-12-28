package com.savers.app.data.repository

import com.savers.app.data.remote.ApiEnvelope
import com.savers.app.data.remote.ApiErrorPayload
import com.savers.app.data.remote.CategoryApi
import com.savers.app.data.remote.CategoryDetailDto
import com.savers.app.data.remote.CategoryMutationRequest
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

data class CategoryItem(
    val id: String,
    val name: String,
    val type: String,
    val icon: String? = null,
    val colorHex: String? = null,
    val isDefault: Boolean,
    val metadata: Map<String, String> = emptyMap(),
)

sealed interface CategoryResult<out T> {
    data class Success<T>(val data: T) : CategoryResult<T>
    data class Failure(val error: AuthFailure) : CategoryResult<Nothing>
}

class CategoryRepository(
    private val api: CategoryApi,
    private val json: Json,
) {
    suspend fun loadCategories(query: String, type: String?): CategoryResult<List<CategoryItem>> =
        execute({ api.getCategories(query = query.ifBlank { null }, type = type) }) { list ->
            list.map { it.toModel() }
        }

    suspend fun createCategory(request: CategoryMutationRequest): CategoryResult<CategoryItem> =
        execute({ api.createCategory(request) }) { it.toModel() }

    suspend fun updateCategory(id: String, request: CategoryMutationRequest): CategoryResult<CategoryItem> =
        execute({ api.updateCategory(id, request) }) { it.toModel() }

    suspend fun deleteCategory(id: String): CategoryResult<Unit> =
        execute({ api.deleteCategory(id) }) {}

    private suspend fun <Dto, Model> execute(
        request: suspend () -> Response<ApiEnvelope<Dto>>,
        transform: (Dto) -> Model,
    ): CategoryResult<Model> = try {
        val response = request()
        if (!response.isSuccessful) {
            CategoryResult.Failure(parseFailure(response.code(), response.errorBody()?.string()))
        } else {
            val body = response.body()?.data
                ?: return CategoryResult.Failure(AuthFailure("INVALID_RESPONSE", "Respons server tidak lengkap."))
            CategoryResult.Success(transform(body))
        }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: SocketTimeoutException) {
        CategoryResult.Failure(AuthFailure("NETWORK_TIMEOUT", "Koneksi ke server membutuhkan waktu terlalu lama. Silakan coba lagi."))
    } catch (_: IOException) {
        CategoryResult.Failure(AuthFailure("NETWORK_ERROR", "Tidak dapat terhubung ke server. Periksa koneksi internet Anda lalu coba lagi."))
    } catch (_: SerializationException) {
        CategoryResult.Failure(AuthFailure("INVALID_RESPONSE", "Format respons server tidak dapat dibaca."))
    } catch (_: Exception) {
        CategoryResult.Failure(AuthFailure("UNEXPECTED_ERROR", "Terjadi kesalahan tak terduga. Silakan coba lagi."))
    }

    private fun parseFailure(status: Int, raw: String?): AuthFailure {
        val error = raw?.let { runCatching { json.decodeFromString<ApiErrorPayload>(it).error }.getOrNull() }
        return AuthFailure(
            code = error?.code ?: "HTTP_$status",
            message = error?.message ?: "Permintaan gagal. Coba lagi.",
            fields = error?.fields.orEmpty(),
        )
    }

    private fun CategoryDetailDto.toModel() = CategoryItem(
        id = id,
        name = name,
        type = type,
        icon = icon,
        colorHex = colorHex,
        isDefault = userId == null,
        metadata = metadata.entries.associate { (key, element) ->
            key to ((element as? JsonPrimitive)?.content ?: element.toString())
        },
    )
}
