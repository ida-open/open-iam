#!/usr/bin/env bash
# Dieselbe Kante wie die Gegenprobe; die Ausnahme ist abgelaufen.
printf '\ndependencies {\n    implementation(project(":blf-persistence-postgresql"))\n}\n' >>blf/core/blf-engine/build.gradle.kts
echo 'AUS-901|HEX-01|blf-engine|Fixture|Gegenprobe des Ablaufs|Fixture|2020-01-31|ARCH-NEG-06' \
	>>tools/repo/architecture/ausnahmen.txt
