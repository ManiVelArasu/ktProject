package com.example.ktproject.Adapter

import LocationModel
import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.ktproject.R

class LocationAdapter(
    private var list: List<LocationModel>,
    private val click: (LocationModel) -> Unit
) : RecyclerView.Adapter<LocationAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.txtTitle)
        val lat: TextView = view.findViewById(R.id.txtLat)
        val lng: TextView = view.findViewById(R.id.txtLng)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_location, parent, false)
        return VH(view)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: VH, position: Int) {

        val item = list[position]

        holder.title.text = "Location ${position + 1}"
        holder.lat.text = "Lat : ${item.lat}"
        holder.lng.text = "Lng : ${item.lng}"

        holder.itemView.setOnClickListener {
            click(item)
        }
    }

    override fun getItemCount() = list.size

    @SuppressLint("NotifyDataSetChanged")
    fun updateList(newList: List<LocationModel>) {
        list = newList
        notifyDataSetChanged()
    }
}


