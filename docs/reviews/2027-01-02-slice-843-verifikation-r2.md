# Verifikation von slice-843 am Stand d72769dfd, Teil 2 — 2027-01-02

**Review-Art:** Unabhängige Verifikation von DoD, Entscheidungen und Plan gegen Code vor der Closure.

**Gegenstand:** Zweig `slice-843` am Stand `d72769dfd`, dazu `6175986a6`, das allein §7 und `mutationen.tsv`
ergänzt.

**Rolle:** Verifier nach `.claude/agents/verifier.md` und `v7.0.0` · `regelwerk/modul-11-verification.md`
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-02

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse**.
> Ein `pfad`-Feld auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:** Plan von slice-843, [ADR-0249](../plan/adr/0249-ergebnisse-je-testklasse-uebernehmen.md),
`SPEC-542` Anm. 10 Nr. 12 und 13, Teil 1 dieser Verifikation, Review und Nachschau, der Plan von slice-844 auf `main`
und auf seinem Zweig.

---

## Verdikt

**Der Code erfüllt die Zusage „auf `main` ausgeschaltet“. Eine Auflage vor dem Merge nach `main` (V-3).** V-1 und V-2
sind behoben. Offen sind die E2E-Abschlussläufe, der Abschluss von §7 und die ganze Probe der Auswahl.

## Findings

| Nr. | Stufe | Stelle | Befund |
|---|---|---|---|
| V-3 | MEDIUM, Auflage vor dem Merge | Plan von slice-844 auf `main` und auf dem Zweig `slice-843` | Er führt die übergebenen Punkte nicht: weder die Freigabe der Persistenz noch ihren Sicherheitsnachweis, die 50 %, die fünf Mutationen oder die Lücke „rot, abgeschaltet, bestanden“. Sie stehen allein auf dem Zweig `slice-844`. Nach dem Merge von slice-843 verweist §2 auf einen Plan, der sie nicht nennt. Der Plan von slice-845 und die Roadmap auf `main` lassen slice-844 sogar entfallen; dann fiele auch der Nachweis weg |
| V-4 | LOW, Hinweis | `.claude/commands/close-welle.md`, Schritt 1; Plan §1, zweiter Punkt der Ausschlüsse | „Jede Testklasse fährt, keine wird übernommen“ stimmt ohne Freigabe nicht. `VOLLER_LAUF=welle-closure make integration-test` übernahm am geprüften Stand alle fünf Einheiten aus ihren Stempeln. Das entspricht `SPEC-542` Anm. 10 Nr. 13 h), die allein Einheiten mit Einträgen nennt, und ist ohne Gefahr: Diese Stempel stammen aus Läufen jeder Testklasse. Falsch ist allein der Satz |
| V-5 | LOW, Hinweis | `docs/reviews/` | Review und Nachschau enden vor `458532dcd`, `dba2b4ecb` und `536ff3748`. `458532dcd` hat diese Verifikation mit eigenen Fällen geprüft, die beiden anderen hat sie gelesen. Ohne Freigabe wirken sie auf `main` nicht. Der Bericht von slice-844 sollte sie mitnehmen, bevor dort gemessen wird |

**Was V-3 behebt.** Der Plan von slice-844 in der Fassung seines Zweigs kommt vor oder mit dem Merge nach `main`, samt
ADR-0252 und ADR-0254, auf die er zeigt. <!-- d-check:ignore (kommt mit adr-0254) -->
Oder der Plan auf `main` bekommt einen Abschnitt „aus slice-843 übernommen“ mit
den fünf Punkten, und der Satz zum Entfallen gilt allein noch für den E2E-Teil.

## Ohne Freigabe: kein Weg an der Ausschaltung vorbei

`freigabe.tsv` enthält allein den Kopf. Gefahren sind 33 Aufrufe in einem Wegwerfklon, mit dem echten `stempel.sh` und
`integration-test.sh` und Stellvertretern für Gradle und Docker. Der Stellvertreter hielt fest, welche Umgebung Gradle
erreicht.

