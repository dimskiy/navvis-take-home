package com.navvis.takehome.domain

import javax.inject.Inject
import javax.inject.Singleton
import kotlin.concurrent.atomics.AtomicInt
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.concurrent.atomics.fetchAndIncrement

@OptIn(ExperimentalAtomicApi::class)
@Singleton
class GetNewIdCase @Inject constructor() {
    private val lastId = AtomicInt(0)

    operator fun invoke(): Int = lastId.fetchAndIncrement()
}