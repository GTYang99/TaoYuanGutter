package com.example.taoyuangutter.map

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.taoyuangutter.R
import com.example.taoyuangutter.databinding.ItemGutterSearchResultBinding

class GutterSearchResultAdapter(
    private val onInspect: (String) -> Unit
) : ListAdapter<GutterSearchResult, GutterSearchResultAdapter.ViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder = ViewHolder(
        ItemGutterSearchResultBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        holder.binding.tvSpiNum.text = item.spiNum
        holder.binding.tvState.text = item.stateLabel
        val stateColor = holder.binding.root.context.getColor(stateColorResource(item.spiState))
        holder.binding.tvState.setTextColor(stateColor)
        holder.binding.tvState.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = holder.binding.tvState.resources.displayMetrics.density * 14f
            setColor(0x00000000)
            setStroke(
                (holder.binding.tvState.resources.displayMetrics.density).toInt().coerceAtLeast(1),
                stateColor
            )
        }
        holder.binding.btnInspect.isEnabled = item.canInspect
        holder.binding.btnInspect.alpha = if (item.canInspect) 1f else 0.42f
        holder.binding.btnInspect.contentDescription = item.inspectUnavailableReason
            ?: holder.binding.root.context.getString(R.string.gutter_search_inspect)
        holder.binding.tvInspectReason.text = item.inspectUnavailableReason
        holder.binding.tvInspectReason.visibility = if (item.canInspect) {
            android.view.View.GONE
        } else {
            android.view.View.VISIBLE
        }
        holder.binding.btnInspect.setOnClickListener {
            if (item.canInspect) onInspect(item.spiNum)
        }
    }

    class ViewHolder(val binding: ItemGutterSearchResultBinding) : RecyclerView.ViewHolder(binding.root)

    private fun stateColorResource(state: Int?): Int = when (state) {
        1 -> R.color.gutter_search_status_done
        2 -> R.color.gutter_search_status_correction
        3 -> R.color.gutter_search_status_import
        4 -> R.color.gutter_search_status_draw
        else -> R.color.gutter_search_status_unknown
    }

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<GutterSearchResult>() {
            override fun areItemsTheSame(oldItem: GutterSearchResult, newItem: GutterSearchResult): Boolean =
                oldItem.sourceIndex == newItem.sourceIndex && oldItem.spiNum == newItem.spiNum

            override fun areContentsTheSame(oldItem: GutterSearchResult, newItem: GutterSearchResult): Boolean =
                oldItem == newItem
        }
    }
}
