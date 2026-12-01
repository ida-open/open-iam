#!/usr/bin/env bash
# Das Testkit nutzt eine Schnittstelle des Persistenzadapters. Die Projektkante deckt eine gueltige Ausnahme, damit der
# Bytecode laeuft und allein die Regel fuer Schnittstellen eines Adaptermoduls (HEX-05) meldet.
printf '\ndependencies {\n    implementation(project(":blf-persistence-postgresql"))\n}\n' >>blf/testing/blf-testing/build.gradle.kts
echo 'AUS-904|SPEC-061|blf-testing|Fixture|Gegenprobe HEX-05|Fixture|2099-12-31|F-6' \
	>>tools/repo/architecture/ausnahmen.txt
