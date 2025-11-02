package edu.bluejack24_1.billy.viewmodels

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.util.Log
import android.widget.TextView
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.getValue
import com.google.firebase.storage.storage
import edu.bluejack24_1.billy.R
import edu.bluejack24_1.billy.models.DefaultSubscription
import edu.bluejack24_1.billy.models.Response
import edu.bluejack24_1.billy.models.Subscription
import edu.bluejack24_1.billy.models.SubscriptionData
import edu.bluejack24_1.billy.models.User
import edu.bluejack24_1.billy.models.UserSubscription
import edu.bluejack24_1.billy.models.UserSubscriptionData
import edu.bluejack24_1.billy.models.UserSubscriptionDataAndUserDetail
import edu.bluejack24_1.billy.models.UserSubscriptionRequest
import edu.bluejack24_1.billy.models.UserSubscriptionRequestData
import edu.bluejack24_1.billy.utils.Helper
import edu.bluejack24_1.billy.views.fragments.AddSubscriptionFragment
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger

class SubscriptionViewModel : ViewModel() {
    private val _subscriptionState = MutableLiveData<SubscriptionState>()
    val subscriptionState: LiveData<SubscriptionState>
        get() = _subscriptionState

    private val _defaultSubscriptions = MutableLiveData<Response<ArrayList<DefaultSubscription>>>()
    val defaultSubscriptions: LiveData<Response<ArrayList<DefaultSubscription>>>
        get() = _defaultSubscriptions

    private val _filteredDefaultSubscriptions =
        MutableLiveData<Response<ArrayList<DefaultSubscription>>>()
    val filteredDefaultSubscriptions: LiveData<Response<ArrayList<DefaultSubscription>>>
        get() = _filteredDefaultSubscriptions

    private val _subscriptions =
        MutableLiveData<Response<ArrayList<UserSubscriptionData>>>()
    val subscriptions: LiveData<Response<ArrayList<UserSubscriptionData>>>
        get() = _subscriptions

    private val _subscriptionFriends =
        MutableLiveData<Response<ArrayList<UserSubscriptionDataAndUserDetail>>>()
    val subscriptionFriends: LiveData<Response<ArrayList<UserSubscriptionDataAndUserDetail>>>
        get() = _subscriptionFriends

    private val _subscriptionRequests =
        MutableLiveData<Response<ArrayList<UserSubscriptionRequest>>>()
    val subscriptionRequests: LiveData<Response<ArrayList<UserSubscriptionRequest>>>
        get() = _subscriptionRequests

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance()

    private var searchJob: Job? = null

    private lateinit var subscriptionArrayList: ArrayList<UserSubscriptionData>
    private lateinit var subscriptionFriendArrayList: ArrayList<UserSubscriptionDataAndUserDetail>


    init {
        fetchSubscriptions()
        fetchSubscriptionRequests()
    }

