package com.dinhlam.sharebox.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.reflect.KProperty1

abstract class BaseStateViewModel<S : State>(internal val managedState: StateManager<S>) :
    ViewModel() {

    constructor(initState: S) : this(StateManagerReal(initState))

    override fun onCleared() {
        managedState.close()
        super.onCleared()
    }

    interface BaseState : State

    val currentState: S get() = managedState.currentState

    protected fun setState(reduce: S.() -> S) {
        managedState.reduce(reduce)
    }

    interface BaseIntent

    private val _intentFlow = MutableSharedFlow<BaseIntent>()
    private val intentFlow: Flow<BaseIntent> = _intentFlow.asSharedFlow()

    init {
        doInBackground {
            launch {
                intentFlow.collectLatest(::processIntent)
            }
        }
    }

    fun sendIntent(intent: BaseIntent) = doInBackground {
        _intentFlow.emit(intent)
    }

    protected open suspend fun processIntent(intent: BaseIntent) {
        // No implemented yet
    }

    protected fun setState(event: UpdateStateEvent) {
        managedState.set(event)
    }

    protected fun getState(block: (S) -> Unit) {
        managedState.get(block)
    }

    protected fun <T> (suspend () -> T).executeEvent(
        dispatcher: CoroutineDispatcher? = null,
        onAsyncCallback: (AsyncLoad<T>) -> Unit
    ): Job {
        onAsyncCallback(AsyncLoad.Loading)
        return viewModelScope.launch(dispatcher ?: EmptyCoroutineContext) {
            try {
                val result = invoke()
                ensureActive()
                onAsyncCallback(AsyncLoad.Success(result))
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                onAsyncCallback(AsyncLoad.Failed(error))
            }
        }
    }

    protected fun <T> (suspend () -> T).execute(
        dispatcher: CoroutineDispatcher? = null,
        reducer: S.(AsyncLoad<T>) -> S
    ): Job = executeEvent(dispatcher) { result -> setState { reducer(result) } }

    protected fun <T> Deferred<T>.execute(
        dispatcher: CoroutineDispatcher? = null,
        reducer: S.(AsyncLoad<T>) -> S
    ): Job {
        return suspend { await() }.execute(dispatcher, reducer)
    }

    protected fun doInBackground(
        errorCatcher: ((Throwable) -> Unit)? = null, block: suspend CoroutineScope.() -> Unit
    ) = viewModelScope.launch(Dispatchers.IO) {
        try {
            block.invoke(this)
        } catch (e: Exception) {
            errorCatcher?.invoke(e)
        }
    }

    protected fun <T> onAsyncChange(
        property: KProperty1<S, AsyncLoad<T>>,
        onFail: (Throwable) -> Unit = {},
        onSuccess: (T) -> Unit
    ) = managedState.state
        .map { state -> Observer1(property.get(state)) }
        .distinctUntilChanged()
        .resolveObserver { observer ->
            if (observer.value is AsyncLoad.Success<T>) {
                onSuccess(observer.value.value)
            } else if (observer.value is AsyncLoad.Failed) {
                onFail(observer.value.error)
            }
        }

    protected fun <V> onChange(
        property: KProperty1<S, V>, block: (V) -> Unit
    ) {
        managedState.state.map {
            Observer1(property.get(it))
        }.distinctUntilChanged()
            .resolveObserver { observer ->
                block(observer.value)
            }
    }

    protected fun <V1, V2> onChange(
        property1: KProperty1<S, V1>,
        property2: KProperty1<S, V2>,
        block: (V1, V2) -> Unit
    ) {
        managedState.state.map { state -> Observer2(property1.get(state), property2.get(state)) }
            .distinctUntilChanged()
            .resolveObserver { observer ->
                block(observer.value1, observer.value2)
            }
    }

    protected fun <V1, V2, V3> onChange(
        property1: KProperty1<S, V1>,
        property2: KProperty1<S, V2>,
        property3: KProperty1<S, V3>,
        block: (V1, V2, V3) -> Unit
    ) {
        managedState.state.map { state ->
            Observer3(
                property1.get(state),
                property2.get(state),
                property3.get(state)
            )
        }.distinctUntilChanged()
            .resolveObserver { observer ->
                block(observer.value1, observer.value2, observer.value3)
            }
    }

    protected fun <V1, V2, V3, V4> onChange(
        property1: KProperty1<S, V1>,
        property2: KProperty1<S, V2>,
        property3: KProperty1<S, V3>,
        property4: KProperty1<S, V4>,
        block: (V1, V2, V3, V4) -> Unit
    ) {
        managedState.state.map { state ->
            Observer4(
                property1.get(state),
                property2.get(state),
                property3.get(state),
                property4.get(state)
            )
        }.distinctUntilChanged()
            .resolveObserver { observer ->
                block(observer.value1, observer.value2, observer.value3, observer.value4)
            }
    }

    protected fun <V1, V2, V3, V4, V5> onChange(
        property1: KProperty1<S, V1>,
        property2: KProperty1<S, V2>,
        property3: KProperty1<S, V3>,
        property4: KProperty1<S, V4>,
        property5: KProperty1<S, V5>,
        block: (V1, V2, V3, V4, V5) -> Unit
    ) {
        managedState.state.map { state ->
            Observer5(
                property1.get(state),
                property2.get(state),
                property3.get(state),
                property4.get(state),
                property5.get(state)
            )
        }.distinctUntilChanged()
            .resolveObserver { observer ->
                block(
                    observer.value1,
                    observer.value2,
                    observer.value3,
                    observer.value4,
                    observer.value5
                )
            }
    }

    private fun <T> Flow<T>.resolveObserver(block: (T) -> Unit): Job {
        return viewModelScope.launch(start = CoroutineStart.UNDISPATCHED) {
            yield()
            collectLatest { data ->
                block(data)
            }
        }
    }
}
