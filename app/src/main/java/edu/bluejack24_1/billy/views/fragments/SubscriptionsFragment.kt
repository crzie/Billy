package edu.bluejack24_1.billy.views.fragments

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import edu.bluejack24_1.billy.R
import edu.bluejack24_1.billy.databinding.FragmentFriendsBinding
import edu.bluejack24_1.billy.databinding.FragmentSubscriptionsBinding
import edu.bluejack24_1.billy.models.UserSubscriptionData
import edu.bluejack24_1.billy.utils.Helper
import edu.bluejack24_1.billy.viewmodels.AppViewModel
import edu.bluejack24_1.billy.viewmodels.FriendsViewModel
import edu.bluejack24_1.billy.viewmodels.SubscriptionViewModel
import edu.bluejack24_1.billy.views.adapters.SubscriptionAdapter
import java.text.DecimalFormat

class SubscriptionsFragment : Fragment() {

    private lateinit var binding: FragmentSubscriptionsBinding
    private val subscriptionViewModel: SubscriptionViewModel by activityViewModels()
    private val appViewModel: AppViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentSubscriptionsBinding.inflate(inflater,container,false)
        val subscriptionDetailFragment  = SubscriptionDetailFragment()

        val subscriptions = arrayListOf<UserSubscriptionData>()
        val subscriptionAdapter = SubscriptionAdapter(subscriptions, subscriptionViewModel,requireContext()){ sub->
            val bundle = Bundle().apply {
                putParcelable("subscription", sub)
            }

            subscriptionDetailFragment.arguments = bundle
            appViewModel.replaceFragment(requireActivity(),subscriptionDetailFragment)
        }



        binding.rvSubscription.adapter = subscriptionAdapter
        binding.rvSubscription.layoutManager = LinearLayoutManager(context)
        binding.rvSubscription.setHasFixedSize(true)

        subscriptionViewModel.subscriptions.observe(viewLifecycleOwner){res->
            res?.data?.let { subsList->
                subscriptions.clear()
                subscriptions.addAll(subsList)
                subscriptionAdapter.notifyDataSetChanged()

                val totalMonthlyExpense = subscriptionViewModel.calculateTotalExpense(subsList, "Monthly")
                binding.expenseText.text = "Rp ${Helper().formatDecimal(totalMonthlyExpense)}"
            }
        }

        return binding.root
    }

}