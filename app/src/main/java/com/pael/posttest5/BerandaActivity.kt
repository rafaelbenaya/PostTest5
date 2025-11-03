package com.pael.posttest5

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
// Semua kelas lokal (Adapter, Model, DAO) ada di package yang sama
// jadi tidak perlu import khusus.

class BerandaActivity : AppCompatActivity() {

    private lateinit var recyclerKisah: RecyclerView
    private lateinit var recyclerPosting: RecyclerView
    private lateinit var postingAdapter: PostingAdapter
    private lateinit var kisahAdapter: KisahAdapter
    private lateinit var tombolTambah: FloatingActionButton

    private lateinit var postinganDao: PostinganDao
    private lateinit var appExecutor: AppExecutor

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main) // Asumsi layout activity_main tetap

        inisialisasiDatabaseDanExecutor()
        inisialisasiViews()
        setupAdapterKisah()
        setupAdapterPosting()
        observeDataPosting()
        setupTombolAksi()
    }

    private fun inisialisasiDatabaseDanExecutor() {
        // Asumsi DatabasePostingan dan AppExecutor ada di package ini
        val db = DatabasePostingan.getDatabase(this)
        postinganDao = db.postinganDao()
        appExecutor = AppExecutor()
    }

    private fun inisialisasiViews() {
        recyclerKisah = findViewById(R.id.rv_stories)
        recyclerPosting = findViewById(R.id.rv_postingan)
        tombolTambah = findViewById(R.id.fab_add)
    }

    private fun setupAdapterKisah() {
        recyclerKisah.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        kisahAdapter = KisahAdapter(getDaftarKisahDummy())
        recyclerKisah.adapter = kisahAdapter
    }

    private fun setupAdapterPosting() {
        postingAdapter = PostingAdapter(
            onUbah = { posting ->
                // Asumsi PostActivity ada di package ini
                val intent = Intent(this, PostActivity::class.java)
                intent.putExtra(PostActivity.EXTRA_POST_ID, posting.id)
                startActivity(intent)
            },
            onHapus = { posting ->
                hapusPosting(posting)
            }
        )

        recyclerPosting.adapter = postingAdapter
        recyclerPosting.layoutManager = LinearLayoutManager(this)
        recyclerPosting.isNestedScrollingEnabled = false
    }

    private fun observeDataPosting() {
        postinganDao.getAllPostingan().observe(this, Observer {
            it?.let { daftar ->
                postingAdapter.submitList(daftar)
            }
        })
    }

    private fun setupTombolAksi() {
        tombolTambah.setOnClickListener {
            val intent = Intent(this, PostActivity::class.java)
            startActivity(intent)
        }
    }

    private fun hapusPosting(posting: Posting) {
        appExecutor.diskIO.execute {
            postinganDao.delete(posting)
            runOnUiThread {
                Toast.makeText(this, "Posting berhasil dihapus", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun getDaftarKisahDummy(): List<Kisah> {
        return listOf(
            Kisah("Anda", R.mipmap.ic_launcher_round),
            Kisah("Pael1", R.mipmap.ic_launcher_round),
            Kisah("Pael2", R.mipmap.ic_launcher_round),
            Kisah("Pael3", R.mipmap.ic_launcher_round),
            Kisah("Pael4", R.mipmap.ic_launcher_round),
            Kisah("Pael5", R.mipmap.ic_launcher_round)
        )
    }
}