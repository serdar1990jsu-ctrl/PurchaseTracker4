package com.purchasetracker.util.camera

import android.app.Activity
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import com.purchasetracker.PurchaseTrackerApplication
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CameraManager(private val context: Context) {

    private var currentPhotoUri: Uri? = null
    private var currentPhotoFile: File? = null

    fun createImageFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "RECEIPT_${timeStamp}_"
        val storageDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
            ?: context.filesDir
        return File.createTempFile(fileName, ".jpg", storageDir)
    }

    fun dispatchTakePictureIntent(): Uri {
        val photoFile = createImageFile()
        currentPhotoFile = photoFile

        val authority = "${context.packageName}.fileprovider"
        currentPhotoUri = FileProvider.getUriForFile(context, authority, photoFile)

        return currentPhotoUri!!
    }

    fun getCurrentPhotoUri(): Uri? = currentPhotoUri

    fun getCurrentPhotoFile(): File? = currentPhotoFile

    fun clearCurrentPhoto() {
        currentPhotoUri = null
        currentPhotoFile = null
    }

    // For ActivityResultLauncher
    fun prepareTakePhoto(): Pair<Intent, Uri> {
        val photoFile = createImageFile()
        currentPhotoFile = photoFile

        val authority = "${context.packageName}.fileprovider"
        currentPhotoUri = FileProvider.getUriForFile(context, authority, photoFile)

        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
            putExtra(MediaStore.EXTRA_OUTPUT, currentPhotoUri)
            addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }

        return Pair(intent, currentPhotoUri!!)
    }

    fun preparePickFromGallery(): Intent {
        return Intent(Intent.ACTION_PICK).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
        }
    }

    companion object {
        fun createInstance(context: Context): CameraManager {
            return CameraManager(context)
        }
    }
}

// Extension function for Activity to use camera
fun Activity.rememberCameraManager(): CameraManager {
    return CameraManager(this)
}