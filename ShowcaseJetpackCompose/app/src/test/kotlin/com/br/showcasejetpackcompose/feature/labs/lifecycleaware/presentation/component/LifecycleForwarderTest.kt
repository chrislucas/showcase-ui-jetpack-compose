package com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.component

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Lifecycle.Event.ON_CREATE
import androidx.lifecycle.Lifecycle.Event.ON_DESTROY
import androidx.lifecycle.Lifecycle.Event.ON_PAUSE
import androidx.lifecycle.Lifecycle.Event.ON_RESUME
import androidx.lifecycle.Lifecycle.Event.ON_START
import androidx.lifecycle.Lifecycle.Event.ON_STOP
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class LifecycleForwarderTest {

    private val owner = object : LifecycleOwner {
        val registry = LifecycleRegistry.createUnsafe(this)
        override val lifecycle: Lifecycle get() = registry
    }
    private val events = mutableListOf<Lifecycle.Event>()
    private val forwarder = LifecycleForwarder { events += it }

    @Test
    fun stateOrder_destroyedIsTheLowest() {
        assertEquals(
            listOf("DESTROYED", "INITIALIZED", "CREATED", "STARTED", "RESUMED"),
            Lifecycle.State.entries.map { it.name },
        )
        assertFalse(Lifecycle.State.DESTROYED.isAtLeast(Lifecycle.State.CREATED))
    }

    @Test
    fun leavingTheScreenWhileResumed_goesDownInOrder_onlyOnce() {
        owner.registry.currentState = Lifecycle.State.RESUMED
        owner.registry.addObserver(forwarder)

        forwarder.release()
        forwarder.release()

        assertEquals(listOf(ON_CREATE, ON_START, ON_RESUME, ON_PAUSE, ON_STOP, ON_DESTROY), events)
    }

    @Test
    fun destroyedByTheOwner_releaseDoesNotDestroyAgain() {
        owner.registry.currentState = Lifecycle.State.RESUMED
        owner.registry.addObserver(forwarder)

        owner.registry.currentState = Lifecycle.State.DESTROYED
        forwarder.release()

        assertEquals(1, events.count { it == ON_DESTROY })
    }
}
