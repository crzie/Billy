package edu.bluejack24_1.billy.views.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import edu.bluejack24_1.billy.databinding.ActivityLoginBinding
import edu.bluejack24_1.billy.utils.Helper
import edu.bluejack24_1.billy.viewmodels.AuthViewModel

class LoginActivity : AppCompatActivity() {
    private val viewModel: AuthViewModel by viewModels()
    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.registerLink.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }

        binding.resetPasswordLink.setOnClickListener {
            val intent = Intent(this, ResetPasswordActivity::class.java)
            startActivity(intent)
        }

        binding.loginBtn.setOnClickListener {
            val username = binding.usernameInput.text.toString()
            val password = binding.passwordInput.text.toString()

            binding.progressBar.visibility = View.VISIBLE
            binding.darkOverlay.visibility = View.VISIBLE

            viewModel.loginUser(username, password)
        }

        viewModel.authState.observe(this) { state ->
            binding.progressBar.visibility = View.GONE
            binding.darkOverlay.visibility = View.GONE

            when (state) {
                is AuthViewModel.AuthState.Success -> {
                    Helper().showToast(this, state.message)
                    val intent = Intent(this, AppActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
                is AuthViewModel.AuthState.Error -> {
                    Helper().showToast(this, state.error)
                }

                AuthViewModel.AuthState.None -> TODO()
            }
        }
    }
}
