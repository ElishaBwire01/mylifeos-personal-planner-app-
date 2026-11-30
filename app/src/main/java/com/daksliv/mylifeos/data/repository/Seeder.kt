package com.daksliv.mylifeos.data.repository

import com.daksliv.mylifeos.data.database.AppDatabase
import com.daksliv.mylifeos.data.entities.ActivityTemplate

/**
 * Seeds the weekly programme once, after categories exist.
 * Safe to call repeatedly: insertAll uses IGNORE, and we only run when empty.
 */
suspend fun seedWeeklyProgramme(db: AppDatabase) {
    val existing = db.templateDao().getAllOnce()
    if (existing.isNotEmpty()) return

    val categories = db.categoryDao().getAllOnce()
    val byName = categories.associateBy { it.name }

    fun cid(name: String): Long? = byName[name]?.id
    fun hm(h: Int, m: Int) = h * 60 + m

    val templates = mutableListOf<ActivityTemplate>()

    fun add(title: String, catName: String, mask: Int, startH: Int, startM: Int, endH: Int, endM: Int, prio: String) {
        val id = cid(catName) ?: return
        templates += ActivityTemplate(
            title = title, categoryId = id, daysOfWeekMask = mask,
            startMinutes = hm(startH, startM), endMinutes = hm(endH, endM), priority = prio
        )
    }

    add("Wake up", "Personal Care", 127, 7, 0, 7, 15, "CRITICAL")
    add("Hygiene and breakfast", "Personal Care", 127, 7, 15, 8, 0, "HIGH")
    add("Morning planning", "Planning", 127, 7, 15, 7, 25, "CRITICAL")
    add("EduGrade development", "Software Development", 1 + 2 + 16, 8, 0, 12, 0, "CRITICAL")
    add("Personal learning", "Learning", 1 + 2 + 16, 12, 0, 13, 0, "HIGH")
    add("Church fellowship", "Church", 4, 16, 0, 18, 0, "HIGH")
    add("Youth fellowship", "Church", 8, 16, 0, 18, 0, "HIGH")
    add("Song downloading support", "Church Media", 32, 16, 0, 18, 0, "NORMAL")
    add("Morning Glory", "Church", 64, 5, 0, 6, 0, "HIGH")
    add("Teaching and prayer", "Church", 64, 8, 0, 9, 0, "HIGH")
    add("Main service", "Church", 64, 9, 0, 13, 0, "CRITICAL")
    add("Meetings", "Church", 64, 13, 0, 14, 40, "NORMAL")
    add("Evening review", "Planning", 127, 19, 30, 20, 0, "HIGH")

    if (templates.isNotEmpty()) db.templateDao().insertAll(templates)
}