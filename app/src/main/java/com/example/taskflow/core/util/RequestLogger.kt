package com.example.taskflow.core.util

import android.util.Log

object RequestLogger {
    private const val TAG = "TaskFlowRequest"

    fun log(name: String, details: String = "") {
        val message = if (details.isBlank()) name else "$name: $details"
        Log.d(TAG, message)
    }
}
