# Verifikation: slice-421 — 2026-12-15

**Review-Art:** Verifikation gegen Plan, DoD, Spezifikation und Entscheidungen.

**Gegenstand:** `slice-421`, Diff von der veröffentlichten Hauptzweigbasis
`918b192811ff2f84f400f9c5475d63d980e2a217` bis `fa162cc6d508aea5c31a4da819808bf386800482`.
Arbeitsbaum des Laufs ist `open-iam-slice-421-pruefung`, Zweig `verifikation-slice-421`.

**Skill:** `.claude/agents/verifier.md` · `v7.0.0` · `regelwerk/modul-11-verification.md` ·
**Modell:** GPT-6 (Codex) · **Datum:** 2026-12-15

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

- `slice-421` §1 bis §7, `wave-011-testabdeckung` §5, Grenzen von `slice-437` und `slice-439`,
  `slice-434` §1 Nr. 4, 17 und 18 sowie `slice-450` und `slice-451`.
- `AGENTS.md` §3.7 bis §3.9 und §6, `.claude/commands/implement-slice.md` Schritt 22.
- [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1, 3 bis 6,
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 4, 7 und 8,
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 2, 5 und 6,
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) Nr. 1 bis 3.
- `SPEC-513` Anm. 6 Satz 3, `SPEC-542` Anm. 10 Nr. 6 und 7 und `SPEC-545` Anm. 12 in den
  [Festlegungen der Harness-Werkzeuge](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge).
  Die fachlichen Vertragsstellen stehen an den Fällen. Der Slice ändert keinen Vertrag des Lastenhefts.
- Erstbericht auf `9d4e300df4d6ec78e6b1e7baaeba6ea47b72947f` und Nachschau auf
  `e661da6d9142f81144fc7670e918d1726fcf0ab5`, jeweils über `git show` geprüft.

---

## Findings

Keine neuen Befunde nach `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.
Die fünf mittleren Befunde des Erstberichts sind auf dem Prüfstand geschlossen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf-engine` · Version und Schreibresultat | Snapshot-Version, fremde Version, ungeschriebener Auditentwurf und eigener History-Befund passen zu den Fallkommentaren. |
| `blf-engine` · Objektbefehle und Abweisungen | Protokoll und Speichervergleiche halten die Sperrfolge und Fachwirkung fest. Die Guard-Abweisungen zählen die geteilte Rechtezählersperre. Bei den Vorteileabweisungen zählen zusätzlich Bestandsvergleiche und der letzte Auditgrund. Die Prüfung `actors.all { it.checked }` trägt die Aussage für vorhandene Urheber. |
| `blf-engine` · Fremdmandant und N-4 | Der Fremdmandantenfall beobachtet die Abweisung vor der Guard-Prüfung und lässt zwei Ausnahmearten zu. Die Kennung für den Guard-Vertrag entfällt dort. N-4 prüft das Guard-Argument einschließlich seiner leeren Form. Beide offenen Festlegungen trägt `slice-434` §1 Nr. 17 und 18. |
| `blf-engine` · Outbox und Neuberechnung | Der Starter-Fall liest Reihenfolge, Zeilenidentität und am Starter die Aufrufertransaktion. Der Fehlerfall liest Ausnahmeart und Endbestand. Die Neuberechnung trägt die Grenzen der Anlageausnahme, Wertvergleich, Vermerk und CAS-Aufruf. Die Festlegung der CAS-Abbruchform trägt `slice-434` §1 Nr. 4. |
| `open-iam-access` · Katalogfälle und Zuweisungsschranke | Isolation über beide Kataloge und vollständige Leselisten passen zu den Tags. Bestehende Katalogkennungen behalten ihre Quellorte. Der `REVOKED`-Fall liest Audit und Ereignisentwurf. Der geplante Entzugsaufruf liest `APPLIED`, den ersten Sperraufruf und leere Relationsschreibungen. |
| `open-iam-identity` · Directory und Quellenattribute | Gelieferte Lebenszyklus- und Personenfelder sowie Wirksamkeit passen zu den Fall-Tags. Bei Quellenattributen gelten zwei direkte Teilbelege für die konfigurierte Menge und den Lesefehler. Die Prüfung der eigentlichen Mutation liegt im bestehenden `MutationGuardTest`. |
| Domain und Typartefakte | Owner-Paar, Formabweisung und Providerlisten sind durch die Orakel gedeckt. Die Paketdatei bleibt Kontext. Die Typregistratur wird in der Referenzanwendung geprüft. |
| Wirksame Tags | Die neuen Tags sind den tragenden Fällen zugeordnet. Die Klassen-Tags und direkten Tags in den bearbeiteten Bereichen wurden zusammen gegen die Teilzusagen und ihre Orakel gelesen. Die Grenzen der sechs Helfer sowie der Quellsätze `integration` und `durchstich` sind eingehalten. |

