mkdir -p docs/probe; sed 's/WERT/1/' /tmp/claude-1000/-Development-open-iam/5ef2dd97-ee69-4652-b7a8-aeff0e0302f1/scratchpad/stempel/m/linktest.kt.tmpl > docs/probe/StempelLinkTest.kt
d=blf/core/blf-security/src/test/kotlin/io/github/pt9912/openiam/blf/security
ln -s "$(realpath --relative-to=$d docs/probe/StempelLinkTest.kt)" $d/StempelLinkTest.kt; ls -la $d
