package edu.bluejack24_1.billy.views.fragments

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import edu.bluejack24_1.billy.databinding.CardAddFriendBinding
import edu.bluejack24_1.billy.databinding.FragmentAddFriendBinding
import edu.bluejack24_1.billy.models.UserWithKey
import edu.bluejack24_1.billy.viewmodels.AppViewModel
import edu.bluejack24_1.billy.viewmodels.FriendsViewModel
import edu.bluejack24_1.billy.views.adapters.AddFriendAdapter

class AddFriendFragment : Fragment() {

    private lateinit var binding: FragmentAddFriendBinding
    private lateinit var rvBinding : CardAddFriendBinding
    private val friendsViewModel: FriendsViewModel by activityViewModels()
    private val appViewModel: AppViewModel by activityViewModels()
    private var selectedUserKey: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentAddFriendBinding.inflate(inflater,container,false)


        val users = arrayListOf<UserWithKey>()
        val userAdapter = AddFriendAdapter(users)
        binding.rvFriend.adapter = userAdapter
        binding.rvFriend.layoutManager = LinearLayoutManager(context)//tempat dimana
        binding.rvFriend.setHasFixedSize(true)

        friendsViewModel.fetchUserList()

        friendsViewModel.filteredUsers.observe(viewLifecycleOwner) { friendsResponse ->
            friendsResponse.data?.let { friendList ->
                users.clear()
                users.addAll(friendList)
                userAdapter.notifyDataSetChanged()
            }
        }

        friendsViewModel.addFriendStatus.observe(viewLifecycleOwner) { isSuccessful ->
            if (isSuccessful) {
                friendsViewModel.fetchUserList()
            }
        }

        binding.searchBar.setOnQueryTextListener(object: android.widget.SearchView.OnQueryTextListener{
            override fun onQueryTextSubmit(query: String?): Boolean {
                query?.let {
                    friendsViewModel.searchDebouncedAddFriend(it)
                }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                newText?.let {
                    friendsViewModel.searchDebouncedAddFriend(newText ?: "")
                }
                return true
            }
        })

        binding.backBtn.setOnClickListener(){
            parentFragmentManager.popBackStack()
        }
        userAdapter.setOnAddFriendClickListener { user ->
            Log.d("click", "Add friend button clicked")
            selectedUserKey = user.key
            selectedUserKey?.let { userKey ->
                Log.d("key: ", userKey)
                friendsViewModel.createAddFriendRequest(userKey)
            } ?: run {
                Log.d("Add Friend null", "Selected user key is null")
            }
        }


        // Inflate the layout for this fragment
        return binding.root
    }


}