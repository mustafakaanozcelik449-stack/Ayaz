package com.example.game.coop

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(
    exception: Throwable,
    operationType: OperationType,
    path: String?
): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val currentUser = Firebase.auth.currentUser
    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

fun formatFriendlyCoopError(error: Throwable): String {
    val root = generateSequence(error) { it.cause }
        .firstOrNull { it is FirebaseFirestoreException }
        ?: generateSequence(error) { it.cause }.firstOrNull { it !is CancellationException }
        ?: error

    if (root is FirebaseFirestoreException) {
        return when (root.code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                "Oda izni reddedildi. Oturumu yenileyip kodu tekrar kontrol et."
            FirebaseFirestoreException.Code.NOT_FOUND ->
                "Dünya kodu veya oda artık bulunmuyor."
            FirebaseFirestoreException.Code.UNAVAILABLE,
            FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ->
                "İnternet bağlantısı yavaş veya kesildi. Lütfen bağlantını kontrol et."
            FirebaseFirestoreException.Code.RESOURCE_EXHAUSTED ->
                "Günlük ücretsiz bulut okuma/yazma kotası doldu; yarın sıfırlanır."
            else -> root.localizedMessage ?: "Bulut bağlantısı hatası oluştu."
        }
    }
    return root.localizedMessage ?: "İşlem tamamlanamadı."
}
