package edu.bluejack24_1.billy.views.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import edu.bluejack24_1.billy.databinding.CardTopSpendingBinding
import edu.bluejack24_1.billy.databinding.CardUserBinding
import edu.bluejack24_1.billy.models.TopSpendingSubscriptionDisplay
import edu.bluejack24_1.billy.models.UserSubscriptionData
import edu.bluejack24_1.billy.models.UserWithKey

class TopSpendingAdapter(private val userList: List<TopSpendingSubscriptionDisplay>, private val onItemClick: (UserSubscriptionData) -> Unit) :
    RecyclerView.Adapter<TopSpendingAdapter.TopSpendingViewHolder>() {

    private lateinit var binding: CardTopSpendingBinding

    //fungsinya menggenggam data kita, lalu meneruskan ke view
    inner class TopSpendingViewHolder(private val binding: CardTopSpendingBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(display: TopSpendingSubscriptionDisplay) {
            binding.display = display
            binding.root.setOnClickListener {
                onItemClick(display.data)
            }
        }
    }

    //ketika view holder pertama dibuat
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TopSpendingViewHolder {
        binding = CardTopSpendingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TopSpendingViewHolder(binding)
    }

    //ksih tau brp jumlah data yg ada di list kita.
    override fun getItemCount(): Int {
        return userList.size
    }

    override fun onBindViewHolder(holder: TopSpendingViewHolder, position: Int) {
        val users = userList[position]
        holder.bind(users)
    }

}