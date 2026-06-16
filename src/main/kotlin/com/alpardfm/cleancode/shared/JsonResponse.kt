package com.alpardfm.cleancode.shared

import com.sun.net.httpserver.HttpExchange

/**
 * HTTP response utilities.
 * Each function does one thing. Top-level functions — no unnecessary class.
 */

/**
 * Write a JSON success response. Single responsibility: serialization and writing.
 */
fun HttpExchange.respondSuccess(statusCode: Int, jsonData: String? = null) {
    val body = if (jsonData != null) {
        """{"success":true,"data":$jsonData}"""
    } else {
        ""
    }
    sendJsonResponse(statusCode, body)
}

/**
 * Write an error JSON response. Separated from success — each does one thing.
 */
fun HttpExchange.respondError(statusCode: Int, message: String) {
    val body = """{"success":false,"error":"${message.escapeJson()}"}"""
    sendJsonResponse(statusCode, body)
}

private fun HttpExchange.sendJsonResponse(statusCode: Int, body: String) {
    responseHeaders.set("Content-Type", "application/json")
    val bytes = body.toByteArray()
    sendResponseHeaders(statusCode, if (bytes.isNotEmpty()) bytes.size.toLong() else -1L)
    if (bytes.isNotEmpty()) {
        responseBody.use { it.write(bytes) }
    } else {
        responseBody.close()
    }
}

private fun String.escapeJson(): String =
    replace("\\", "\\\\").replace("\"", "\\\"")
