package edu.bluejack24_1.billy.views.activities

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import edu.bluejack24_1.billy.R
import edu.bluejack24_1.billy.utils.Helper
import edu.bluejack24_1.billy.viewmodels.AuthViewModel
import java.util.concurrent.Executor

class SplashActivity : AppCompatActivity() {
    private val viewModel: AuthViewModel by viewModels()
    private lateinit var executor: Executor

    private lateinit var biometricPrompt: BiometricPrompt
    private lateinit var promptInfo: BiometricPrompt.PromptInfo

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        executor = ContextCompat.getMainExecutor(this)

        Handler(Looper.getMainLooper()).postDelayed({
            viewModel.authUser.observe(this) { userResponse ->
                if (userResponse.data == null) {
                    navigateToOnboarding()
                    return@observe
                }
                viewModel.isBiometricEnabled.observe(this) { res ->
                    if (res.data == true&&viewModel.checkBiometricAvailability(BiometricManager.from(this))) {
                            viewModel.setupBiometricPrompt(executor, this)
                            viewModel.showBiometricPrompt()
                    }else{
                        navigateToApp()
                    }
                }
            }
        }, 1000)


//        viewModel.authUser.observe(this) { userResponse ->
//            Handler(Looper.getMainLooper()).postDelayed({
//                if (userResponse.data == null) {
//                    navigateToOnboarding()
//                } else {
//                    if (viewModel.checkBiometricAvailability(BiometricManager.from(this))) {
//                        viewModel.setupBiometricPrompt(executor, this)
//                        viewModel.showBiometricPrompt()
//                    } else {
//                        navigateToApp()
//                    }
//                }
//            }, 1000)
//        }

        viewModel.biometricAuthState.observe(this) { biometricState ->
            when (biometricState) {
                is AuthViewModel.AuthState.Success -> {
                    Helper().showToast(this, biometricState.message)
                    navigateToApp()
                }

                is AuthViewModel.AuthState.Error -> {
                    Helper().showToast(this, biometricState.error)
                    navigateToOnboarding()
                }

                AuthViewModel.AuthState.None -> TODO()
            }
        }
    }

    private fun navigateToOnboarding() {
        val intent = Intent(this, OnboardingActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
//        viewModel.authUser.observe(this) { userResponse ->
//            Handler(Looper.getMainLooper()).postDelayed({
//                if (userResponse.data == null) {
//                    val intent = Intent(this, OnboardingActivity::class.java)
//                    startActivity(intent)
//                    finish()
//                } else {
//                    if (isBiometricAvailable()) {
//                        showBiometricPrompt()
//                    } else {
//                        navigateToApp()
//                    }
//                }
//            }, 1000)
//        }
    }

//    private fun isBiometricAvailable(): Boolean {
//        val biometricManager = BiometricManager.from(this)
//        return biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) ==
//                BiometricManager.BIOMETRIC_SUCCESS
//    }

//    private fun showBiometricPrompt() {
//        executor = ContextCompat.getMainExecutor(this)
//        biometricPrompt = BiometricPrompt(this, executor,
//            object : BiometricPrompt.AuthenticationCallback() {
//                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
//                    super.onAuthenticationError(errorCode, errString)
//                    Helper().showToast(applicationContext, "Authentication Failed: $errString")
//                    navigateToOnboarding()
//                }
//
//                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
//                    super.onAuthenticationSucceeded(result)
//                    Helper().showToast(applicationContext, "Login Succeeded")
//                    navigateToApp()
//                }
//
//                override fun onAuthenticationFailed() {
//                    super.onAuthenticationFailed()
//                    Helper().showToast(applicationContext, "Authentication Failed")
//                    navigateToOnboarding()
//                }
//            })
//
//        promptInfo = BiometricPrompt.PromptInfo.Builder()
//            .setTitle("Biometric login for Billy")
//            .setSubtitle("Place your finger here")
//            .setNegativeButtonText("Use account password")
//            .build()
//
//        biometricPrompt.authenticate(promptInfo)
//    }

    private fun navigateToApp() {
        val intent = Intent(this, AppActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
