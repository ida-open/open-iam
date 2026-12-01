#!/usr/bin/env bash
# Der Kern implementiert eine Schnittstelle des Persistenzadapters. Kante und Import (HEX-01) deckt eine gueltige
# Ausnahme, damit der Bytecode laeuft und die Schnittstelle des Adaptermoduls (HEX-05) meldet.
printf '\ndependencies {\n    implementation(project(":blf-persistence-postgresql"))\n}\n' >>blf/core/blf-engine/build.gradle.kts
echo 'AUS-905|HEX-01|blf-engine|Fixture|Gegenprobe HEX-05 im Kern|Fixture|2099-12-31|N4' \
	>>tools/repo/architecture/ausnahmen.txt
