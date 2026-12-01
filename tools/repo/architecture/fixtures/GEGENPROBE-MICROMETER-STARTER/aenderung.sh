#!/usr/bin/env bash
# Die Integration fuer Spring Boot bindet Micrometer (ObservationRegistry); das ist ihre Technik, kein Befund.
printf '\ndependencies {\n    implementation("io.micrometer:micrometer-observation:1.15.0")\n}\n' \
	>>blf/adapters/driving/blf-spring-boot-starter/build.gradle.kts
