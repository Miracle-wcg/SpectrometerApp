plugins {
    kotlin("multiplatform")
    id("org.jetbrains.compose")
    // 修复报错 2: 显式引入 Compose 编译器插件
    kotlin("plugin.compose")
}

kotlin {
    jvm {
        // 修复报错 1 的关键步骤 A：允许 KMP 编译 src/jvmMain/java 目录下的 Java 源码
        withJava()
    }

    sourceSets {
        val jvmMain by getting {
            dependencies {
                implementation(project(":sharedUI"))
                implementation(compose.desktop.currentOs)

                // Spring Boot 和日志依赖放在这里
                implementation("org.springframework.boot:spring-boot-starter:3.1.5")
                implementation("jakarta.annotation:jakarta.annotation-api:2.1.1")
                implementation("org.slf4j:slf4j-api:2.0.7")
                implementation("ch.qos.logback:logback-classic:1.4.14")
            }
        }
    }
}

// 修复报错 1 的关键步骤 B：Java 的注解处理器必须放在全局的 dependencies 块中
dependencies {
    val lombok = "org.projectlombok:lombok:1.18.30"
    "compileOnly"(lombok)
    "annotationProcessor"(lombok)
}

compose.desktop {
    application {
        mainClass = "com.trionesdev.oca.desktop.MainKt"
        nativeDistributions {
            targetFormats(
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Dmg,
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Exe
            )
            packageName = "SpectrometerApp"
            packageVersion = "1.0.0"
        }
    }
}