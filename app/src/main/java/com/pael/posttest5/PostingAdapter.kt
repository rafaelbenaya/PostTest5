package com.pael.posttest5

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
// R diimpor dari package root
// Posting diimpor dari package root (tidak perlu import karena package sama)

class PostingAdapter(
    private val onUbah: (Posting) -> Unit,
    private val onHapus: (Posting) -> Unit
) : RecyclerView.Adapter<PostingAdapter.PostingViewHolder>() {

    private var daftarPosting = emptyList<Posting>()

    fun submitList(posting: List<Posting>) {
        this.daftarPosting = posting
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_posting, parent, false) // Menggunakan layout item_posting
        return PostingViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostingViewHolder, position: Int) {
        holder.bind(daftarPosting[position])
    }

    override fun getItemCount() = daftarPosting.size

    inner class PostingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        // --- BAGIAN YANG DIPERBAIKI ADA DI SINI ---
        // ID disamakan dengan yang ada di item_posting.xml
        private val txtUsername: TextView = itemView.findViewById(R.id.tv_username)
        private val imgPostContent: ImageView = itemView.findViewById(R.id.iv_post_image)
        private val txtCaption: TextView = itemView.findViewById(R.id.tv_caption)
        private val btnMenuOptions: ImageView = itemView.findViewById(R.id.iv_menu)
        // ------------------------------------------

        fun bind(posting: Posting) {
            with(posting) {
                txtUsername.text = username
                txtCaption.text = caption

                Glide.with(itemView.context)
                    .load(Uri.parse(imageUri))
                    .into(imgPostContent)
            }

            btnMenuOptions.setOnClickListener {
                tampilkanPopupMenu(it, posting)
            }
        }

        private fun tampilkanPopupMenu(view: View, posting: Posting) {
            val popup = PopupMenu(view.context, view)
            popup.inflate(R.menu.post_menu) // Asumsi R.menu.post_menu ada
            popup.setOnMenuItemClickListener {
                when (it.itemId) {
                    R.id.menu_edit -> { // Asumsi ID menu
                        onUbah(posting)
                        true
                    }
                    R.id.menu_hapus -> { // Asumsi ID menu
                        onHapus(posting)
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }
    }
}