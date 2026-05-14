plugins {
  id("weing-library")
}

android {
  namespace = "org.signal.paging"
}

dependencies {
  implementation(project(":core-util"))
}
