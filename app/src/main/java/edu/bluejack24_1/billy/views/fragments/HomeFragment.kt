package edu.bluejack24_1.billy.views.fragments

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.transition.Visibility
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import edu.bluejack24_1.billy.R
import edu.bluejack24_1.billy.databinding.FragmentHomeBinding
import edu.bluejack24_1.billy.models.TopSpendingSubscriptionDisplay
import edu.bluejack24_1.billy.models.UserSubscriptionData
import edu.bluejack24_1.billy.models.UserSubscriptionRequest
import edu.bluejack24_1.billy.utils.Helper
import edu.bluejack24_1.billy.viewmodels.AppViewModel
import edu.bluejack24_1.billy.viewmodels.AuthViewModel
import edu.bluejack24_1.billy.viewmodels.SubscriptionViewModel
import edu.bluejack24_1.billy.views.activities.LoginActivity
import edu.bluejack24_1.billy.views.adapters.SubscriptionRequestAdapter
import edu.bluejack24_1.billy.views.adapters.TopSpendingAdapter
import java.util.Locale

class HomeFragment : Fragment() {
    private val subscriptions: ArrayList<UserSubscriptionData> = ArrayList()
    private val subscriptionRequests: ArrayList<UserSubscriptionRequest> = ArrayList()
    private val topSpendingDisplays: ArrayList<TopSpendingSubscriptionDisplay> = ArrayList()
    private val toggleSelections by lazy {
        arrayListOf(
            getString(R.string.daily),
            getString(R.string.weekly),
            getString(R.string.monthly),
            getString(R.string.yearly)
        )
    }
    private var currentToggleIndex = 2;

    private lateinit var binding: FragmentHomeBinding
    private var isSpinnerInit = false
    private val subscriptionViewModel: SubscriptionViewModel by activityViewModels()
    private val authViewModel: AuthViewModel by activityViewModels()
    private val appViewModel: AppViewModel by activityViewModels()
    private lateinit var subscriptionRequestAdapter: SubscriptionRequestAdapter
    private lateinit var topSpendingAdapter: TopSpendingAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentHomeBinding.inflate(inflater, container, false)
        val subscriptionDetailFragment = SubscriptionDetailFragment()
        subscriptionRequestAdapter = SubscriptionRequestAdapter(subscriptionRequests)
        topSpendingAdapter = TopSpendingAdapter(topSpendingDisplays) { sub ->
            val bundle = Bundle().apply {
                putParcelable("subscription", sub)
            }

            subscriptionDetailFragment.arguments = bundle
            appViewModel.replaceFragment(requireActivity(), subscriptionDetailFragment)
        }

        authViewModel.authUser.observe(requireActivity()) { userResponse ->
            binding.usernameText.text = "Hello, ${userResponse.data?.username}!"
        }

        subscriptionViewModel.subscriptions.observe(viewLifecycleOwner) { subsResponse ->
            subsResponse.data?.let { subsList ->
                subscriptions.clear()
                subscriptions.addAll(subsList)

                refreshTotalExpense()
                refreshTopSpending()
                topSpendingAdapter.notifyDataSetChanged()
                binding.topSpendingContainer.visibility = if (topSpendingDisplays.isNotEmpty()) View.VISIBLE else View.GONE
            }
        }

        // toggle button
        binding.expenseToggleBtn.text = toggleSelections[currentToggleIndex]
        binding.expenseToggleBtn.setOnClickListener {
            currentToggleIndex = (currentToggleIndex + 1) % toggleSelections.size

            val selectedPeriod = toggleSelections[currentToggleIndex]

            binding.expenseToggleBtn.text = selectedPeriod
            refreshTotalExpense()
            refreshTopSpending()
            topSpendingAdapter.notifyDataSetChanged()
        }

        // recycler views (subscription request, top spending)
        binding.rvSubscriptionRequest.adapter = subscriptionRequestAdapter
        binding.rvSubscriptionRequest.layoutManager = LinearLayoutManager(context)
        binding.rvSubscriptionRequest.setHasFixedSize(true)

