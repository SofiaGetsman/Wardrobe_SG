package com.example.wardrobe

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.wardrobe.databinding.ItemClothingBinding

class ClothingAdapter(
    private var items: List<ClothingItem>,
    private val onToggleLaundry: (ClothingItem) -> Unit,
    private val onToggleFavorite: (ClothingItem) -> Unit,
    private val onDeleteItem: (ClothingItem) -> Unit
) : RecyclerView.Adapter<ClothingAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemClothingBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemClothingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val context = holder.itemView.context

        holder.binding.tvItemName.text = item.name

        // Статус и цвет по состоянию (В шкафу / В стирке) + стеклянная плашка
        holder.binding.tvItemStatus.setBackgroundResource(R.drawable.bg_tag_glass)
        if (item.isInLaundry) {
            holder.binding.tvItemStatus.text = "• В стирке"
            holder.binding.tvItemStatus.setTextColor(ContextCompat.getColor(context, R.color.status_amber))
        } else {
            holder.binding.tvItemStatus.text = "• В шкафу"
            holder.binding.tvItemStatus.setTextColor(ContextCompat.getColor(context, R.color.status_green))
        }
        val toggleLaundryClick = { _: android.view.View -> onToggleLaundry(item) }
        holder.binding.flItemStatus.setOnClickListener(toggleLaundryClick)
        holder.binding.tvItemStatus.setOnClickListener(toggleLaundryClick)

        // Звёздочка избранного: жёлтая — если в избранном, пустая с серой обводкой — если нет
        if (item.isFavorite) {
            holder.binding.ivFavorite.setImageResource(android.R.drawable.btn_star_big_on)
            holder.binding.ivFavorite.setColorFilter(ContextCompat.getColor(context, R.color.status_amber))
        } else {
            holder.binding.ivFavorite.setImageResource(android.R.drawable.btn_star_big_off)
            holder.binding.ivFavorite.setColorFilter(ContextCompat.getColor(context, R.color.text_secondary))
        }
        holder.binding.ivFavorite.setOnClickListener {
            onToggleFavorite(item)
        }

        // Удаление вещи по клику на корзину
        holder.binding.ivDelete.setOnClickListener {
            onDeleteItem(item)
        }

        // Показываем реальное фото (если выбрали) или SVG-иконку
        if (!item.photoUri.isNullOrEmpty()) {
            holder.binding.ivItemImage.setImageURI(Uri.parse(item.photoUri))
        } else {
            val resId = context.resources.getIdentifier(item.iconResName, "drawable", context.packageName)
            holder.binding.ivItemImage.setImageResource(if (resId != 0) resId else R.drawable.ic_tshirt)
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<ClothingItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}