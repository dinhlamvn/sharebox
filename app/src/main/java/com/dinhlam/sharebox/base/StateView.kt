package com.dinhlam.sharebox.base

import androidx.fragment.app.Fragment
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.dinhlam.sharebox.extensions.launchWhenAtLeast
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.channels.produce
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.selects.SelectBuilder
import kotlinx.coroutines.selects.select
import kotlin.reflect.KProperty1

internal interface StateView<S : State> :
    LifecycleOwner {
    val stateManager: StateManager<S>
    fun onStateChanged(state: S)

    val subscriptionLifecycleOwner: LifecycleOwner
        get() = try {
            if (this is Fragment) {
                viewLifecycleOwner
            } else {
                this as LifecycleOwner
            }
        } catch (e: IllegalStateException) {
            this
        }

    fun <R> getState(block: (S) -> R) = block.invoke(stateManager.currentState)

    fun <R> getState(viewModel: BaseStateViewModel<S>, block: (S) -> R): R =
        block(viewModel.currentState)

    fun <T> onAsyncChange(
        property: KProperty1<S, AsyncLoad<T>>,
        onFail: (Throwable) -> Unit = {},
        onSuccess: (T) -> Unit
    ) = stateManager.state
        .map { state -> Observer1(property.get(state)) }
        .resolveObserver(subscriptionLifecycleOwner) { observer ->
            if (observer.value is AsyncLoad.Success<T>) {
                onSuccess(observer.value.value)
            } else if (observer.value is AsyncLoad.Failed) {
                onFail(observer.value.error)
            }
        }

    fun onChange(block: (S) -> Unit) = stateManager.state
        .map { state -> Observer1(state) }
        .resolveObserver(subscriptionLifecycleOwner) { observer ->
            block(observer.value)
        }

    fun <V> onChange(property: KProperty1<S, V>, block: (V) -> Unit) = stateManager.state
        .map { state -> Observer1(property.get(state)) }
        .resolveObserver(subscriptionLifecycleOwner) { observer ->
            block(observer.value)
        }

    fun <V1, V2> onChange(
        property1: KProperty1<S, V1>,
        property2: KProperty1<S, V2>,
        block: (V1, V2) -> Unit
    ) = stateManager.state.map { state -> Observer2(property1.get(state), property2.get(state)) }
        .resolveObserver(subscriptionLifecycleOwner) { observer ->
            block(observer.value1, observer.value2)
        }

    fun <V1, V2, V3> onChange(
        property1: KProperty1<S, V1>,
        property2: KProperty1<S, V2>,
        property3: KProperty1<S, V3>,
        block: (V1, V2, V3) -> Unit
    ) = stateManager.state.map { state ->
        Observer3(
            property1.get(state),
            property2.get(state),
            property3.get(state)
        )
    }.resolveObserver(subscriptionLifecycleOwner) { observer ->
        block(observer.value1, observer.value2, observer.value3)
    }

    fun <V1, V2, V3, V4> onChange(
        property1: KProperty1<S, V1>,
        property2: KProperty1<S, V2>,
        property3: KProperty1<S, V3>,
        property4: KProperty1<S, V4>,
        block: (V1, V2, V3, V4) -> Unit
    ) = stateManager.state.map { state ->
        Observer4(
            property1.get(state),
            property2.get(state),
            property3.get(state),
            property4.get(state)
        )
    }.resolveObserver(subscriptionLifecycleOwner) { observer ->
        block(observer.value1, observer.value2, observer.value3, observer.value4)
    }

    fun <V1, V2, V3, V4, V5> onChange(
        property1: KProperty1<S, V1>,
        property2: KProperty1<S, V2>,
        property3: KProperty1<S, V3>,
        property4: KProperty1<S, V4>,
        property5: KProperty1<S, V5>,
        block: (V1, V2, V3, V4, V5) -> Unit
    ) = stateManager.state.map { state ->
        Observer5(
            property1.get(state),
            property2.get(state),
            property3.get(state),
            property4.get(state),
            property5.get(state)
        )
    }.resolveObserver(subscriptionLifecycleOwner) { observer ->
        block(
            observer.value1,
            observer.value2,
            observer.value3,
            observer.value4,
            observer.value5
        )
    }

    private fun <T> Flow<T>.resolveObserver(
        lifecycleOwner: LifecycleOwner, block: (T) -> Unit
    ): Job {
        val flow = flowWhenStarted(lifecycleOwner).distinctUntilChanged()
        val scope = lifecycleOwner.lifecycleScope
        return scope.launch(Dispatchers.Main, start = CoroutineStart.UNDISPATCHED) {
            flow.collectLatest { observerValue ->
                lifecycleOwner.launchWhenAtLeast(Lifecycle.State.STARTED) {
                    block(observerValue)
                }
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun <T : Any?> Flow<T>.flowWhenStarted(owner: LifecycleOwner): Flow<T> = flow {
        coroutineScope {
            val startedChannel = startedChannel(owner.lifecycle)
            val flowChannel = produce { collect { send(it) } }

            val nullValue = Any()
            var started: Boolean? = null
            var flowResult: Any? = nullValue
            var isClosed = false

            while (!isClosed) {
                val result = select {
                    onReceive(
                        startedChannel,
                        { flowChannel.cancel(); isClosed = true; nullValue }) { value ->
                        started = value
                        if (flowResult != nullValue && value) {
                            flowResult
                        } else {
                            nullValue
                        }
                    }
                    onReceive(flowChannel, { isClosed = true; nullValue }) { value ->
                        flowResult = value
                        if (started == true) {
                            value
                        } else {
                            nullValue
                        }
                    }
                }
                if (result != nullValue) {
                    @Suppress("UNCHECKED_CAST")
                    emit(result as T)
                }
            }
        }
    }

    private fun startedChannel(owner: Lifecycle): Channel<Boolean> {
        val channel = Channel<Boolean>(Channel.CONFLATED)
        val observer = object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                channel.trySend(true)
            }

            override fun onStop(owner: LifecycleOwner) {
                channel.trySend(false)
            }

            override fun onDestroy(owner: LifecycleOwner) {
                channel.close()
            }
        }
        owner.addObserver(observer)
        channel.invokeOnClose {
            owner.removeObserver(observer)
        }
        return channel
    }

    private inline fun <T : Any?, R : Any?> SelectBuilder<R>.onReceive(
        channel: ReceiveChannel<T>,
        crossinline onClosed: () -> R,
        noinline onReceive: suspend (value: T) -> R
    ) {
        channel.onReceiveCatching { result ->
            if (result.isClosed) {
                onClosed()
            } else {
                onReceive(result.getOrThrow())
            }
        }
    }
}