package com.example.taskflow.core.util

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private val uiFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm")
private val inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

fun LocalDateTime.toUiString(): String = format(uiFormatter)

fun LocalDateTime.toInputString(): String = format(inputFormatter)

fun String.toLocalDateTimeOrNull(): LocalDateTime? = runCatching {
    LocalDateTime.parse(trim(), inputFormatter)
}.getOrNull()
