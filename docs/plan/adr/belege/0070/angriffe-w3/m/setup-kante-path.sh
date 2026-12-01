bash /tmp/claude-1000/-Development-open-iam/5ef2dd97-ee69-4652-b7a8-aeff0e0302f1/scratchpad/stempel/m/engine-fn.sh
sed -i 's|^dependencies {|dependencies {\n    testImplementation(project(path = ":blf-engine"))|' blf/core/blf-security/build.gradle.kts
