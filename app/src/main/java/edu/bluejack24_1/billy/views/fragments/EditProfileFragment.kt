package edu.bluejack24_1.billy.views.fragments

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.ActivityResultCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.activityViewModels
import com.google.firebase.Firebase
import com.google.firebase.storage.storage
import edu.bluejack24_1.billy.GlideApp
import edu.bluejack24_1.billy.databinding.FragmentEditProfileBinding
import edu.bluejack24_1.billy.utils.Helper
import edu.bluejack24_1.billy.viewmodels.AppViewModel
import edu.bluejack24_1.billy.viewmodels.AuthViewModel

class EditProfileFragment : Fragment() {
    private lateinit var binding: FragmentEditProfileBinding
    private val authViewModel: AuthViewModel by activityViewModels()
    private val appViewModel: AppViewModel by activityViewModels()
    private lateinit var resultLauncher: ActivityResultLauncher<Intent>
    private var uploadedImage: Uri? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        authViewModel.authUser.observe(viewLifecycleOwner) { userResponse ->
            binding.usernameInput.setText(userResponse.data?.username)
            binding.emailTextbox.setText(userResponse.data?.email)

            if (userResponse.data?.imageUrl != null) {
                binding.profileImagePlaceholder.visibility = View.GONE
                binding.profileImage.visibility = View.VISIBLE

                val storageReference =
                    Firebase.storage.reference.child(userResponse.data?.imageUrl!!)
                GlideApp.with(this).load(storageReference).into(binding.profileImage)
            }
        }

        authViewModel.authState.observe(viewLifecycleOwner) { state ->
            // dismiss overlay?
            when (state) {
                is AuthViewModel.AuthState.Success -> {
                    Helper().showToast(requireActivity(), state.message)
                    parentFragmentManager.popBackStack()
                    authViewModel.clearAuthState()
                }
                is AuthViewModel.AuthState.Error -> {
                    Helper().showToast(requireActivity(), state.error)
                    authViewModel.clearAuthState()
                }
                else -> {}
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentEditProfileBinding.inflate(inflater, container, false)

        resultLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult(),
            ActivityResultCallback { result ->
                try {
                    binding.profileImagePlaceholder.visibility = View.GONE
                    binding.profileImage.visibility = View.VISIBLE

                    val imageUri = result.data?.data
                    binding.profileImage.setImageURI(imageUri)
                    uploadedImage = imageUri
                } catch (e: Exception) {
                    Helper().showToast(requireActivity(), "Error picking image: ${e.message}")
                }
            }
        )

        binding.backBtn.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        binding.imageInput.setOnClickListener {
            resultLauncher.launch(Intent(MediaStore.ACTION_PICK_IMAGES))
        }

        binding.saveBtn.setOnClickListener {
            // display overlay?
            authViewModel.updateProfile(binding.usernameInput.text.toString(), uploadedImage, requireContext().contentResolver)
        }

        return binding.root
    }
}