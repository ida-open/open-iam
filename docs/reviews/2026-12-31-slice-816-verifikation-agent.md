# Ergänzende Verifikation von slice-816 am 31.12.2026

**Review-Art:** Unabhängige Teilverifikation des Agentnachweises zu A.

**Gegenstand:** Erster Versuchsstand auf Basis von `631cce261` auf main mit den Änderungen in
`docs/plan/adr/belege/0241/versuchsstand.tsv`. Eigene Archivkopie des Git-Baums
`7ef8ebf290f1d8f84c4d5694c2e1c2efac7db025`.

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

- slice-816 §§2, 3 und 6,
  [LH-FA-22](../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), SPEC-540 Anm. 9, SPEC-542 Anm.
  10 Nr. 1,
[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) und Entwurf
  [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) Nr. 1 samt Fitness Function.
- Vorabverifikation, Ergänzung zum Messbericht, Protokoll und Messdateien von
  `make durchstich-abdeckung`, Ereignisse, JUnit-Berichte und beide Falllisten der
  Qualifikation ohne Agent. Keine eigenen Builds oder E2E-Aufrufe.

## Abgleich mit der DoD

**A · Serielle Messung mit Agent bestätigt.** Die Vorprüfungen liefen vor dem Messskript.
Das Protokoll nennt 53 übernommene Testeinheiten und 637 bestandene Vertragsfälle. Danach
folgen drei Integrationen, Embedded und die beiden Keycloak-Läufe nacheinander. Das Messskript
meldet 2.716 Sekunden. Der vollständige Make-Aufruf einschließlich Vorprüfungen dauerte
2.746,56 Sekunden und endete mit Exit 0. Die ergänzte Fassung des Messberichts trennt die Werte.

`durchstich.sh` wählt bei gesetzter Messvariable vor der Prüfung einer Gruppenbuchung den
seriellen Pfad. Der Test-Task erhält die Anzahl der Forks aus der Gruppendatei. Für
`openiam-durchstich-1217399-31466` belegen die Konsolenausgabe und die einzige Ereignisdatei
`group-1.tsv` eine Gruppe. Zwischen Start und Ende eines Falls war kein weiterer Fall aktiv.
Die nachfolgende Korrektur der Buchungsprüfung verändert diesen Agentpfad nicht.

Der Stand ist sauber. Commit und Artefaktdigest stimmen mit den beiden Kontrollen ohne Agent
überein. Alle 461 Methoden der 90 Klassen stimmen mit dem ungeteilten Soll überein. Jede der
470 Instanzen hat genau die Folge Registrierung, Start, Erfolg. Der sortierte Vergleich von
JUnit-Kennung, Klasse und Anzeigename gegen beide Kontrollen ist einschließlich der Häufigkeiten
gleich. Darin enthalten sind alle 15 Parameterinstanzen. Die Klassen und Anzeigenamen samt
Häufigkeiten stimmen ebenfalls mit den 470 JUnit-Zeilen überein. Die folgenden Keycloak-Läufe
belegen 14 und einen bestandenen Fall. Alle drei Laufnachweise nennen Exit 0.

**Messdateien und Bericht.** Für Embedded gibt es genau eine `e2e-embedded.abdeckung` mit
`format 1`, `einheit e2e-embedded` und `hash -`. Sie enthält 2.148 verschiedene Klassennamen
mit jeweils mindestens einer getroffenen Probe. Ihre SHA-256-Prüfsumme lautet
`448904555f547cf868580507d76563f40c1e96bdadb963d914f1f1abf0fc55c6`.
Die sechs Messdateien der Läufe mit Testumgebung tragen die zugehörigen Kennungen und Klassen.
Die Eingangs-Hashes der 22 gemessenen Testeinheiten aus dem Archiv stehen im Protokoll.
Die Modulwerte für Zeilen und Zweige in `bericht.tsv` stimmen für alle 23 Module mit den
drei Rohberichten zu Testumgebung, Testeinheiten und Vereinigung überein.

## Findings

Keine offenen Befunde zum Agentnachweis.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `tools/repo/` und `referenzanwendung/` | Auswahl des seriellen Pfads und Bindung an den Test-Task geprüft |
| Ereignisse und JUnit | Identität, Häufigkeit, Reihenfolge und Übereinstimmung mit den Kontrollen geprüft |
| Messdateien und Bericht | Köpfe, Klassen, Proben, Modulwerte und Abgrenzung der Zeiten geprüft |

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** Kein Befund aus dieser Teilprüfung. Die Übernahme bleibt offen.

**Übergabe:** Dieser Bericht schließt den offenen Agentnachweis der Vorabverifikation.
Die Qualifikation nach Korrektur der Buchungsprüfung, Annahme der
[ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md), vollständige
Verifikation und die E2E-Pflichtläufe der Closure liegen außerhalb dieser Prüfung.
