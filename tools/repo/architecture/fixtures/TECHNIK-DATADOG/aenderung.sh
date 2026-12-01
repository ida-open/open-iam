#!/usr/bin/env bash
# Die eine Kante: ein Fachmodul haengt am Client eines Telemetrie-Anbieters statt am Observability-Port.
printf '\ndependencies {\n    implementation("com.datadoghq:dd-trace-api:1.40.0")\n}\n' \
	>>iam/application/open-iam-governance/build.gradle.kts
