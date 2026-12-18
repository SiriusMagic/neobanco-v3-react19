package com.zirakusa.neobanco.data.repository

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializer
import com.google.gson.JsonPrimitive
import com.google.gson.JsonSerializer
import java.time.LocalDateTime

// Fechas como texto ISO. También lee el formato antiguo ({"date":{...},"time":{...}}) de versiones anteriores.
internal fun gsonConFechas(): Gson = GsonBuilder()
    .registerTypeAdapter(LocalDateTime::class.java, JsonSerializer<LocalDateTime> { f, _, _ -> JsonPrimitive(f.toString()) })
    .registerTypeAdapter(LocalDateTime::class.java, JsonDeserializer { json, _, _ ->
        if (json.isJsonPrimitive) LocalDateTime.parse(json.asString)
        else {
            val d = json.asJsonObject.getAsJsonObject("date")
            val t = json.asJsonObject.getAsJsonObject("time")
            LocalDateTime.of(
                d["year"].asInt, d["month"].asInt, d["day"].asInt,
                t["hour"].asInt, t["minute"].asInt, t["second"].asInt, t["nano"].asInt,
            )
        }
    })
    .create()
