#!/usr/bin/env bash
# Dieselbe Kante wie ARCH-NEG-06; die Ausnahme gilt. Belegt, dass eine gueltige Ausnahme alle drei Pruefer deckt.
printf '\ndependencies {\n    implementation(project(":blf-persistence-postgresql"))\n}\n' >>blf/core/blf-engine/build.gradle.kts
echo 'AUS-902|HEX-01|blf-engine|Fixture|Gegenprobe der Deckung|Fixture|2099-12-31|ARCH-NEG-06' \
	>>tools/repo/architecture/ausnahmen.txt
