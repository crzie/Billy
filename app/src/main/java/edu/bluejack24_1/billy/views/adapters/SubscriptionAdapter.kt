package edu.bluejack24_1.billy.views.adapters

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import edu.bluejack24_1.billy.R
import edu.bluejack24_1.billy.databinding.CardSubscriptionsBinding
import edu.bluejack24_1.billy.models.DefaultSubscription
import edu.bluejack24_1.billy.models.UserSubscriptionData
import edu.bluejack24_1.billy.viewmodels.SubscriptionViewModel

class SubscriptionAdapter(
    private val subscriptionList: List<UserSubscriptionData>,
    private val subscriptionViewModel: SubscriptionViewModel,
    private val context: Context,
    private val onItemClick: (UserSubscriptionData) -> Unit,
) : RecyclerView.Adapter<SubscriptionAdapter.SubscriptionViewHolder>() {

    private lateinit var binding: CardSubscriptionsBinding

    inner class SubscriptionViewHolder(private val binding: CardSubscriptionsBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(subscription: UserSubscriptionData) {
            binding.subscription = subscription
            binding.executePendingBindings()
            binding.root.setOnClickListener {
                onItemClick(subscription)
            }
            val cycleText = when (subscription.subscriptionData?.cycle) {
                "Yearly" -> context.getString(R.string.yearly)
                "Monthly" -> context.getString(R.string.monthly)
                "Weekly" -> context.getString(R.string.weekly)
                "Daily" -> context.getString(R.string.daily)
                else -> subscription.subscriptionData?.cycle
            }
            binding.cycleText.text = cycleText
        }

        val dueTextView: TextView = binding.dueText
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SubscriptionViewHolder {
        binding =
            CardSubscriptionsBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SubscriptionViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return subscriptionList.size

    }

    override fun onBindViewHolder(holder: SubscriptionViewHolder, position: Int) {
        val subscriptions = subscriptionList[position]
        holder.bind(subscriptions)

        val nextDueDate = subscriptions.subscriptionData?.date
        val cycle = subscriptions.subscriptionData?.cycle

        subscriptionViewModel.setDueDate(holder.itemView.context,holder.dueTextView, nextDueDate, cycle)
    }
}