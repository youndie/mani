import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(wip.plugins.kotlinMultiplatform)
    alias(wip.plugins.androidKotlinMultiplatformLibrary)
    alias(wip.plugins.kotlinSerialization)
    id("io.github.youndie.sborka.base")
    id("io.github.youndie.sborka.lint")
    // Mutation testing (kaputt, through sborka): nothing is instrumented until `mutationTest` is named;
    // then the lines changed since origin/main are.
    id("io.github.youndie.sborka.mutation")
}

kotlin {
    android {
        namespace = "io.github.youndie.mani.shared"
        compileSdk {
            version =
                release(libs.versions.android.compileSdk.get().toInt()) {
                    minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
                }
        }
        minSdk =
            libs.versions.android.minSdk
                .get()
                .toInt()

        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_21)
        }
    }

    iosArm64()
    iosSimulatorArm64()

    jvm()

    // Ради нативного сервера: контракт (`@Resource`-классы, модель, сериализаторы) один на
    // клиента и обе сборки сервера, и без этого таргета `:server-common` не слинкуется.
    linuxX64()

    // Без настройки dev-сервера: она была скопирована из `:composeApp`, а у библиотеки нет ни
    // страницы, ни сервера, который её отдаёт, — webpack здесь только собирает klib в модуль.
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
    }

    sourceSets {
        commonMain.dependencies {
            // `api`, а не `implementation`: `Transaction.amount` — тип из bignum, то есть он
            // часть публичного контракта. Потребители (сервер, клиент) иначе обязаны объявлять
            // ту же зависимость сами и молча разъедутся по версиям.
            api(libs.bignum)

            api(libs.ktor.client.resources)
            api(libs.kotlinx.datetime)
            api(libs.kotlinx.serialization.json)
        }

        commonTest.dependencies {
            api(wip.kotlin.test)
        }
    }
}
