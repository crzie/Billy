package edu.bluejack24_1.billy.views.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.Recycler
import com.bumptech.glide.Glide
import edu.bluejack24_1.billy.databinding.CardUserBinding
import edu.bluejack24_1.billy.models.User
import edu.bluejack24_1.billy.models.UserWithKey

class UserAdapter (private val userList: List<UserWithKey>): RecyclerView.Adapter<UserAdapter.UserViewHolder>(){

    private lateinit var binding: CardUserBinding

    //fungsinya menggenggam data kita, lalu meneruskan ke view
    class UserViewHolder(private val binding: CardUserBinding):RecyclerView.ViewHolder(binding.root){
        fun bind(user :UserWithKey){
            binding.user = user.user
        }
    }


    //ketika view holder pertama dibuat
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        binding = CardUserBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return UserViewHolder(binding)
    }

    //ksih tau brp jumlah data yg ada di list kita.
    override fun getItemCount(): Int {
        return userList.size
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val users = userList[position]
        holder.bind(users)
    }

}