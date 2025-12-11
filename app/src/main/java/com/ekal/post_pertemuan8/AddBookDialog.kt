package com.ekal.post_pertemuan8

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.Toast
import com.ekal.post_pertemuan8.databinding.UploadDialogBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddBookDialog(
    private val context: Context,
    private val booksRef: DatabaseReference,
    private val book: Book? = null
) {

    fun show() {
        val dialogBinding = UploadDialogBinding.inflate(LayoutInflater.from(context))

        book?.let {
            dialogBinding.editTextTitleBook.setText(it.title)
            dialogBinding.editTextDescription.setText(it.description)
            dialogBinding.editTextRelease.setText(it.releaseDate)
        }

        dialogBinding.editTextRelease.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog = DatePickerDialog(
                context,
                { _, selectedYear, selectedMonth, selectedDay ->
                    val selectedCalendar = Calendar.getInstance()
                    selectedCalendar.set(selectedYear, selectedMonth, selectedDay)
                    val dateFormat = SimpleDateFormat("d/M/yyyy", Locale.getDefault())

                    dialogBinding.editTextRelease.setText(dateFormat.format(selectedCalendar.time))
                },
                year, month, day
            )

            datePickerDialog.datePicker.minDate = calendar.timeInMillis
            datePickerDialog.show()
        }

        val dialogTitle = if (book == null) "Tambah Tugas Baru" else "Edit Tugas"

        MaterialAlertDialogBuilder(context)
            .setTitle(dialogTitle)
            .setView(dialogBinding.root)
            .setPositiveButton("Simpan") { dialog, _ ->

                val title = dialogBinding.editTextTitleBook.text.toString().trim()
                val description = dialogBinding.editTextDescription.text.toString().trim()
                val release = dialogBinding.editTextRelease.text.toString().trim()

                when {
                    title.isEmpty() -> {
                        Toast.makeText(context, "Judul tugas tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                    }
                    release.isEmpty() -> {
                        Toast.makeText(context, "Deadline tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                    }
                    else -> {
                        if (book == null) {
                            saveDataToFirebase(title, description, release)
                        } else {
                            updateDataToFirebase(book.id!!, title, description, release, book.isCompleted)
                        }
                        dialog.dismiss()
                    }
                }
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun saveDataToFirebase(title: String, description: String, release: String) {
        val id = booksRef.push().key
        val newBook = Book(id, title, release, description, false)

        id?.let {
            booksRef.child(it).setValue(newBook)
                .addOnSuccessListener {
                    Toast.makeText(context, "Tugas berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { error ->
                    Toast.makeText(context, error.message, Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun updateDataToFirebase(id: String, title: String, description: String, release: String, isCompleted: Boolean) {
        val updatedBook = Book(id, title, release, description, isCompleted)

        booksRef.child(id).setValue(updatedBook)
            .addOnSuccessListener {
                Toast.makeText(context, "Tugas berhasil diperbarui!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { error ->
                Toast.makeText(context, error.message, Toast.LENGTH_SHORT).show()
            }
    }
}