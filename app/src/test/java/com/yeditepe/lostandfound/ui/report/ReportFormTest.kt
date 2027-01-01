package com.yeditepe.lostandfound.ui.report

import com.yeditepe.lostandfound.data.SampleData
import com.yeditepe.lostandfound.model.Category
import com.yeditepe.lostandfound.model.ItemStatus
import com.yeditepe.lostandfound.model.Location
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Tests the validation rules of the report form.
 * No emulator needed; runs on the computer in seconds.
 */
class ReportFormValidationTest {

    /** A VALID form by default; each test breaks exactly one field. */
    private fun validate(
        title: String = "Graphing calculator",
        category: Category? = SampleData.categories.first(),
        location: Location? = SampleData.locations.first(),
        description: String = "",
        photoCount: Int = 1
    ) = validateReportForm(title, category, location, description, photoCount)

    @Test
    fun validForm_hasNoErrors() {
        assertTrue(validate().isValid)
    }

    @Test
    fun noPhoto_isRejected() {
        val errors = validate(photoCount = 0)
        assertFalse(errors.isValid)
        assertEquals("Add at least one photo.", errors.photos)
    }

    @Test
    fun blankTitle_isRequired() {
        val errors = validate(title = "   ")
        assertFalse(errors.isValid)
        assertEquals("Write a title.", errors.title)
    }

    @Test
    fun oneLetterTitle_isTooShort() {
        assertEquals("Enter at least 2 characters.", validate(title = "a").title)
    }

    @Test
    fun missingCategory_isRejected() {
        assertEquals("Select a category.", validate(category = null).category)
    }

    @Test
    fun missingBuilding_isRejected() {
        assertEquals("Select a building.", validate(location = null).location)
    }

    @Test
    fun descriptionOver500Characters_isRejected() {
        assertNotNull(validate(description = "x".repeat(501)).description)
    }
}

/**
 * Tests ReportViewModel's behaviour:
 * photo limit, invalid submit and valid submit (loading -> success).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ReportViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        // The ViewModel's background work (viewModelScope) runs on this test dispatcher
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun fillValidForm(viewModel: ReportViewModel) {
        viewModel.onTitleChange("Graphing calculator")
        viewModel.onCategoryChange(SampleData.categories.first())
        viewModel.onLocationChange(SampleData.locations.first())
    }

    @Test
    fun cannotAddMoreThanMaxPhotos() {
        val viewModel = ReportViewModel()
        repeat(MAX_PHOTOS + 2) { i -> viewModel.onPhotoAdded("file:///photo$i.jpg") }
        assertEquals(MAX_PHOTOS, viewModel.form.photoUris.size)
    }

    @Test
    fun removePhoto_removesOnlyThatPhoto() {
        val viewModel = ReportViewModel()
        viewModel.onPhotoAdded("file:///a.jpg")
        viewModel.onPhotoAdded("file:///b.jpg")
        viewModel.onPhotoRemoved("file:///a.jpg")
        assertEquals(listOf("file:///b.jpg"), viewModel.form.photoUris)
    }

    @Test
    fun submitWithEmptyForm_showsErrors_andDoesNotSave() {
        val viewModel = ReportViewModel()
        viewModel.submit(ItemType.FOUND)
        assertTrue(viewModel.form.showErrors)
        assertEquals(SubmitStatus.Idle, viewModel.submitStatus)
    }

    @Test
    fun submitWithoutPhoto_showsError_andDoesNotSave() {
        val viewModel = ReportViewModel()
        fillValidForm(viewModel)          // everything filled in, but no photo
        viewModel.submit(ItemType.FOUND)
        assertTrue(viewModel.form.showErrors)
        assertEquals(SubmitStatus.Idle, viewModel.submitStatus)
    }

    @Test
    fun submitWithValidForm_goesLoadingThenSuccess_andClearsForm() = runTest(testDispatcher) {
        val viewModel = ReportViewModel()
        fillValidForm(viewModel)
        viewModel.onPhotoAdded("file:///photo.jpg")

        viewModel.submit(ItemType.FOUND)
        assertEquals(SubmitStatus.Loading, viewModel.submitStatus)

        advanceUntilIdle()   // Wait for the save to finish

        val status = viewModel.submitStatus
        assertTrue(status is SubmitStatus.Success)
        val item = (status as SubmitStatus.Success).item
        assertEquals("Graphing calculator", item.title)
        assertEquals(SampleData.categories.first(), item.category)
        assertEquals(SampleData.locations.first(), item.location)
        assertEquals(ItemStatus.FOUND, item.status)
        assertEquals(1, item.imageUrls.size)
        assertTrue(item.isCurrentUserOwner)                  // the poster is the current user
        assertTrue(item.createdAtEpochMs > 0)                // date set automatically: now

        // The form must be cleared
        assertEquals("", viewModel.form.title)
        assertFalse(viewModel.form.showErrors)
        assertTrue(viewModel.form.photoUris.isEmpty())
    }
}
