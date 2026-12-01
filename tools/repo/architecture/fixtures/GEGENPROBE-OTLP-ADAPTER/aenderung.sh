#!/usr/bin/env bash
# Der OTLP-Adapter bindet den OTLP-Exporter und die OTLP-Registry von Micrometer: der Weg, den SPEC-076 c) vorgibt.
# Das Modul hat keine Quellen, darum loest die Uebersetzung die Koordinaten nicht auf.
printf '\ndependencies {\n    implementation("io.opentelemetry:opentelemetry-exporter-otlp:1.0.0")\n    implementation("io.micrometer:micrometer-registry-otlp:1.15.0")\n}\n' \
	>>blf/adapters/driven/blf-observability-otel/build.gradle.kts
