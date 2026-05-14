/*
 * Copyright 2023 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

val weingJavaVersion: JavaVersion by rootProject.extra

plugins {
  id("java-library")
  id("org.jetbrains.kotlin.jvm")
  id("ktlint")
}

java {
  sourceCompatibility = weingJavaVersion
  targetCompatibility = weingJavaVersion
}

dependencies {
  testImplementation(testLibs.junit.junit)
  testImplementation(testLibs.assertj.core)
}
