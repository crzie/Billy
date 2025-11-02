package edu.bluejack24_1.billy.views.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import edu.bluejack24_1.billy.databinding.CardDefaultSubscriptionBinding
import edu.bluejack24_1.billy.models.DefaultSubscription


class DefaultSubscriptionAdapter(
    private val defaultSubscriptionList: List<DefaultSubscription>,
    private val onItemClick: (DefaultSubscription) -> Unit
) :
    RecyclerView.Adapter<DefaultSubscriptionAdapter.DefaultSubscriptionViewHolder>() {

    private lateinit var binding: CardDefaultSubscriptionBinding

    //fungsinya menggenggam data kita, lalu meneruskan ke view
    inner class DefaultSubscriptionViewHolder(private val binding: CardDefaultSubscriptionBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(defaultSubscription: DefaultSubscription) {
            binding.defaultSubscription = defaultSubscription
            binding.root.setOnClickListener {
                onItemClick(defaultSubscription)
            }
        }
    }

    //ketika view holder pertama dibuat
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): DefaultSubscriptionViewHolder {
        binding = CardDefaultSubscriptionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return DefaultSubscriptionViewHolder(binding)
    }

    //ksih tau brp jumlah data yg ada di list kita.
    override fun getItemCount(): Int {
        return defaultSubscriptionList.size
    }

    override fun onBindViewHolder(holder: DefaultSubscriptionViewHolder, position: Int) {
        val subs = defaultSubscriptionList[position]
        holder.bind(subs)
    }

}