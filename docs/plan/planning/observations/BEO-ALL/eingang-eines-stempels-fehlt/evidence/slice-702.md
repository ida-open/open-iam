**Vorgang:** slice-702
**Fund:** Das Merkmal der lokalen Stempel kannte zwei gelesene Eingänge nicht: die Dateien eines eigenen
  git-Repositorys im Arbeitsbaum und einen Verweis ins Leere unter `.cache-gradle/init.d/`. In gestellten Fällen
  übernahm die Prüfung `PASS`, das Programm selbst war rot. Behoben im Slice (`e3df5a4ef`) mit Fällen in der Probe. Für
  weitere Eingänge bleibt das Risiko offen.
**Quelle:** F-1 und F-2 im
[Review](../../../../../../reviews/2026-12-23-slice-702-lokale-stempel-fuer-dokupruefung-und-build-werkzeuge-review.md).
