package com.example.wardrobe

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.example.wardrobe.databinding.ActivityProfileBinding

class ProfileActivity : AppCompatActivity() {

    private var _binding: ActivityProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: WardrobeDbHelper
    private lateinit var prefs: SharedPreferences
    private var isWarmWeather = false
    private var activeTab = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = WardrobeDbHelper(this)
        prefs = getSharedPreferences("wardrobe_prefs", Context.MODE_PRIVATE)

        val savedName = prefs.getString("username", "Гецман София")
        if (!savedName.isNullOrEmpty()) {
            binding.tvProfileName.text = savedName
        }

        bindProfileAvatar()

        // При нажатии на профиль открывается карточка с фото и информацией о проекте
        binding.cardProfileHeader.setOnClickListener {
            showProfileInfoDialog()
        }

        // Интерактивная смена погоды по клику
        binding.cardWeather.setOnClickListener {
            isWarmWeather = !isWarmWeather
            if (isWarmWeather) {
                binding.tvTemp.text = "+18° ☀"
                binding.tvWeatherAdvice.text = "Футболка и легкие кеды"
            } else {
                binding.tvTemp.text = "-8° ❄"
                binding.tvWeatherAdvice.text = "Теплая куртка и шарф"
            }
        }

        // Переключение вкладок Гардероб | Образы | Избранное
        binding.tabWardrobe.setOnClickListener {
            showWardrobeTab()
        }

        binding.tabOutfits.setOnClickListener {
            showOutfitsTab()
        }

        binding.tabFavorites.setOnClickListener {
            showFavoritesTab()
        }

        // Нижняя панель навигации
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
        binding.navStats.setOnClickListener {
            startActivity(Intent(this, StatsActivity::class.java))
        }

        // Выход из аккаунта
        binding.btnLogout.setOnClickListener {
            prefs.edit().clear().apply()
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        refreshProfileData()
    }

    override fun onResume() {
        super.onResume()
        bindProfileAvatar()
        refreshProfileData()
    }

    private fun bindProfileAvatar() {
        val photoUri = prefs.getString("profile_photo_uri", null)
        binding.ivProfileAvatar.setPadding(0, 0, 0, 0)
        binding.ivProfileAvatar.clearColorFilter()
        binding.ivProfileAvatar.scaleType = ImageView.ScaleType.CENTER_CROP

        if (!photoUri.isNullOrEmpty()) {
            binding.ivProfileAvatar.setImageURI(Uri.parse(photoUri))
        } else {
            // Замени my_avatar на своё имя файла из res/drawable (без расширения)
            binding.ivProfileAvatar.setImageResource(R.drawable.my_avatar)
        }
    }

