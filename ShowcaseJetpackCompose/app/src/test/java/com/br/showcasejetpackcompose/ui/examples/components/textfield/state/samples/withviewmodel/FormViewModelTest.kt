package com.br.showcasejetpackcompose.ui.examples.components.textfield.state.samples.withviewmodel

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshots.Snapshot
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FormViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: FormViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = FormViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state - name is invalid`() = runTest {
        assertFalse(viewModel.isValidName)
    }

    @Test
    fun `when name is blank - name is invalid`() = runTest {
        viewModel.nameState.setTextAndPlaceCursorAtEnd("")
        Snapshot.sendApplyNotifications()
        advanceUntilIdle()
        assertFalse(viewModel.isValidName)
    }

    @Test
    fun `when name is too short - name is invalid`() = runTest {
        viewModel.nameState.setTextAndPlaceCursorAtEnd("Ab")
        Snapshot.sendApplyNotifications()
        advanceUntilIdle()
        assertFalse(viewModel.isValidName)
    }

    @Test
    fun `when name is long enough - name is valid`() = runTest {
        viewModel.nameState.setTextAndPlaceCursorAtEnd("Abc")
        Snapshot.sendApplyNotifications()
        advanceUntilIdle()
        assertTrue(viewModel.isValidName)
    }

    @Test
    fun `cleanFieldName - should clear the text`() = runTest {
        viewModel.nameState.setTextAndPlaceCursorAtEnd("Some Name")
        Snapshot.sendApplyNotifications()
        advanceUntilIdle()
        assertTrue(viewModel.isValidName)

        viewModel.cleanFieldName()
        Snapshot.sendApplyNotifications()
        advanceUntilIdle()

        assertFalse(viewModel.isValidName)
        assertEquals("", viewModel.nameState.text.toString())
    }
}
