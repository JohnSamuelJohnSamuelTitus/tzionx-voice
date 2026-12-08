pluginManagement {
    repositories { google(); mavenCentral() }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        exclusiveContent {
            forRepository { maven { url = uri("https://jitpack.io") } }
            filter { includeGroup("com.github.MuntashirAkon.spake2-java") }
        }
    }
}

rootProject.name = "TzionX Voice"
include(":app")
include(":libadb")

include(":daemon-tests")
project(":daemon-tests").projectDir = file("shellserver/tests")

include(":daemon-lint")
project(":daemon-lint").projectDir = file("shellserver/lint")

include(":pure-tests")
project(":pure-tests").projectDir = file("app/pure-tests")
