package edu.bluejack24_1.billy.viewmodels

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bumptech.glide.disklrucache.DiskLruCache.Value
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.getValue
import edu.bluejack24_1.billy.models.Friend
import edu.bluejack24_1.billy.models.Response
import edu.bluejack24_1.billy.models.User
import edu.bluejack24_1.billy.models.UserWithKey
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID

class FriendsViewModel : ViewModel() {

    private val _friendState = MutableLiveData<FriendState>()
    val friendState: LiveData<FriendState>
        get() = _friendState

    private val _friends = MutableLiveData<Response<ArrayList<UserWithKey>>>()
    val friends: LiveData<Response<ArrayList<UserWithKey>>>
        get() = _friends

    private val _filteredFriends = MutableLiveData<Response<ArrayList<UserWithKey>>>()
    val filteredFriends: LiveData<Response<ArrayList<UserWithKey>>> get() = _filteredFriends

    private val _users = MutableLiveData<Response<List<UserWithKey>>>()
    val users: LiveData<Response<List<UserWithKey>>> get() = _users

    private val _filteredUsers = MutableLiveData<Response<ArrayList<UserWithKey>>>()
    val filteredUsers: LiveData<Response<ArrayList<UserWithKey>>> get() = _filteredUsers

    private val _requestedUsers = MutableLiveData<Response<ArrayList<UserWithKey>>>()
    val requestedUsers: LiveData<Response<ArrayList<UserWithKey>>> get() = _requestedUsers

    private val _addFriendStatus = MutableLiveData<Boolean>(false)
    val addFriendStatus: LiveData<Boolean> get() = _addFriendStatus

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance()

    private lateinit var friendArrayList: ArrayList<UserWithKey>
    private lateinit var userArrayList: ArrayList<UserWithKey>

    private var searchJob: Job? = null

    init {
        fetchFriendList()
    }

    private fun debounceSearch(action: () -> Unit) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(500)
            action()
        }
    }

    fun searchDebounced(text: String) {
        debounceSearch {
            searchFriends(text)
        }
    }

    fun searchDebouncedAddFriend(text: String) {
        debounceSearch {
            searchAddFriends(text)
        }
    }

    fun createAddFriendRequest(requestedId: String) {
        val requesterId = auth.currentUser?.uid
        val friend = Friend(requestedId, requesterId, false)
        database.reference.child("friends").push().setValue(friend)
            .addOnCompleteListener { dbTask ->
                if (dbTask.isSuccessful) {
                    _friendState.value = FriendState.Success("Add Friend Request Successful")
                    _addFriendStatus.value = true
                } else {
                    _friendState.value = FriendState.Error("Add Friend Failed")
                }
            }
    }

    fun fetchFriendList() {
        val currentUid = auth.currentUser?.uid ?: return
        val dbRef = database.getReference("friends")
        friendArrayList = ArrayList<UserWithKey>()

        dbRef.addChildEventListener(object:ChildEventListener{
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                val friend = snapshot.getValue<Friend>()
                println("onChildAdded called: ${snapshot.key} -> $friend")
                if(friend != null) {
                    println("Friend data: ${friend.accepted}, ${friend.requesterId}, ${friend.requestedId}")
                }
                if (friend?.accepted == true) {
                    println("Friendship accepted")
                } else {
                    println("Friendship not accepted")
                }

                if (friend?.requesterId == currentUid || friend?.requestedId == currentUid) {
                    println("Current user is part of this friendship")
                } else {
                    println("Current user is NOT part of this friendship")
                }
                if(friend!=null && friend.accepted == true && (friend.requesterId==currentUid||friend.requestedId==currentUid)){
                    val friendId = if(friend.requesterId==currentUid) friend.requestedId else friend.requesterId
                    println("Friend ID: $friendId")
                    fetchUserInfo(friendId)
                }else{
                    println("gak masuk - Debug Info:")
                    println("friend: $friend")
                    println("friend.accepted: ${friend?.accepted}")
                    println("friend.requesterId: ${friend?.requesterId}")
                    println("friend.requestedId: ${friend?.requestedId}")
                    println("currentUid: $currentUid")
                }
            }

            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {
                val friend = snapshot.getValue<Friend>()
                Log.i("woi", "onChildChanged : ${snapshot.key}}")

                if(friend!=null && friend.accepted == true){
                    val friendId = if(friend.requesterId == currentUid) friend.requestedId else friend.requesterId
                    fetchUserInfo(friendId)
                }
            }

            override fun onChildRemoved(snapshot: DataSnapshot) {
                val friend = snapshot.getValue<Friend>()
            }

            override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {
                TODO("Not yet implemented")
            }

            override fun onCancelled(error: DatabaseError) {
                TODO("Not yet implemented")
            }

        })
    }
    private fun fetchUserInfo(uid: String?) {
        val dbRef = database.getReference("users").child(uid ?: return)

        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val friend = snapshot.getValue<User>()
                    if (friend != null) {
                        val idx = friendArrayList.indexOfFirst {
                                f -> f.key == snapshot.key
                        }
                        if (idx != -1) {
                            friendArrayList[idx] = UserWithKey(snapshot.key, friend, "accepted")
                        }
                        else {
                            friendArrayList.add(UserWithKey(snapshot.key, friend, "accepted"))
                        }
                        _friends.value = Response(null, friendArrayList)
                        _filteredFriends.value = Response(null, friendArrayList)
                        println("Friend added: $friend")
                    } else {
                        println("Friend data is null for UID: $uid")
                    }
                } else {
                    println("No data exists for UID: $uid")
                }
            }

            override fun onCancelled(error: DatabaseError) {
                _filteredFriends.value =
                    Response("failed to fetch data: ${error.message}", ArrayList())
            }
        })
    }

    fun fetchRequestedUsers() {
        val currentUid = auth.currentUser?.uid ?: return
        val friendRef = database.getReference("friends")
        val userRef = database.getReference("users")
        val userArrayList = ArrayList<UserWithKey>()

        friendRef.orderByChild("requestedId").equalTo(currentUid).addChildEventListener(object: ChildEventListener{
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                val friend = snapshot.getValue<Friend>()
                if(friend!=null && friend.accepted == false){
                    val userKey = friend.requesterId
                    userRef.child(userKey!!).get()
                        .addOnSuccessListener { userSnapshot ->
                            val user = userSnapshot.getValue(User::class.java)
                            if (user != null) {
                                userArrayList.add(
                                    UserWithKey(
                                        userKey,
                                        user,
                                        "requested"
                                    )
                                )
                            }
                            _requestedUsers.value = Response("Success", userArrayList)
                        }.addOnFailureListener { error ->
                            Log.e(
                                "fetchRequestedUsers",
                                "Failed to fetch user: ${error.message}"
                            )
                        }
                }

            }

            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {
                val friend = snapshot.getValue<Friend>()
                Log.d("Push","req changed")
                if (friend != null && friend.accepted == true) {
                    val userKey = friend.requesterId
                    val index = userArrayList.indexOfFirst { it.key == userKey }
                    if (index != -1) {
                        userArrayList.removeAt(index)
                        _requestedUsers.value = Response("Success", userArrayList)
                    }
                }
            }

            override fun onChildRemoved(snapshot: DataSnapshot) {
                val friend = snapshot.getValue<Friend>()
                Log.d("Push","req removed")
                if (friend != null) {
                    val userKey = friend.requesterId
                    val index = userArrayList.indexOfFirst { it.key == userKey }
                    if (index != -1) {
                        userArrayList.removeAt(index)
                        _requestedUsers.value = Response("Success", userArrayList)
                    }
                }
            }

            override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {
                TODO("Not yet implemented")
            }

            override fun onCancelled(error: DatabaseError) {
                TODO("Not yet implemented")
            }

        })

