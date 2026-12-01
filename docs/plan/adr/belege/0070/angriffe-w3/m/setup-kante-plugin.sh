bash /tmp/claude-1000/-Development-open-iam/5ef2dd97-ee69-4652-b7a8-aeff0e0302f1/scratchpad/stempel/m/engine-fn.sh
printf '\nif (project.name == "blf-security") {\n    dependencies { "testImplementation"(project(":blf-engine")) }\n}\n' >> build-logic/src/main/kotlin/openiam.library.gradle.kts
