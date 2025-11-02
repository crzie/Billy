package edu.bluejack24_1.billy.views.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import edu.bluejack24_1.billy.databinding.CardUserBinding
import edu.bluejack24_1.billy.models.DefaultSubscription
import edu.bluejack24_1.billy.models.UserWithKey

class AddFriendToSubscriptionAdapter(
    private val userList: List<UserWithKey>,
    private val onItemClick: (UserWithKey) -> Unit
) : RecyclerView.Adapter<AddFriendToSubscriptionAdapter.AddFriendToSubscriptionViewHolder>() {

    private lateinit var binding: CardUserBinding

    //fungsinya menggenggam data kita, lalu meneruskan ke view
    inner class AddFriendToSubscriptionViewHolder(private val binding: CardUserBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(user: UserWithKey) {
            binding.user = user.user
            binding.userCard.setOnClickListener {
                onItemClick(user)
            }
        }
    }


    //ketika view holder pertama dibuat
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): AddFriendToSubscriptionViewHolder {
        binding = CardUserBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AddFriendToSubscriptionViewHolder(binding)
    }

    //ksih tau brp jumlah data yg ada di list kita.
    override fun getItemCount(): Int {
        return userList.size
    }

    override fun onBindViewHolder(holder: AddFriendToSubscriptionViewHolder, position: Int) {
        val users = userList[position]
        holder.bind(users)
    }

}