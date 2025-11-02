package edu.bluejack24_1.billy.views.activities

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Observer
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import edu.bluejack24_1.billy.R
import edu.bluejack24_1.billy.databinding.ActivityLoginBinding
import edu.bluejack24_1.billy.databinding.ActivityRegisterBinding
import edu.bluejack24_1.billy.models.User
import edu.bluejack24_1.billy.utils.Helper
import edu.bluejack24_1.billy.viewmodels.AuthViewModel

class RegisterActivity : AppCompatActivity() {

    private val viewModel: AuthViewModel by viewModels()
    private lateinit var binding : ActivityRegisterBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.loginLink.setOnClickListener{
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }

        binding.registerBtn.setOnClickListener {
            val username = binding.usernameInput.text.toString()
            val email = binding.emailInput.text.toString()
            val password = binding.passwordInput.text.toString()
            val confirmPassword = binding.confirmPasswordInput.text.toString()

            binding.progressBar.visibility = View.VISIBLE
            binding.darkOverlay.visibility = View.VISIBLE

            viewModel.registerUser(username,email, password, confirmPassword)
        }
        viewModel.authState.observe(this, Observer{state->
            binding.progressBar.visibility = View.GONE
            binding.darkOverlay.visibility = View.GONE

            when(state){
                is AuthViewModel.AuthState.Success->{
                    Helper().showToast(this,state.message)
                    startActivity(Intent(this,AppActivity::class.java))
                }
                is AuthViewModel.AuthState.Error ->{
                    Helper().showToast(this,state.error)
                }
                else -> {}
            }
        })
    }
}