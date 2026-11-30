package com.emilioaugust.copypus.data.repository

import android.content.Context
import com.emilioaugust.copypus.R
import com.emilioaugust.copypus.data.dao.SnippetDao
import com.emilioaugust.copypus.data.entity.SnippetEntity
import com.emilioaugust.copypus.utils.LocaleHelper
import kotlinx.coroutines.flow.Flow

class SnippetRepository(
    private val context: Context,
    private val dao: SnippetDao
) {
    fun observeAll(): Flow<List<SnippetEntity>> = dao.observeAll()

    suspend fun getAll(): List<SnippetEntity> = dao.getAll()

    suspend fun findValueByKey(rawKey: String): String? {
        val normalized = rawKey.trim().lowercase()
        if (normalized.isEmpty()) return null
        return dao.getByKey(normalized)?.value
    }

    suspend fun create(key: String, value: String): Long {
        val localized = LocaleHelper.withSavedLocale(context)
        val normalized = normalizeKey(key)
        require(normalized.isNotEmpty()) { localized.getString(R.string.snippet_key_empty) }
        require(normalized.matches(KEY_REGEX)) {
            localized.getString(R.string.snippet_key_invalid_chars)
        }
        require(value.isNotEmpty()) { localized.getString(R.string.snippet_value_empty) }
        require(dao.getByKey(normalized) == null) {
            localized.getString(R.string.snippet_key_exists, normalized)
        }
        return dao.insert(
            SnippetEntity(
                key = normalized,
                value = value,
            )
        )
    }

    suspend fun updateSnippet(
        id: Long,
        newKey: String,
        newValue: String
    ) {
        val localized = LocaleHelper.withSavedLocale(context)
        val normalized = normalizeKey(newKey)
        require(normalized.isNotEmpty()) { localized.getString(R.string.snippet_key_empty) }
        require(normalized.matches(KEY_REGEX)) {
            localized.getString(R.string.snippet_key_invalid_chars)
        }
        require(newValue.isNotEmpty()) { localized.getString(R.string.snippet_value_empty) }

        val existing = dao.getById(id)
            ?: throw IllegalArgumentException(localized.getString(R.string.snippet_not_found, id))

        if (existing.key != normalized) {
            val conflict = dao.getByKey(normalized)
            if (conflict != null && conflict.id != id) {
                throw IllegalStateException(
                    localized.getString(R.string.snippet_key_exists, normalized)
                )
            }
        }

        dao.update(
            existing.copy(
                key = normalized,
                value = newValue,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun delete(snippet: SnippetEntity) = dao.delete(snippet)

    suspend fun deleteById(id: Long) {
        val s = dao.getById(id) ?: return
        dao.delete(s)
    }

    suspend fun clearAll() = dao.clearAll()

    private fun normalizeKey(raw: String): String =
        raw.removePrefix(";;").trim().lowercase()

    companion object {
        val KEY_REGEX = Regex("^[\\p{L}0-9_\\-]{1,32}$")
    }
}