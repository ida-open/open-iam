#!/usr/bin/env bash
# Die eine Kante: der generische Kern haengt an einem Typmodul der IAM-Module (SPEC-076 a), ARCH-NEG-09).
printf '\ndependencies {\n    implementation(project(":open-iam-identity-types"))\n}\n' >>blf/core/blf-engine/build.gradle.kts
