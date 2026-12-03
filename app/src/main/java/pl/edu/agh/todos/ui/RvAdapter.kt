package pl.edu.agh.todos.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import pl.edu.agh.todos.data.local.TodoEntity
import pl.edu.agh.todos.databinding.ListItemBinding

/**
 * Adapter RecyclerView oparty na RvAdapter z wykładowego Demo_2,
 * rozszerzony o ViewBinding i DiffUtil (ListAdapter) do płynnych aktualizacji z Rooma.
 */
class RvAdapter : ListAdapter<TodoEntity, RvAdapter.ViewHolder>(TodoDiffCallback) {

    inner class ViewHolder(
        private val binding: ListItemBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: TodoEntity) {
            binding.tvListItemTitle.text = item.title
            binding.cbListItemIsChecked.isChecked = item.completed
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ListItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    private object TodoDiffCallback : DiffUtil.ItemCallback<TodoEntity>() {
        override fun areItemsTheSame(oldItem: TodoEntity, newItem: TodoEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: TodoEntity, newItem: TodoEntity): Boolean {
            return oldItem == newItem
        }
    }
}
