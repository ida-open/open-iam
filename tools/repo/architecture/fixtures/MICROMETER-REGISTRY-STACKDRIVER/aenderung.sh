#!/usr/bin/env bash
# Die Integration fuer Spring Boot bindet die Registry eines Anbieters; Micrometer ist ihr nur in den produktneutralen
# Teilen erlaubt.
printf '\ndependencies {\n    implementation("io.micrometer:micrometer-registry-stackdriver:1.15.0")\n}\n' \
	>>blf/adapters/driving/blf-spring-boot-starter/build.gradle.kts