    private fun debounceSearch(action: () -> Unit) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(200)
            action()
        }
    }

    fun clearState() {
        _subscriptionState.value = SubscriptionState.None
    }

    fun searchDebouncedDefaultSubscriptions(text: String) {
        debounceSearch {
            searchDefaultSubscriptions(text)
        }
    }

    fun convertToDaily(paymentAmount: Double, cycle: String): Double {
        return when (cycle) {
            "Daily" -> paymentAmount
            "Weekly" -> paymentAmount / 7
            "Monthly" -> paymentAmount / 30
            "Yearly" -> paymentAmount / 365
            else -> 0.0
        }
    }

    fun convertToWeekly(paymentAmount: Double, cycle: String): Double {
        return when (cycle) {
            "Daily" -> paymentAmount * 7
            "Weekly" -> paymentAmount
            "Monthly" -> paymentAmount / 4.33
            "Yearly" -> paymentAmount / 52.14
            else -> 0.0
        }
    }

    fun convertToMonthly(paymentAmount: Double, cycle: String): Double {
        return when (cycle) {
            "Daily" -> paymentAmount * 30
            "Weekly" -> paymentAmount * 4.33
            "Monthly" -> paymentAmount
            "Yearly" -> paymentAmount / 12
            else -> 0.0
        }
    }

    fun convertToYearly(paymentAmount: Double, cycle: String): Double {
        return when (cycle) {
            "Daily" -> paymentAmount * 365
            "Weekly" -> paymentAmount * 52.14
            "Monthly" -> paymentAmount * 12
            "Yearly" -> paymentAmount
            else -> 0.0
        }
    }

    fun calculateTotalExpense(subscriptions: List<UserSubscriptionData>, period: String): Double {
        var totalExpense = 0.00

        for (subscription in subscriptions) {
            val paymentAmount = subscription.userSubscription?.paymentAmount ?: 0.00
            val paymentCycle = subscription.subscriptionData?.cycle ?: "Monthly"

            totalExpense += when (period) {
                "Daily" -> convertToDaily(paymentAmount, paymentCycle)
                "Harian" -> convertToDaily(paymentAmount, paymentCycle)
                "Weekly" -> convertToWeekly(paymentAmount, paymentCycle)
                "Mingguan" -> convertToWeekly(paymentAmount, paymentCycle)
                "Monthly" -> convertToMonthly(paymentAmount, paymentCycle)
                "Bulanan" -> convertToMonthly(paymentAmount, paymentCycle)
                "Yearly" -> convertToYearly(paymentAmount, paymentCycle)
                "Tahunan" -> convertToYearly(paymentAmount, paymentCycle)
                else -> 0.0
            }
        }

//        val decimalFormat = DecimalFormat("#,##0.00")
        return totalExpense
    }

    fun setDueDate(context: Context, view: TextView, nextDueDate: String?, cycle: String?) {
        nextDueDate?.let {
            try {
                val inputDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val outputDateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                var dueDate: Date = inputDateFormat.parse(it)

                val currentDate = Date()

                val calendar = Calendar.getInstance().apply {
                    time = dueDate
                }

                when (cycle) {
                    "Daily" -> {
                        while (currentDate.after(dueDate)) {
                            calendar.add(Calendar.DAY_OF_MONTH, 1)
                            dueDate = calendar.time
                        }
                    }

                    "Weekly" -> {
                        while (currentDate.after(dueDate)) {
                            calendar.add(Calendar.WEEK_OF_YEAR, 1)
                            dueDate = calendar.time
                        }
                    }

                    "Monthly" -> {
                        while (currentDate.after(dueDate)) {
                            calendar.add(Calendar.MONTH, 1)
                            dueDate = calendar.time
                        }
                    }

                    "Yearly" -> {
                        while (currentDate.after(dueDate)) {
                            calendar.add(Calendar.YEAR, 1)
                            dueDate = calendar.time
                        }
                    }
                }
                val daysDifference =
                    ((dueDate.time - currentDate.time) / (1000 * 60 * 60 * 24)).toInt()
                view.text = when {
                    daysDifference > 0 -> context.getString(R.string.due_in_days, daysDifference)
                    daysDifference == 1 -> context.getString(R.string.due_tomorrow)
                    daysDifference == 0 -> context.getString(R.string.due_today)
                    else -> ""
                }

            } catch (e: Exception) {
                view.text = "Invalid due date"
            }
        } ?: run {
            view.text = "No due date"
        }
    }

    fun getAdjustedDueDate(nextDueDate: String?, cycle: String?): Date? {
        return nextDueDate?.let {
            try {
                val inputDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                var dueDate: Date = inputDateFormat.parse(it)

                val currentDate = Date()

                val calendar = Calendar.getInstance().apply {
                    time = dueDate
                }

                when (cycle) {
                    "Daily" -> {
                        while (currentDate.after(dueDate)) {
                            calendar.add(Calendar.DAY_OF_MONTH, 1)
                            dueDate = calendar.time
                        }
                    }

                    "Weekly" -> {
                        while (currentDate.after(dueDate)) {
                            calendar.add(Calendar.WEEK_OF_YEAR, 1)
                            dueDate = calendar.time
                        }
                    }

                    "Monthly" -> {
                        while (currentDate.after(dueDate)) {
                            calendar.add(Calendar.MONTH, 1)
                            dueDate = calendar.time
                        }
                    }

                    "Yearly" -> {
                        while (currentDate.after(dueDate)) {
                            calendar.add(Calendar.YEAR, 1)
                            dueDate = calendar.time
                        }
                    }
                }
                return dueDate
            } catch (e: Exception) {
                null
            }
        }
    }

    fun fetchSubscriptionFriend(subscriptionId: String) {
        val currentUid = auth.currentUser?.uid
        val userSubsRef = database.getReference("userSubscriptions")
        subscriptionFriendArrayList = ArrayList<UserSubscriptionDataAndUserDetail>()
        userSubsRef.orderByChild("subscriptionId").equalTo(subscriptionId)
            .addChildEventListener(object : ChildEventListener {
                override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                    if (snapshot.exists()) {
                        val userSubscription = snapshot.getValue<UserSubscription>()
                        if (userSubscription != null) {
                            Log.d(
                                "SubscriptionViewModel",
                                "User Subscription: $userSubscription"
                            )
                            fetchSubscriptionFriendInfo(userSubscription)
                        }
                    }
                }

                override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {
                    TODO("Not yet implemented")
                }

                override fun onChildRemoved(snapshot: DataSnapshot) {
                    val subs = snapshot.getValue<UserSubscription>()
                    val index =
                        subscriptionFriendArrayList.indexOfFirst { it.userSubscriptionData?.userSubscription!!.userId == snapshot.key }
                    if (index != -1) {
                        subscriptionFriendArrayList.removeAt(index)
                        _subscriptionFriends.value = Response(null, subscriptionFriendArrayList)
                    }
                }

                override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {
                    TODO("Not yet implemented")
                }

                override fun onCancelled(error: DatabaseError) {
                    TODO("Not yet implemented")
                }

            })

    }

    fun fetchSubscriptionFriendInfo(userSubscription: UserSubscription) {
        val userId = userSubscription.userId ?: return

        val currentUid = auth.currentUser?.uid
//        println("ini subss" + subscriptionFriendArrayList.toString())
        if (userId == currentUid) return
        val dbRef = database.getReference("users").child(userId)
        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val friend = snapshot.getValue<User>()
                    if (friend != null) {
                        val idx =
                            subscriptionFriendArrayList.indexOfFirst { s -> s.userSubscriptionData?.userSubscription!!.userId == snapshot.key }
                        if (idx != -1) {
                            subscriptionFriendArrayList[idx] = UserSubscriptionDataAndUserDetail(
                                userSubscriptionData = (UserSubscriptionData(
                                    userSubscription,
                                    null
                                )), friend
                            )
                        } else {
                            subscriptionFriendArrayList.add(
                                UserSubscriptionDataAndUserDetail(
                                    userSubscriptionData = (UserSubscriptionData(
                                        userSubscription,
                                        null
                                    )),
                                    friend
                                )
                            )
                        }
                        _subscriptionFriends.value = Response(null, subscriptionFriendArrayList)
                    }
                }

            }

            override fun onCancelled(error: DatabaseError) {
                TODO("Not yet implemented")
            }

        })
    }


    fun removeSubscription(subscriptionId: String) {
        val subsRef = database.getReference("subscriptions").child(subscriptionId)
        val userSubsRef = database.getReference("userSubscriptions")

        subsRef.removeValue()
            .addOnSuccessListener {
                Response("$subscriptionId is removed", null)
            }
            .addOnFailureListener {
                Response("Remove $subscriptionId failed", null)
            }

        userSubsRef.orderByChild("subscriptionId").equalTo(subscriptionId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    for (subscriptionSnapshot in snapshot.children) {
                        subscriptionSnapshot.ref.removeValue()
                            .addOnSuccessListener {
                                Response("$subscriptionId is removed", null)
                            }
                            .addOnFailureListener {
                                Response("Remove $subscriptionId failed", null)
                            }
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("Error", "Error querying")
                }

            })

    }

    private fun fetchSubscriptions() {
        val currentUid = auth.currentUser?.uid
        val userSubsRef = database.getReference("userSubscriptions")
        subscriptionArrayList = ArrayList<UserSubscriptionData>()

        if (currentUid != null) {
            userSubsRef.orderByChild("userId").equalTo(currentUid)
                .addChildEventListener(object : ChildEventListener {
                    override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                        if (snapshot.exists()) {
                            val userSubscription = snapshot.getValue<UserSubscription>()
                            if (userSubscription != null) {
                                Log.d(
                                    "SubscriptionViewModel",
                                    "User Subscription: $userSubscription"
                                )
                                fetchSubscriptionInfo(userSubscription)
                            }
                        }
                    }

                    override fun onChildChanged(
                        snapshot: DataSnapshot,
                        previousChildName: String?
                    ) {
                        if (snapshot.exists()) {
                            val userSubscription = snapshot.getValue<UserSubscription>()
                            if (userSubscription != null) {
                                Log.d(
                                    "SubscriptionViewModel",
                                    "User Subscription: $userSubscription"
                                )
                                fetchSubscriptionInfo(userSubscription)
                            }
                        }
                    }

                    override fun onChildRemoved(snapshot: DataSnapshot) {
                        val subs = snapshot.getValue<UserSubscription>()
                        if (subs != null) {
                            val subsId = subs.subscriptionId
                            val index =
                                subscriptionArrayList.indexOfFirst { it.userSubscription?.subscriptionId == subsId }

                            if (index != -1) {
                                subscriptionArrayList.removeAt(index)
                                _subscriptions.value = Response(null, subscriptionArrayList)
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
        }
    }

    fun fetchSubscriptionInfo(userSubscription: UserSubscription) {
        val subscriptionId = userSubscription.subscriptionId ?: return

        val dbRef = database.getReference("subscriptions").child(subscriptionId)

        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val subscription = snapshot.getValue<SubscriptionData>()

                    if (subscription != null) {
                        val idx = subscriptionArrayList.indexOfFirst { s ->
                            s.userSubscription?.subscriptionId == snapshot.key
                        }
                        if (idx != -1) {
                            subscriptionArrayList[idx] = UserSubscriptionData(
                                userSubscription = userSubscription,
                                subscriptionData = subscription
                            )
                        } else {
                            subscriptionArrayList.add(
                                UserSubscriptionData(
                                    userSubscription = userSubscription,
                                    subscriptionData = subscription
                                )
                            )
                        }
                        subscriptionArrayList.sortBy { userSubData ->
                            getAdjustedDueDate(
                                userSubData.subscriptionData?.date,
                                userSubData.subscriptionData?.cycle
                            )?.time ?: Long.MAX_VALUE
                        }

                        _subscriptions.value = Response(null, subscriptionArrayList)
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("SubscriptionViewModel", "Error fetching subs info: ${error.message}")
            }

        })
    }

    fun fetchDefaultSubscriptions() {
        val ref = database.getReference("defaultSubscriptions")
        val subs = ArrayList<DefaultSubscription>()

        ref.get().addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                _defaultSubscriptions.value = Response(
                    "Error fetching default subscriptions: ${task.exception?.message}",
                    null
                )
                return@addOnCompleteListener
            }
            if (!task.result.exists()) {
                _defaultSubscriptions.value = Response("Unexpected Error", null)
                return@addOnCompleteListener
            }

            val snapshot = task.result
            for (snapshot in snapshot.children) {
                val sub = snapshot.getValue<DefaultSubscription>()

                subs.add(sub!!)
            }

            _defaultSubscriptions.value = Response(null, subs)
            _filteredDefaultSubscriptions.value = Response(null, subs)
        }
    }

    fun createSubscription(
        name: String,
        cycle: String,
        description: String,
        date: String,
        paymentAmount: Double,
        image: Uri?,
        contentResolver: ContentResolver,
    ) {
        _subscriptionState.value = when {
            name.isBlank() -> SubscriptionState.Error("Please fill the name")
            cycle.isBlank() -> SubscriptionState.Error("Please select the cycle")
            date.isBlank() -> SubscriptionState.Error("Please select date")
            paymentAmount == -1.0 -> SubscriptionState.Error("Please provide the payment amount")
            else -> null
        }

        if (_subscriptionState.value != null) {
            return
        }

        val subscription = SubscriptionData(name, cycle, description, date)
        if (image != null) {
            uploadSubscriptionImage(image, contentResolver) { fileName ->
                saveSubscriptionToDatabase(
                    subscription.copy(imageUrl = fileName),
                    paymentAmount,
                    date
                )
            }
        } else {
            saveSubscriptionToDatabase(subscription, paymentAmount, date)
        }
    }

    fun createSubscription(
        name: String,
        cycle: String,
        description: String,
        date: String,
        paymentAmount: Double,
        image: ByteArray,
        extension: String,
    ) {
        _subscriptionState.value = when {
            name.isBlank() -> SubscriptionState.Error("Please fill the name")
            cycle.isBlank() -> SubscriptionState.Error("Please select the cycle")
            date.isBlank() -> SubscriptionState.Error("Please select date")
            paymentAmount == -1.0 -> SubscriptionState.Error("Please provide the payment amount")
            else -> null
        }

        if (_subscriptionState.value != null) {
            return
        }

        val subscription = SubscriptionData(name, cycle, description, date)
        uploadSubscriptionImage(image, extension) { fileName ->
            saveSubscriptionToDatabase(subscription.copy(imageUrl = fileName), paymentAmount, date)
        }
    }


    fun createSubscriptionRequest(
        name: String,
        cycle: String,
        description: String,
        date: String,
        users: List<AddSubscriptionFragment.SubscriptionUser>,
        image: Uri?,
        contentResolver: ContentResolver,
    ) {
        _subscriptionState.value = when {
            name.isBlank() -> SubscriptionState.Error("Please fill the name")
            cycle.isBlank() -> SubscriptionState.Error("Please select the cycle")
            date.isBlank() -> SubscriptionState.Error("Please select date")
            else -> null
        }
        if (_subscriptionState.value != null) return

        val subscription = SubscriptionData(name, cycle, description, date)

        val saveSubscription = { fileName: String? ->
            if (users.size > 1) {
                saveSubscriptionRequestToDatabase(subscription.copy(imageUrl = fileName), users)
            } else {
                saveSubscriptionToDatabase(
                    subscription.copy(imageUrl = fileName),
                    users[0].paymentAmount,
                    date
                )
            }
        }

        if (image != null) {
            uploadSubscriptionImage(image, contentResolver) { fileName ->
                saveSubscription(fileName)
            }
        } else {
            saveSubscription(null)
        }
    }

    fun createSubscriptionRequest(
        name: String,
        cycle: String,
        description: String,
        date: String,
        users: List<AddSubscriptionFragment.SubscriptionUser>,
        image: ByteArray,
        extension: String,
    ) {
        _subscriptionState.value = when {
            name.isBlank() -> SubscriptionState.Error("Please fill the name")
            cycle.isBlank() -> SubscriptionState.Error("Please select the cycle")
            date.isBlank() -> SubscriptionState.Error("Please select date")
            else -> null
        }

        if (_subscriptionState.value != null) {
            return
        }

        val subscription = SubscriptionData(name, cycle, description, date)
        uploadSubscriptionImage(image, extension) { fileName ->
            if (users.size > 1) {
                saveSubscriptionRequestToDatabase(subscription.copy(imageUrl = fileName), users)
            } else {
                saveSubscriptionToDatabase(
                    subscription.copy(imageUrl = fileName),
                    users[0].paymentAmount,
                    date
                )
            }
        }
    }

    private fun fetchSubscriptionRequests() {
        val currentUid = auth.currentUser?.uid ?: return

        val userRequestRef =
            database.getReference("userSubscriptionRequests") // user subscription requests
        val requestRef = database.getReference("subscriptionRequests") // the subscription data

        val requests = ArrayList<UserSubscriptionRequest>()

        userRequestRef.orderByChild("userId").equalTo(currentUid)
            .addChildEventListener(object : ChildEventListener {
                override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                    val userSubscriptionRequest = snapshot.getValue<UserSubscriptionRequestData>()
                    val userRequestId = snapshot.key

                    if (userSubscriptionRequest != null && userSubscriptionRequest.accepted == false) {
                        // is a request
                        val requestId = userSubscriptionRequest.requestId
                        // get request data
                        requestRef.child(requestId!!).get()
                            .addOnSuccessListener { requestSnapshot ->
                                val subscriptionRequest =
                                    requestSnapshot.getValue<SubscriptionData>()
                                if (userRequestId != null && subscriptionRequest != null) {
                                    val userRequest = UserSubscriptionRequest(
                                        userRequestId,
                                        userSubscriptionRequest,
                                        Subscription(requestId, subscriptionRequest)
                                    )
                                    requests.add(userRequest)
                                    _subscriptionRequests.value = Response(null, requests)
                                    println("subscription reqs: ${userRequest.subscription.data?.name}")
                                }
                            }.addOnFailureListener { e ->
                                println("Error fetching subscription data: ${e.message}")
                            }
                    }
                }

                override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {
                    val userRequestId = snapshot.key
                    val userRequest = snapshot.getValue<UserSubscriptionRequestData>()
                    if (userRequestId != null) {
                        val updatedIndex = requests.indexOfFirst {
                            it.id == userRequestId
                        }

                        if (updatedIndex != -1 && userRequest?.accepted!!) {
                            requests.removeAt(updatedIndex)
                            _subscriptionRequests.value = Response(null, requests)
                        }
                    }
                }

                override fun onChildRemoved(snapshot: DataSnapshot) {
                    val userRequestId = snapshot.key

                    if (userRequestId != null) {
                        val removedIndex = requests.indexOfFirst {
                            it.id == userRequestId
                        }

                        if (removedIndex != -1) {
                            requests.removeAt(removedIndex)
                            _subscriptionRequests.value = Response(null, requests)
                        }
                    }
                }

                override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {
                    TODO("Not yet implemented")
                }

                override fun onCancelled(error: DatabaseError) {
                    println("Error fetching subscription request: $error")
                }
            })
    }

    private fun createSubscriptionFromRequest(requestId: String) {
        val userRequestRef =
            database.getReference("userSubscriptionRequests") // user subscription requests
        val requestRef =
            database.getReference("subscriptionRequests") // the subscription data
        val userSubscriptionRef = database.getReference("userSubscriptions")
        val subscriptionRef = database.getReference("subscriptions")

        val fetchTasks = mutableListOf<Task<DataSnapshot>>()
        val deleteTasks = mutableListOf<Task<Void>>()
        val userRequests = ArrayList<UserSubscriptionRequestData>()
        lateinit var subscriptionRequest: SubscriptionData

        // fetch request and users
        val userRequestFetchTask = userRequestRef.orderByChild("requestId").equalTo(requestId).get()
        val subscriptionRequestFetchTask = requestRef.child(requestId).get()
        fetchTasks.add(userRequestFetchTask)
        fetchTasks.add(subscriptionRequestFetchTask)

        userRequestFetchTask.addOnSuccessListener { snapshot ->
            for (childSnapshot in snapshot.children) {
                childSnapshot.getValue<UserSubscriptionRequestData>()?.let {
                    userRequests.add(it)
                    // delete after fetching
                    val deleteTask = childSnapshot.ref.removeValue()
                    deleteTasks.add(deleteTask)
                }
            }
        }
        subscriptionRequestFetchTask.addOnSuccessListener { snapshot ->
            snapshot.getValue<SubscriptionData>()?.let {
                subscriptionRequest = it
                // delete after fetching
                val deleteTask = snapshot.ref.removeValue()
                deleteTasks.add(deleteTask)
            }
        }


        Tasks.whenAll(fetchTasks).addOnSuccessListener {
            val insertedSubscriptionRef = subscriptionRef.push()
            val subscriptionId = insertedSubscriptionRef.key
            val insertTasks = mutableListOf<Task<Void>>()

            val task = insertedSubscriptionRef.setValue(subscriptionRequest)
            insertTasks.add(task)

            for (userRequest in userRequests) {
                val userSubscription = UserSubscription(
                    userRequest.userId,
                    subscriptionId,
                    userRequest.paymentAmount,
                    false,
                    userRequest.owner,
                    subscriptionRequest.date
                )
                val task = userSubscriptionRef.push().setValue(userSubscription)
                insertTasks.add(task)
            }

            Tasks.whenAll(insertTasks).addOnSuccessListener {
                _subscriptionState.value = SubscriptionState.Success("All friends accepted subscription, a new subscription is added")
            }.addOnFailureListener { e ->
                _subscriptionState.value = SubscriptionState.Error("Error when creating subscription ${e.message}")
            }
        }.addOnFailureListener { e ->
            _subscriptionState.value = SubscriptionState.Error("Failed to accept subscription: ${e.message}")
        }
    }

    fun acceptSubscriptionRequest(request: UserSubscriptionRequest) {
        val userRequestRef =
            database.getReference("userSubscriptionRequests") // user subscription requests
        val requestRef = database.getReference("subscriptionRequests") // the subscription data

        // update accepted to true
        userRequestRef.child(request.id).child("accepted").setValue(true).addOnSuccessListener {
            // fetch all user subscription request from the subscription
            userRequestRef.orderByChild("requestId").equalTo(request.subscription.id).get()
                .addOnSuccessListener { snapshot ->
                    val users = ArrayList<UserSubscriptionRequestData>() // can i?
                    for (childSnapshot in snapshot.children) {
                        val userRequest = childSnapshot.getValue<UserSubscriptionRequestData>()
                        userRequest?.let { users.add(it) }
                    }

                    // if all requests are accepted
                    val allAccepted = users.all { it.accepted!! }
                    if (allAccepted) {
                        createSubscriptionFromRequest(request.subscription.id!!)
                    } else {
                        _subscriptionState.value =
                            SubscriptionState.Success("Accepted Subscription")
                    }
                }.addOnFailureListener { e ->
                    _subscriptionState.value =
                        SubscriptionState.Error("Failed to accept subscription: ${e.message}")
                }
        }.addOnFailureListener { e ->
            _subscriptionState.value =
                SubscriptionState.Error("Failed to accept subscription: ${e.message}")
        }
    }

    fun rejectSubscriptionRequest(request: UserSubscriptionRequest) {
        val userRequestRef =
            database.getReference("userSubscriptionRequests") // user subscription requests
        val requestRef = database.getReference("subscriptionRequests") // the subscription data

        val tasks = mutableListOf<Task<Void>>()

        userRequestRef.orderByChild("requestId").equalTo(request.subscription.id).get()
            .addOnSuccessListener { snapshot ->
                println("removing subscription request")
                // delete all user subscription request from the subscription
                for (childSnapshot in snapshot.children) {
                    val deleteTask = childSnapshot.ref.removeValue()
                    tasks.add(deleteTask)
                }

                // delete subscription request
                val subscriptionDeleteTask =
                    requestRef.child(request.subscription.id!!).removeValue()
                tasks.add(subscriptionDeleteTask)

                Tasks.whenAll(tasks)
                    .addOnSuccessListener {
                        _subscriptionState.value =
                            SubscriptionState.Success("Rejected Subscription")
                    }
                    .addOnFailureListener { e ->
                        _subscriptionState.value =
                            SubscriptionState.Error("Failed to reject subscription: ${e.message}")
                    }
            }.addOnFailureListener { e ->
                _subscriptionState.value =
                    SubscriptionState.Error("Failed to reject subscription: ${e.message}")
            }
    }

    private fun saveSubscriptionRequestToDatabase(
        subscription: SubscriptionData,
        users: List<AddSubscriptionFragment.SubscriptionUser>
    ) {
        val requestRef = database.reference.child("subscriptionRequests").push()
        val requestId = requestRef.key

        requestRef.setValue(subscription)
            .addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    _subscriptionState.value =
                        SubscriptionState.Error("Error Creating Subscription: ${task.exception?.message}")
                    return@addOnCompleteListener
                }

                val successCount = AtomicInteger(0)
                val failureCount = AtomicInteger(0)
                for (user in users) {
                    val userSubscriptionRequest = UserSubscriptionRequestData(
                        user.user.key,
                        requestId,
                        user.paymentAmount,
                        user.isOwner,
                        auth.currentUser?.uid == user.user.key
                    )

                    database.reference.child("userSubscriptionRequests").push()
                        .setValue(userSubscriptionRequest).addOnCompleteListener { userTask ->
                            if (userTask.isSuccessful) {
                                successCount.incrementAndGet()
                            } else {
                                failureCount.incrementAndGet()
                                println("Error creating subscription request: ${userTask.exception?.message}")
                            }

                            if (successCount.get() + failureCount.get() == users.size) {
                                if (failureCount.get() == 0) {
                                    _subscriptionState.value =
                                        SubscriptionState.Success("Create Subscription Success, wait for friends to accept")
                                } else {
                                    _subscriptionState.value =
                                        SubscriptionState.Success("Some subscription requests failed")
                                }
                            }
                        }
                }
            }
    }

    private fun saveSubscriptionToDatabase(
        subscription: SubscriptionData,
        paymentAmount: Double,
        date: String
    ) {
        val subscriptionRef = database.reference.child("subscriptions").push()
        val subscriptionId = subscriptionRef.key

        subscriptionRef.setValue(subscription)
            .addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    _subscriptionState.value =
                        SubscriptionState.Error("Error Creating Subscription: ${task.exception?.message}")
                    return@addOnCompleteListener
                }

                val userSubscription = UserSubscription(
                    auth.currentUser?.uid,
                    subscriptionId,
                    paymentAmount,
                    paymentStatus = false,
                    owner = true,
                    date
                )
                database.reference.child("userSubscriptions").push().setValue(userSubscription)
                    .addOnCompleteListener { task ->
                        if (!task.isSuccessful) {
                            _subscriptionState.value =
                                SubscriptionState.Error("Error Creating Subscription: ${task.exception?.message}")
                        } else {
                            _subscriptionState.value =
                                SubscriptionState.Success("Create Subscription Success")
                        }
                    }
            }
    }

    private fun searchDefaultSubscriptions(query: String) {
        if (query.isEmpty()) {
            _filteredDefaultSubscriptions.value = _defaultSubscriptions.value
        } else {
            val filteredList = _defaultSubscriptions.value?.data?.filter {
                it.name!!.contains(query, ignoreCase = true)
            } ?: ArrayList()
            _filteredDefaultSubscriptions.value = Response(null, ArrayList(filteredList))
        }
    }

    private fun getImageUniqueFilename(extension: String): String {
        return "${UUID.randomUUID()}.${extension}"
    }

    private fun uploadSubscriptionImage(
        image: ByteArray,
        extension: String,
        callback: (String) -> Unit
    ) {
        val fileName = "subscription/" + getImageUniqueFilename(extension)
        val storageRef = Firebase.storage.reference.child(fileName)
        storageRef.putBytes(image).addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                _subscriptionState.value =
                    SubscriptionState.Error("Failed to store image: ${task.exception?.message}")
                return@addOnCompleteListener
            }
            callback(fileName)
        }
    }

    private fun uploadSubscriptionImage(
        image: Uri,
        contentResolver: ContentResolver,
        callback: (String) -> Unit
    ) {
        val extension = Helper().getFileExtension(image, contentResolver)

        if (extension == null) {
            _subscriptionState.value = SubscriptionState.Error("Error getting image extension")
        } else {
            // get unique file name
            val fileName = "subscription/" + getImageUniqueFilename(extension)
            val storageRef = Firebase.storage.reference.child(fileName)
            storageRef.putFile(image).addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    _subscriptionState.value =
                        SubscriptionState.Error("Failed to store image: ${task.exception?.message}")
                    return@addOnCompleteListener
                }
                callback(fileName)
            }
        }
    }

    sealed class SubscriptionState {
        data object None : SubscriptionState()
        data class Success(val message: String) : SubscriptionState()
        data class Error(val error: String) : SubscriptionState()
    }
}