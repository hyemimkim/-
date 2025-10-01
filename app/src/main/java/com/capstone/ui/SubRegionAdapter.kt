package com.capstone.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.capstone.databinding.ItemSubRegionBinding

class SubRegionAdapter : RecyclerView.Adapter<SubRegionAdapter.ViewHolder>() {

    private var subRegions: List<String> = listOf()
    private var onSubRegionSelectedListener: ((String) -> Unit)? = null

    fun submitList(newSubRegions: List<String>) {
        subRegions = newSubRegions
        notifyDataSetChanged()
    }

    // 리스너 설정
    fun setOnSubRegionSelectedListener(listener: (String) -> Unit) {
        this.onSubRegionSelectedListener = listener
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSubRegionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(subRegions[position])
    }

    override fun getItemCount(): Int = subRegions.size

    inner class ViewHolder(private val binding: ItemSubRegionBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(subRegion: String) {
            binding.subRegion = subRegion

            binding.root.setOnClickListener {
                // 하위 지역 클릭 시 리스너 호출
                onSubRegionSelectedListener?.invoke(subRegion)
            }

            binding.executePendingBindings()
        }
    }
}
