package com.pael.posttest5

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
// R diimpor dari package root
// Kisah diimpor dari package root (tidak perlu import karena package sama)

class KisahAdapter(private val daftarKisah: List<Kisah>) :
    RecyclerView.Adapter<KisahAdapter.KisahViewHolder>() {

    inner class KisahViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // Asumsi ID dari item_story.xml
        val imgProfile: ImageView = itemView.findViewById(R.id.iv_profile_story)
        val tvUsername: TextView = itemView.findViewById(R.id.tv_username_story)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KisahViewHolder {
        // Asumsi nama layout item_story.xml
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_story, parent, false)
        return KisahViewHolder(view)
    }

    override fun getItemCount() = daftarKisah.size

    override fun onBindViewHolder(holder: KisahViewHolder, position: Int) {
        val kisah = daftarKisah[position]
        holder.tvUsername.text = kisah.username
        holder.imgProfile.setImageResource(kisah.profileImageResId)
    }
}