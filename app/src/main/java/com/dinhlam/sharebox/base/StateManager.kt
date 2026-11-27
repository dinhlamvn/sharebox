package com.dinhlam.sharebox.base

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.reflect.KClass

interface State

interface UpdateStateEvent

abstract class UpdateStateHandler<S : State> {
    abstract val eventHandlers: Map<KClass<out UpdateStateEvent>, (S, UpdateStateEvent) -> S>

    fun handle(state: S, event: UpdateStateEvent): S {
        val handler = eventHandlers[event::class]
            ?: error("No event handler for this event $event")
        return handler(state, event)
    }
}

interface StateManager<S : State> {
    val currentState: S
    val state: StateFlow<S>

    fun set(event: UpdateStateEvent)

    fun reduce(reducer: S.() -> S)

    fun get(block: (S) -> Unit)

    fun close()
}

class StateManagerReal<S : State>(
    initState: S,
    private val eventHandler: UpdateStateHandler<S>? = null,
) : StateManager<S> {
    private val stateFlow = MutableStateFlow(initState)
    private val operations = Channel<() -> Unit>(Channel.UNLIMITED)
    private val scope = CoroutineScope(Dispatchers.Default)

    override val state: StateFlow<S> = stateFlow

    override val currentState: S
        get() = stateFlow.value

    init {
        scope.launch {
            for (operation in operations) operation()
        }
    }

    override fun set(event: UpdateStateEvent) {
        val handler = checkNotNull(eventHandler)
        reduce { handler.handle(this, event) }
    }

    override fun reduce(reducer: S.() -> S) {
        operations.trySend { stateFlow.value = currentState.reducer() }
    }

    override fun get(block: (S) -> Unit) {
        operations.trySend { block(currentState) }
    }

    override fun close() {
        operations.cancel()
        scope.cancel()
    }
}
