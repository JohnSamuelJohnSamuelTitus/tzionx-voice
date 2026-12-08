import java.util.Properties
import org.apache.tools.ant.taskdefs.condition.Os
import org.gradle.testing.jacoco.plugins.JacocoTaskExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.jemcik.jemrec"

    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    buildToolsVersion = "36.0.0"

    defaultConfig {
        applicationId = "com.tzionx.voice"
        minSdk = 31
        targetSdk = 36

        versionCode = (property("tzionxVersionCode") as String).toInt()
        versionName = property("tzionxVersionName") as String
    }

    val keystoreProps = Properties().apply {
        val propsFile = rootProject.file("keystore.properties")
        if (propsFile.isFile) {
            propsFile.inputStream().use { load(it) }
        }
    }
    val keystorePath: String? =
        System.getenv("TZIONX_KEYSTORE")?.takeIf { it.isNotBlank() }
            ?: System.getenv("JEMREC_KEYSTORE")?.takeIf { it.isNotBlank() }
            ?: keystoreProps.getProperty("storeFile")?.takeIf { it.isNotBlank() }
    val keystoreFile = keystorePath?.let { rootProject.file(it) }?.takeIf { it.exists() }
        ?: keystorePath?.let { file(it) }?.takeIf { it.exists() }
    val signingReady = keystoreFile != null

    signingConfigs {
        if (signingReady) {
            create("release") {
                storeFile = keystoreFile!!
                storePassword = System.getenv("TZIONX_KEYSTORE_PASSWORD")
                    ?: System.getenv("JEMREC_KEYSTORE_PASSWORD")
                    ?: keystoreProps.getProperty("storePassword")
                keyAlias = System.getenv("TZIONX_KEY_ALIAS")
                    ?: System.getenv("JEMREC_KEY_ALIAS")
                    ?: keystoreProps.getProperty("keyAlias")
                    ?: "tzionx"
                keyPassword = System.getenv("TZIONX_KEY_PASSWORD")
                    ?: System.getenv("JEMREC_KEY_PASSWORD")
                    ?: keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            if (signingReady) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
        debug {
            enableUnitTestCoverage = providers.gradleProperty("coverage").isPresent
        }
        create("shrunk") {
            initWith(getByName("debug"))
            isDebuggable = false
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            matchingFallbacks += "debug"
        }
    }

    sourceSets.named("shrunk") { setRoot("src/debug") }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures { compose = true }

    lint {
        lintConfig = file("lint.xml")
        warningsAsErrors = true
        abortOnError = true
    }

    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    packaging {
        jniLibs {
            keepDebugSymbols += "**/*.so"
            excludes += listOf("**/x86/**", "**/x86_64/**")
        }
        resources {
            excludes += listOf(
                "org/bouncycastle/pqc/**",
                "org/bouncycastle/x509/CertPathReviewerMessages*",
                "org/bouncycastle/pkix/CertPathReviewerMessages*",
            )
        }
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
        unitTests.isIncludeAndroidResources = true
        unitTests.all { test ->
            val record = project.findProperty("recordScreens") == "true"
            test.systemProperty("roborazzi.test.record", record.toString())
            test.systemProperty("roborazzi.test.verify", (!record).toString())
            test.jvmArgs("--add-opens=java.base/jdk.internal.access=ALL-UNNAMED")
            test.inputs.dir(rootProject.file("shellserver/tests/fixtures"))
                .withPropertyName("protocolFixture")
            test.extensions.findByType(JacocoTaskExtension::class.java)?.apply {
                isIncludeNoLocationClasses = true
                excludes = listOf("jdk.internal.*")
            }
        }
    }
}

androidComponents {
    val measuredWith = com.android.build.api.AndroidPluginVersion(9, 5, 3)
    if (providers.gradleProperty("android.r8.versionOverride").isPresent && pluginVersion != measuredWith) {
        throw GradleException(
            "AGP is ${pluginVersion.version}, and gradle.properties' android.r8.versionOverride was set " +
                "for AGP ${measuredWith.version}: take it out if this AGP bundles R8 9.5.34 or later; " +
                "if not, keep it and move this check in app/build.gradle.kts to the new AGP",
        )
    }
}

dependencies {
    implementation(project(":libadb"))

    implementation("org.bouncycastle:bcprov-jdk15to18:1.87")
    implementation("org.bouncycastle:bcpkix-jdk15to18:1.87")
    implementation("org.conscrypt:conscrypt-android:2.10.0")

    implementation(platform("androidx.compose:compose-bom:2026.11.01"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.compose.ui:ui")
    debugImplementation("androidx.compose.ui:ui-tooling")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.11.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
    implementation("androidx.core:core-ktx:1.19.1")

    implementation("androidx.media3:media3-session:1.11.1")
    implementation("androidx.media3:media3-exoplayer:1.11.1")
    implementation("androidx.work:work-runtime-ktx:2.12.0")

    lintChecks("com.slack.lint.compose:compose-lint-checks:1.6.1")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.mockito:mockito-core:5.25.0")
    testImplementation("org.robolectric:robolectric:4.18.1")
    testImplementation("io.github.takahirom.roborazzi:roborazzi:1.79.0")
    testImplementation("io.github.takahirom.roborazzi:roborazzi-compose:1.79.0")
    testImplementation(platform("androidx.compose:compose-bom:2026.11.01"))
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation("androidx.work:work-testing:2.12.0")
    testImplementation("androidx.media3:media3-test-utils:1.11.1")
    testImplementation("androidx.media3:media3-test-utils-robolectric:1.11.1")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

val robolectricAndroid16: Configuration = configurations.create("robolectricAndroid16")
val robolectricAndroid13: Configuration = configurations.create("robolectricAndroid13")

dependencies {
    robolectricAndroid16("org.robolectric:android-all-instrumented:16-robolectric-13921718-2-i7")
    robolectricAndroid13("org.robolectric:android-all-instrumented:13-robolectric-9030017-i7")
}

val robolectricJarsDir = layout.buildDirectory.dir("robolectric-jars")
val robolectricJars = tasks.register<Sync>("robolectricJars") {
    description = "Copies Robolectric's Android jars to where the unit tests read them"
    from(robolectricAndroid16, robolectricAndroid13)
    into(robolectricJarsDir)
}

tasks.withType<Test>().configureEach {
    inputs.files(robolectricJars).withPropertyName("robolectricJars")
        .withPathSensitivity(PathSensitivity.NAME_ONLY)
    systemProperty("robolectric.offline", "true")
    systemProperty("robolectric.dependency.dir", robolectricJarsDir.get().asFile.absolutePath)
}

val shellServerDir = rootProject.file("shellserver")
val shellServerJar = File(shellServerDir, "jemrec-capture.jar")

val buildShellServer = tasks.register<Exec>("buildShellServer") {
    description = "Compiles the shell-side capture daemon to a classes.dex jar"
    workingDir = shellServerDir
    if (Os.isFamily(Os.FAMILY_WINDOWS)) {
        commandLine("powershell", "-ExecutionPolicy", "Bypass", "-File", "build.ps1")
        inputs.file(File(shellServerDir, "build.ps1"))
    } else {
        commandLine("./build.sh")
        inputs.file(File(shellServerDir, "build.sh"))
    }
    inputs.dir(File(shellServerDir, "src"))
    inputs.property("ANDROID_PLATFORM", providers.environmentVariable("ANDROID_PLATFORM").orElse("37"))
    inputs.property("BUILD_TOOLS", providers.environmentVariable("BUILD_TOOLS").orElse("36.0.0"))
    inputs.property("JEMREC_JAVA_HOME", providers.environmentVariable("JEMREC_JAVA_HOME").orElse(""))
    inputs.property("JAVA_HOME", providers.environmentVariable("JAVA_HOME").orElse(""))
    inputs.property("JEMREC_JDK_MAJOR", providers.environmentVariable("JEMREC_JDK_MAJOR").orElse("17"))
    outputs.file(shellServerJar)
}

val copyShellServer = tasks.register<Copy>("copyShellServer") {
    dependsOn(buildShellServer)
    from(shellServerJar)
    into(layout.projectDirectory.dir("src/main/assets"))
}

tasks.named("preBuild") { dependsOn(copyShellServer) }

val licenceNotices = layout.projectDirectory.file("src/main/assets/licenses/NOTICES.txt")
val checkLicenceNotices = tasks.register("checkLicenceNotices") {
    description = "Checks that NOTICES.txt names every library on the release runtime classpath"
    val carried = configurations.named("releaseRuntimeClasspath").flatMap { classpath ->
        classpath.incoming.resolutionResult.rootComponent.map { root ->
            val seen = mutableSetOf<ComponentIdentifier>(root.id)
            val queue = ArrayDeque(listOf(root))
            val found = sortedSetOf<String>()
            while (queue.isNotEmpty()) {
                for (dependency in queue.removeFirst().dependencies) {
                    val next = (dependency as? ResolvedDependencyResult)?.selected ?: continue
                    if (!seen.add(next.id)) continue
                    queue += next
                    when (val id = next.id) {
                        is ModuleComponentIdentifier -> found += "${id.group}:${id.module}:${id.version}"
                        is ProjectComponentIdentifier -> found += id.projectPath
                    }
                }
            }
            found.toList()
        }
    }
    inputs.property("carried", carried)
    inputs.file(licenceNotices)
    mustRunAfter(copyShellServer)
    val notices = licenceNotices.asFile
    doLast {
        val named = Regex("^Built from: (.+)$", RegexOption.MULTILINE)
            .findAll(notices.readText()).map { it.groupValues[1].trim() }.toList()
        fun part(pattern: String, value: String) =
            if (pattern.endsWith("*")) value.startsWith(pattern.dropLast(1)) else pattern == value
        fun covers(pattern: String, library: String): Boolean {
            if (pattern.startsWith(":") || library.startsWith(":")) return pattern == library
            val p = pattern.split(":")
            val l = library.split(":")
            return p.size in 2..3 && part(p[0], l[0]) && part(p[1], l[1]) && (p.size == 2 || p[2] == l[2])
        }
        val libraries = carried.get()
        val problems = libraries.filter { library -> named.none { covers(it, library) } }
            .map { "$it is on the release runtime classpath, and no line in NOTICES.txt names it" } +
            named.filter { pattern -> libraries.none { covers(pattern, it) } }
                .map { "NOTICES.txt names $it, and nothing on the release runtime classpath matches it" }
        if (problems.isNotEmpty()) {
            throw GradleException(
                "Licence notices (app/src/main/assets/licenses/NOTICES.txt):\n" +
                    problems.joinToString("\n") { "  $it" } +
                    "\nWrite or change its entry with what its licence asks to travel with the app.",
            )
        }
    }
}

tasks.named("preBuild") { dependsOn(checkLicenceNotices) }
