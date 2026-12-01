#!/usr/bin/env bash
# Die eine Kante: ein Connector haengt am Fachmodul der Provisionierung statt allein an den Port-Modulen.
printf '\ndependencies {\n    implementation(project(":open-iam-provisioning"))\n}\n' \
	>>iam/adapters/driven/connectors/open-iam-connector-keycloak/build.gradle.kts
