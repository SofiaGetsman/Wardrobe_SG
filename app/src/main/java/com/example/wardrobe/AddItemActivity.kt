package com.example.wardrobe

import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.example.wardrobe.databinding.ActivityAddItemBinding
import java.io.File
import java.io.FileOutputStream

class AddItemActivity : AppCompatActivity() {

    private var _binding: ActivityAddItemBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: WardrobeDbHelper
    private var selectedCategory = "Верх"
    private var selectedColor = "#18181B"
    private var selectedIconName = "ic_tshirt"
    private var savedPhotoUri: String? = null

    // Запуск камеры
    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            binding.ivPreview.setImageBitmap(bitmap)
            savedPhotoUri = saveBitmapToInternalStorage(bitmap)
            binding.layoutDetails.isVisible = true
        }
    }

    // Запуск галереи с копированием фото во внутреннюю память приложения
    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val copiedUri = copyUriToInternalStorage(uri)
            if (copiedUri != null) {
                savedPhotoUri = copiedUri
                binding.ivPreview.setImageURI(Uri.parse(copiedUri))
            } else {
                savedPhotoUri = uri.toString()
                binding.ivPreview.setImageURI(uri)
            }
            binding.layoutDetails.isVisible = true
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityAddItemBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = WardrobeDbHelper(this)

        binding.btnBack.setOnClickListener { finish() }

        binding.btnCamera.setOnClickListener { cameraLauncher.launch(null) }
        binding.btnGallery.setOnClickListener { galleryLauncher.launch("image/*") }
        binding.btnTemplate.setOnClickListener { showTemplateDialog() }

        setupCategoryChips()
        setupColorCircles()

        // Свитч В шкафу / В стирке
        binding.switchLaundry.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.tvSwitchStatus.text = "• В шкафу (чистое)"
                binding.tvSwitchStatus.setTextColor(ContextCompat.getColor(this, R.color.status_green))
            } else {
                binding.tvSwitchStatus.text = "• В стирке"
                binding.tvSwitchStatus.setTextColor(ContextCompat.getColor(this, R.color.status_amber))
            }
        }

        // Сохранение вещи в SQLite
        binding.btnSaveItem.setOnClickListener {
            val name = binding.etItemName.text.toString().trim()
            if (name.isEmpty()) {
                binding.etItemName.setBackgroundResource(R.drawable.bg_input_error)
                Toast.makeText(this, "Введите название вещи", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val item = ClothingItem(
                name = name,
                category = selectedCategory,
                colorHex = selectedColor,
                iconResName = selectedIconName,
                photoUri = savedPhotoUri,
                isInLaundry = !binding.switchLaundry.isChecked
            )
            db.addItem(item)
            Toast.makeText(this, "Вещь добавлена в гардероб!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun showTemplateDialog() {
        val names = arrayOf("Футболка", "Худи", "Джинсы / Брюки", "Кроссовки", "Платье", "Кепка")
        val icons = arrayOf("ic_tshirt", "ic_hoodie", "ic_pants", "ic_shoes", "ic_dress", "ic_cap")

        AlertDialog.Builder(this)
            .setTitle("Выберите шаблон вещи")
            .setItems(names) { _, which ->
                selectedIconName = icons[which]
                savedPhotoUri = null
                val resId = resources.getIdentifier(selectedIconName, "drawable", packageName)
                binding.ivPreview.setImageResource(if (resId != 0) resId else R.drawable.ic_tshirt)
                binding.layoutDetails.isVisible = true
            }
            .show()
    }

    private fun setupCategoryChips() {
        val chips = mapOf(
            binding.catTop to "Верх",
            binding.catBottom to "Низ",
            binding.catShoes to "Обувь",
            binding.catAcc to "Аксессуары"
        )
        chips.forEach { (view, cat) ->
            view.setOnClickListener {
                selectedCategory = cat
                chips.keys.forEach { c ->
                    c.setBackgroundResource(if (c == view) R.drawable.bg_chip_active else R.drawable.bg_chip_inactive)
                    c.setTextColor(ContextCompat.getColor(this, if (c == view) R.color.bg_card else R.color.text_primary))
                }
            }
        }
    }

    private fun setupColorCircles() {
        val colors = mapOf(
            binding.colorBlack to "#18181B",
            binding.colorWhite to "#FFFFFF",
            binding.colorBeige to "#D6C7B2",
            binding.colorBlue to "#2563EB",
            binding.colorRed to "#DC2626",
            binding.colorGray to "#808080",
            binding.colorBrown to "#78350F"
        )
        colors.forEach { (view, hex) ->
            view.setOnClickListener {
                selectedColor = hex
                Toast.makeText(this, "Цвет выбран", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun copyUriToInternalStorage(sourceUri: Uri): String? {
        return try {
            val inputStream = contentResolver.openInputStream(sourceUri) ?: return null
            val outFile = File(filesDir, "gallery_${System.currentTimeMillis()}.jpg")
            inputStream.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output)
                }
            }
            Uri.fromFile(outFile).toString()
        } catch (_: Exception) {
            null
        }
    }

    private fun saveBitmapToInternalStorage(bitmap: Bitmap): String {
        val file = File(filesDir, "photo_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { out -> bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out) }
        return Uri.fromFile(file).toString()
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}