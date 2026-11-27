package com.dinhlam.sharebox.base

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlin.reflect.KClass
import kotlin.reflect.KProperty1

fun <S : State, V> StateManager<S>.toStateFlow(
    coroutineScope: CoroutineScope,
    property: KProperty1<S, V>
): StateFlow<V> {
    return state.map { stateVal ->
        property.get(stateVal)
    }.distinctUntilChanged()
        .stateIn(coroutineScope, SharingStarted.Eagerly, property.get(currentState))
}


inline fun <S : State, reified E : UpdateStateEvent> handlerOf(
    crossinline block: (S, E) -> S
): Pair<KClass<E>, (S, UpdateStateEvent) -> S> {
    return E::class to { state, event -> block(state, event as E) }
}
