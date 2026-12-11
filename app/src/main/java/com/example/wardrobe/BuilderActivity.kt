package com.example.wardrobe

import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.wardrobe.databinding.ActivityBuilderBinding

class BuilderActivity : AppCompatActivity() {

    private var _binding: ActivityBuilderBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: WardrobeDbHelper
    private var tops = listOf<ClothingItem>()
    private var bottoms = listOf<ClothingItem>()
    private var shoes = listOf<ClothingItem>()
    private var accessories = listOf<ClothingItem>()

    private var topIdx = 0
    private var bottomIdx = 0
    private var shoesIdx = 0
    private var accessoryIdx = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityBuilderBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = WardrobeDbHelper(this)
        val all = db.getAllItems().filter { !it.isInLaundry }

        tops = all.filter { it.category == "Верх" }.ifEmpty {
            listOf(ClothingItem(name = "Белая футболка", category = "Верх", colorHex = "#FFFFFF", iconResName = "ic_tshirt"))
        }
        bottoms = all.filter { it.category == "Низ" }.ifEmpty {
            listOf(ClothingItem(name = "Синие джинсы", category = "Низ", colorHex = "#2563EB", iconResName = "ic_pants"))
        }
        shoes = all.filter { it.category == "Обувь" }.ifEmpty {
            listOf(ClothingItem(name = "Белые кеды", category = "Обувь", colorHex = "#FFFFFF", iconResName = "ic_shoes"))
        }
        accessories = all.filter { it.category == "Аксессуары" }.ifEmpty {
            listOf(ClothingItem(name = "Кепки и шапки", category = "Аксессуары", colorHex = "#FFFFFF", iconResName = "ic_cap"))
        }

        updateAllSlots()

        binding.btnBack.setOnClickListener { finish() }

        binding.ivTopPrev.setOnClickListener {
            topIdx = (topIdx - 1 + tops.size) % tops.size
            updateAllSlots()
        }
        binding.ivTopNext.setOnClickListener {
            topIdx = (topIdx + 1) % tops.size
            updateAllSlots()
        }

        binding.ivBottomPrev.setOnClickListener {
            bottomIdx = (bottomIdx - 1 + bottoms.size) % bottoms.size
            updateAllSlots()
        }
        binding.ivBottomNext.setOnClickListener {
            bottomIdx = (bottomIdx + 1) % bottoms.size
            updateAllSlots()
        }

        binding.ivShoesPrev.setOnClickListener {
            shoesIdx = (shoesIdx - 1 + shoes.size) % shoes.size
            updateAllSlots()
        }
        binding.ivShoesNext.setOnClickListener {
            shoesIdx = (shoesIdx + 1) % shoes.size
            updateAllSlots()
        }

        binding.ivAccessoriesPrev.setOnClickListener {
            accessoryIdx = (accessoryIdx - 1 + accessories.size) % accessories.size
            updateAllSlots()
        }
        binding.ivAccessoriesNext.setOnClickListener {
            accessoryIdx = (accessoryIdx + 1) % accessories.size
            updateAllSlots()
        }

        // Случайный подбор образа
        binding.btnRandom.setOnClickListener {
            topIdx = tops.indices.random()
            bottomIdx = bottoms.indices.random()
            shoesIdx = shoes.indices.random()
            accessoryIdx = accessories.indices.random()
            updateAllSlots()
            Toast.makeText(this, "Образ подобран случайно!", Toast.LENGTH_SHORT).show()
        }

        // Сохранение в базу SQLite
        binding.btnSaveOutfit.setOnClickListener {
            val top = tops[topIdx]
            val bottom = bottoms[bottomIdx]
            val shoe = shoes[shoesIdx]
            db.addOutfit(
                Outfit(
                    title = "${top.name} + ${bottom.name}",
                    topIcon = top.iconResName ?: "ic_tshirt",
                    bottomIcon = bottom.iconResName ?: "ic_pants",
                    shoesIcon = shoe.iconResName ?: "ic_shoes"
                )
            )
            Toast.makeText(this, "Образ сохранен в профиль!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun updateAllSlots() {
        bindCarouselRow(
            items = tops,
            currentIndex = topIdx,
            prevView = binding.ivTopPrev,
            currentView = binding.ivTopCurrent,
            nextView = binding.ivTopNext,
            titleView = binding.tvTopName
        )
        bindCarouselRow(
            items = bottoms,
            currentIndex = bottomIdx,
            prevView = binding.ivBottomPrev,
            currentView = binding.ivBottomCurrent,
            nextView = binding.ivBottomNext,
            titleView = binding.tvBottomName
        )
        bindCarouselRow(
            items = shoes,
            currentIndex = shoesIdx,
            prevView = binding.ivShoesPrev,
            currentView = binding.ivShoesCurrent,
            nextView = binding.ivShoesNext,
            titleView = binding.tvShoesName
        )
        bindCarouselRow(
            items = accessories,
            currentIndex = accessoryIdx,
            prevView = binding.ivAccessoriesPrev,
            currentView = binding.ivAccessoriesCurrent,
            nextView = binding.ivAccessoriesNext,
            titleView = binding.tvAccessoriesName
        )
    }

    private fun bindCarouselRow(
        items: List<ClothingItem>,
        currentIndex: Int,
        prevView: ImageView,
        currentView: ImageView,
        nextView: ImageView,
        titleView: TextView
    ) {
        val size = items.size
        val prevItem = items[(currentIndex - 1 + size) % size]
        val currentItem = items[currentIndex]
        val nextItem = items[(currentIndex + 1) % size]

        titleView.text = currentItem.name

        bindMedia(prevItem, prevView, scale = 0.75f, alpha = 0.35f)
        bindMedia(currentItem, currentView, scale = 1.0f, alpha = 1.0f)
        bindMedia(nextItem, nextView, scale = 0.75f, alpha = 0.35f)
    }

    private fun bindMedia(item: ClothingItem, imageView: ImageView, scale: Float, alpha: Float) {
        imageView.scaleX = scale
        imageView.scaleY = scale
        imageView.alpha = alpha

        if (!item.photoUri.isNullOrEmpty()) {
            imageView.scaleType = ImageView.ScaleType.CENTER_CROP
            imageView.setImageURI(Uri.parse(item.photoUri))
        } else {
            imageView.scaleType = ImageView.ScaleType.FIT_CENTER
            val resId = resources.getIdentifier(item.iconResName, "drawable", packageName)
            imageView.setImageResource(if (resId != 0) resId else R.drawable.ic_tshirt)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}