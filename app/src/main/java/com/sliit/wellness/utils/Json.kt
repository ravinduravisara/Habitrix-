package com.sliit.wellness.utils

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object Json {
    val gson: Gson = Gson()

    inline fun <reified T> fromJson(json: String?): T? =
        json?.let { gson.fromJson<T>(it, object : TypeToken<T>() {}.type) }

    fun toJson(any: Any?): String = gson.toJson(any)
}
