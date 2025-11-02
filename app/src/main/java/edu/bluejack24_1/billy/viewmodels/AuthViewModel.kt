package edu.bluejack24_1.billy.viewmodels

import android.content.ContentResolver
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.getValue
import com.google.firebase.storage.StorageException
import com.google.firebase.storage.storage
import edu.bluejack24_1.billy.models.Response
import edu.bluejack24_1.billy.models.User
import edu.bluejack24_1.billy.models.UserWithKey
import edu.bluejack24_1.billy.utils.Helper
import kotlinx.coroutines.DEBUG_PROPERTY_VALUE_AUTO
import java.util.UUID
import java.util.concurrent.Executor

class AuthViewModel : ViewModel() {

    private val _biometricAuthState = MutableLiveData<AuthState>()
    val biometricAuthState: LiveData<AuthState>
        get() = _biometricAuthState

    private val _isBiometricEnabled = MutableLiveData<Response<Boolean>>()
    val isBiometricEnabled: LiveData<Response<Boolean>>
        get() = _isBiometricEnabled

    private lateinit var biometricPrompt: BiometricPrompt
    private lateinit var promptInfo: BiometricPrompt.PromptInfo

    private val _authState = MutableLiveData<AuthState>()
    val authState: LiveData<AuthState>
        get() = _authState

    private val _authUser = MutableLiveData<Response<User>>()
    val authUser: LiveData<Response<User>>
        get() = _authUser

    private val _authUserWithKey = MutableLiveData<Response<UserWithKey>>()
    val authUserWithKey: LiveData<Response<UserWithKey>>
        get() = _authUserWithKey

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance()

    init {
        fetchAuthUser()
    }

    fun setBiometricEnabled(isEnabled: Boolean) {
        val currentUser = Firebase.auth.currentUser
        val userRef = database.getReference("users/${currentUser?.uid}")
        if(currentUser==null){
            _authState.value = AuthState.Error("Unauthorized")
            return
        }
        val listener = OnCompleteListener<Void> {
            if (it.isSuccessful) {
                _authState.value = AuthState.Success("Profile Updated")
            }
            else {
                _authState.value = AuthState.Error("Failed to update database!")
            }
        }
        val prev = _authUser.value?.data!!
        userRef.child("enableBio").setValue(isEnabled).addOnCompleteListener{task->
            if(task.isSuccessful){
                userRef.setValue(prev.copy(enableBio = isEnabled))
//                _authState.value = AuthState.Success("Updated")
            } else {
//                _authState.value = AuthState.Error("Failed to updated")
            }
        }
    }

