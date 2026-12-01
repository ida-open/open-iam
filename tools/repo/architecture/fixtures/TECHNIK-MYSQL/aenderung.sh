#!/usr/bin/env bash
# Die eine Kante: der generische Kern haengt an einem JDBC-Treiber, den kein Adapter des Frameworks bindet.
printf '\ndependencies {\n    implementation("com.mysql:mysql-connector-j:9.1.0")\n}\n' >>blf/core/blf-engine/build.gradle.kts
