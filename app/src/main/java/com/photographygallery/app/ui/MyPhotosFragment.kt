package com.photographygallery.app.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration
import com.photographygallery.app.data.FirebaseRepository
import com.photographygallery.app.data.PhotoPost
import com.photographygallery.app.databinding.FragmentMyPhotosBinding
import com.photographygallery.app.util.ImageCodec
import com.photographygallery.app.util.show
import com.photographygallery.app.util.textValue

/** Editing happens in the top panel of this page, never on a separate screen. */
class MyPhotosFragment : Fragment() {
    private var _binding: FragmentMyPhotosBinding? = null
    private val binding get() = _binding!!
    private val repository = FirebaseRepository()
    private val adapter = PhotoAdapter(::openEditor)
    private var listener: ListenerRegistration? = null
    private var editingPhoto: PhotoPost? = null
    private var replacementPhoto: Uri? = null

    private val imagePicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            persistReadPermission(it)
            replacementPhoto = it
            binding.editPhotoPreview.setImageURI(it)
            binding.editPhotoHint.text = "New photo selected"
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMyPhotosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.photosList.layoutManager = LinearLayoutManager(requireContext())
        binding.photosList.adapter = adapter
        binding.changePhotoButton.setOnClickListener { imagePicker.launch(arrayOf("image/*")) }
        binding.saveButton.setOnClickListener { saveChanges() }
        binding.deleteButton.setOnClickListener { confirmDelete() }
        binding.cancelEditButton.setOnClickListener { closeEditor() }
        startListening()
    }

    private fun startListening() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        listener?.remove()
        binding.progress.show(true)
        listener = repository.listenToMyPhotos(uid,
            onChanged = { photos ->
                if (!isAdded) return@listenToMyPhotos
                binding.progress.show(false)
                adapter.submitList(photos)
                binding.emptyMessage.show(photos.isEmpty())
            },
            onError = { error ->
                if (!isAdded) return@listenToMyPhotos
                binding.progress.show(false)
                binding.errorMessage.text = error.localizedMessage ?: "Could not load your photos."
                binding.errorMessage.show(true)
            }
        )
    }

    private fun openEditor(photo: PhotoPost) = with(binding) {
        editingPhoto = photo
        replacementPhoto = null
        editPanel.show(true)
        editPhotoTitleInput.editText?.setText(photo.photoTitle)
        editCategoryInput.editText?.setText(photo.category)
        editDescriptionInput.editText?.setText(photo.description)
        editRatingBar.rating = photo.rating.toFloat()
        ImageCodec.loadDataUri(editPhotoPreview, photo.photoBase64)
        editPhotoHint.text = "Keep current photo or choose a replacement"
        editPanel.requestFocus()
        scrollContainer.smoothScrollTo(0, 0)
    }

    private fun saveChanges() {
        val photo = editingPhoto ?: return
        val title = binding.editPhotoTitleInput.textValue()
        val category = binding.editCategoryInput.textValue()
        val description = binding.editDescriptionInput.textValue()
        val rating = binding.editRatingBar.rating.toLong()
        listOf(binding.editPhotoTitleInput, binding.editCategoryInput, binding.editDescriptionInput).forEach { it.error = null }
        when {
            title.length !in 2..60 -> binding.editPhotoTitleInput.error = "Use 2–60 characters."
            category.length !in 2..30 -> binding.editCategoryInput.error = "Use 2–30 characters."
            rating !in 1L..5L -> binding.editRatingHint.text = "Choose a rating from 1 to 5."
            description.length !in 10..1024 -> binding.editDescriptionInput.error = "Description must be 10–1024 characters."
            else -> {
                setLoading(true)
                val imageResult = replacementPhoto?.let { ImageCodec.toSmallDataUri(requireContext(), it) }
                    ?: Result.success(photo.photoBase64)
                imageResult.onSuccess { image ->
                    repository.updatePhoto(photo, title, category, rating, description, image) { result ->
                        if (!isAdded) return@updatePhoto
                        setLoading(false)
                        result.onSuccess { closeEditor() }
                            .onFailure { showEditError(it.localizedMessage ?: "Could not save your changes.") }
                    }
                }.onFailure {
                    setLoading(false)
                    showEditError(it.localizedMessage ?: "Could not prepare this image.")
                }
            }
        }
    }

    private fun confirmDelete() {
        val photo = editingPhoto ?: return
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete photo?")
            .setMessage("This will permanently remove this photo and its description.")
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton("Delete") { _, _ ->
                setLoading(true)
                repository.deletePhoto(photo.id) { result ->
                    if (!isAdded) return@deletePhoto
                    setLoading(false)
                    result.onSuccess { closeEditor() }
                        .onFailure { showEditError(it.localizedMessage ?: "Could not delete this photo.") }
                }
            }.show()
    }

    private fun showEditError(message: String) {
        binding.editMessage.text = message
        binding.editMessage.show(true)
    }

    private fun closeEditor() = with(binding) {
        editingPhoto = null
        replacementPhoto = null
        editPanel.show(false)
        editMessage.show(false)
    }

    private fun setLoading(loading: Boolean) {
        binding.saveButton.isEnabled = !loading
        binding.deleteButton.isEnabled = !loading
        binding.changePhotoButton.isEnabled = !loading
        binding.progress.show(loading)
        if (loading) binding.editMessage.show(false)
    }

    override fun onStop() {
        listener?.remove()
        listener = null
        super.onStop()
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
