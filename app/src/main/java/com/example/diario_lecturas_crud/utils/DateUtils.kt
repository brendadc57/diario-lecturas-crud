package com.example.diario_lecturas_crud.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatDate(timestamp: Long): String {
    val locale = Locale("es", "MX")
    val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", locale)
    return formatter.format(Date(timestamp))
}