#!/usr/bin/env bash
# Die eine Kante: ein Fachmodul haengt am Exporter eines Telemetrie-Anbieters (Micrometer-Registry fuer Datadog) statt
# am Observability-Port und dem OTLP-Adapter (SPEC-076 c)).
printf '\ndependencies {\n    implementation("io.micrometer:micrometer-registry-datadog:1.15.0")\n}\n' \
	>>iam/application/open-iam-identity/build.gradle.kts
