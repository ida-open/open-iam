#!/usr/bin/env bash
# Die eine Kante: das Domain-Modell der IAM-Module haengt an einem Modul des Kerns ausser blf-model und blf-api.
printf '\ndependencies {\n    implementation(project(":blf-engine"))\n}\n' >>iam/domain/open-iam-domain/build.gradle.kts
