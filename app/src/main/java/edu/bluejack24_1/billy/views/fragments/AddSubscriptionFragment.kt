package edu.bluejack24_1.billy.views.fragments

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.Firebase
import com.google.firebase.storage.storage
import edu.bluejack24_1.billy.R
import edu.bluejack24_1.billy.databinding.DialogAddFriendToSubscriptionBinding
import edu.bluejack24_1.billy.databinding.FragmentAddSubscriptionBinding
import edu.bluejack24_1.billy.models.DefaultSubscription
import edu.bluejack24_1.billy.models.UserWithKey
import edu.bluejack24_1.billy.utils.Helper
import edu.bluejack24_1.billy.viewmodels.AppViewModel
import edu.bluejack24_1.billy.viewmodels.AuthViewModel
import edu.bluejack24_1.billy.viewmodels.FriendsViewModel
import edu.bluejack24_1.billy.viewmodels.SubscriptionViewModel
import edu.bluejack24_1.billy.views.adapters.AddFriendToSubscriptionAdapter
import edu.bluejack24_1.billy.views.adapters.AddSubscriptionUserAdapter
import edu.bluejack24_1.billy.views.adapters.UserAdapter
import java.util.Calendar


class AddSubscriptionFragment : Fragment() {
    private var userList: ArrayList<SubscriptionUser> = ArrayList()
    private var uploadedImage: Uri? = null
    private var defaultImage: ByteArray? = null;
    private var defaultSubs: DefaultSubscription? = null
    private var friendList: ArrayList<UserWithKey> = ArrayList()

    private lateinit var binding: FragmentAddSubscriptionBinding
    private lateinit var resultLauncher: ActivityResultLauncher<Intent>
    private val appViewModel: AppViewModel by activityViewModels()
    private val authViewModel: AuthViewModel by activityViewModels()
    private val subscriptionViewModel: SubscriptionViewModel by activityViewModels()
    private val friendViewModel: FriendsViewModel by activityViewModels()
//    private val cycles = arrayOf(
//        "Yearly",
//        "Monthly",
//        "Weekly",
//        "Daily"
//    )
    private val userAdapter = AddSubscriptionUserAdapter(userList)
    private val oneMB: Long = 1024 * 1024

