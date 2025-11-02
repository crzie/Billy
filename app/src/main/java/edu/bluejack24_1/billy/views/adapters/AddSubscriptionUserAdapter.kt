package edu.bluejack24_1.billy.views.adapters

import android.app.AlertDialog
import android.content.DialogInterface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.widget.PopupMenu
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import edu.bluejack24_1.billy.R
import edu.bluejack24_1.billy.databinding.CardUserAddSubscriptionBinding
import edu.bluejack24_1.billy.views.fragments.AddSubscriptionFragment

class AddSubscriptionUserAdapter(private val subscriptionUserList: ArrayList<AddSubscriptionFragment.SubscriptionUser>) :
    RecyclerView.Adapter<AddSubscriptionUserAdapter.AddSubscriptionUserViewHolder>() {

    private lateinit var binding: CardUserAddSubscriptionBinding

    //fungsinya menggenggam data kita, lalu meneruskan ke view
    inner class AddSubscriptionUserViewHolder(private val binding: CardUserAddSubscriptionBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(subscriptionUser: AddSubscriptionFragment.SubscriptionUser) {
            binding.subscriptionUser = subscriptionUser
            binding.popupMenuButton.setOnClickListener {
                val popupMenu = PopupMenu(binding.root.context, binding.popupMenuButton)
                popupMenu.inflate(R.menu.menu_subscription_user)

                if (subscriptionUser.isOwner) {
                    popupMenu.menu.findItem(R.id.menu_make_owner).isVisible = false
                }
                if (subscriptionUser.user.key == subscriptionUserList[0].user.key) {
                    popupMenu.menu.findItem(R.id.menu_remove).isVisible = false
                }

                popupMenu.setOnMenuItemClickListener { menuItem ->
                    when (menuItem.itemId) {
                        R.id.menu_make_owner -> {
                            makeOwner(subscriptionUser); true
                        }

                        R.id.menu_set_price -> {
                            setPrice(subscriptionUser); true
                        }

                        R.id.menu_remove -> {
                            removeUser(subscriptionUser); true
                        }

                        else -> false
                    }
                }

                popupMenu.show()
            }
            binding.ownerText.visibility = when (subscriptionUser.isOwner) {
                true -> View.VISIBLE
                false -> View.GONE
            }
        }
    }

    //ketika view holder pertama dibuat
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): AddSubscriptionUserViewHolder {
        binding = CardUserAddSubscriptionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AddSubscriptionUserViewHolder(binding)
    }

    //ksih tau brp jumlah data yg ada di list kita.
    override fun getItemCount(): Int {
        return subscriptionUserList.size
    }

    override fun onBindViewHolder(holder: AddSubscriptionUserViewHolder, position: Int) {
        val users = subscriptionUserList[position]
        holder.bind(users)
    }

    private fun makeOwner(chosenUser: AddSubscriptionFragment.SubscriptionUser) {
        for (subscriptionUser in subscriptionUserList) {
            subscriptionUser.isOwner = chosenUser == subscriptionUser
        }
        this.notifyDataSetChanged()
    }

    private fun setPrice(chosenUser: AddSubscriptionFragment.SubscriptionUser) {
        val dialogView =
            LayoutInflater.from(binding.root.context).inflate(R.layout.dialog_set_price, null)
        val titleText = dialogView.findViewById<TextView>(R.id.title)
        val priceInput = dialogView.findViewById<EditText>(R.id.price_input)

        titleText.text = "Enter Price for ${chosenUser.user.user?.username}"
        priceInput.setText(chosenUser.paymentAmount.toString())

        val dialogBuilder = AlertDialog.Builder(binding.root.context)
        dialogBuilder.setView(dialogView)
        dialogBuilder.setPositiveButton("OK") { dialog, _ ->
            chosenUser.paymentAmount = priceInput.text.toString().toDoubleOrNull() ?: 0.0
            this.notifyDataSetChanged()
            dialog.dismiss()
        }
        dialogBuilder.setNegativeButton("Cancel") { dialog, _ ->
            dialog.dismiss()
        }

        val dialog = dialogBuilder.create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setTextColor(ContextCompat.getColor(binding.root.context, R.color.primary))
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                .setTextColor(ContextCompat.getColor(binding.root.context, R.color.primary))
        }
        dialog.show()
    }

    private fun removeUser(chosenUser: AddSubscriptionFragment.SubscriptionUser) {
        subscriptionUserList.remove(chosenUser)
        if (chosenUser.isOwner) {
            subscriptionUserList[0].isOwner = true
        }
        this.notifyDataSetChanged()
    }
}