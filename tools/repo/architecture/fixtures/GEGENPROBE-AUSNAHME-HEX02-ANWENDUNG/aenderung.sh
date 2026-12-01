#!/usr/bin/env bash
# Ausserhalb des Kerns deckt eine Ausnahme fuer HEX-02 ihren Befund wie jede Ausnahme nach SPEC-080. Das Modul hat keine
# Quellen, darum loest die Uebersetzung die Koordinate nicht auf.
printf '\ndependencies {\n    implementation("io.ktor:ktor-client-core:3.2.0")\n}\n' >>iam/application/open-iam-provisioning/build.gradle.kts
echo 'AUS-907|HEX-02|open-iam-provisioning|Fixture|Gegenprobe V-3|Fixture|2099-12-31|V-3' \
	>>tools/repo/architecture/ausnahmen.txt
