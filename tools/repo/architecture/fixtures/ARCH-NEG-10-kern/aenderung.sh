#!/usr/bin/env bash
# Die eine Kante: der generische Kern haengt am JDBC-Treiber eines Provisionierungsziels.
printf '\ndependencies {\n    implementation("org.postgresql:postgresql:42.7.8")\n}\n' >>blf/core/blf-engine/build.gradle.kts
