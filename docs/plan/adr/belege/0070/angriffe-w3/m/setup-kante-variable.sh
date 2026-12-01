bash /tmp/claude-1000/-Development-open-iam/5ef2dd97-ee69-4652-b7a8-aeff0e0302f1/scratchpad/stempel/m/engine-fn.sh
f=blf/core/blf-security/build.gradle.kts
sed -i 's|^dependencies {|val engine = ":blf-engine"\n\ndependencies {\n    testImplementation(project(engine))|' $f; cat $f
