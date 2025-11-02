package edu.bluejack24_1.billy.views.fragments

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import edu.bluejack24_1.billy.databinding.FragmentFriendsBinding
import edu.bluejack24_1.billy.models.User
import edu.bluejack24_1.billy.models.UserWithKey
import edu.bluejack24_1.billy.viewmodels.AppViewModel
import edu.bluejack24_1.billy.viewmodels.FriendsViewModel
import edu.bluejack24_1.billy.views.adapters.FriendRequestAdapter
import edu.bluejack24_1.billy.views.adapters.UserAdapter

class FriendsFragment : Fragment() {

    private lateinit var binding: FragmentFriendsBinding
    private val friendsViewModel: FriendsViewModel by activityViewModels()
    private val appViewModel: AppViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentFriendsBinding.inflate(inflater, container, false)

        val users = arrayListOf<UserWithKey>()
        val userAdapter = UserAdapter(users)

        val requests = arrayListOf<UserWithKey>()
        val requestAdapter = FriendRequestAdapter(requests)

        binding.rvFriend.adapter = userAdapter
        binding.rvFriend.layoutManager = LinearLayoutManager(context)
        binding.rvFriend.setHasFixedSize(true)

        binding.rvRequest.adapter = requestAdapter
        binding.rvRequest.layoutManager = LinearLayoutManager(context)
        binding.rvRequest.setHasFixedSize(true)

        binding.addFriendBtn.setOnClickListener {
            appViewModel.replaceFragment(requireActivity(), AddFriendFragment())
        }

        binding.searchBar.setOnQueryTextListener(object :
            android.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                query?.let {
                    friendsViewModel.searchDebounced(it)
                }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                newText?.let {
                    friendsViewModel.searchDebounced(it)
                }
                return true
            }
        })

        friendsViewModel.fetchRequestedUsers()
        friendsViewModel.requestedUsers.observe(viewLifecycleOwner) { response ->
            response.data?.let { requestList ->
                requests.clear()
                requests.addAll(requestList)
                requestAdapter.notifyDataSetChanged()

                binding.addedTitle.visibility = if (requestList.isNotEmpty()) View.VISIBLE else View.GONE
            }
        }

        friendsViewModel.filteredFriends.observe(viewLifecycleOwner) { friendsResponse ->
            friendsResponse?.data?.let { friendList ->
                users.clear()
                users.addAll(friendList)
                userAdapter.notifyDataSetChanged()

                binding.noFriendTitle.visibility =
                    if (users.isEmpty()) View.VISIBLE else View.GONE
            } ?: run {
                binding.noFriendTitle.visibility = View.VISIBLE
            }
        }

        // Set requestAdapter click listeners
        requestAdapter.setOnAccReqClickListener { userWithKey ->
            friendsViewModel.acceptReq(userWithKey.key)
        }

        requestAdapter.setOnRejectReqClickListener { userWithKey ->
            friendsViewModel.rejectReq(userWithKey.key)
        }

        return binding.root
    }
}
