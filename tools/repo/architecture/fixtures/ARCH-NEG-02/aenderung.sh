#!/usr/bin/env bash
# Die eine Kante: blf-api haengt an blf-engine, das ueber blf-rules und blf-model an blf-api haengt.
printf '\ndependencies {\n    implementation(project(":blf-engine"))\n}\n' >>blf/ports/blf-api/build.gradle.kts
