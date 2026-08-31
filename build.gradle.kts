import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

buildscript {
    repositories {
        mavenCentral()
        maven(url = "https://oss.sonatype.org/content/repositories/snapshots/") {
            name = "ossrh-snapshot"
        }
        maven(url = "https://maven.minecraftforge.net/") {
            name = "forge"
        }
    }
    dependencies {
        classpath("com.anatawa12.forge:ForgeGradle:1.2-1.0.+") {
            isChanging = true
        }
    }
}

plugins {
    id("java-library")
    id("maven-publish")
    kotlin("jvm") version "2.4.10"
    id("com.github.johnrengelman.shadow") version "7.1.2"
}

apply(plugin = "forge")

// These settings allow you to choose what version of Java you want to be compatible with. Forge 1.7.10 runs on Java 6 to 8.
java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

version = project.property("version").toString()
group = project.property("group").toString()

// ForgeGradle 1.2's `minecraft` extension was written for Groovy and has no
// Kotlin-DSL type-safe accessors (that requires the plugin be declared via
// `plugins { id(...) }`, which this old-style plugin doesn't support). We
// fall back to dynamic GroovyObject property access here instead of the
// `minecraft { ... }` block syntax, which the Kotlin script compiler can't
// resolve statically.
val minecraftExt = project.extensions.getByName("minecraft") as groovy.lang.GroovyObject
minecraftExt.setProperty("version", "${project.property("minecraft_version")}-${project.property("forge_version")}")
minecraftExt.setProperty("runDir", "run")

// Reused below wherever the original code referenced `project.minecraft.version`.
val minecraftVersionStr = minecraftExt.getProperty("version") as String

repositories {
    mavenCentral()
}

val generator by sourceSets.creating

val shade by configurations.creating
configurations.implementation.get().extendsFrom(shade)

dependencies {
    shade(kotlin("stdlib-jdk8"))
    generator.implementationConfigurationName("com.squareup:kotlinpoet:1.12.0")

    // 测试只在 test source set 里，不会被 shade 进发布 jar。
    testImplementation(kotlin("test"))
    testImplementation("org.junit.jupiter:junit-jupiter:5.9.3")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
    // 默认只在失败时才有输出；这几套测试的价值在于"逐条断言可读"，所以显式打开。
    testLogging {
        events("passed", "skipped", "failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        showStandardStreams = false
    }
}

tasks.processResources {
    // This will ensure that this task is redone when the versions change.
    inputs.property("version", project.version)
    inputs.property("mcversion", minecraftVersionStr)

    // Replace values in only mcmod.info.
    filesMatching("mcmod.info") {
        // Replace version and mcversion.
        expand(
            mapOf(
                "version" to project.version,
                "mcversion" to minecraftVersionStr
            )
        )
    }
}

// Ensures that the encoding of source files is set to UTF-8, see http://yodaconditions.net/blog/fix-for-java-file-encoding-problems-with-gradle.html
tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

tasks.jar {
    manifest {
        attributes(
            // CoreMod 入口。没有这两条，ASMClassTransformer 永远不会被 FML 加载，
            // 所有字节码注入静默失效（getLoadingPlayersAt 会抛
            // "implement by core mod"）。
            "FMLCorePlugin" to "mil.usn.asm.coreMod.ASMFMLLoadingPlugin",
            // 本 jar 既是 coreMod 又是普通 mod，必须显式声明，否则 FML 只把它当
            // coreMod 加载，@Mod 主类不会被注册。
            "FMLCorePluginContainsFMLMod" to "true",
        )
    }

    shade.forEach { dep ->
        from(project.zipTree(dep)) {
            exclude("META-INF", "META-INF/**")
            exclude("COPYING")
            exclude("COPYING.LESSER")
            exclude("NOTICE")
        }
    }
}

val shadowModJar by tasks.creating(com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar::class) {
    // `reobf` is another ForgeGradle 1.2 task not known at script-compile
    // time (same reason as the `minecraft` extension above) — look it up by
    // name at runtime instead of `tasks.reobf`.
    dependsOn(tasks.named("reobf"))

    val basePkg = "mil.usn.asm.libs"
    relocate("kotlin.", "$basePkg.kotlin.")
    relocate("kotlinx.", "$basePkg.kotlinx.")
    relocate("org.intellij.lang.annotations.", "$basePkg.ij_annotations.")
    relocate("org.jetbrains.annotations.", "$basePkg.jb_annotations.")

    from(provider { zipTree(tasks.jar.get().archiveFile) })
    destinationDirectory.set(buildDir.resolve("shadowing"))
    archiveVersion.set("")
    manifest.from(provider {
        zipTree(tasks.jar.get().archiveFile)
            .matching { include("META-INF/MANIFEST.MF") }
            .files.first()
    })
}

val copyShadowedJar by tasks.creating {
    dependsOn(shadowModJar)
    doLast {
        shadowModJar.archiveFile.get().asFile.inputStream().use { src ->
            tasks.jar.get().archiveFile.get().asFile.apply { parentFile.mkdirs() }
                .outputStream()
                .use { dst -> src.copyTo(dst) }
        }
    }
}

tasks.assemble.get().dependsOn(copyShadowedJar)

val generatedSourceDir = "$projectDir/src/main/generated"

java.sourceSets["main"].java {
    srcDir(generatedSourceDir)
}

val generateCode by tasks.creating(JavaExec::class) {
    dependsOn(tasks[generator.classesTaskName])
    inputs.files(tasks[generator.classesTaskName].outputs)
    outputs.files(fileTree(generatedSourceDir).include("**/*.g.kt"))
    mainClass.set("mil.usn.asm.gen.Main")
    classpath = generator.runtimeClasspath
    args(generatedSourceDir)
    tasks.compileKotlin.get().dependsOn(this)
    // `sourceMainJava` is another ForgeGradle 1.2 task without a static
    // Kotlin-DSL accessor — same fix as above, look it up by name.
    tasks.named("sourceMainJava").get().dependsOn(this)
}

// This task creates a .jar file containing the source code of this mod.
val sourcesJar by tasks.creating(Jar::class) {
    dependsOn(tasks.classes.get())
    archiveClassifier.set("sources")
    from(sourceSets.main.get().allSource)
}

// This task creates a .jar file containing a deobfuscated version of this mod, for other developers to use in a development environment.
val devJar by tasks.creating(Jar::class) {
    archiveClassifier.set("dev")
    from(sourceSets.main.get().output)
}

// Creates the listed artifacts on building the mod.
artifacts {
    archives(sourcesJar)
    archives(devJar)
}

// This block configures any maven publications you want to make.
publishing {
    publications {
        @Suppress("UNUSED_VARIABLE")
        val mavenJava by creating(MavenPublication::class) {
            // Add any other artifacts here that you would like to publish!
            artifact(tasks.jar) {
                builtBy(tasks.build)
            }
            artifact(sourcesJar) {
                builtBy(sourcesJar)
            }
            artifact(devJar) {
                builtBy(devJar)
            }
        }
    }

    // This block selects the repositories you want to publish to.
    repositories {
        // Add the repositories you want to publish to here.
    }
}
val compileKotlin: KotlinCompile by tasks
compileKotlin.kotlinOptions {
    jvmTarget = "1.8"
}
val compileTestKotlin: KotlinCompile by tasks
compileTestKotlin.kotlinOptions {
    jvmTarget = "1.8"
}