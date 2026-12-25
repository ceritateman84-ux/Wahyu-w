package com.example.data.remote

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import org.json.JSONObject

enum class OperationType {
    CREATE,
    UPDATE,
    DELETE,
    LIST,
    GET,
    WRITE
}

fun handleFirestoreError(
    error: Throwable,
    operationType: OperationType,
    path: String
) {
    val user = Firebase.auth.currentUser
    val payload = runCatching {
        JSONObject().apply {
            put("error", error.message ?: error.toString())
            put("operationType", operationType.name.lowercase())
            put("path", path)
            put(
                "authInfo",
                JSONObject().apply {
                    put("userId", user?.uid ?: "")
                    put("email", user?.email ?: "")
                    put("isEmailVerified", user?.isEmailVerified ?: false)
                }
            )
        }.toString()
    }.getOrElse {
        "{\"error\":\"${error.message}\",\"operationType\":\"${operationType.name.lowercase()}\",\"path\":\"$path\"}"
    }
    Log.e("FirestoreError", payload, error)
}
