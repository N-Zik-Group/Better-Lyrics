buildscript {
    if (project == rootProject) {
        dependencies {
            constraints {
                add("classpath", libs.tooling.bcprov)
                add("classpath", libs.tooling.bcpkix)
                add("classpath", libs.tooling.bcutil)
                add("classpath", libs.tooling.guava)
                add("classpath", libs.tooling.httpclient)
                add("classpath", libs.tooling.jose4j)
                add("classpath", libs.tooling.jdom)
                add("classpath", libs.commons.lang3)
            }
        }
    }
}

plugins {
    id("com.android.library")
    kotlin("android")
    @Suppress("DSL_SCOPE_VIOLATION")
    alias(libs.plugins.kotlin.serialization)
}

configure<com.android.build.api.dsl.LibraryExtension> {
    namespace = "app.n_zik.android.betterlyrics"
    compileSdk = 37

    defaultConfig {
        minSdk = 24
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    sourceSets["main"].java.srcDir("src/main/kotlin")
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    compilerOptions.jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
}

// AGP adds lint-gradle only while this configuration has no direct dependencies.
configurations.configureEach {
    if (name == "androidLintTool") {
        val scope = name
        project.dependencies.constraints {
            add(scope, libs.tooling.bcprov)
            add(scope, libs.tooling.bcpkix)
            add(scope, libs.tooling.bcutil)
            add(scope, libs.tooling.guava)
            add(scope, libs.tooling.httpclient)
            add(scope, libs.commons.lang3)
        }
    }
}

dependencies {
    implementation(libs.kotlinx.coroutines)

    implementation(libs.ktor.core)
    implementation(libs.ktor.okhttp)
    implementation(libs.ktor.content.negotiation)
    implementation(libs.ktor.encoding)
    implementation(libs.ktor.serialization)
    implementation(libs.ktor.serialization.json)
    implementation(libs.timber)

    testImplementation(kotlin("test"))
}
