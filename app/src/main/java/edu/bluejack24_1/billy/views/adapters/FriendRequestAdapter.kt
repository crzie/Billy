package edu.bluejack24_1.billy.views.adapters

import android.content.DialogInterface.OnClickListener
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.ValueEventListener
import edu.bluejack24_1.billy.databinding.CardFriendRequestBinding
import edu.bluejack24_1.billy.models.UserWithKey
import edu.bluejack24_1.billy.viewmodels.FriendsViewModel

class FriendRequestAdapter(
    private val userList: List<UserWithKey>,
) :
    RecyclerView.Adapter<FriendRequestAdapter.FriendRequestViewHolder>() {
    private lateinit var binding: CardFriendRequestBinding
    private var onAcceptReqClickListener: ((UserWithKey) -> Unit)? = null
    private var onRejectReqClickListener: ((UserWithKey) -> Unit)? = null

    class FriendRequestViewHolder(private val binding: CardFriendRequestBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(
            userWithKey: UserWithKey,
            acceptClickListener: ((UserWithKey) -> Unit)?,
            rejectClickListener: ((UserWithKey) -> Unit)?
        ) {
            binding.user = userWithKey.user
            binding.acceptBtn.setOnClickListener {
                acceptClickListener?.invoke(userWithKey)
            }
            binding.rejectBtn.setOnClickListener {
                rejectClickListener?.invoke(userWithKey)
            }
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): FriendRequestAdapter.FriendRequestViewHolder {
        binding =
            CardFriendRequestBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FriendRequestViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: FriendRequestAdapter.FriendRequestViewHolder,
        position: Int
    ) {
        val userWithKey = userList[position]
        holder.bind(userWithKey, onAcceptReqClickListener, onRejectReqClickListener)
    }

    fun setOnAccReqClickListener(listener: (UserWithKey)->Unit){
        onAcceptReqClickListener = listener
    }
    fun setOnRejectReqClickListener(listener: (UserWithKey)->Unit){
        onRejectReqClickListener = listener
    }

    override fun getItemCount(): Int {
        return userList.size
    }

}