package edu.bluejack24_1.billy.views.fragments

import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.fragment.app.activityViewModels
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.storage.storage
import edu.bluejack24_1.billy.GlideApp
import edu.bluejack24_1.billy.R
import edu.bluejack24_1.billy.databinding.FragmentProfileBinding
import edu.bluejack24_1.billy.utils.Helper
import edu.bluejack24_1.billy.viewmodels.AppViewModel
import edu.bluejack24_1.billy.viewmodels.AuthViewModel
import edu.bluejack24_1.billy.views.activities.LoginActivity
import edu.bluejack24_1.billy.views.activities.ResetPasswordActivity
import java.util.Locale


class ProfileFragment : Fragment() {
    private lateinit var binding: FragmentProfileBinding
    private val languages = arrayOf("Select", "English", "Indonesia")
    private lateinit var adapterItems: ArrayAdapter<String>
    private val appViewModel: AppViewModel by activityViewModels()
    private val authViewModel: AuthViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentProfileBinding.inflate(inflater, container, false)

        adapterItems = ArrayAdapter(requireContext(), R.layout.list_item, languages);

        binding.autoCompleteText.setAdapter(adapterItems)
        binding.autoCompleteText.setText(languages[0], false)

        binding.autoCompleteText.setOnItemClickListener { adapterView, _, i, _ ->
            val item = adapterView.getItemAtPosition(i).toString()
            // set language?
        }

        binding.biometricToggle.setOnCheckedChangeListener { _, isChecked ->
            authViewModel.setBiometricEnabled(isChecked)
            Log.d("ProfileFragment", "Biometric toggle changed: $isChecked")
        }

        binding.editProfileBtn.setOnClickListener {
            Log.d("ProfileFragment", "Edit Profile button clicked")
            appViewModel.replaceFragment(requireActivity(), EditProfileFragment())
        }

        binding.resetPasswordLink.setOnClickListener {
            startActivity(Intent(requireActivity(), ResetPasswordActivity::class.java))
        }

        binding.friendsLink.setOnClickListener {
            appViewModel.binding.botNav.menu.findItem(R.id.menu_friends).isChecked = true
            appViewModel.replaceFragment(requireActivity(), FriendsFragment())
        }

        binding.logoutLink.setOnClickListener {
            Firebase.auth.signOut()
            startActivity(Intent(requireActivity(), LoginActivity::class.java))
            requireActivity().finish()
        }

        authViewModel.isBiometricEnabled.observe(requireActivity()) { response ->
            response.data?.let { isEnabled ->
                binding.biometricToggle.isChecked = isEnabled
            }
        }

        authViewModel.authUser.observe(requireActivity()) { userResponse ->
            println(userResponse.data?.username)
            binding.usernameText.text = userResponse.data?.username

            if (userResponse.data?.imageUrl != null) {
                binding.profileImagePlaceholder.visibility = View.GONE
                binding.profileImage.visibility = View.VISIBLE

                val storageReference =
                    Firebase.storage.reference.child(userResponse.data?.imageUrl!!)

                GlideApp.with(this).load(storageReference).into(binding.profileImage)
            }
        }

        fun setLocale(languageCode: String) {
            val localeList = LocaleListCompat.forLanguageTags(languageCode)
            AppCompatDelegate.setApplicationLocales(localeList)
            requireActivity().recreate()
        }

        binding.autoCompleteText.setOnItemClickListener { _, _, position, _ ->
            when (position) {
                1 -> setLocale("en")
                2 -> setLocale("id")
            }
        }


        return binding.root
    }
}