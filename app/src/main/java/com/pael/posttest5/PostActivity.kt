package com.pael.posttest5

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import android.view.View // <-- TAMBAHKAN IMPORT INI

class PostActivity : AppCompatActivity() {

    private lateinit var ivPostImage: ImageView
    private lateinit var etCaption: EditText
    private lateinit var btnPost: Button
    private lateinit var btnPilihGambar: Button // <-- TAMBAHKAN INI

    private var selectedImageUri: Uri? = null
    private var currentPostId: Int? = null
    private var isEditMode = false

    private lateinit var postinganDao: PostinganDao
    private lateinit var appExecutor: AppExecutor

    // Launcher untuk memilih gambar
    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            selectedImageUri = result.data?.data
            ivPostImage.setImageURI(selectedImageUri)
            ivPostImage.visibility = View.VISIBLE // <-- TAMBAHKAN INI (Agar preview terlihat)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_post)

        val db = DatabasePostingan.getDatabase(this)
        postinganDao = db.postinganDao()
        appExecutor = AppExecutor()

        ivPostImage = findViewById(R.id.iv_image_preview)
        etCaption = findViewById(R.id.et_caption)
        btnPost = findViewById(R.id.btn_simpan)
        btnPilihGambar = findViewById(R.id.btn_pilih_gambar) // <-- TAMBAHKAN INI

        // HAPUS ATAU KOMENTARI BLOK INI:
        // ivPostImage.setOnClickListener {
        //     openImagePicker()
        // }

        // TAMBAHKAN BLOK INI:
        btnPilihGambar.setOnClickListener {
            openImagePicker()
        }

        btnPost.setOnClickListener {
            savePost()
        }

        // Cek apakah ini mode Edit
        if (intent.hasExtra(EXTRA_POST_ID)) {
            currentPostId = intent.getIntExtra(EXTRA_POST_ID, 0)
            isEditMode = true
            btnPost.text = "Update"
            loadPostData(currentPostId!!)
        }
    }

    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "image/*"
        }
        pickImageLauncher.launch(intent)
    }

    private fun loadPostData(postId: Int) {
        postinganDao.getPostinganById(postId).observe(this, Observer { posting ->
            posting?.let {
                etCaption.setText(it.caption)
                selectedImageUri = Uri.parse(it.imageUri)
                ivPostImage.setImageURI(selectedImageUri)
                ivPostImage.visibility = View.VISIBLE // <-- TAMBAHKAN INI (Agar preview terlihat saat edit)
            }
        })
    }

    private fun savePost() {
        // ... (Fungsi savePost Anda tidak perlu diubah)
        val caption = etCaption.text.toString()

        if (selectedImageUri == null) {
            Toast.makeText(this, "Pilih gambar terlebih dahulu", Toast.LENGTH_SHORT).show()
            return
        }

        if (caption.isBlank()) {
            Toast.makeText(this, "Caption tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return
        }

        // "username" di-hardcode di sini, bisa Anda ganti
        val username = "pael_user"

        val posting = Posting(
            id = if (isEditMode) currentPostId!! else 0,
            username = username,
            caption = caption,
            imageUri = selectedImageUri.toString()
        )

        appExecutor.diskIO.execute {
            if (isEditMode) {
                postinganDao.update(posting)
            } else {
                postinganDao.insert(posting)
            }
            runOnUiThread {
                Toast.makeText(this, "Postingan berhasil disimpan", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    companion object {
        const val EXTRA_POST_ID = "EXTRA_POST_ID"
    }
}