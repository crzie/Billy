package edu.bluejack24_1.billy.viewmodels

import android.content.Context
import android.util.Log
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.ViewModel
import edu.bluejack24_1.billy.R
import edu.bluejack24_1.billy.databinding.ActivityAppBinding

class AppViewModel : ViewModel() {
    lateinit var binding: ActivityAppBinding

    fun replaceFragment(context: FragmentActivity, fragment: Fragment){
        Log.d("AppViewModel", "Replacing fragment with: ${fragment::class.java.simpleName}")
        val fragmentTransaction = context.supportFragmentManager.beginTransaction()
        fragmentTransaction.replace(R.id.fragment_container, fragment)
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.commit()
    }

    fun clearBackstack(manager: FragmentManager) {
        if (manager.backStackEntryCount > 0) {
            val first = manager.getBackStackEntryAt(0)
            manager.popBackStack(first.id, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        }
    }
}