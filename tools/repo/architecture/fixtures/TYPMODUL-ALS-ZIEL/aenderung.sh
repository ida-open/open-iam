#!/usr/bin/env bash
# Die eine Kante: ein Connector haengt an einem Typmodul statt allein an den Port-Modulen.
printf '\ndependencies {\n    implementation(project(":open-iam-identity-types"))\n}\n' \
	>>iam/adapters/driven/connectors/open-iam-connector-scim/build.gradle.kts
