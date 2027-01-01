package com.yeditepe.lostandfound.ui.report

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yeditepe.lostandfound.model.Category
import com.yeditepe.lostandfound.model.Item
import com.yeditepe.lostandfound.model.ItemStatus
import com.yeditepe.lostandfound.model.Location
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID

/** Maximum number of photos per listing. */
const val MAX_PHOTOS = 3

/** Which form is open: "I found something" or "I lost something" (only FOUND is used for now). */
enum class ItemType { LOST, FOUND }

/** Shown as the poster until the login screens (Developer 1) provide the real user. */
const val CURRENT_USER_NAME = "You"
const val CURRENT_USER_INITIALS = "YO"

/**
 * Current values of all form fields.
 * The screen only READS this; to change it, it calls the ViewModel's functions.
 */
data class ReportFormState(
    val title: String = "",
    val category: Category? = null,
    val location: Location? = null,
    val description: String = "",
    val photoUris: List<String> = emptyList(),
    val showErrors: Boolean = false   // Errors are shown after the first "Publish" attempt
)

/** State of the save operation: idle / saving / success / error. */
sealed interface SubmitStatus {
    data object Idle : SubmitStatus
    data object Loading : SubmitStatus
    data class Success(val item: Item) : SubmitStatus
    data class Error(val message: String) : SubmitStatus
}

/**
 * ViewModel of the report form (MVVM).
 *
 * - Holds the form data (ReportFormState) and the save state (SubmitStatus).
 * - Nothing is lost on screen rotation, because the ViewModel outlives the screen.
 * - Validation and Item creation happen here; the screen only displays.
 */
class ReportViewModel : ViewModel() {

    var form by mutableStateOf(emptyForm())
        private set

    var submitStatus by mutableStateOf<SubmitStatus>(SubmitStatus.Idle)
        private set

    // --- Field changes (called by the screen) ---

    fun onTitleChange(value: String) { form = form.copy(title = value) }
    fun onCategoryChange(value: Category) { form = form.copy(category = value) }
    fun onLocationChange(value: Location) { form = form.copy(location = value) }
    fun onDescriptionChange(value: String) { form = form.copy(description = value) }

    fun onPhotoAdded(uri: String) {
        if (form.photoUris.size < MAX_PHOTOS) {
            form = form.copy(photoUris = form.photoUris + uri)
        }
    }

    fun onPhotoRemoved(uri: String) {
        form = form.copy(photoUris = form.photoUris - uri)
    }

    // --- Saving ---

    fun submit(type: ItemType) {
        if (submitStatus is SubmitStatus.Loading) return   // Ignore a second tap while saving

        form = form.copy(showErrors = true)
        val errors = validateReportForm(
            form.title, form.category, form.location, form.description,
            photoCount = form.photoUris.size
        )
        if (!errors.isValid) return

        // The app's shared Item model (model/Item.kt)
        val item = Item(
            id = UUID.randomUUID().toString(),
            title = form.title.trim(),
            description = form.description.trim(),
            status = if (type == ItemType.LOST) ItemStatus.LOST else ItemStatus.FOUND,
            category = form.category!!,      // cannot be null once validated
            location = form.location!!,      // cannot be null once validated
            imageUrls = form.photoUris,      // file:// URIs in the app's own storage
            ownerName = CURRENT_USER_NAME,
            ownerInitials = CURRENT_USER_INITIALS,
            isCurrentUserOwner = true,
            postedAgo = "Just now",
            replyCount = 0,
            createdAtEpochMs = System.currentTimeMillis() // no date field in the design: listing date = now
        )

        submitStatus = SubmitStatus.Loading
        viewModelScope.launch {
            try {
                saveItem(item)
                form = emptyForm()                      // Clear the form
                submitStatus = SubmitStatus.Success(item)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                submitStatus = SubmitStatus.Error(e.message ?: "Something went wrong. Please try again.")
            }
        }
    }

    /** An empty form. */
    private fun emptyForm() = ReportFormState()

    /** Called by the screen after it has handled the success state. */
    fun onSubmitStatusShown() {
        submitStatus = SubmitStatus.Idle
    }

    /**
     * TEMPORARY: simulates saving.
     * The real save will call Developer 4's repository here once it exists.
     */
    private suspend fun saveItem(item: Item) {
        delay(800)
    }
}
