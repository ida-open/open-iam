# Ergänzende Verifikation von slice-816 an der Closure am 31.12.2026

**Review-Art:** Abgleich der vorgelegten Abschlussbelege, Falllisten und Folgeaufträge.

**Gegenstand:** Git-Baum `ba114a386f7a4cb92acaa726f34e85995192f091` aus der eigenen Archivkopie der
Lieferverifikation. Basis auf main ist `761c08470`. Die Abweichungen stehen in
`docs/plan/adr/belege/0241/lieferstand.tsv`. Hinzu kommen diese Liste selbst,
`dienstmessungen-lieferstand.tsv` und die Ergänzung von `messbericht.md` im selben Verzeichnis.

**Rolle:** Verifier nach `.claude/agents/verifier.md` und `v7.0.0` · `regelwerk/modul-11-verification.md`.
**Berichtsform:** `.harness/skills/reviewer.md` Version 18 · **Modell:** OpenAI Codex GPT-6 · **Datum:** 2026-12-31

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

**Eingangs-Kontext**

- slice-816 §§1–7, Lieferverifikation,
  [LH-FA-22](../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
  SPEC-542 Anm. 10 Nr. 1 und 5 bis 7,
  SPEC-088, SPEC-089, SPEC-283 Nr. 4,
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md),
  [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md) und
  [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md).
- Protokolle der Closure, Laufnachweise, JUnit-XML, Embedded-Ereignisse, Fallliste, Einzelberichte,
  Matrix und Befundlisten des ersten Vergleichs und des Abschlusses, Entwürfe von slice-817 und slice-818.
  Die Closure führte die beiden Targets aus. Meine Prüfung wertet ihre Belege aus.

## Abschlussläufe

Die drei Laufnachweise nennen denselben sauberen Commit
`31455fdb31bbbae00c62f8e1ba640998ace3697c` und denselben Artefaktdigest
`sha256:b1514b475165e2dd7cdb5ea114e57a3a42f23692759ba06e4e43440a6fad1f8e`.
Der Commit enthält den Hauptzweig bis zur geprüften Basis. Die Targets liefen nacheinander.
Der Embedded-Erfolg ist vor dem Start des Keycloak-Aufrufs geschrieben. Alle drei Laufkennungen
in den Einzelberichten und der Matrix entsprechen den Laufnachweisen.

| Target | Wartezeit in s | Laufzeit in s | Exit | Bestandene Fälle |
|---|---:|---:|---:|---:|
| `make e2e-embedded` | 0,059 | 2.150,48 | 0 | 476 |
| `make keycloak-e2e-embedded` | 0,210 | 204 | 0 | 14 und 1 |

Auf `legion7i16` mit 20 logischen CPUs und 33.362.550.784 Bytes RAM blieben nach 2 GiB Reserve
31.215.067.136 Bytes für Buchungen. Je Gradle-Scope galten 300 % CPU, 4 GiB RAM und kein Swap.
Die Zeitgrenzen betrugen 5.400 und 3.600 Sekunden. PostgreSQL erhielt 200 % und 1 GiB, jedes Archiv
100 % und 512 MiB, Keycloak 200 % und 1,5 GiB. Während Embedded liefen die Skalierungsmessung von
slice-572 und zeitweise Gates von `odata-recorder`. Der Keycloak-Monitor zeigt daneben Gates von
`odata-recorder`. Kein überlappendes E2E-Target eines anderen Slice ist in den Protokollen erkennbar.

**Embedded.** Beim Start waren 16,25 GiB belegt. Ein weiteres Profil mit 16,25 GiB hätte das
gemeinsame Budget überschritten. Der Runner wählte vorab den vollständigen seriellen Lauf mit
8,25 GiB einschließlich Steuerung, Generator und vier Archivplätzen. Alle 220 aufgezeichneten
Generator-Kennungen haben Messwerte, auch wenn Docker beim späteren Lesen bereits entfernte
Container meldete. Der Runner bestätigte den Erfolg nach der Abschlussprüfung.

Die Ereignisse ergeben 91 Klassen, 467 Methoden und 476 verschiedene JUnit-Kennungen mit jeweils
genau einer Folge aus Registrierung, Start und Erfolg. Die sortierte Liste der Kennungen stimmt
bytegenau mit beiden Varianten der letzten Rechnerprüfung überein. Das belegt die Fallgleichheit
über die Ergänzung der Messunterlagen hinweg. Der Vergleich am selben Digest zwischen Gruppen
und serieller Kontrolle gehört zur gesonderten Rechnerprüfung.

