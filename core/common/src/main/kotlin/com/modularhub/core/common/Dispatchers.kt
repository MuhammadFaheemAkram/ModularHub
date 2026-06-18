package com.modularhub.core.common

import javax.inject.Qualifier

enum class ModularDispatcher {
    DEFAULT,
    IO,
}

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DispatcherQualifier(val value: ModularDispatcher)