| Vorbelegung des Aufrufs | `make`-Weg (`stempel.sh integration`) | `integration-test.sh` direkt |
|---|---|---|
| keine | fährt, Aufzeichnung aus, Stempel nach `PASS` | fährt, Aufzeichnung aus, kein Stempel |
| `OPENIAM_KLASSENAUSWAHL`, `_TASK`, `_EINTRAEGE`, `_WECHSELND`, `OPENIAM_AUFZEICHNUNG_ABLAGE` | wie ohne; keine davon erreicht Gradle | ebenso |
| `_MODUS` `aus`, `auswahl` | fährt, Aufzeichnung aus, Stempel nach `PASS` | fährt, Aufzeichnung aus, kein Stempel |
| `_MODUS` `voll` | Exit 2 vor dem Lauf | fährt, Aufzeichnung aus, kein Stempel |
| `_MODUS` `freigabelauf` | Exit 2 vor dem Lauf | Exit 2 ohne eigene Ablage; mit ihr der Freigabelauf, der keinen Stempel schreibt |
| `_MODUS` unbekannt; `OPENIAM_AUFZEICHNUNG=2` | Exit 2 vor dem Lauf | Exit 2 vor dem Lauf |
| `_ABLAGE` | Exit 2 vor dem Lauf | fährt, Aufzeichnung aus, kein Stempel |
| `OPENIAM_AUFZEICHNUNG=1` | Probelauf: fährt alles, kein Stempel | ebenso |
| `OPENIAM_DURCHSTICH_ABDECKUNG`; `VOLLER_LAUF` je Projekt | Exit 2 vor dem Lauf | nicht gefahren |
| Gradle endet rot, mit und ohne Vorbelegung | Exit 1, kein Stempel | Exit 1 |
| Bericht der Vertragsfälle fehlt | Exit 2, kein Stempel | Exit 2 |

Das Plugin, das Testklassen auslässt, hängt allein an `OPENIAM_KLASSENAUSWAHL`; beide Skripte entfernen die Variable
oder setzen sie erst mit Freigabe. `make test` startet Gradle mit leerer Umgebung. Wer Gradle von Hand ruft, kann
Testklassen auslassen, bekommt aber keinen Stempel. Der echte Lauf bestätigt es: Die Persistenz hat 46 Berichte mit 304
Fällen, Archiv und Keycloak je einen. Keiner ist rot oder übersprungen, und jeder Bericht nennt „keine Freigabe“ und
„Aufzeichnung aus“.

## DoD

| DoD | Verdikt | Grundlage |
|---|---|---|
| **A** Auswahl mit Begründung, Beleg durch Proben | bestätigt, sobald die ganze Probe der Auswahl grün ist | V-1 nachgestellt, siehe unten; Mutationen gelesen |
| **Ausgeschaltet auf `main`** | bestätigt | 33 Aufrufe, Berichte des echten Laufs |
| **Übernahme ohne Änderung** | bestätigt | Protokoll am Stand `536ff3748`: 434 s, dann 29 s, beide grün. Seither änderte sich an Auswahl, Sonde, Listen und Laufskript nichts |
| Übergabe an slice-844 | im Plan von slice-843 richtig; am Ziel nicht bestätigt: V-3 | Beide Fassungen gelesen |
| `make aufzeichnung-probe`: Teilmuster, Archivinhalt | bestätigt | Probe am Stand ganz gefahren: `PASS`; darin der Fall „ech“; beide Mutationen in `mutationen.tsv` rot (`N5-woerter`, `T-archivinhalt`) |
| `make gates`, Mutationen in §7 | bestätigt | Der Nachweis nennt den Dateibaum von `3a54a12ad`; bis `d72769dfd` änderten sich allein drei Stempel der Integration. §7 und `mutationen.tsv` nennen beide 176, alle rot |
| `make stempel-check` | bestätigt | Am Stand ohne Docker und Gradle gefahren: Exit 0. Alle fünf Einheiten der Integration und des Generators haben einen passenden Stempel |
| E2E | offen, Closure | Beleg folgt getrennt, auf dem Stand, der nach `main` geht |
| Review und Verifikation | bestätigt, mit Hinweis V-5 | `docs/reviews/` |
| Dokumentation | bestätigt, mit Hinweis V-4 | V-2 behoben; `harness/README.md`, Bauanleitung, Sensor-Beschreibungen und Rollen gelesen |
| §7, Register, Risiken | offen, Closure | Lerneintrag steht; Register, Ausgang je Risiko und E2E fehlen, §7 sagt es selbst |