**Keycloak.** Die gemeinsame Buchung von 8,75 GiB enthält zwei Archivplätze, 256 MiB für die
Steuerung und 1 GiB für den Schemagenerator. Belegt sind Grenzen und Messungen für den
Gradle-Scope und die Compose-Dienste. Die 1 GiB für den einmaligen Generatoraufruf sind ein
Budgetansatz. Für diesen Hilfsprozess außerhalb von Compose fehlt ein eigener Messwert und
eine wirksame Einzelgrenze ist nicht nachgewiesen.
[ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) Nr. 2 verlangt die Einbeziehung der
Hilfsprozesse ins Budget. SPEC-542 Anm. 10 Nr. 6 b) und
[ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md) binden die Einzelgrenzen an
Scope und Dienst. Die zusätzliche Kontrolle der Generator-Kennungen aus slice-816 §§1 und 3
gilt für Embedded. Aus dieser Abgrenzung folgt kein erneuter Keycloak-Lauf mit Wrapper.

**Ergebnisse.** Die JUnit-Berichte aller drei Tasks enthalten zusammen 491 erfolgreiche Fälle,
ohne Fehler oder Auslassungen. Der Abgleich nach Klasse, Anzeigename und Häufigkeit mit den
Einzelberichten stimmt für jeden Task. Für Embedded stimmen die Daten mit den Erfolgsereignissen
überein, für Keycloak mit der Ergebnisliste des Monitors.

## Zusatzbericht und Folgeaufträge

Die Vorprüfung mit `make spec-abdeckung` meldete null Befunde. Die dabei gesicherte Fallliste
hat SHA-256 `49619b26ffe5927dc4c14cba3d7ce5d948333c5f71e1112af50f3a4f32fe1aef`.
`make e2e-report` scheiterte mit Skript-Exit 1 und Make-Exit 2. Die sortierte Befundliste
des Abschlusses hat SHA-256 `34e96b625841b3dd4ceaedc9c0264f02ed88075a355d36a26d7593397bd3532c`.

| Befund | Erster Vergleich | Abschluss |
|---|---:|---:|
| Anforderung ohne bestandenes Szenario | 43 | 43 |
| Verschiedene Meldungen ohne Szenariokennung | 361 | 363 |
| Als nicht ausgeführt gemeldete Methoden | 6 | 6 |
| Insgesamt | 410 | 412 |

Der beidseitige Abgleich zeigt keine entfallene Meldung. Die 363 Zuordnungsmeldungen verteilen
sich auf 81 Klassen und auf 348 Meldungen für Embedded, 14 für Keycloak und eine für den ganzen
Weg. Die sechs Methoden betreffen dieselben 15 ausgeführten Parameterinstanzen wie im ersten
Vergleich. Ihre Zuordnung einschließlich gleichlautender Anzeigenamen ist Gegenstand von slice-817.

Beide neuen Meldungen gehören zu `ProzessfortsetzungDurchstichTest`. Die folgenden Fälle
bestanden und tragen im Bericht keine Szenariokennung.

- „ein Schreibkonflikt zählt einen Versuch und erst der nächste Lauf setzt fort“
- „nach dem Neustart bleibt die Vergabe an die weitere Person aus“

Die übrigen vier Fälle dieser Klasse tragen POL-E2E-064. Die beiden Anlagen zum ersten Vergleich
und zum Abschlusslauf enthalten jeweils bytegenau die gesicherte Befundliste. Die SHA-256-Werte
der Codeblöcke einschließlich des letzten Zeilenumbruchs stimmen mit den Angaben in slice-818 §3
überein. Laufkennungen, Stände und Digests entsprechen den Nachweisen der jeweiligen Prüfung.

Die Ergänzung von slice-818 §§1–4 erfasst beide Listen und die zwei zusätzlichen Meldungen.
Die DoD verlangt für jeden Eintrag beider Listen den Ausgang am Prüfstand nach der Korrektur aus
slice-817. Die beiden Zusatzmeldungen erhalten je eine eigene Zeile. Der beidseitige Abgleich
schließt aufgeteilte, weggefallene und neu hinzugekommene Befunde ein. Die gesicherten Fall-
und Ergebnisdaten decken den Eingang aus slice-816 für slice-817 ab. Für den Start von slice-818
bleibt ein Bericht am Bestand mit der Korrektur aus slice-817 erforderlich.

## Findings

Keine offenen Befunde zu den Pflichtläufen von slice-816. Die Vollständigkeit der fachlichen
Szenariomatrix bleibt offen. Der Zusatzbericht belegt keine Release-Abnahme.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Laufnachweise und Startprotokolle | Reihenfolge, Stand, Budgetentscheidung, Zeiten und Exit geprüft |
| Ereignisse, XML und Einzelberichte | Identität und Häufigkeiten im jeweils verfügbaren Umfang geprüft |
| Matrix und Befundlisten | Mengen in beiden Richtungen geprüft, Zuständigkeiten der Folgeaufträge abgeglichen |

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** Kein Befund aus der ergänzenden Verifikation der Abschlussläufe.

**Übergabe:** Der Planner sichert die Nachweise in §7 und die beiden Vergleichsstände für die
Folgeaufträge. Die Bestätigung gilt für den geprüften Stand. Bei einer Änderung außerhalb der
Ausnahme nach SPEC-542 Anm. 10 Nr. 6 b) sind beide Targets erneut auszuführen.
