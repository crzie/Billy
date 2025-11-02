package edu.bluejack24_1.billy.views.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import edu.bluejack24_1.billy.databinding.CardSubscriptionFriendBinding
import edu.bluejack24_1.billy.databinding.CardSubscriptionsBinding
import edu.bluejack24_1.billy.models.UserSubscriptionDataAndUserDetail
import edu.bluejack24_1.billy.viewmodels.SubscriptionViewModel

class SubscriptionFriendAdapter(
    private val subsFriendList: List<UserSubscriptionDataAndUserDetail>,
) : RecyclerView.Adapter<SubscriptionFriendAdapter.SubscriptionFriendViewHolder>(){
    private lateinit var binding: CardSubscriptionFriendBinding

    inner class SubscriptionFriendViewHolder(private val binding: CardSubscriptionFriendBinding):RecyclerView.ViewHolder(binding.root){
        fun bind(subscriptionFriend: UserSubscriptionDataAndUserDetail)
        {
            binding.subscription = subscriptionFriend
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SubscriptionFriendViewHolder {
        binding = CardSubscriptionFriendBinding.inflate(LayoutInflater.from(parent.context),parent, false)
        return SubscriptionFriendViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return subsFriendList.size
    }

    override fun onBindViewHolder(holder: SubscriptionFriendViewHolder, position: Int) {
        val subsFriends = subsFriendList[position]
        holder.bind(subsFriends)
    }
}