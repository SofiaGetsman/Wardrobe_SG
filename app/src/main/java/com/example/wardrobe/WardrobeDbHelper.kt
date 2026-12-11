package com.example.wardrobe

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class WardrobeDbHelper(context: Context) : SQLiteOpenHelper(context, "wardrobe.db", null, 3) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT UNIQUE NOT NULL,
                password TEXT NOT NULL
            )
        """)
        db.execSQL("""
            CREATE TABLE items (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                category TEXT NOT NULL,
                colorHex TEXT NOT NULL,
                iconResName TEXT,
                photoUri TEXT,
                isInLaundry INTEGER NOT NULL DEFAULT 0,
                isFavorite INTEGER NOT NULL DEFAULT 0
            )
        """)
        db.execSQL("""
            CREATE TABLE outfits (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                topIcon TEXT,
                bottomIcon TEXT,
                shoesIcon TEXT
            )
        """)

        // Стартовые вещи
        insertInitialItem(db, "Белая футболка", "Верх", "#FFFFFF", "ic_tshirt", 0, 1)
        insertInitialItem(db, "Черное худи", "Верх", "#18181B", "ic_hoodie", 1, 0)
        insertInitialItem(db, "Синие джинсы", "Низ", "#2563EB", "ic_pants", 0, 0)
        insertInitialItem(db, "Белые кеды", "Обувь", "#FFFFFF", "ic_shoes", 0, 1)
    }

    private fun insertInitialItem(
        db: SQLiteDatabase,
        name: String,
        cat: String,
        color: String,
        icon: String,
        laundry: Int,
        favorite: Int
    ) {
        val cv = ContentValues().apply {
            put("name", name)
            put("category", cat)
            put("colorHex", color)
            put("iconResName", icon)
            put("isInLaundry", laundry)
            put("isFavorite", favorite)
        }
        db.insert("items", null, cv)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE items ADD COLUMN isFavorite INTEGER NOT NULL DEFAULT 0")
        }
    }

    // --- Пользователи ---

    fun registerUser(username: String, password: String): Boolean {
        val cv = ContentValues().apply {
            put("username", username)
            put("password", password)
        }
        return writableDatabase.insertWithOnConflict(
            "users",
            null,
            cv,
            SQLiteDatabase.CONFLICT_IGNORE
        ) != -1L
    }

    fun checkUser(username: String, password: String): Boolean {
        val cursor = readableDatabase.rawQuery(
            "SELECT id FROM users WHERE username = ? AND password = ? LIMIT 1",
            arrayOf(username, password)
        )
        val exists = cursor.moveToFirst()
        cursor.close()
        return exists
    }

    fun isUsernameExists(username: String): Boolean {
        val cursor = readableDatabase.rawQuery(
            "SELECT id FROM users WHERE username = ? LIMIT 1",
            arrayOf(username)
        )
        val exists = cursor.moveToFirst()
        cursor.close()
        return exists
    }

    // --- Вещи ---

    fun addItem(item: ClothingItem) {
        val cv = ContentValues().apply {
            put("name", item.name)
            put("category", item.category)
            put("colorHex", item.colorHex)
            put("iconResName", item.iconResName)
            put("photoUri", item.photoUri)
            put("isInLaundry", if (item.isInLaundry) 1 else 0)
            put("isFavorite", if (item.isFavorite) 1 else 0)
        }
        writableDatabase.insert("items", null, cv)
    }

    fun getAllItems(): List<ClothingItem> {
        val list = mutableListOf<ClothingItem>()
        val cursor = readableDatabase.rawQuery("SELECT * FROM items ORDER BY id DESC", null)
        cursor.use {
            val idIdx = it.getColumnIndexOrThrow("id")
            val nameIdx = it.getColumnIndexOrThrow("name")
            val catIdx = it.getColumnIndexOrThrow("category")
            val colorIdx = it.getColumnIndexOrThrow("colorHex")
            val iconIdx = it.getColumnIndexOrThrow("iconResName")
            val photoIdx = it.getColumnIndexOrThrow("photoUri")
            val laundryIdx = it.getColumnIndexOrThrow("isInLaundry")
            val favIdx = it.getColumnIndexOrThrow("isFavorite")

            while (it.moveToNext()) {
                list.add(
                    ClothingItem(
                        id = it.getInt(idIdx),
                        name = it.getString(nameIdx) ?: "",
                        category = it.getString(catIdx) ?: "",
                        colorHex = it.getString(colorIdx) ?: "#FFFFFF",
                        iconResName = it.getString(iconIdx),
                        photoUri = it.getString(photoIdx),
                        isInLaundry = it.getInt(laundryIdx) == 1,
                        isFavorite = it.getInt(favIdx) == 1
                    )
                )
            }
        }
        return list
    }

    fun toggleLaundry(id: Int, currentLaundry: Boolean) {
        val cv = ContentValues().apply { put("isInLaundry", if (currentLaundry) 0 else 1) }
        writableDatabase.update("items", cv, "id = ?", arrayOf(id.toString()))
    }

    fun toggleFavorite(id: Int, currentFavorite: Boolean) {
        val cv = ContentValues().apply { put("isFavorite", if (currentFavorite) 0 else 1) }
        writableDatabase.update("items", cv, "id = ?", arrayOf(id.toString()))
    }

    fun deleteItem(id: Int) {
        writableDatabase.delete("items", "id = ?", arrayOf(id.toString()))
    }

    // --- Образы ---

    fun addOutfit(outfit: Outfit) {
        val cv = ContentValues().apply {
            put("title", outfit.title)
            put("topIcon", outfit.topIcon)
            put("bottomIcon", outfit.bottomIcon)
            put("shoesIcon", outfit.shoesIcon)
        }
        writableDatabase.insert("outfits", null, cv)
    }

    fun getAllOutfits(): List<Outfit> {
        val list = mutableListOf<Outfit>()
        val cursor = readableDatabase.rawQuery("SELECT * FROM outfits ORDER BY id DESC", null)
        cursor.use {
            val idIdx = it.getColumnIndexOrThrow("id")
            val titleIdx = it.getColumnIndexOrThrow("title")
            val topIdx = it.getColumnIndexOrThrow("topIcon")
            val bottomIdx = it.getColumnIndexOrThrow("bottomIcon")
            val shoesIdx = it.getColumnIndexOrThrow("shoesIcon")

            while (it.moveToNext()) {
                list.add(
                    Outfit(
                        id = it.getInt(idIdx),
                        title = it.getString(titleIdx) ?: "",
                        topIcon = it.getString(topIdx),
                        bottomIcon = it.getString(bottomIdx),
                        shoesIcon = it.getString(shoesIdx)
                    )
                )
            }
        }
        return list
    }
}