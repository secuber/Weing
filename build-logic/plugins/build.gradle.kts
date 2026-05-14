import org.gradle.kotlin.dsl.extra

plugins {
  `kotlin-dsl`
  id("groovy-gradle-plugin")
  id("org.jlleitschuh.gradle.ktlint") version "11.4.2"
}

val weingJavaVersion: JavaVersion by rootProject.extra
val weingKotlinJvmTarget: String by rootProject.extra

java {
  sourceCompatibility = weingJavaVersion
  targetCompatibility = weingJavaVersion
}

kotlinDslPluginOptions {
  jvmTarget.set(weingKotlinJvmTarget)
}

dependencies {
  implementation(libs.kotlin.gradle.plugin)
  implementation(libs.android.library)
  implementation(libs.android.application)
  implementation(project(":tools"))
  implementation(libs.ktlint)

  // These allow us to reference the dependency catalog inside of our compiled plugins
  implementation(files(libs.javaClass.superclass.protectionDomain.codeSource.location))
  implementation(files(testLibs.javaClass.superclass.protectionDomain.codeSource.location))
}

ktlint {
  filter {
    exclude { element ->
      element.file.path.contains("/build/generated-sources")
    }
  }
}
