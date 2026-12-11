package com.example.wardrobe

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.wardrobe.databinding.ActivityStatsBinding

class StatsActivity : AppCompatActivity() {

    private var _binding: ActivityStatsBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: WardrobeDbHelper

    private data class ColorStat(
        val name: String,
        val hex: String,
        val percent: Int
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityStatsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = WardrobeDbHelper(this)

        // Переходы по нижней панели навигации
        binding.navHome.setOnClickListener {
            startActivity(Intent(this, WardrobeActivity::class.java))
            finish()
        }

        binding.navBuilder.setOnClickListener {
            startActivity(Intent(this, BuilderActivity::class.java))
        }

        binding.navAdd.setOnClickListener {
            startActivity(Intent(this, AddItemActivity::class.java))
        }

        binding.navProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
            finish()
        }

        updateStats()
    }

    override fun onResume() {
        super.onResume()
        updateStats()
    }

    private fun updateStats() {
        val all = db.getAllItems()

        // Автоматический подсчет вещей из базы SQLite
        binding.tvTotalCount.text = all.size.toString()
        binding.tvTopCount.text = all.count { it.category == "Верх" }.toString()
        binding.tvBottomCount.text = all.count { it.category == "Низ" }.toString()
        binding.tvShoesCount.text = all.count { it.category == "Обувь" }.toString()

        // Частота носки (избранное и статус стирки из актуальных вещей)
        val favoriteCount = all.count { it.isFavorite }
        val laundryCount = all.count { it.isInLaundry }
        val cleanNotFavCount = (all.size - favoriteCount - laundryCount).coerceAtLeast(0)
        binding.tvRareCount.text = laundryCount.toString()
        binding.tvSometimesCount.text = cleanNotFavCount.toString()
        binding.tvOftenCount.text = (all.size - favoriteCount).coerceAtLeast(0).toString()
        binding.tvFavoriteCount.text = favoriteCount.toString()

        // Динамические проценты и цвета по вещам в базе
        val colorStats = calculateColorStats(all)
        val slots = listOf(
            Triple(binding.vColor1, binding.tvColor1Percent, binding.tvColor1Name),
            Triple(binding.vColor2, binding.tvColor2Percent, binding.tvColor2Name),
            Triple(binding.vColor3, binding.tvColor3Percent, binding.tvColor3Name),
            Triple(binding.vColor4, binding.tvColor4Percent, binding.tvColor4Name)
        )

        slots.forEachIndexed { index, (circleView, percentText, nameText) ->
            val stat = colorStats.getOrNull(index)
            if (stat != null) {
                percentText.text = "${stat.percent}%"
                nameText.text = stat.name
                applyCircleColor(circleView, percentText, nameText, stat.hex)
            } else {
                percentText.text = "0%"
                nameText.text = "—"
                applyCircleColor(circleView, percentText, nameText, "#F3F4F6")
            }
        }
    }

    private fun calculateColorStats(items: List<ClothingItem>): List<ColorStat> {
        if (items.isEmpty()) return emptyList()
        val total = items.size.toFloat()

        return items
            .groupingBy { normalizeHex(it.colorHex) }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(4)
            .map { (hex, count) ->
                val pct = Math.round((count / total) * 100f)
                ColorStat(
                    name = resolveColorName(hex),
                    hex = hex,
                    percent = pct
                )
            }
    }

    private fun normalizeHex(raw: String): String {
        val cleaned = raw.trim().uppercase()
        return if (cleaned.startsWith("#")) cleaned else "#$cleaned"
    }

    private fun resolveColorName(hex: String): String = when (hex) {
        "#000000", "#18181B", "#111827" -> "Черный"
        "#FFFFFF", "#F8FAFC", "#F3F4F6" -> "Белый"
        "#6B7280", "#9CA3AF", "#808080", "#9E9E9E" -> "Серый"
        "#78350F", "#6F4E37", "#5C4033", "#8B4513", "#785838" -> "Коричневый"
        "#2563EB", "#3B82F6" -> "Синий"
        "#D2B48C", "#F5F5DC", "#C8AD7F", "#E5D3B3", "#D6C7B2" -> "Бежевый"
        "#DC2626", "#EF4444" -> "Красный"
        else -> "Другой"
    }

    private fun applyCircleColor(
        circleView: View,
        percentText: TextView,
        nameText: TextView,
        hex: String
    ) {
        circleView.backgroundTintList = null
        circleView.setBackgroundResource(R.drawable.bg_circle_gray_stroke)

        val fillColor = try {
            Color.parseColor(hex)
        } catch (_: IllegalArgumentException) {
            ContextCompat.getColor(this, R.color.bg_card)
        }

        val strokeWidthPx = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            1.5f,
            resources.displayMetrics
        ).toInt()
        val strokeColor = Color.parseColor("#9CA3AF")

        val drawable = (circleView.background?.mutate() as? GradientDrawable)
            ?: GradientDrawable().apply { shape = GradientDrawable.OVAL }

        drawable.shape = GradientDrawable.OVAL
        drawable.setColor(fillColor)
        drawable.setStroke(strokeWidthPx, strokeColor)
        circleView.background = drawable

        percentText.visibility = View.VISIBLE
        nameText.visibility = View.VISIBLE
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}