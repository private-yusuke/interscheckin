plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.ksp)
    alias(libs.plugins.dependency.analysis)
    id("dagger.hilt.android.plugin")
}

android {
    namespace = "pub.yusuke.interscheckin.viewmodel"
    compileSdk = 37

    defaultConfig {
        minSdk = 26
    }
}

dependencies {
    api(project(":library:repositories"))
    implementation(project(":library:foursquare-client"))
    implementation(project(":library:fusedlocationktx"))

    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.runtime)
    api(libs.androidx.lifecycle.viewmodel.core)
    api(libs.androidx.lifecycle.viewmodel.savedstate)
    api(libs.androidx.paging.common)
    api(libs.kotlinx.collections.immutable)
    api(libs.kotlinx.coroutines.core)

    api(libs.dagger.core)
    api(libs.dagger.hilt.android.core)
    api(libs.javax.inject)
    implementation(libs.androidx.annotation)
    implementation(libs.androidx.core.core)
    implementation(libs.gms.play.services.location)
    implementation(libs.spatia.room)
    implementation(libs.dagger.hilt.core)
    ksp(libs.dagger.hilt.compiler)
    constraints {
        add("implementation", libs.androidx.core.ktx) {
            because("Keep transitive Core KTX aligned with Core, which now contains its extensions")
        }
        add("ksp", libs.kotlin.metadata.jvm) {
            because("Hilt must read metadata produced by the project Kotlin compiler")
        }
    }

    testImplementation(libs.androidx.paging.testing)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
