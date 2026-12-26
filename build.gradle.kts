// Plugins are declared here (not applied) so every module resolves the same versions.
// Module build files apply the convention plugins from build-logic/ instead.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}
