package com.tewodros.codeclass

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

// Saves your classes, deadlines and theme inside the phone (SharedPreferences).
class Store(context: Context) {
    private val sp = context.getSharedPreferences("codeclass", Context.MODE_PRIVATE)

    var dark: Boolean
        get() = sp.getBoolean("dark", false)
        set(value) { sp.edit().putBoolean("dark", value).apply() }

    fun loadClasses(): List<ClassItem> {
        val raw = sp.getString("classes", null) ?: return defaultClasses
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                ClassItem(
                    day = o.getInt("day"),
                    subject = o.getString("subject"),
                    time = o.getString("time"),
                    room = if (o.has("room")) o.getString("room") else null,
                    free = o.optBoolean("free", false),
                    night = o.optBoolean("night", false)
                )
            }
        } catch (e: Exception) {
            defaultClasses
        }
    }

    fun saveClasses(list: List<ClassItem>) {
        val arr = JSONArray()
        list.forEach { c ->
            val o = JSONObject()
            o.put("day", c.day)
            o.put("subject", c.subject)
            o.put("time", c.time)
            if (c.room != null) o.put("room", c.room)
            o.put("free", c.free)
            o.put("night", c.night)
            arr.put(o)
        }
        sp.edit().putString("classes", arr.toString()).apply()
    }

    fun loadDeadlines(): List<Deadline> {
        val raw = sp.getString("deadlines", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                Deadline(o.getString("title"), o.getString("iso"))
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveDeadlines(list: List<Deadline>) {
        val arr = JSONArray()
        list.forEach { d ->
            val o = JSONObject()
            o.put("title", d.title)
            o.put("iso", d.iso)
            arr.put(o)
        }
        sp.edit().putString("deadlines", arr.toString()).apply()
    }
}