    data class SubscriptionUser(
        var user: UserWithKey,
        var paymentAmount: Double = 0.0,
        var isOwner: Boolean = false,
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentAddSubscriptionBinding.inflate(inflater, container, false)

        defaultSubs = arguments?.getParcelable("subscription", DefaultSubscription::class.java)

        initializeDropdown()
        initializeImagePicker()
        initializeDatePicker()
        initializeWithFriendSwitch()
        initializeFriendsRecyclerView()
        initializeAddFriendButton(inflater, container)
        initializeSaveButton()

        if (defaultSubs != null) {
            // if subscription is default
            binding.nameInput.setText(defaultSubs!!.name)
            binding.amountInput.setText(defaultSubs!!.amount.toString())
//            binding.autoCompleteText.setText(defaultSubs!!.cycle, false)
            binding.withFriendSwitch.isChecked = defaultSubs!!.withFriend ?: false
            binding.descriptionInput.setText(defaultSubs!!.description)

            binding.subscriptionImagePlaceholder.visibility = View.GONE
            binding.subscriptionImageContainer.visibility = View.VISIBLE
            val storageReference =
                Firebase.storage.reference.child(defaultSubs!!.imageUrl!!)
            storageReference.getBytes(oneMB).addOnSuccessListener { byteArray ->
                defaultImage = byteArray
                val bitmap = BitmapFactory.decodeByteArray(byteArray, 0, byteArray.size)
                binding.subscriptionImage.setImageBitmap(bitmap)
            }

            if (defaultSubs!!.withFriend == true) {
                binding.addFriendBtn.visibility = View.VISIBLE
                binding.rvSubscriptionUser.visibility = View.VISIBLE
                binding.amountInput.visibility = View.GONE
                binding.amountText.visibility = View.GONE
            }
        }

        friendViewModel.fetchFriendList()

        authViewModel.authUserWithKey.observe(viewLifecycleOwner) { userWithKeyResponse ->
            if (userWithKeyResponse.message == null) {
                userList[0].user = userWithKeyResponse.data!!
                userList[0].isOwner = true
                userList[0].paymentAmount =
                    binding.amountInput.text.toString().toDoubleOrNull() ?: 0.0
            } else {
                Helper().showToast(requireActivity(), userWithKeyResponse.message!!)
            }
        }

        friendViewModel.friends.observe(viewLifecycleOwner) { friendResponse ->
            friendList = friendResponse.data ?: ArrayList()
        }

        subscriptionViewModel.subscriptionState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is SubscriptionViewModel.SubscriptionState.Error -> {
                    Helper().showToast(requireActivity(), state.error)
                    subscriptionViewModel.clearState()
                }

                is SubscriptionViewModel.SubscriptionState.Success -> {
                    appViewModel.clearBackstack(parentFragmentManager)
                    appViewModel.replaceFragment(requireActivity(), SubscriptionsFragment())
                    Helper().showToast(requireActivity(), state.message)
                    subscriptionViewModel.clearState()
                }

                else -> {}
            }
        }

        return binding.root
    }

    private fun initializeDropdown() {
        val cycles = arrayOf(
            getString(R.string.yearly),
            getString(R.string.monthly),
            getString(R.string.weekly),
            getString(R.string.daily)
        )
        val adapter = ArrayAdapter(requireContext(), R.layout.list_item, cycles)
        binding.autoCompleteText.setAdapter(adapter)
        binding.autoCompleteContainer.hint = getString(R.string.cycle)
    }

    private fun initializeImagePicker() {
        resultLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            try {
                binding.subscriptionImagePlaceholder.visibility = View.GONE
                binding.subscriptionImageContainer.visibility = View.VISIBLE

                val imageUri = result.data?.data
                binding.subscriptionImage.setImageURI(imageUri)
                uploadedImage = imageUri
            } catch (e: Exception) {
                Helper().showToast(requireActivity(), "Error picking image: ${e.message}")
            }
        }

        binding.imageInput.setOnClickListener {
            resultLauncher.launch(Intent(MediaStore.ACTION_PICK_IMAGES))
        }
    }

    private fun initializeDatePicker() {
        binding.dateInput.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog = DatePickerDialog(
                requireActivity(),
                { _, inputYear, monthOfYear, dayOfMonth ->
                    val selectedDate =
                        "$inputYear-" + (monthOfYear + 1).toString()
                            .padStart(2, '0') + "-" + dayOfMonth.toString().padStart(2, '0')
                    binding.dateInput.setText(selectedDate)
                },
                year, month, day
            )

            datePickerDialog.show()
        }
    }

    private fun initializeWithFriendSwitch() {
        binding.withFriendSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.addFriendBtn.visibility = View.VISIBLE
                binding.rvSubscriptionUser.visibility = View.VISIBLE
                binding.amountInput.visibility = View.GONE
                binding.amountText.visibility = View.GONE
            } else {
                binding.addFriendBtn.visibility = View.GONE
                binding.rvSubscriptionUser.visibility = View.GONE
                binding.amountInput.visibility = View.VISIBLE
                binding.amountText.visibility = View.VISIBLE
            }
        }
    }

    private fun initializeFriendsRecyclerView() {
        userList.add(SubscriptionUser(UserWithKey()))

        binding.rvSubscriptionUser.adapter = userAdapter
        binding.rvSubscriptionUser.layoutManager = LinearLayoutManager(context)
        binding.rvSubscriptionUser.setHasFixedSize(true)
    }

    private fun initializeAddFriendButton(inflater: LayoutInflater, container: ViewGroup?) {
        binding.addFriendBtn.setOnClickListener {
            friendViewModel.fetchFriendList()
            val dialogAddFriendBinding =
                DialogAddFriendToSubscriptionBinding.inflate(inflater, container, false)

            val builder = AlertDialog.Builder(context).setView(dialogAddFriendBinding.root)
            val dialog = builder.create()

            val filteredFriends = friendList.filter { friend ->
                userList.none { user -> user.user.key == friend.key }
            }

            val adapter = AddFriendToSubscriptionAdapter(filteredFriends) { friend ->
                userList.add(SubscriptionUser(friend, 0.0, false))
                userAdapter.notifyDataSetChanged()

                dialog.dismiss()
            }
            dialogAddFriendBinding.backBtn.setOnClickListener {
                dialog.dismiss()
            }
            dialogAddFriendBinding.rvFriend.adapter = adapter
            dialogAddFriendBinding.rvFriend.layoutManager = LinearLayoutManager(context)

            dialog.show()
        }
    }

    private fun initializeSaveButton() {
        binding.saveBtn.setOnClickListener {
            val name = binding.nameInput.text.toString()
            val cycleLocalized = binding.autoCompleteText.text.toString()
            val description = binding.descriptionInput.text.toString()
            val date = binding.dateInput.text.toString()

            val cycle = when (cycleLocalized) {
                getString(R.string.yearly) -> "Yearly"
                getString(R.string.monthly) -> "Monthly"
                getString(R.string.weekly) -> "Weekly"
                getString(R.string.daily) -> "Daily"
                else -> cycleLocalized
            }

            if (binding.withFriendSwitch.isChecked) {
                // with friend
                if (defaultImage != null && uploadedImage == null) {
                    val extension = defaultSubs!!.imageUrl!!.split(".").last()
                    subscriptionViewModel.createSubscriptionRequest(
                        name,
                        cycle,
                        description,
                        date,
                        userList,
                        defaultImage!!,
                        extension
                    )
                } else {
                    subscriptionViewModel.createSubscriptionRequest(
                        name,
                        cycle,
                        description,
                        date,
                        userList,
                        uploadedImage,
                        requireContext().contentResolver
                    )
                }
            } else {
                val amount = binding.amountInput.text.toString().toDoubleOrNull() ?: -1.0

                if (defaultImage != null && uploadedImage == null) {
                    val extension = defaultSubs!!.imageUrl!!.split(".").last()
                    subscriptionViewModel.createSubscription(
                        name,
                        cycle,
                        description,
                        date,
                        amount,
                        defaultImage!!,
                        extension
                    )
                } else {
                    subscriptionViewModel.createSubscription(
                        name,
                        cycle,
                        description,
                        date,
                        amount,
                        uploadedImage,
                        requireContext().contentResolver
                    )
                }
            }
        }
    }
}