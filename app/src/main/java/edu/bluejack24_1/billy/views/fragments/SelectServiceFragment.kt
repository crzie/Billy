package edu.bluejack24_1.billy.views.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import edu.bluejack24_1.billy.R
import edu.bluejack24_1.billy.databinding.FragmentEditProfileBinding
import edu.bluejack24_1.billy.databinding.FragmentSelectServiceBinding
import edu.bluejack24_1.billy.models.DefaultSubscription
import edu.bluejack24_1.billy.models.User
import edu.bluejack24_1.billy.utils.Helper
import edu.bluejack24_1.billy.viewmodels.AppViewModel
import edu.bluejack24_1.billy.viewmodels.SubscriptionViewModel
import edu.bluejack24_1.billy.views.adapters.DefaultSubscriptionAdapter
import edu.bluejack24_1.billy.views.adapters.UserAdapter

class SelectServiceFragment : Fragment() {
    private lateinit var binding: FragmentSelectServiceBinding
    private val subscriptionViewModel: SubscriptionViewModel by viewModels()
    private val appViewModel: AppViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentSelectServiceBinding.inflate(inflater, container, false)
        val addSubscriptionFragment = AddSubscriptionFragment()

        val subs = arrayListOf<DefaultSubscription>()
        val adapter = DefaultSubscriptionAdapter(subs) { sub ->
            val bundle = Bundle().apply {
                putParcelable("subscription", sub)
            }

            addSubscriptionFragment.arguments = bundle
            appViewModel.replaceFragment(requireActivity(), addSubscriptionFragment)
        }

        binding.rvSubscription.adapter = adapter
        binding.rvSubscription.layoutManager = LinearLayoutManager(context)//tempat dimana
        binding.rvSubscription.setHasFixedSize(true)

        binding.addOwnBtn.setOnClickListener {
            appViewModel.replaceFragment(requireActivity(), addSubscriptionFragment)
        }

        binding.searchBar.setOnQueryTextListener(object: android.widget.SearchView.OnQueryTextListener{
            override fun onQueryTextSubmit(query: String?): Boolean {
                query?.let {
                    subscriptionViewModel.searchDebouncedDefaultSubscriptions(query)
                }
                return true
            }

            override fun onQueryTextChange(query: String?): Boolean {
                query?.let {
                    subscriptionViewModel.searchDebouncedDefaultSubscriptions(query)
                }
                return true
            }
        })

        subscriptionViewModel.fetchDefaultSubscriptions()

        subscriptionViewModel.filteredDefaultSubscriptions.observe(requireActivity()) { subsResponse ->
            if (subsResponse.message == null) {
                subsResponse.data?.let { subsList ->
                    subs.clear()
                    subs.addAll(subsList)
                    adapter.notifyDataSetChanged()
                }
            } else {
                Helper().showToast(requireActivity(), subsResponse.message!!)
            }
        }

        return binding.root
    }
}