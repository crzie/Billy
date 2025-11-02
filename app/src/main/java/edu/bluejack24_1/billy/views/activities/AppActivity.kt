package edu.bluejack24_1.billy.views.activities

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import edu.bluejack24_1.billy.R
import edu.bluejack24_1.billy.databinding.ActivityAppBinding
import edu.bluejack24_1.billy.databinding.ActivityMainBinding
import edu.bluejack24_1.billy.viewmodels.AppViewModel
import edu.bluejack24_1.billy.viewmodels.AuthViewModel
import edu.bluejack24_1.billy.views.fragments.AddSubscriptionFragment
import edu.bluejack24_1.billy.views.fragments.FriendsFragment
import edu.bluejack24_1.billy.views.fragments.HomeFragment
import edu.bluejack24_1.billy.views.fragments.ProfileFragment
import edu.bluejack24_1.billy.views.fragments.SelectServiceFragment
import edu.bluejack24_1.billy.views.fragments.SubscriptionDetailFragment
import edu.bluejack24_1.billy.views.fragments.SubscriptionsFragment

class AppActivity : AppCompatActivity() {
//    private lateinit var binding: ActivityAppBinding
    private val appViewModel: AppViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        binding = ActivityAppBinding.inflate(layoutInflater)
//        setContentView(binding.root)
        appViewModel.binding = ActivityAppBinding.inflate(layoutInflater)
        val binding = appViewModel.binding

        setContentView(binding.root)
        replaceFragment(HomeFragment())

        binding.fab.setOnClickListener{
            clearBackStack()
            replaceFragment(SelectServiceFragment())
        }

        binding.botNav.setOnItemSelectedListener {
            when(it.itemId){
                R.id.menu_home -> {
                    binding.botNav.menu.findItem(R.id.menu_home).isChecked = true
                    clearBackStack()
                    replaceFragment(HomeFragment())
                }
                R.id.menu_subscriptions -> {
                    binding.botNav.menu.findItem(R.id.menu_subscriptions).isChecked = true
                    clearBackStack()
                    replaceFragment(SubscriptionsFragment())
                }
                R.id.menu_friends -> {
                    binding.botNav.menu.findItem(R.id.menu_friends).isChecked = true
                    clearBackStack()
                    replaceFragment(FriendsFragment())
                }
                R.id.menu_profile -> {
                    binding.botNav.menu.findItem(R.id.menu_profile).isChecked = true
                    clearBackStack()
                    replaceFragment(ProfileFragment())
                }
            }
            false
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (supportFragmentManager.backStackEntryCount > 1) {
                    supportFragmentManager.popBackStack()
                } else {
                    finish()
                }
            }
        })
    }

    private fun replaceFragment(fragment: Fragment){
        val fragmentTransaction = supportFragmentManager.beginTransaction()
        fragmentTransaction.replace(R.id.fragment_container, fragment)
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.commit()
    }

    private fun clearBackStack() {
        if (supportFragmentManager.backStackEntryCount > 0) {
            val first = supportFragmentManager.getBackStackEntryAt(0)
            supportFragmentManager.popBackStack(first.id, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        }
    }
}