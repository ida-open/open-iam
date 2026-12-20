# Nachverifikation von slice-435 am 2026-12-20

**Prüfstand:** Hauptzweig-Vorgänger `b399546e1` und die integrierten Änderungen von slice-435 bis
`9e310369c`. Gegenstand sind V-1 und V-2 des Verifikationsberichts, die Testquellen, die Fallliste,
die Abdeckungsmatrix, §8 des Slice-Plans und die Laufnachweise. Verifier, GPT-6.

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

## Befunde der ersten Verifikation

**V-1 erledigt.** Die beiden Fälle in `AuditTest` zum erschöpften Wiederholen und zum Fehlschlag beim Anfügen
des Ereignisses von VERIFIED tragen jeweils SPEC-253 Nr. 10 c). Beide prüfen RECONCILING nach dem
Zielschreiben. Der Fall zum bestätigten Rollback in `FehlerwegeKontoTest` löst beim Einfügen des Kontos
UNAVAILABLE aus und prüft PERSISTENCE_UNAVAILABLE am Worker. Sein Tag nennt SPEC-441 Nr. 2 d) und e).
Die erzeugte Fallliste enthält alle drei Zuordnungen mit Quellsatz test und Ergebnis PASS.

**V-2 erledigt.** §8 nennt die Produktions- und Unit-Testquellen von open-iam-provisioning samt Sensorbindung,
Stempeln und Abdeckungsmatrix. Diese Angaben stimmen mit dem Diff gegen den integrierten Hauptzweig überein.

## Laufnachweise

- Der Matrixlauf nach der Integration meldet 2826 Fälle mit Kennung, 592 Festlegungen ohne Nachweis und null
  Befunde. Die eingecheckte Matrix zählt 87 Unit-Fälle für SPEC-253 und 241 für SPEC-441.
- Die Provisionierungseinheiten auf JDK 21 und 25 stehen im Laufprotokoll mit `gelaufen PASS`. Die Hashes
  stimmen mit den beiden eingecheckten Stempeln überein.
- Das Protokoll von `make gates` endet mit gültiger Stempel-Selbstprobe. Der lokale HEAD-Nachweis nennt
  `9e310369c`. Der unabhängig berechnete Hash des Arbeitsbaums entspricht dem Hash des Gate-Laufs.
  Für die Integrationseinheiten und den Generator meldete die Prüfung gültige Stempel.
- Der Diff gegen `b399546e1` enthält keinen E2E-Auslöser nach SPEC-542 Anm. 10 Nr. 7.

## Verdikt

V-1 und V-2 sind geschlossen. Beide Lieferpunkte sind belegt. Freigabe zur Slice-Closure mit den
administrativen Pflichten aus §2 des Plans.
