plugins {
    kotlin("multiplatform")
    id("org.jetbrains.compose")
    // UI 模块同样需要声明该编译器插件
    kotlin("plugin.compose")
}

kotlin {
    jvm()

    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation(compose.runtime)
                implementation(compose.foundation)
                implementation(compose.material)
            }
        }
    }
}