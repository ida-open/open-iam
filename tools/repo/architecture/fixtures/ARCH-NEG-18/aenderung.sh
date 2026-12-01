#!/usr/bin/env bash
# Der Import braucht die Projektkante; sie schliesst mit open-iam-governance -> open-iam-access einen Zyklus.
printf '\ndependencies {\n    implementation(project(":open-iam-governance"))\n}\n' >>iam/application/open-iam-access/build.gradle.kts
