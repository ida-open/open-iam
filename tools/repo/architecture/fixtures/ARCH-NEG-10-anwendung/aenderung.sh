#!/usr/bin/env bash
# Die eine Kante: ein IAM-Modul der Anwendungsschicht haengt an der Client-Bibliothek eines LDAP-Ziels.
printf '\ndependencies {\n    implementation("com.unboundid:unboundid-ldapsdk:7.0.3")\n}\n' \
	>>iam/application/open-iam-provisioning/build.gradle.kts
