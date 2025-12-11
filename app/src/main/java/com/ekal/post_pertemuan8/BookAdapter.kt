package com.ekal.post_pertemuan8

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.widget.CompoundButtonCompat
import androidx.recyclerview.widget.RecyclerView
import com.ekal.post_pertemuan8.databinding.ItemBookBinding

class BookAdapter(
    private val books: MutableList<Book>,
    private val onEditClick: (Book) -> Unit,
    private val onDeleteClick: (Book) -> Unit,
    private val onCheckboxClick: (Book, Boolean) -> Unit
) : RecyclerView.Adapter<BookAdapter.BookViewHolder>() {

    inner class BookViewHolder(private val binding: ItemBookBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(
            book: Book,
            onEditClick: (Book) -> Unit,
            onDeleteClick: (Book) -> Unit,
            onCheckboxClick: (Book, Boolean) -> Unit
        ) {
            binding.tvTitle.text = book.title
            binding.tvRelease.text = book.description
            binding.tvDeadline.text = book.releaseDate

            val states = arrayOf(
                intArrayOf(android.R.attr.state_checked),
                intArrayOf(-android.R.attr.state_checked)
            )
            val colors = intArrayOf(
                Color.parseColor("#5B4CCC"),
                Color.parseColor("#999999")
            )
            CompoundButtonCompat.setButtonTintList(
                binding.checkbox,
                ColorStateList(states, colors)
            )

            binding.checkbox.setOnCheckedChangeListener(null)
            binding.checkbox.isChecked = book.isCompleted
            applyStyle(book.isCompleted)

            binding.checkbox.setOnCheckedChangeListener { buttonView, isChecked ->
                if (buttonView.isPressed) {
                    book.isCompleted = isChecked
                    applyStyle(isChecked)
                    onCheckboxClick(book, isChecked)
                    sortBooks()
                }
            }

            binding.btnDelete.setOnClickListener { onDeleteClick(book) }
            binding.cardView.setOnClickListener { onEditClick(book) }
        }

        private fun applyStyle(isCompleted: Boolean) {
            if (isCompleted) {
                binding.cardView.setCardBackgroundColor(Color.parseColor("#F2F4F5"))
                binding.cardView.cardElevation = 0f

                binding.tvTitle.paintFlags = binding.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.tvTitle.setTextColor(Color.parseColor("#999999"))

                binding.tvRelease.paintFlags = binding.tvRelease.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.tvRelease.setTextColor(Color.parseColor("#999999"))

                binding.tvDeadline.setTextColor(Color.parseColor("#999999"))
            } else {
                binding.cardView.setCardBackgroundColor(Color.WHITE)
                binding.cardView.cardElevation = 4f

                binding.tvTitle.paintFlags = binding.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.tvTitle.setTextColor(Color.BLACK)

                binding.tvRelease.paintFlags = binding.tvRelease.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.tvRelease.setTextColor(Color.parseColor("#666666"))

                binding.tvDeadline.setTextColor(Color.parseColor("#5B4CCC"))
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val binding = ItemBookBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BookViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        holder.bind(books[position], onEditClick, onDeleteClick, onCheckboxClick)
    }

    override fun getItemCount() = books.size

    fun sortBooks() {
        books.sortWith(compareBy({ it.isCompleted }, { it.title }))
        notifyDataSetChanged()
    }
}
