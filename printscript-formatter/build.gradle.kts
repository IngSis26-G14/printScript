plugins {
    id("shared-build-config")
    id("org.jetbrains.kotlinx.kover")

}

version = providers.gradleProperty("releaseVersion").getOrElse("1.0-SNAPSHOT")

dependencies {
    implementation(project(":printscript-common"))
    implementation(project(":printscript-api"))
    testImplementation(project(":printscript-lexer"))
    testImplementation(project(":printscript-parser"))
}
