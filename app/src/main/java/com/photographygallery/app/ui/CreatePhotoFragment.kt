package com.photographygallery.app.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.photographygallery.app.data.FirebaseRepository
import com.photographygallery.app.databinding.FragmentCreatePhotoBinding
import com.photographygallery.app.util.ImageCodec
import com.photographygallery.app.util.show
import com.photographygallery.app.util.textValue

class CreatePhotoFragment : Fragment() {
    private var _binding: FragmentCreatePhotoBinding? = null
    private val binding get() = _binding!!
    private val repository = FirebaseRepository()
    private var selectedPhoto: Uri? = null

    private val photoPicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            persistReadPermission(it)
            selectedPhoto = it
            binding.photoPreview.setImageURI(it)
            binding.photoHint.text = "Photo selected"
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCreatePhotoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.choosePhotoButton.setOnClickListener { photoPicker.launch(arrayOf("image/*")) }
        binding.postButton.setOnClickListener { postPhoto() }
    }

    private fun postPhoto() {
        val title = binding.photoTitleInput.textValue()
        val category = binding.categoryInput.textValue()
        val description = binding.descriptionInput.textValue()
        val rating = binding.ratingBar.rating.toLong()
        listOf(binding.photoTitleInput, binding.categoryInput, binding.descriptionInput).forEach { it.error = null }
        when {
            title.length !in 2..60 -> binding.photoTitleInput.error = "Use 2–60 characters."
            category.length !in 2..30 -> binding.categoryInput.error = "Use 2–30 characters."
            rating !in 1L..5L -> binding.ratingHint.text = "Choose a rating from 1 to 5."
            description.length !in 10..1024 -> binding.descriptionInput.error = "Description must be 10–1024 characters."
            selectedPhoto == null -> binding.message.apply { text = "Choose one photo first."; show(true) }
            else -> {
                setLoading(true)
                ImageCodec.toSmallDataUri(requireContext(), selectedPhoto!!)
                    .onSuccess { photoData ->
                        repository.addPhoto(title, category, rating, description, photoData) { result ->
                            if (!isAdded) return@addPhoto
                            setLoading(false)
                            result.onSuccess {
                                binding.message.text = "Photo posted!"
                                binding.message.show(true)
                                clearForm()
                                findNavController().popBackStack()
                            }.onFailure { error ->
                                binding.message.text = error.localizedMessage ?: "Could not post your photo."
                                binding.message.show(true)
                            }
                        }
                    }
                    .onFailure { error ->
                        setLoading(false)
                        binding.message.text = error.localizedMessage ?: "Could not prepare this image."
                        binding.message.show(true)
                    }
            }
        }
    }

    private fun clearForm() = with(binding) {
        photoTitleInput.editText?.text?.clear()
        categoryInput.editText?.text?.clear()
        descriptionInput.editText?.text?.clear()
        ratingBar.rating = 0f
        selectedPhoto = null
        photoPreview.setImageResource(android.R.drawable.ic_menu_report_image)
        photoHint.text = "One photo is required"
    }

    private fun setLoading(loading: Boolean) {
        binding.postButton.isEnabled = !loading
        binding.choosePhotoButton.isEnabled = !loading
        binding.progress.show(loading)
        if (loading) binding.message.show(false)
    }

    private fun persistReadPermission(uri: Uri) {
        try {
            requireContext().contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: SecurityException) {
            // Some providers do not support persistence; the immediate read permission still works.
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
