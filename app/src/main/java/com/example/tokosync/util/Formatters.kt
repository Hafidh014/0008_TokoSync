package com.example.tokosync.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val indonesia = Locale("id", "ID")

fun Number.formatRupiah(): String = NumberFormat.getCurrencyInstance(indonesia).apply {
    maximumFractionDigits = 0
    minimumFractionDigits = 0
}.format(toDouble()).replace("Rp", "Rp ").replace("Rp  ", "Rp ")

fun Number.formatNumber(): String = NumberFormat.getNumberInstance(indonesia).apply {
    maximumFractionDigits = 0
    minimumFractionDigits = 0
}.format(toDouble())

fun Date.formatDate(): String = SimpleDateFormat("dd MMM yyyy", indonesia).format(this)
fun Date.formatDateTime(): String = SimpleDateFormat("dd MMM yyyy, HH.mm", indonesia).format(this)
