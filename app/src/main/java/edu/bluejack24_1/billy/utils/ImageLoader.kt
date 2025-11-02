package edu.bluejack24_1.billy.utils

import android.widget.ImageView
import androidx.databinding.BindingAdapter
import com.bumptech.glide.Glide
import com.google.firebase.Firebase
import com.google.firebase.storage.storage
import edu.bluejack24_1.billy.GlideApp
import edu.bluejack24_1.billy.R

@BindingAdapter("imageUrl")
fun loadImage(imageView: ImageView, url:String?){
    if (url.isNullOrEmpty()) {
        imageView.setImageResource(R.drawable.billy_logo_no_background)
    } else {
        val storageReference = Firebase.storage.reference.child(url)
        GlideApp
            .with(imageView.context)
            .load(storageReference)
            .placeholder(R.drawable.billy_logo_no_background)
            .error(R.drawable.billy_logo_no_background)
            .into(imageView)
    }
}