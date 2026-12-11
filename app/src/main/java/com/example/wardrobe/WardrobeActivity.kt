package com.example.wardrobe

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import com.example.wardrobe.databinding.ActivityWardrobeBinding

class WardrobeActivity : AppCompatActivity() {

    private var _binding: ActivityWardrobeBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: WardrobeDbHelper
    private lateinit var adapter: ClothingAdapter
    private var selectedCategory = "Все"
    private var onlyFavorites = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityWardrobeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = WardrobeDbHelper(this)

        // Подставляем имя пользователя из экрана входа
        val prefs = getSharedPreferences("wardrobe_prefs", Context.MODE_PRIVATE)
        val userName = prefs.getString("username", "")
        if (!userName.isNullOrEmpty()) {
            binding.tvGreeting.text = "Гардероб, $userName"
        }

        // Настраиваем сетку в 2 колонки: статус стирки, избранное и удаление
        adapter = ClothingAdapter(
            items = emptyList(),
            onToggleLaundry = { clickedItem ->
                db.toggleLaundry(clickedItem.id, clickedItem.isInLaundry)
                loadFilteredItems()
                Toast.makeText(this, "Статус вещи обновлен", Toast.LENGTH_SHORT).show()
            },
            onToggleFavorite = { clickedItem ->
                val willBeFavorite = !clickedItem.isFavorite
                db.toggleFavorite(clickedItem.id, clickedItem.isFavorite)
                loadFilteredItems()
                val message = if (willBeFavorite) {
                    "\"${clickedItem.name}\" добавлена в избранное"
                } else {
                    "\"${clickedItem.name}\" удалена из избранного"
                }
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            },
            onDeleteItem = { clickedItem ->
                AlertDialog.Builder(this)
                    .setTitle("Удалить вещь")
                    .setMessage("Удалить \"${clickedItem.name}\" из гардероба?")
                    .setPositiveButton("Удалить") { _, _ ->
                        db.deleteItem(clickedItem.id)
                        loadFilteredItems()
                        Toast.makeText(this, "\"${clickedItem.name}\" удалена", Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton("Отмена", null)
                    .show()
            }
        )
        binding.rvClothes.layoutManager = GridLayoutManager(this, 2)
        binding.rvClothes.adapter = adapter

        // Верхняя звездочка: фильтр «только избранное»
        binding.btnFavorites.setOnClickListener {
            onlyFavorites = !onlyFavorites
            updateTopFavoritesIcon()
            loadFilteredItems()
        }

        // Переходы по кнопкам нижней панели навигации
        binding.navAdd.setOnClickListener {
            startActivity(Intent(this, AddItemActivity::class.java))
        }
        binding.navBuilder.setOnClickListener {
            startActivity(Intent(this, BuilderActivity::class.java))
        }
        binding.navStats.setOnClickListener {
            startActivity(Intent(this, StatsActivity::class.java))
        }
        binding.navProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        setupFilters()
        setupSearch()
        updateTopFavoritesIcon()
        loadFilteredItems()
    }

    private fun updateTopFavoritesIcon() {
        if (onlyFavorites) {
            binding.btnFavorites.setImageResource(android.R.drawable.btn_star_big_on)
            binding.btnFavorites.setColorFilter(ContextCompat.getColor(this, R.color.status_amber))
        } else {
            binding.btnFavorites.setImageResource(android.R.drawable.btn_star_big_off)
            binding.btnFavorites.setColorFilter(ContextCompat.getColor(this, R.color.text_secondary))
        }
    }

    override fun onResume() {
        super.onResume()
        loadFilteredItems()
    }

    private fun setupFilters() {
        val chips = mapOf(
            binding.chipAll to "Все",
            binding.chipTop to "Верх",
            binding.chipBottom to "Низ",
            binding.chipShoes to "Обувь",
            binding.chipAcc to "Аксессуары",
            binding.chipOuterwear to "Верхняя одежда",
            binding.chipDresses to "Платья"
        )

        chips.forEach { (view, category) ->
            view.setOnClickListener {
                selectedCategory = category
                updateChipStyles(chips.keys.toList(), view)
                loadFilteredItems()
            }
        }
    }

    private fun updateChipStyles(allChips: List<TextView>, activeChip: TextView) {
        allChips.forEach { chip ->
            if (chip == activeChip) {
                chip.setBackgroundResource(R.drawable.bg_chip_active)
                chip.setTextColor(ContextCompat.getColor(this, R.color.bg_card))
            } else {
                chip.setBackgroundResource(R.drawable.bg_chip_inactive)
                chip.setTextColor(ContextCompat.getColor(this, R.color.text_primary))
            }
        }
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { loadFilteredItems() }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun loadFilteredItems() {
        val query = binding.etSearch.text.toString().trim().lowercase()
        val all = db.getAllItems()
        val filtered = all.filter { item ->
            val matchesCat = (selectedCategory == "Все" || item.category == selectedCategory)
            val matchesSearch = item.name.lowercase().contains(query)
            val matchesFav = !onlyFavorites || item.isFavorite
            matchesCat && matchesSearch && matchesFav
        }
        adapter.updateData(filtered)
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}