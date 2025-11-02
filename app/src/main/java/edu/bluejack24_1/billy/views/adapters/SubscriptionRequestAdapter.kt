package edu.bluejack24_1.billy.views.adapters

import edu.bluejack24_1.billy.databinding.CardSubscriptionRequestBinding
import edu.bluejack24_1.billy.models.UserSubscriptionRequest

import android.content.DialogInterface.OnClickListener
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.ValueEventListener
import edu.bluejack24_1.billy.databinding.CardFriendRequestBinding
import edu.bluejack24_1.billy.models.UserWithKey
import edu.bluejack24_1.billy.viewmodels.FriendsViewModel

class SubscriptionRequestAdapter(
    private val requestList: List<UserSubscriptionRequest>,
) :
    RecyclerView.Adapter<SubscriptionRequestAdapter.SubscriptionRequestViewHolder>() {
    private lateinit var binding: CardSubscriptionRequestBinding
    private var onAcceptReqClickListener: ((UserSubscriptionRequest) -> Unit)? = null
    private var onRejectReqClickListener: ((UserSubscriptionRequest) -> Unit)? = null

    class SubscriptionRequestViewHolder(private val binding: CardSubscriptionRequestBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(
            request: UserSubscriptionRequest,
            acceptClickListener: ((UserSubscriptionRequest) -> Unit)?,
            rejectClickListener: ((UserSubscriptionRequest) -> Unit)?
        ) {
            binding.subscriptionRequest = request
            binding.acceptBtn.setOnClickListener {
                acceptClickListener?.invoke(request)
            }
            binding.rejectBtn.setOnClickListener {
                rejectClickListener?.invoke(request)
            }
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SubscriptionRequestAdapter.SubscriptionRequestViewHolder {
        binding =
            CardSubscriptionRequestBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SubscriptionRequestViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: SubscriptionRequestAdapter.SubscriptionRequestViewHolder,
        position: Int
    ) {
        val request = requestList[position]
        holder.bind(request, onAcceptReqClickListener, onRejectReqClickListener)
    }

    fun setOnAccReqClickListener(listener: (UserSubscriptionRequest)->Unit){
        onAcceptReqClickListener = listener
    }
    fun setOnRejectReqClickListener(listener: (UserSubscriptionRequest)->Unit){
        onRejectReqClickListener = listener
    }

    override fun getItemCount(): Int {
        return requestList.size
    }

}