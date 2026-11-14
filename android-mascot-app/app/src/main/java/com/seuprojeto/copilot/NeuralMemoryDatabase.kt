/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 */
package com.seuprojeto.copilot

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class NeuralMemoryDatabase(context: Context) :
    SQLiteOpenHelper(context, "copilot_hc_memory.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS memories (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "category TEXT, " +
                "content TEXT, " +
                "created_at INTEGER)"
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS procedural_skills (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "trigger_phrase TEXT, " +
                "app_package TEXT, " +
                "action_sequence TEXT, " +
                "created_at INTEGER)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS memories")
        onCreate(db)
    }

    fun storeMemory(category: String, content: String) {
        val values = ContentValues().apply {
            put("category", category)
            put("content", content)
            put("created_at", System.currentTimeMillis())
        }
        writableDatabase.insert("memories", null, values)
    }

    // --- Memória Procedimental: receitas de cliques para automatizar sem IA ---

    fun storeProceduralSkill(triggerPhrase: String, appPackage: String, actionSequence: String) {
        val values = ContentValues().apply {
            put("trigger_phrase", triggerPhrase)
            put("app_package", appPackage)
            put("action_sequence", actionSequence)
            put("created_at", System.currentTimeMillis())
        }
        writableDatabase.insert("procedural_skills", null, values)
    }

    fun getProceduralSkills(limit: Int = 10): List<String> {
        val list = mutableListOf<String>()
        val cursor = readableDatabase.rawQuery(
            "SELECT trigger_phrase, app_package, action_sequence " +
                "FROM procedural_skills ORDER BY id DESC LIMIT ?",
            arrayOf(limit.toString())
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add("[${it.getString(1)}] ${it.getString(0)} -> ${it.getString(2)}")
            }
        }
        return list
    }

    fun getRecentMemories(limit: Int = 25): List<String> {
        val list = mutableListOf<String>()
        val cursor = readableDatabase.rawQuery(
            "SELECT category, content FROM memories ORDER BY id DESC LIMIT ?",
            arrayOf(limit.toString())
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add("[${it.getString(0)}] ${it.getString(1)}")
            }
        }
        return list
    }
}