## DoD und Entscheidungen

| DoD aus §2 | Ergebnis am Verifikationsstand |
|---|---|
| Umformen und Bilanz je Datei | Die Falltabelle in §3 benennt das Orakel, Kontext oder den Folge-Slice zu den Altkommentaren. Die Dateibilanz liegt als Laufbeleg vor. Ihre Übernahme in §7 erfolgt an der Closure. |
| Matrix nach dem letzten Hauptzweigstand | Bestätigt durch den eigenen Lauf. Die neu erzeugte Matrix ist bytegleich mit der auf dem Prüfstand committeten Matrix. |
| Vollgate, Stempel und Umzugsbilanz | Der archivierte Vollgate-Lauf gehört zum Prüfstand und endete mit Exit 0. Die Umzugsbilanz zählt 2456 Fälle auf beiden Seiten mit 0 bilanzpflichtigen Einträgen und 0 Befunden. Die eigene Stempelprüfung bestätigt alle Integrations- und Generatorstempel. |
| Unabhängiger Review-Report | Erstbericht und Nachschau liegen als zwei committete Reports vor. F-1 bis F-5 sind geschlossen. |
| Doku-Update bei öffentlichem Vertrag | Der Diff besteht aus Testkommentaren, Daten der Matrix und der Stempel sowie Slice-Belegen. Die Prüfung ergibt keine Änderung eines öffentlichen Vertrags. |
| Closure-Notiz mit Steering-Loop-Lerneintrag | §7 verweist auf die Belege. Der Planner ergänzt die Closure-Notiz mit Lerneintrag und die Dateibilanz vor dem Statuswechsel. |
| Beobachtungs-Register | Die Eingangsanker stehen in §8. Zuordnung und Registerstand gehen an den Planner. §7 nennt den Ausgang an der Closure. |
| Risikoausgänge aus §6 | Klassenweite Fehlzählung abgefangen durch die Fallzuordnung. Breitere Stempelinvalidierung eingetreten und durch die Test- und Integrationsläufe abgedeckt. Matrix am letzten Hauptzweigstand neu erzeugt. Die Closure hält die Ausgänge in §7 fest. |
| Paarungen Anker, Folge-Slice und Register | Wellenpflicht. Der Planner hält die Paarungen an der Wellen-Closure gegen den Bestand. |

Der Plan-vs-Code-Diff umfasst 14 Kotlin-Dateien in sechs Testprojekten, Matrix, Slice-Plan und Stempel. Nach Entfernen
vollständiger KDoc-Blöcke ohne Code auf der schließenden Zeile sind die 14 Dateien bytegleich. Die unabhängige
Quellerkennung liefert dieselben Fallnamen und -pfade. Die sechs Projekte zählen 56 Testdateien mit 414 Fällen und
sechs Helfer. Mit mindestens einer Kennung sind am Start 242 Fälle und am Prüfstand 308 Fälle erfasst, am Prüfstand
bleiben 106 Fälle ohne Kennung. Gegen die Hauptzweigbasis kommen 84 wirksame Fall-Kennungs-Zuordnungen hinzu,
13 sind präzisiert und 4 entfallen. Gegen den ersten umgeformten Stand umfasst die Nacharbeit 16 einzeln geprüfte
Präzisierungen mit `PASS` und drei Entfälle. Gezählt wird je Datei, Klasse, Fall, Kennung und Kriterium.

