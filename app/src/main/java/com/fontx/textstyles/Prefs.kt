package com.fontx.textstyles

import android.content.Context
import android.content.SharedPreferences

class Prefs(ctx: Context) {
    private val p: SharedPreferences =
        ctx.applicationContext.getSharedPreferences("fontx", Context.MODE_PRIVATE)

    private val sep = "\u001F"

    var lang: String
        get() = p.getString("lang", "fa") ?: "fa"
        set(v) { p.edit().putString("lang", v).apply() }

    private fun readList(key: String): List<String> {
        val raw = p.getString(key, "") ?: ""
        return if (raw.isEmpty()) emptyList() else raw.split(sep)
    }

    private fun writeList(key: String, list: List<String>) {
        p.edit().putString(key, list.joinToString(sep)).apply()
    }

    fun saved(): List<String> = readList("saved")

    fun history(): List<String> = readList("history")

    fun addSaved(s: String): List<String> {
        if (s.isBlank()) return saved()
        val l = (listOf(s) + saved().filter { it != s }).take(200)
        writeList("saved", l)
        return l
    }

    fun removeSaved(s: String): List<String> {
        val l = saved().filter { it != s }
        writeList("saved", l)
        return l
    }

    fun addHistory(s: String): List<String> {
        if (s.isBlank()) return history()
        val l = (listOf(s) + history().filter { it != s }).take(40)
        writeList("history", l)
        return l
    }

    fun clearHistory(): List<String> {
        writeList("history", emptyList())
        return emptyList()
    }
}
