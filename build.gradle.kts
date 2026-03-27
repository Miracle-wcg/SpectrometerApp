plugins {
    kotlin("multiplatform") version "2.0.0" apply false
    kotlin("plugin.compose") version "2.0.0" apply false
    id("org.jetbrains.compose") version "1.6.11" apply false
}

group = "com.trionesdev.oca"
version = "1.0.0"

// 关键修复：添加 allprojects 包裹，让子模块也能识别 Maven 仓库
allprojects {
    repositories {
        // 优先使用阿里云镜像加速
        maven("https://maven.aliyun.com/repository/public")
        maven("https://maven.aliyun.com/repository/google")
        maven("https://maven.aliyun.com/repository/gradle-plugin")

        // 备用官方仓库
        mavenCentral()
        google()
        maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
    }
}