Die Form und die Wirkung je Fall folgen
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).
Die vorhandenen Vertragskennungen wie `ERS-CT-01`, `PRS-CT-01` und `ISO-01` bleiben an ihren vorhandenen Quellorten.
Kennungsform und ihre Matrixbindung tragen `slice-450` und `slice-451`. Die JaCoCo-Zähler für Zeilen und Zweige aller
22 gemessenen Module sowie ihre Untergrenzen stimmen mit dem Startlauf überein. Das Gate führt weiterhin den
Selbsttest des Matrixerzeugers. Die Matrix des Bestands bleibt ein eigenes Target.

Die E2E-Auslöser sind Referenzanwendung, Rahmen und die in der Spezifikation genannten E2E-Skripte samt ihren
aufgerufenen Skripten. Im Diff liegt keiner dieser Pfade. Er enthält erzeugte Unit-Stempel der Referenzanwendung.
Die Verifikation lief ohne Docker. Ein E2E-Pflichtlauf ist für diese Slice-Closure nicht ausgelöst.

## Laufbelege

- **Eigener Lauf `make -j2 stempel-check spec-abdeckung`**, mit 6 GiB Speichergrenze und 1500 Sekunden Zeitgrenze.
  Exit 0. `test-open-iam-access-types-jdk21` und `test-open-iam-identity-types-jdk21` liefen als Stichproben mit
  `PASS`. Das Protokoll nennt keinen fehlenden, ungültigen oder nicht stempelbaren Integrations- oder Generatorstempel.
  Die fünf Dateien führen `PASS` für Archiv-Integration, Persistenz-Integration, Keycloak-Integration und die zwei
  DDL-Generatoren. Die Fallliste stimmt bytegleich mit dem Beleg der Nacharbeit überein. Die Matrix meldet
  2065 Fälle mit Kennung, 511 Festlegungen ohne Nachweis und 0 Formbefunde. Der erste Aufruf mit einem Leerzeichen
  als Stichprobentrenner endete an der Parameterprüfung mit Exit 2 und liegt als separater Vorläufer vor.
- **Archiviertes `make gates` auf `fa162cc6d508aea5c31a4da819808bf386800482`**, Exit 0. Der unabhängig berechnete
  Baumhash aus `gates-passed.diffsha` lautet
  `6bfbc7670b5bc993dcc45f81ca90a93758d54b3f5f36fb7c19a5cc52e7c99a1e`.
  Der Bericht zählt 558 Vertragsfälle mit `PASS`, davon 406 aus `blf-testing` und 152 aus `open-iam-testing`.
- **Archiviertes `make integration-test` auf `408427d67588eaa885912cced52e6be4ae62c4c1`**, Exit 0.
  Das Protokoll enthält den ausgeführten Task `:open-iam-connector-keycloak:integrationTest` und `gelaufen PASS`.
  Dabei entstand der Keycloak-Stempel mit Eingang `f49d81e10c36dfe8dc50a0ec1c310d4df79433279fd4805eff237ee4ccc5e776`.
  Er gilt am Prüfstand weiterhin. Der DDL-Generator der Persistenz lief im selben Aggregat als Stichprobe.

Eigene Protokolle stehen unter `.harness/state/runs/slice-421-verifier/`. Die Originale stammen aus dem
Implementer-Arbeitsbaum, `.harness/state/runs/slice-421/`, dort `start-918b19281/`, `vor-gates/`,
`nacharbeit-5761fe73e/`, `gates-fa162cc6d/` und `integration-408427d67/`.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Keine. „Kommentar sagt mehr als der Code“ aus dem Erstbericht geht zur Closure.

## Verdikt

**Merge-blockierend:** nein. Die fachlichen Lieferpunkte und der Prüfstand sind bestätigt.

**Übergabe:** Der Planner verankert die nachgewiesenen Dateizahlen, Risikoausgänge und den Lerneintrag in §7,
führt das Beobachtungs-Register und belegt den Stand auf `main`. Die Paarungsprüfung gehört zur Wellen-Closure.
