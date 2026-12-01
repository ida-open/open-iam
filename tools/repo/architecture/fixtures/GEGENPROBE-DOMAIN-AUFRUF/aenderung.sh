#!/usr/bin/env bash
# Erlaubte Projektkante nach kanten.txt (Driven Adapter an Domain-Typen), damit der Adapter das Domain-Modell sieht.
printf '\ndependencies {\n    implementation(project(":blf-model"))\n}\n' \
	>>blf/adapters/driven/blf-persistence-postgresql/build.gradle.kts
