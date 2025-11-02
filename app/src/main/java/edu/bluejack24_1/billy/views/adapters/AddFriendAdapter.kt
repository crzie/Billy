package edu.bluejack24_1.billy.views.adapters

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import edu.bluejack24_1.billy.databinding.CardAddFriendBinding
import edu.bluejack24_1.billy.models.UserWithKey

class AddFriendAdapter(private val userList:List<UserWithKey>): RecyclerView.Adapter<AddFriendAdapter.AddUserViewHolder>(){
    private lateinit var binding: CardAddFriendBinding
    private var onAddFriendClickListener: ((UserWithKey) -> Unit)? = null
    class AddUserViewHolder(private val binding: CardAddFriendBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(userWithKey: UserWithKey, addFriendClickListener: ((UserWithKey) -> Unit)?) {
            binding.user = userWithKey.user
//            binding.addFriendBtn.setOnClickListener {
//                Log.d("Add friend button clicked", "button clicked for user with key: ${userWithKey.status}")
//                addFriendClickListener?.invoke(userWithKey)
//            }
            when (userWithKey.status) {
                "accepted" -> {
                    binding.addFriendBtn.text = "Added"
                    binding.addFriendBtn.isEnabled = false
                }
                "requested" -> {
                    binding.addFriendBtn.text = "Requested"
                    binding.addFriendBtn.isEnabled = false
                }
                else -> {
                    binding.addFriendBtn.text = "Add"
                    binding.addFriendBtn.isEnabled = true
                }
            }
            binding.addFriendBtn.setOnClickListener {
                Log.d("Add friend button clicked", "button clicked for user with key: ${userWithKey.key}")
                addFriendClickListener?.invoke(userWithKey)
                binding.addFriendBtn.text = "Requested"
                binding.addFriendBtn.isEnabled = false
            }
        }
    }

    fun setOnAddFriendClickListener(listener: (UserWithKey) -> Unit) {
        onAddFriendClickListener = listener
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AddUserViewHolder {
        binding = CardAddFriendBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AddUserViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return userList.size
    }

    override fun onBindViewHolder(holder: AddUserViewHolder, position: Int) {
        val userWithKey = userList[position]
        holder.bind(userWithKey, onAddFriendClickListener)
    }

}