//        friendRef.orderByChild("requestedId").equalTo(currentUid).get()
//            .addOnCompleteListener { task ->
//                if (task.isSuccessful) {
//                    val userArrayList = ArrayList<UserWithKey>()
//                    val requestedSnapshot = task.result
//                    val userRef = database.getReference("users")
//
//                    if (requestedSnapshot != null && requestedSnapshot.exists()) {
//                        for (requestedChildSnapshot in requestedSnapshot.children) {
//                            val friend = requestedChildSnapshot.getValue(Friend::class.java)
//
//                            if (friend != null && friend.accepted == false) {
//                                val userKey = friend.requesterId
//                                userRef.child(userKey!!).get()
//                                    .addOnSuccessListener { userSnapshot ->
//                                        val user = userSnapshot.getValue(User::class.java)
//                                        if (user != null) {
//                                            userArrayList.add(
//                                                UserWithKey(
//                                                    userKey,
//                                                    user,
//                                                    "requested"
//                                                )
//                                            )
//                                        }
//                                        _requestedUsers.value = Response("Success", userArrayList)
//                                    }.addOnFailureListener { error ->
//                                        Log.e(
//                                            "fetchRequestedUsers",
//                                            "Failed to fetch user: ${error.message}"
//                                        )
//                                    }
//                            } else {
//                                _requestedUsers.value = Response("no req found", ArrayList())
//                            }
//                        }
//                    }
//                } else {
//                    val error = task.exception
//                    Log.e(
//                        "fetchRequestedUsers",
//                        "Error fetching friend: ${error?.message}"
//                    )
//                    _requestedUsers.value =
//                        Response("Failed to fetch requests: ${error?.message}", ArrayList())
//                }
//
//            }
    }

    fun fetchUserList() {
        val currentUid = auth.currentUser?.uid ?: return
        val dbRef = database.getReference("users")

        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val userArrayList = ArrayList<UserWithKey>()
                if (snapshot.exists()) {
                    for (childSnapshot in snapshot.children) {
                        val user = childSnapshot.getValue(User::class.java)
                        val key = childSnapshot.key
                        if (user != null && key != currentUid) {
                            val friendRef = database.getReference("friends")

                            friendRef.orderByChild("requestedId").equalTo(currentUid)
                                .addListenerForSingleValueEvent(object : ValueEventListener {
                                    override fun onDataChange(requestedSnapshot: DataSnapshot) {
                                        var status = "not"

                                        for (requestedChildSnapshot in requestedSnapshot.children) {
                                            val friend =
                                                requestedChildSnapshot.getValue(Friend::class.java)
                                            if (friend != null && friend.requesterId == key) {
                                                status =
                                                    if (friend.accepted == true) "accepted" else "requested"
                                                break
                                            }
                                        }

                                        if (status == "not") {
                                            friendRef.orderByChild("requesterId")
                                                .equalTo(currentUid)
                                                .addListenerForSingleValueEvent(object :
                                                    ValueEventListener {
                                                    override fun onDataChange(requesterSnapshot: DataSnapshot) {
                                                        for (requesterChildSnapshot in requesterSnapshot.children) {
                                                            val friend =
                                                                requesterChildSnapshot.getValue(
                                                                    Friend::class.java
                                                                )
                                                            if (friend != null && friend.requestedId == key) {
                                                                status =
                                                                    if (friend.accepted == true) "accepted" else "requested"
                                                                break
                                                            }
                                                        }
                                                        userArrayList.add(
                                                            UserWithKey(
                                                                key,
                                                                user,
                                                                status
                                                            )
                                                        )
                                                        _users.value =
                                                            Response("Success", userArrayList)
                                                    }

                                                    override fun onCancelled(error: DatabaseError) {
                                                        _users.value = Response(
                                                            "Failed to fetch users: ${error.message}",
                                                            ArrayList()
                                                        )
                                                    }
                                                })
                                        } else {
                                            userArrayList.add(UserWithKey(key, user, status))
                                            _users.value = Response("Success", userArrayList)
                                        }
                                    }

                                    override fun onCancelled(error: DatabaseError) {
                                        _users.value = Response(
                                            "Failed to fetch users: ${error.message}",
                                            ArrayList()
                                        )
                                    }
                                })
                        }
                    }
                } else {
                    _users.value = Response("No users found", ArrayList())
                }
            }

            override fun onCancelled(error: DatabaseError) {
                _users.value = Response("Failed to fetch users: ${error.message}", ArrayList())
            }
        })
    }

    private fun searchFriends(query: String) {
        if (query.isEmpty()) {
            _filteredFriends.value = _friends.value
        } else {
            val filteredList = _friends.value?.data?.filter {
                it.user?.username!!.contains(query, ignoreCase = true)
            } ?: ArrayList()
            _filteredFriends.value = Response(null, ArrayList(filteredList))
        }
    }

    private fun searchAddFriends(query: String) {
        val filteredList = _users.value?.data?.filter {
            it.user?.username?.equals(query, ignoreCase = true) == true
        } ?: ArrayList()
        _filteredUsers.value = Response(null, ArrayList(filteredList))
    }

    fun acceptReq(requesterId: String?) {
        val currentUid = auth.currentUser?.uid
        val dbRef = database.getReference("friends")

        dbRef.orderByChild("requesterId").equalTo(requesterId)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    for (childSnapshot in snapshot.children) {
                        val friend = childSnapshot.getValue(Friend::class.java)
                        if (friend != null && friend.requestedId == currentUid) {
                            val friendId = childSnapshot.key ?: return
                            dbRef.child(friendId).child("accepted").setValue(true)
                                .addOnCompleteListener { task ->
                                    if (task.isSuccessful) {
                                        _friendState.value =
                                            FriendState.Success("Friend request accepted")
                                    } else {
                                        _friendState.value =
                                            FriendState.Error("Friend request accepted failed")
                                    }
                                }
                            return
                        }
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    _friendState.value =
                        FriendState.Error("Friend request accepted failed:${error.message} ")
                }
            })
    }

    fun rejectReq(requesterId: String?) {
        val currentUid = auth.currentUser?.uid
        val dbRef = database.getReference("friends")

        dbRef.orderByChild("requesterId").equalTo(requesterId)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    for (childSnapshot in snapshot.children) {
                        val friend = childSnapshot.getValue(Friend::class.java)
                        if (friend != null && friend.requestedId == currentUid) {
                            val friendId = childSnapshot.key ?: return
                            dbRef.child(friendId).removeValue().addOnCompleteListener { task ->
                                if (task.isSuccessful) {
                                    _friendState.value =
                                        FriendState.Success("Friend request rejected")
                                } else {
                                    _friendState.value =
                                        FriendState.Error("Friend request rejected failed")
                                }
                            }
                            return
                        }
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    _friendState.value =
                        FriendState.Error("Friend request rejected failed:${error.message} ")
                }
            })
    }

    sealed class FriendState {
        data object None : FriendState()
        data class Success(val message: String) : FriendState()
        data class Error(val error: String) : FriendState()
    }
}
