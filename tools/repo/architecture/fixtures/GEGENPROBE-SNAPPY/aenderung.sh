#!/usr/bin/env bash
# snappy-java liegt in der Gruppe org.xerial.snappy, ist aber kein JDBC-Treiber; kein Befund. Das Modul hat keine
# Quellen, darum loest die Uebersetzung die Koordinate nicht auf.
printf '\ndependencies {\n    implementation("org.xerial.snappy:snappy-java:1.1.10.7")\n}\n' >>blf/core/blf-rules/build.gradle.kts
