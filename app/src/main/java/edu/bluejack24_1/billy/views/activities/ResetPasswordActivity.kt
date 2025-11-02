package edu.bluejack24_1.billy.views.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Observer
import androidx.transition.Visibility
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import edu.bluejack24_1.billy.R
import edu.bluejack24_1.billy.databinding.ActivityResetPasswordBinding
import edu.bluejack24_1.billy.utils.Helper
import edu.bluejack24_1.billy.viewmodels.AuthViewModel
import edu.bluejack24_1.billy.views.activities.LoginActivity

class ResetPasswordActivity : AppCompatActivity() {
    private lateinit var binding : ActivityResetPasswordBinding
    private val viewModel: AuthViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResetPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.backBtn.setOnClickListener {
            finish()
        }

        binding.sendBtn.setOnClickListener{
            val email = binding.emailInput.text.toString()
            binding.progressBar.visibility = View.VISIBLE
            binding.darkOverlay.visibility = View.VISIBLE
            viewModel.sendPasswordResetEmail(email)
        }

        viewModel.authState.observe(this, Observer{ state->
            binding.progressBar.visibility = View.GONE
            binding.darkOverlay.visibility = View.GONE
            when(state){
                is AuthViewModel.AuthState.Error -> {
                    Helper().showToast(this,state.error)
                }
                is AuthViewModel.AuthState.Success ->{
                    Helper().showToast(this,state.message)
                    if (state.message == "Email sent successfully") {
                        startActivity(Intent(this, LoginActivity::class.java))
                    }
                }
                else -> {}
            }
        })

    }
}