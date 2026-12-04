package com.livego.app.hooks

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import com.livego.app.data.ApiClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// Réplica de hooks/useStreamUrls.ts — edição/salvagem das URLs de ingest/playback.

enum class ToastType { Success, Error, Info }

class StreamUrlsState {
    val isEditingUrls = MutableStateFlow(false)
    val editRtmpUrl = MutableStateFlow("")
    val editStreamKey = MutableStateFlow("")
    val editSrtUrl = MutableStateFlow("")
    val editPlaybackUrl = MutableStateFlow("")
    val editWhipUrl = MutableStateFlow("")

    fun toggleEditMode() { isEditingUrls.value = !isEditingUrls.value }

    fun updateUrl(field: String, value: String) {
        when (field) {
            "editRtmpUrl" -> editRtmpUrl.value = value
            "editStreamKey" -> editStreamKey.value = value
            "editSrtUrl" -> editSrtUrl.value = value
            "editPlaybackUrl" -> editPlaybackUrl.value = value
            "editWhipUrl" -> editWhipUrl.value = value
        }
    }

    /** saveUrls — POST /api/streams/:id/urls; fallback local em caso de falha (igual web). */
    suspend fun saveUrls(streamId: String?, stream: Map<String, Any?>?, addToast: (ToastType, String) -> Unit): Map<String, Any?>? {
        if (streamId.isNullOrEmpty()) {
            addToast(ToastType.Error, "Nenhuma stream encontrada para salvar URLs.")
            return null
        }
        val urlsData = mapOf(
            "rtmpIngestUrl" to (editRtmpUrl.value.ifEmpty { "" }),
            "streamKey" to (editStreamKey.value.ifEmpty { "" }),
            "srtIngestUrl" to (editSrtUrl.value.ifEmpty { "" }),
            "playbackUrl" to (editPlaybackUrl.value.ifEmpty { "" }),
        )
        return try {
            val res = ApiClient.api.saveStreamUrls(streamId, urlsData)
            val ok = res["success"] as? Boolean ?: false
            @Suppress("UNCHECKED_CAST")
            val updated = res["stream"] as? Map<String, Any?>
            if (ok && updated != null) {
                addToast(ToastType.Success, (res["message"] as? String) ?: "URLs salvas com sucesso!")
                isEditingUrls.value = false
                updated
            } else {
                throw Exception("API failed to save URLs")
            }
        } catch (e: Exception) {
            if (stream != null) {
                val merged = stream.toMutableMap().apply {
                    putAll(urlsData)
                }
                addToast(ToastType.Success, "URLs atualizadas localmente!")
                isEditingUrls.value = false
                merged
            } else {
                addToast(ToastType.Error, "Falha ao salvar URLs.")
                null
            }
        }
    }

    fun copyToClipboard(context: Context, text: String?, addToast: (ToastType, String) -> Unit) {
        if (text.isNullOrEmpty()) return
        try {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("livego", text))
            addToast(ToastType.Success, "Copiado!")
        } catch (_: Exception) {
            addToast(ToastType.Error, "Falha ao copiar.")
        }
    }
}
