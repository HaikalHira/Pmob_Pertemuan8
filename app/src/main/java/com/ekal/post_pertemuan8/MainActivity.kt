package com.ekal.post_pertemuan8

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ekal.post_pertemuan8.databinding.ActivityMainBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity() {

    private lateinit var rvBooks: RecyclerView
    private lateinit var booksRef : DatabaseReference
    private lateinit var binding: ActivityMainBinding
    private lateinit var bookAdapter: BookAdapter
    private val booksList = mutableListOf<Book>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        rvBooks = binding.rvBooks
        rvBooks.layoutManager = LinearLayoutManager(this)

        booksRef = FirebaseDatabase.getInstance().getReference("books")

        setupAdapter()
        fetchData()
        setupAddButton()
    }

    private fun setupAdapter() {
        bookAdapter = BookAdapter(
            books = booksList,
            onEditClick = { book ->
                showEditDialog(book)
            },
            onDeleteClick = { book ->
                showDeleteConfirmation(book)
            },
            onCheckboxClick = { book, isChecked ->
                updateBookCompletion(book, isChecked)
            }
        )
        rvBooks.adapter = bookAdapter
    }

    private fun fetchData() {
        booksRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                booksList.clear()
                for (data in snapshot.children) {
                    val book = data.getValue(Book::class.java)
                    book?.let { booksList.add(it) }
                }

                booksList.sortWith(compareBy({ it.isCompleted }, { it.title }))

                bookAdapter.notifyDataSetChanged()

                if (booksList.isEmpty()) {
                    binding.emptyState.visibility = android.view.View.VISIBLE
                    binding.rvBooks.visibility = android.view.View.GONE
                } else {
                    binding.emptyState.visibility = android.view.View.GONE
                    binding.rvBooks.visibility = android.view.View.VISIBLE
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupAddButton() {
        binding.fabAddBooks.setOnClickListener {
            val dialog = AddBookDialog(this, booksRef)
            dialog.show()
        }
    }

    private fun showEditDialog(book: Book) {
        val dialog = AddBookDialog(this, booksRef, book)
        dialog.show()
    }

    private fun showDeleteConfirmation(book: Book) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus Tugas")
            .setMessage("Apakah Anda yakin ingin menghapus tugas \"${book.title}\"?")
            .setPositiveButton("Hapus") { dialog, _ ->
                deleteBook(book)
                dialog.dismiss()
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun deleteBook(book: Book) {
        book.id?.let { id ->
            booksRef.child(id).removeValue()
                .addOnSuccessListener {
                    Toast.makeText(this, "Tugas dihapus", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { error ->
                    Toast.makeText(this, error.message, Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun updateBookCompletion(book: Book, isCompleted: Boolean) {
        book.id?.let { id ->
            val updatedBook = book.copy(isCompleted = isCompleted)
            booksRef.child(id).setValue(updatedBook)
                .addOnSuccessListener {
                    val message = if (isCompleted) "✓ Tugas selesai" else "○ Tugas dibuka kembali"
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

                    bookAdapter.sortBooks()

                    val newPosition = booksList.indexOfFirst { it.id == book.id }
                    if (newPosition != -1) {
                        rvBooks.smoothScrollToPosition(newPosition)
                    }
                }
                .addOnFailureListener { error ->
                    Toast.makeText(this, error.message, Toast.LENGTH_SHORT).show()
                }
        }
    }
}