**Einstufung.** A und die Ausschaltung sind korrektheitskritisch: Ein zu Unrecht übernommenes `PASS` ist eine falsche
Freigabe.

## Frühere Befunde

**V-1 ist behoben.** Je Fall ein grüner Lauf, ein unveränderter, dann die Änderung:

| Änderung am benutzten Typ | Mit Eintrag | Leere Ablage |
|---|---|---|
| Zwei Felder, zwei Schnittstellen, zwei Komponenten eines Records, zwei Annotationen getauscht (vier Fälle) | fährt, `AUFBAU`, Exit 1 | Exit 1 |
| Zwei Komponenten getauscht, gelesen über den Namen des Parameters | fährt, `AUFBAU`, Exit 1 | Exit 1 |
| Annotation an einer Komponente entfernt | fährt, `AUFBAU`, Exit 1 | Exit 1 |
| Gegenprobe: anderer Wert eines Felds | fährt, Exit 1 | Exit 1 |
| Gegenprobe: allein ein Kommentar | übernommen, Exit 0 | Exit 0 |

Jeder unveränderte Lauf übernahm jede Testklasse, jeder geänderte fuhr allein die betroffene.

**V-2 ist behoben.** `close-welle.md` nennt `VOLLER_LAUF=welle-closure`; zum Satz daneben V-4.

## Die übergebenen Punkte auf dem Zweig slice-844

| Punkt | Stelle dort |
|---|---|
| B, eingebaute Fehler der Persistenz | DoD B; B6 mit ihrer Liste, ohne `methode-ausgefuehrt` |
| C, 50 %, drei Änderungen, 2 % | DoD C; B9, B10 |
| Erste Freigabe der Persistenz | §1, DoD B, B6, Startbedingungen |
| Fünf Mutationen mit echten Läufen | DoD B, B11, Tabelle `m1` bis `m5` |
| Lücke „rot, abgeschaltet, bestanden“ | Tabelle „Folgen nicht bestandener Läufe“, mit roten Mutationen |
| A1 und A14 am echten Lauf mit Freigabe | nicht wörtlich: B9 und B11 fahren den unveränderten Lauf der Persistenz; das A14 dort meint etwas anderes. Den ersten echten Lauf nach der Freigabe verlangt keine Zeile |

§6 und §7 von slice-843 beschreiben die Lücke richtig: Sie steht in `Auswahl.java`, wirkt ohne Freigabe nicht und
verstößt erst mit ihr gegen `SPEC-542` Anm. 10 Nr. 13 f).

## Plan gegen Diff

Kein Fund. Die Messung ist in §3 nach slice-844 gelegt; Code für sie liegt ohne Wirkung auf `main`.

## Offen

- Die ganze Probe der Auswahl am Endstand.
- E2E-Abschlussläufe, Register, Ausgang je Risiko, Häkchen.

## Selbst gefahren, nur gelesen, nicht geprüft

- **Selbst gefahren**, in eigenen Klonen: die 33 Aufrufe, acht Fälle zum Aufbau einer Klasse, `stempel.sh check` und
  `integration`, auch mit `welle-closure`, dazu `aufzeichnung-probe.sh` ganz.
- **Nur gelesen:** Nachweis 46 von 46, `make gates`, die Mutationen, `dba2b4ecb`, `536ff3748`.
- **Nicht geprüft:** der Freigabelauf mit echten Läufen. Gradle, Docker, Integration und E2E fuhr die Verifikation
  nicht.

---

## Nachtrag des Planners zur Closure, 2027-01-02

Diesen Abschnitt schrieb der Planner, nicht die Verifikation.

- **V-3 behoben mit `c75308a96`:** Der Plan von slice-844 steht dort in der Fassung seines Zweigs, samt den beiden
  Entscheidungen, auf die er zeigt. Er nennt zusätzlich den ersten echten Lauf nach der Freigabe (B13) und den Umfang
  aus V-5. Roadmap und Plan von slice-845 sagen nicht mehr, dass slice-844 entfallen kann. Die Auflage ist erfüllt, wenn
  `c75308a96` im selben Push wie slice-843 nach `main` geht.
- **V-4 behoben mit `45bf9f0c5`:** `close-welle.md` und §1 des Plans unterscheiden Läufe mit und ohne Freigabe; den
  Wortlaut hat der Nutzer angenommen.
