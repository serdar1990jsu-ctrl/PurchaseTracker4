package com.purchasetracker.util.permission

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment

class PermissionUtils {

    companion object {
        private val CAMERA_PERMISSIONS = arrayOf(
            Manifest.permission.CAMERA
        )

        private val STORAGE_PERMISSIONS = if (android.os.Build.VERSION.SDK_INT >= 33) {
            arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES
            )
        } else {
            arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
        }

        fun hasCameraPermission(context: Activity): Boolean {
            return CAMERA_PERMISSIONS.all { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }
        }

        fun hasStoragePermission(context: Activity): Boolean {
            return STORAGE_PERMISSIONS.all { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }
        }

        fun hasAllPermissions(context: Activity): Boolean {
            return hasCameraPermission(context) && hasStoragePermission(context)
        }
    }
}

// Extension functions for Activity/Fragment
fun Activity.requestCameraPermissionLauncher(): ActivityResultLauncher<Array<String>> {
    return registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
        // Handle result in calling code
    }
}

fun Activity.requestStoragePermissionLauncher(): ActivityResultLauncher<Array<String>> {
    return registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
        // Handle result in calling code
    }
}

fun Fragment.requestCameraPermissionLauncher(): ActivityResultLauncher<Array<String>> {
    return registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
        // Handle result in calling code
    }
}

fun Fragment.requestStoragePermissionLauncher(): ActivityResultLauncher<Array<String>> {
    return registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
        // Handle result in calling code
    }
}