package com.example.orchidify.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.orchidify.data.Orchid
import com.example.orchidify.databinding.ItemOrchidBinding

class OrchidAdapter(private val orchids: List<Orchid>, private val onClick: (Orchid) -> Unit) :
    RecyclerView.Adapter<OrchidAdapter.OrchidViewHolder>() {

    class OrchidViewHolder(private val binding: ItemOrchidBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(orchid: Orchid, onClick: (Orchid) -> Unit) {
            binding.apply {
                ivOrchid.setImageResource(orchid.imageUrl)
                tvOrchidName.text = orchid.name
                tvOrchidShortDesc.text = orchid.description
                    .take(100) + if (orchid.description.length > 100) "..." else ""

                root.setOnClickListener { onClick(orchid) }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrchidViewHolder {
        val binding = ItemOrchidBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return OrchidViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OrchidViewHolder, position: Int) {
        holder.bind(orchids[position], onClick)
    }

    override fun getItemCount() = orchids.size
}