package dev.conrados.idatt2506.oving3.util

import java.text.SimpleDateFormat
import java.util.*

private val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

fun millisToIsoDate(millis: Long): String = isoFormat.format(Date(millis))

fun isoDateToMillis(iso: String): Long? = try {
    isoFormat.parse(iso)?.time
} catch (_: Exception) { null }

