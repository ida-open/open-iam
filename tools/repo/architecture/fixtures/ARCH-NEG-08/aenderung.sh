#!/usr/bin/env bash
# Die eine Kante: ein IAM-Modul der Anwendungsschicht haengt am Exporter eines Telemetrie-Anbieters.
printf '\ndependencies {\n    implementation("io.opentelemetry:opentelemetry-exporter-otlp:1.0.0")\n}\n' \
	>>iam/application/open-iam-identity/build.gradle.kts