    private fun showProfileInfoDialog() {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dpToPx(20), dpToPx(16), dpToPx(20), dpToPx(8))
        }

        val photoView = ImageView(this).apply {
            val size = dpToPx(84)
            layoutParams = LinearLayout.LayoutParams(size, size).apply {
                bottomMargin = dpToPx(12)
            }
            background = ContextCompat.getDrawable(this@ProfileActivity, R.drawable.bg_beige_box)
            clipToOutline = true
            scaleType = ImageView.ScaleType.CENTER_CROP

            val photoUri = prefs.getString("profile_photo_uri", null)
            if (!photoUri.isNullOrEmpty()) {
                setImageURI(Uri.parse(photoUri))
            } else {
                setImageResource(R.drawable.my_avatar)
            }
        }

        val infoText = TextView(this).apply {
            text = "Индивидуальный проект на тему «Онлайн-гардероб» по дисциплине «МДК.01.03 Разработка мобильных приложений».\n\n" +
                    "Проект подготовил студент Гецман София группы 404-ИС-23.\n" +
                    "Руководитель проекта: Кусков Фёдор Витальевич."
            textSize = 14f
            setTextColor(ContextCompat.getColor(this@ProfileActivity, R.color.text_primary))
        }

        container.addView(photoView)
        container.addView(infoText)

        AlertDialog.Builder(this)
            .setTitle(binding.tvProfileName.text)
            .setView(container)
            .setPositiveButton("Закрыть", null)
            .show()
    }

    private fun refreshProfileData() {
        val items = db.getAllItems()
        binding.tvAllClothesLabel.text = "Вся одежда (${items.size})"
        bindFolderPreviews(items)

        when (activeTab) {
            1 -> showOutfitsTab()
            2 -> showFavoritesTab()
            else -> showWardrobeTab()
        }
    }

    private fun bindFolderPreviews(items: List<ClothingItem>) {
        val folderViews = listOf(
            binding.ivFolder1,
            binding.ivFolder2,
            binding.ivFolder3,
            binding.ivFolder4
        )
        val fallbackIcons = listOf(
            R.drawable.ic_tshirt,
            R.drawable.ic_hoodie,
            R.drawable.ic_pants,
            R.drawable.ic_shoes
        )

        folderViews.forEachIndexed { index, imageView ->
            val item = items.getOrNull(index)
            if (item != null) {
                bindMedia(item, imageView, fallbackIcons[index])
            } else {
                val pad = dpToPx(14)
                imageView.setPadding(pad, pad, pad, pad)
                imageView.scaleType = ImageView.ScaleType.FIT_CENTER
                imageView.setImageResource(fallbackIcons[index])
            }
        }
    }

    private fun bindMedia(item: ClothingItem, imageView: ImageView, defaultIconRes: Int) {
        if (!item.photoUri.isNullOrEmpty()) {
            imageView.setPadding(0, 0, 0, 0)
            imageView.scaleType = ImageView.ScaleType.CENTER_CROP
            imageView.setImageURI(Uri.parse(item.photoUri))
        } else {
            val pad = dpToPx(14)
            imageView.setPadding(pad, pad, pad, pad)
            imageView.scaleType = ImageView.ScaleType.FIT_CENTER
            val resId = resources.getIdentifier(item.iconResName, "drawable", packageName)
            imageView.setImageResource(if (resId != 0) resId else defaultIconRes)
        }
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

    private fun showWardrobeTab() {
        activeTab = 0
        selectTab(0)
        binding.layoutFolders.isVisible = true
        binding.layoutOutfitsList.isVisible = false
    }

    private fun showOutfitsTab() {
        activeTab = 1
        selectTab(1)
        val outfits = db.getAllOutfits()
        binding.layoutFolders.isVisible = false
        binding.layoutOutfitsList.isVisible = true
        binding.tvOutfitsListTitle.text = "Сохраненные образы (${outfits.size})"
        binding.tvOutfitsContent.text = if (outfits.isEmpty()) {
            "Вы еще не создали ни одного образа.\nНажмите на иконку календаря внизу, чтобы собрать первый!"
        } else {
            outfits.joinToString("\n• ", prefix = "• ") { it.title }
        }
    }

    private fun showFavoritesTab() {
        activeTab = 2
        selectTab(2)
        val favItems = db.getAllItems().filter { it.isFavorite }
        binding.layoutFolders.isVisible = false
        binding.layoutOutfitsList.isVisible = true
        binding.tvOutfitsListTitle.text = "Избранные вещи (${favItems.size})"
        binding.tvOutfitsContent.text = if (favItems.isEmpty()) {
            "Список избранного пуст.\nНажмите на звездочку на карточке вещи, чтобы добавить ее сюда."
        } else {
            favItems.joinToString("\n★ ", prefix = "★ ") { "${it.name} (${it.category})" }
        }
    }

    private fun selectTab(index: Int) {
        val activeColor = ContextCompat.getColor(this, R.color.text_primary)
        val inactiveColor = ContextCompat.getColor(this, R.color.text_secondary)

        binding.tvTabWardrobe.setTextColor(if (index == 0) activeColor else inactiveColor)
        binding.lineWardrobe.visibility = if (index == 0) View.VISIBLE else View.INVISIBLE

        binding.tvTabOutfits.setTextColor(if (index == 1) activeColor else inactiveColor)
        binding.lineOutfits.visibility = if (index == 1) View.VISIBLE else View.INVISIBLE

        binding.tvTabFavorites.setTextColor(if (index == 2) activeColor else inactiveColor)
        binding.lineFavorites.visibility = if (index == 2) View.VISIBLE else View.INVISIBLE
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}