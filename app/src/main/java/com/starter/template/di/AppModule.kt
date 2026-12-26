package com.starter.template.di

import org.koin.dsl.module

/** Root Koin module, started in `StarterApplication`. Add new modules to `includes`. */
val appModule = module {
    includes(networkModule, dataModule, viewModelModule)
}
