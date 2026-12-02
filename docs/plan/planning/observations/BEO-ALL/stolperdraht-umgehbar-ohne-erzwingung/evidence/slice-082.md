**Vorgang:** slice-082
**Fund:** Der pre-push-Hook für `main` läuft nicht ohne Ausführbit im Arbeitsbaum (git meldet allein `hook was
ignored`, der Push geht ungeprüft durch), nicht in einem Klon ohne `make hooks-install` und nicht mit `--no-verify`;
ein von Hand geschriebener Nachweis und ein `chmod +x` bei gelöschtem `gates-passed.head` kommen durch (Verifikation
V-3, V-5, V-8; Review INFO-3). Plan §6 nennt die Grenzen, `harness/README.md`, der Hook-Kopf und die Spezifikation
tragen sie.