        binding.rvTopSpending.adapter = topSpendingAdapter
        binding.rvTopSpending.layoutManager = LinearLayoutManager(context)
        binding.rvTopSpending.setHasFixedSize(true)

        subscriptionViewModel.subscriptionRequests.observe(viewLifecycleOwner) { requestListResponse ->
            if (requestListResponse.message != null) {
                Helper().showToast(requireContext(), requestListResponse.message!!)
            }

            requestListResponse.data?.let { requestList ->
                subscriptionRequests.clear()
                subscriptionRequests.addAll(requestList)
                subscriptionRequestAdapter.notifyDataSetChanged()

                binding.subscriptionRequestsContainer.visibility =
                    if (subscriptionRequests.isNotEmpty()) View.VISIBLE else View.GONE
            }
        }

        subscriptionRequestAdapter.setOnAccReqClickListener { request ->
            subscriptionViewModel.acceptSubscriptionRequest(request)
        }

        subscriptionRequestAdapter.setOnRejectReqClickListener { request ->
            println("reject button clicked")
            subscriptionViewModel.rejectSubscriptionRequest(request)
        }

        subscriptionViewModel.subscriptionState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is SubscriptionViewModel.SubscriptionState.Error -> {
                    Helper().showToast(requireActivity(), state.error)
                    subscriptionViewModel.clearState()
                }

                is SubscriptionViewModel.SubscriptionState.Success -> {
                    Helper().showToast(requireActivity(), state.message)
                    subscriptionViewModel.clearState()
                }

                else -> {}
            }
        }

        return binding.root
    }

    private fun refreshTotalExpense() {
        val selectedPeriod = toggleSelections[currentToggleIndex]
        val total = subscriptionViewModel.calculateTotalExpense(subscriptions, selectedPeriod)

        binding.expenseTitlePeriodText.text = String.format(getString(R.string.your_periodic_expense), selectedPeriod)
        binding.expenseAmountText.text = "Rp ${Helper().formatDecimal(total)}"
    }

    private fun refreshTopSpending() {
        val selectedPeriod = toggleSelections[currentToggleIndex]

        val displays = subscriptions.sortedByDescending { sub ->
            subscriptionViewModel.convertToMonthly(
                sub.userSubscription?.paymentAmount ?: 0.0,
                sub.subscriptionData?.cycle ?: ""
            )
        }.take(3).map { userSubData ->
            val sub = userSubData.subscriptionData
            val paymentAmount = userSubData.userSubscription?.paymentAmount ?: 0.0
            val cycle = sub?.cycle ?: ""

            val priceInPeriod = when (selectedPeriod) {
                getString(R.string.daily) -> subscriptionViewModel.convertToDaily(paymentAmount, cycle)
                getString(R.string.weekly) -> subscriptionViewModel.convertToWeekly(paymentAmount, cycle)
                getString(R.string.monthly) -> subscriptionViewModel.convertToMonthly(paymentAmount, cycle)
                getString(R.string.yearly) -> subscriptionViewModel.convertToYearly(paymentAmount, cycle)
                else -> 0.0
            }
            val priceText = when (selectedPeriod) {
                "Daily" -> "Rp ${Helper().formatDecimal(priceInPeriod)}/d"
                "Weekly" -> "Rp ${Helper().formatDecimal(priceInPeriod)}/w"
                "Monthly" -> "Rp ${Helper().formatDecimal(priceInPeriod)}/mo"
                "Yearly" -> "Rp ${Helper().formatDecimal(priceInPeriod)}/yr"
                "Harian" -> "Rp ${Helper().formatDecimal(priceInPeriod)}/hr"
                "Mingguan" -> "Rp ${Helper().formatDecimal(priceInPeriod)}/mg"
                "Bulanan" -> "Rp ${Helper().formatDecimal(priceInPeriod)}/bl"
                "Tahunan" -> "Rp ${Helper().formatDecimal(priceInPeriod)}/th"
                else -> "?"
            }
            return@map TopSpendingSubscriptionDisplay(
                sub?.name ?: "",
                sub?.imageUrl,
                priceText,
                userSubData
            )
        }

        topSpendingDisplays.clear()
        topSpendingDisplays.addAll(displays)
    }

}