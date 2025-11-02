package edu.bluejack24_1.billy.views.fragments

import android.annotation.SuppressLint
import android.app.Dialog
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.Firebase
import com.google.firebase.storage.storage
import edu.bluejack24_1.billy.R
import edu.bluejack24_1.billy.databinding.CardSubscriptionFriendBinding
import edu.bluejack24_1.billy.databinding.DialogBoxBinding
import edu.bluejack24_1.billy.databinding.DialogSuccessBinding
import edu.bluejack24_1.billy.databinding.FragmentEditProfileBinding
import edu.bluejack24_1.billy.databinding.FragmentSubscriptionDetailBinding
import edu.bluejack24_1.billy.models.DefaultSubscription
import edu.bluejack24_1.billy.models.UserSubscriptionData
import edu.bluejack24_1.billy.models.UserSubscriptionDataAndUserDetail
import edu.bluejack24_1.billy.viewmodels.AppViewModel
import edu.bluejack24_1.billy.viewmodels.SubscriptionViewModel
import edu.bluejack24_1.billy.views.adapters.SubscriptionFriendAdapter

class SubscriptionDetailFragment : Fragment() {
    private lateinit var binding: FragmentSubscriptionDetailBinding
    private lateinit var popUpBinding: DialogBoxBinding
    private lateinit var successPopUpBinding: DialogSuccessBinding

    private var defaultImage: ByteArray? = null;
    private var subs: UserSubscriptionData? = null
    private val oneMB: Long = 1024 * 1024
    private val appViewModel: AppViewModel by activityViewModels()
    private val subscriptionViewModel: SubscriptionViewModel by activityViewModels()
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding =  FragmentSubscriptionDetailBinding.inflate(inflater, container, false)

        val subscriptionFriend = arrayListOf<UserSubscriptionDataAndUserDetail>()
        val subscriptionFriendAdapter = SubscriptionFriendAdapter(subscriptionFriend)

        subs = arguments?.getParcelable("subscription", UserSubscriptionData::class.java)
        if(subs != null){
            subscriptionViewModel.fetchSubscriptionFriend(subs?.userSubscription?.subscriptionId.toString())

            binding.subsNameText.text = subs!!.subscriptionData?.name
            binding.subsPriceText.text = "Rp "+ String.format("%,.2f", subs?.userSubscription?.paymentAmount ?: 0.0)
            binding.subsDateText.text = subs!!.subscriptionData?.date
            binding.subsDescText.text = subs!!.subscriptionData?.description
            binding.subsCycleText.text = when (subs!!.subscriptionData?.cycle) {
                "Yearly" -> getString(R.string.yearly)
                "Monthly" -> getString(R.string.monthly)
                "Weekly" -> getString(R.string.weekly)
                "Daily" -> getString(R.string.daily)
                else -> subs!!.subscriptionData?.cycle
            }
            subscriptionViewModel.setDueDate(requireContext(),binding.dueText, subs!!.subscriptionData?.date, subs!!.subscriptionData?.cycle)

            if(subs!!.subscriptionData?.imageUrl!=null){
                binding.subscriptionImagePlaceholder.visibility = View.GONE
                binding.subscriptionImageContainer.visibility = View.VISIBLE
                val storageReference =
                    Firebase.storage.reference.child(subs!!.subscriptionData?.imageUrl!!)
                storageReference.getBytes(oneMB).addOnSuccessListener { byteArray ->
                    defaultImage = byteArray
                    val bitmap = BitmapFactory.decodeByteArray(byteArray, 0, byteArray.size)
                    binding.subscriptionImage.setImageBitmap(bitmap)
                }
                binding.rvSubscriptionFriend.adapter = subscriptionFriendAdapter
                binding.rvSubscriptionFriend.layoutManager = LinearLayoutManager(context)
                binding.rvSubscriptionFriend.setHasFixedSize(true)

                subscriptionViewModel.subscriptionFriends.observe(viewLifecycleOwner){res->res?.data?.let{ subFriendList->
                    subscriptionFriend.clear()
                    subscriptionFriend.addAll(subFriendList)
                    subscriptionFriendAdapter.notifyDataSetChanged()
                    if(subFriendList.isNotEmpty()){
                        binding.friendText.visibility = View.VISIBLE
                    }
                }}



            }else{
                binding.subscriptionImagePlaceholder.visibility = View.VISIBLE
                binding.subscriptionImageContainer.visibility = View.GONE
            }




        }

        binding.backBtn.setOnClickListener{
            parentFragmentManager.popBackStack()
        }
        binding.deleteBtn.setOnClickListener{
            showDialog()
        }

        return binding.root
    }

    private fun showSuccessPopUp(){
        val dialog = Dialog(requireActivity())
        successPopUpBinding = DialogSuccessBinding.inflate(layoutInflater)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(successPopUpBinding.root)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        successPopUpBinding.buttonClosePopUp.setOnClickListener{
            dialog.dismiss()
            appViewModel.replaceFragment(requireActivity(),SubscriptionsFragment())
        }
        dialog.show()
    }

    private fun showDialog() {
        val dialog = Dialog(requireActivity())
        popUpBinding = DialogBoxBinding.inflate(layoutInflater)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(popUpBinding.root)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        popUpBinding.dialogDeleteBtn.setOnClickListener() {
            subscriptionViewModel.removeSubscription(subs!!.userSubscription?.subscriptionId.toString())
            dialog.dismiss()
            showSuccessPopUp()
        }

        popUpBinding.dialogCancelBtn.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }
}