    fun checkBiometricAvailability(biometricManager: BiometricManager): Boolean {
        return biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) == BiometricManager.BIOMETRIC_SUCCESS
    }

    fun setupBiometricPrompt(executor: Executor, context: AppCompatActivity) {
        biometricPrompt = BiometricPrompt(context, executor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                _biometricAuthState.value = AuthState.Error("Authentication Error: $errString")
            }

            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                _biometricAuthState.value = AuthState.Success("Login Succeeded")
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
                _biometricAuthState.value = AuthState.Error("Authentication Failed")
            }
        })

        promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Biometric login for Billy")
            .setSubtitle("Log in using your biometric credential")
            .setNegativeButtonText("Use account password")
            .build()
    }

    fun showBiometricPrompt() {
        biometricPrompt.authenticate(promptInfo)
    }
    fun registerUser(username: String, email: String, password: String, confirmPassword: String) {
        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            _authState.value = AuthState.Error("All fields are required")
            return
        }

        if (confirmPassword != password) {
            _authState.value = AuthState.Error("The password must match the confirm password")
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _authState.value = AuthState.Error("Email address must be valid")
            return
        }

        checkUsernameUnique(username) { isUnique ->
            if (isUnique) {
                auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener { authTask ->
                        if (authTask.isSuccessful) {
                            val profileUpdates = userProfileChangeRequest {
                                var displayName = username
                            }
                            auth.currentUser!!.updateProfile(profileUpdates)

                            val user = User(email, username, null, false)
                            database.reference.child("users").child(auth.currentUser!!.uid)
                                .setValue(user)
                                .addOnCompleteListener { dbTask ->
                                    if (dbTask.isSuccessful) {
                                        _authState.value = AuthState.Success("Register successful")
                                    } else {
                                        _authState.value = AuthState.Error(
                                            dbTask.exception?.message ?: "Registration failed"
                                        )
                                    }
                                }
                        } else {
                            _authState.value = AuthState.Error(
                                authTask.exception?.message ?: "Registration failed"
                            )
                        }
                    }
            } else {
                _authState.value = AuthState.Error("Username must be unique")
            }
        }
    }

    fun loginUser(username: String, password: String) {
        if (username.isEmpty() || password.isEmpty()) {
            _authState.value = AuthState.Error("All fields are required")
            return
        }

        val userRef = database.getReference("users").orderByChild("username").equalTo(username)

        userRef.get().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val dataSnapshot = task.result
                if (dataSnapshot.exists()) {
                    for (userSnapshot in dataSnapshot.children) {
                        val email = userSnapshot.child("email").value.toString()
                        auth.signInWithEmailAndPassword(email, password)
                            .addOnCompleteListener { authTask ->
                                if (authTask.isSuccessful) {
                                    _authState.value = AuthState.Success("Login successful")
                                } else {
                                    _authState.value =
                                        AuthState.Error("Authentication failed: ${authTask.exception?.message}")
                                }
                            }
                        break
                    }
                } else {
                    _authState.value = AuthState.Error("Username not found")
                }
            } else {
                _authState.value =
                    AuthState.Error("Failed to retrieve user data: ${task.exception?.message}")
            }
        }
    }

    fun sendPasswordResetEmail(email: String) {
        _authState.value = AuthState.Success("Sending password reset email")

        Firebase.auth.sendPasswordResetEmail(email).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                _authState.value = AuthState.Success("Email sent successfully")
            } else {
                _authState.value =
                    AuthState.Error("Failed to send email: ${task.exception?.message}")
            }
        }
    }

    private fun fetchAuthUser() {
        val currentUser = Firebase.auth.currentUser
        println("CURRENT USER: $currentUser")

        if (currentUser == null) {
            _authUser.value = Response("No authenticated user", null)
            return
        }

        val userRef = database.getReference("users/${currentUser.uid}")
        println("DB REF: $userRef")

        val userListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                println("FETCHING USER DATA")
                if (snapshot.exists()) {
                    val user = snapshot.getValue<User>()
                    _authUser.value = Response(null, user)

                    _isBiometricEnabled.value = Response(null,user?.enableBio)

                    _authUserWithKey.value = Response(null, UserWithKey(snapshot.key, user, "accepted"))
                } else {
                    _isBiometricEnabled.value = Response("User not found", null)
                    _authUser.value = Response("User Id not found", null)
                    _authUserWithKey.value = Response("User Id not found", null)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                println("FIREBASE ERROR: ${error.message}")
            }
        }

        userRef.addValueEventListener(userListener)
        println("DONE FETCH USER")
    }

    fun updateProfile(username: String, image: Uri?, contentResolver: ContentResolver) {
        val currentUser = Firebase.auth.currentUser

        if (currentUser == null) {
            _authState.value = AuthState.Error("Unauthorized")
            return
        }

        val userRef = database.getReference("users/${currentUser.uid}")

        // validate unique username and get unique file name, then upload file and update profile
        // validate unique username
        var prev = _authUser.value?.data!!
        if (username == prev.username && image == null) {
            _authState.value = AuthState.Success("Profile Updated")
            return
        }

        val listener = OnCompleteListener<Void> {
            if (it.isSuccessful) {
                _authState.value = AuthState.Success("Profile Updated")
            }
            else {
                _authState.value = AuthState.Error("Failed to update database!")
            }
        }

        if (username != prev.username && image == null) {
            checkUsernameUnique(username) { isUnique ->
                if (isUnique) {
                    userRef.setValue(
                        prev.copy(username = username)
                    ).addOnCompleteListener(listener)
                } else {
                    _authState.value = AuthState.Error("Username already taken")
                }
            }
            return
        }

        // image changed
        if (image != null && username == prev.username) {
            uploadProfileImage(currentUser.uid, image, contentResolver) { fileName ->
                _authState.value = AuthState.Success("Profile Updated")
                userRef.setValue(prev.copy(imageUrl = fileName)).addOnCompleteListener(listener)
            }
            return
        }

        checkUsernameUnique(username) { isUnique ->
            if (isUnique) {
                uploadProfileImage(currentUser.uid, image!!, contentResolver) { fileName ->
                    _authState.value = AuthState.Success("Profile Updated")
                    userRef.setValue(prev.copy(imageUrl = fileName, username = username)).addOnCompleteListener(listener)
                }
            } else {
                _authState.value = AuthState.Error("Username already taken")
            }
        }
    }

    fun clearAuthState() {
        _authState.value = AuthState.None;
    }

    private fun checkUsernameUnique(username: String, callback: (Boolean) -> Unit) {
        val userRef = database.reference.child("users")
        userRef.orderByChild("username").equalTo(username).addListenerForSingleValueEvent(object :
            ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                callback(!snapshot.exists())
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false)
            }
        })
    }

    private fun getProfileUniqueFilename(extension: String) : String {
        return "${UUID.randomUUID()}.${extension}"
    }

    private fun uploadProfileImage(uid: String, image: Uri, contentResolver: ContentResolver, callback: (String) -> Unit) {
        val extension = Helper().getFileExtension(image, contentResolver)
        val userRef = database.getReference("users/${uid}")

        if (extension == null) {
            _authState.value = AuthState.Error("Error getting image extension")
        } else {
            // get unique file name
            val fileName = "profile/" + getProfileUniqueFilename(extension)
            val storageRef = Firebase.storage.reference.child(fileName)
            storageRef.putFile(image).addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    _authState.value = AuthState.Error("Failed to store image")
                    return@addOnCompleteListener
                }
                callback(fileName)
            }
        }
    }

    sealed class AuthState {
        data object None : AuthState()
        data class Success(val message: String) : AuthState()
        data class Error(val error: String) : AuthState()
    }
}

