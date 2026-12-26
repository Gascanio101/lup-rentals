package com.starter.template

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import com.starter.template.di.appModule
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.test.verify.verify
import org.junit.Test

/** Fails if any Koin definition is missing a dependency. Catches DI mistakes before runtime. */
class KoinModulesTest {

    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun `all Koin definitions can be resolved`() {
        appModule.verify(
            extraTypes = listOf(Context::class, SavedStateHandle::class),
        )
    }
}
