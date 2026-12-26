plugins {
    alias(libs.plugins.starter.android.library)
}

android {
    namespace = "com.starter.template.styles"
}

dependencies {
    // Exposed with `api` so modules that use the design system also get Material 3.
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.material.icons)
    api(libs.androidx.compose.material.icons.extended)
}
