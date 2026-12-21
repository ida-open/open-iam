# Review-Report: slice-545 · Speicherkompositionsprobe — 2026-12-21

**Review-Art:** Code, Abgleich des dritten Herkunftsbausteins gegen Plan, Entscheidungen und Konventionen.

**Gegenstand:** slice-545, Diff `27f53f0c4..73055ffc1`, Prüfstand `73055ffc1`.

**Skill:** `.harness/skills/reviewer.md` Version 12 · **Modell:** GPT-6.2-sol · **Datum:** 2026-12-21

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

- `slice-545` §3, dritter Baustein der unabhängigen Herkunftsprüfung, Planstand `27f53f0c4`.
- [ADR-0140](../plan/adr/0140-speichergebundene-kompositionsproben.md) in freigegebener Fassung R2,
  [ADR-0139](../plan/adr/0139-tatsaechliche-direkte-positionsbeobachtung.md),
  [ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md),
  [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md).
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-QA-15](../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), ARC-004, ARC-087.
- SPEC-061, SPEC-076, SPEC-082, SPEC-107, SPEC-110, SPEC-401 Nr. 3, SPEC-441 Nr. 4 f), SPEC-456 Nr. 5,
  SPEC-457 Nr. 5 d), SPEC-513 Anm. 6 Nr. 3 und SPEC-542 Anm. 10 Nr. 1.
- `AGENTS.md` §3–4, Harness-Konventionen,
  [voriger Code-Review](2026-12-21-slice-545-stufe2-code-review.md),
  [gemeinsame Spec-/ADR-Nachschau](2026-12-21-slice-545-adr-0140-nachschau.md).

---

## Findings

**P-1 (HIGH).** Die Speicherkomposition verwendet eine eigene konstante Uhr, deren Double-Bindung keinen
Vertragslauf besitzt. Das Testkit führt für `Clock` bereits `CLK-CT-01` mit der geprüften MemoryClock-Bindung.

- Quelle: [ADR-0140](../plan/adr/0140-speichergebundene-kompositionsproben.md) Nr. 1, Prüfpflicht für Doubles.
- Pfad: `ProzessHerkunftSpeicherTest.kt` · `private val clock = Clock { now }`.
- Verifizierbar: nein, Review der tatsächlichen Portbindung gegen die vorhandenen Vertragsfälle.
- Klasse: Gebundenes Double ohne seinen vorhandenen Vertragsbeleg.

## Prüfergebnis

- Der legitime Fall verwendet die vorhandenen realen Freigabe-, Katalog-, Autorisierungs-, Objekt-, Engine-,
  Prozess- und Rollenteilnehmer. Die gewählte reguläre GrantPolicy-Bindung entspricht dem dafür vorgesehenen
  Referenzprofil. Die übrigen Speicherports sind im gemeinsamen MemoryDatabase-/UnitOfWork-Aufbau gebunden.
  Ihre Vertragsträger stehen im Testkit. Der testlokale Sollzustandsempfänger beobachtet die Benachrichtigung.
- Der unabhängige Prüfer wird im echten regulären Lauf aufgerufen. Er korreliert die tatsächliche direkte
  Regelposition und die erneut gelesene gespeicherte Version samt Ereignisbezug. Die ausgewählte Entscheidung
  ist durch ihre technische Kennung mit den tatsächlich beobachteten Auswertungsergebnissen sowie der wirklichen
  Befehlsvorbereitung verbunden. Die Anwendung verwendet dasselbe vorbereitete Ergebnis und dieselbe Transaktion.
- Die erneute Lesung nach Transaktionsabschluss bestätigt Zuweisungssatz, Relation, Revision, Befehl und Audit.
  Die tatsächlichen Schreib- und Befehlsbezüge werden mit den unabhängig bekannten Sollbezügen des regulären Falls
  abgeglichen. Der Prüfer schreibt keine Daten und ersetzt keine Produktentscheidung. Die getrennten technischen
  Formfälle unterscheiden eindeutige, fehlende und mehrdeutige Zuordnung; frühere tatsächliche Beobachtungen
  werden aus historischen Daten nicht erfunden.
- Vollständig beobachtet ist die Herkunftszuordnung der konkreten regulären zulässigen Speicherwirkung im
  gewählten Referenzprofil. Der Nachweis der Schutzwirkung im ausdrücklich geforderten gemeinsamen
  PostgreSQL-Durchstich nach [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md)
  und SPEC-401 bleibt F-1 der Slice-Verifikation. Die Speicherprobe ist ein zusätzlicher Unit-Beleg gemäß
  [ADR-0140](../plan/adr/0140-speichergebundene-kompositionsproben.md).

## Beobachtete Laufbelege

Die regulären XML-Berichte bestätigen `ProzessHerkunftSpeicherTest` auf JDK 21 und JDK 25 mit je vier Fällen,
null Fehlern, Fehlschlägen oder Skip und tatsächlicher Ausführung des gemeinsamen Fachfalls. Die beiden
Referenzstempel im geprüften Commit stimmen mit dem protokollierten Abschluss der Matrix-Erzeugung überein.
`make spec-abdeckung` meldet 2888 gekennzeichnete Fälle, 592 Festlegungen ohne Beleg, null Formbefunde. Der
Fallkatalog führt die vier Methoden als Unit. Die Matrix des geprüften Stands zeigt die drei von den geänderten
Build-Eingängen betroffenen Integrationseinheiten als nicht bewertet. Ihre Erneuerung und das abschließende
Gesamtgate laufen beim Implementer. Der Review hat keine Tests ausgeführt.

Die Architektur-Sollform ist bytegleich der tatsächlichen Build-Datei. Der dokumentierte Lauf der Architektur-
Beispiele meldet 41 Beispiele, 60 erwartete Befunde und sechs Schlüsselproben Exit 2. Der gemeinsame Architekturteil
war auf `b8af11aa9` bereits geprüft. Die nachgezogenen verlinkten Sensorbindungen sind im aktuellen Commit enthalten.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `referenzanwendung/src/test` · echte Fach- und Speicherbindung | geprüft, P-1 zur Uhr; ohne weiteren Befund |
| `referenzanwendung/src/test` · Beobachtung und unabhängiger Prüfer | geprüft, ohne Befund |
| `.a-check.yml`, Sollform, Build- und Architektur-Fixture-Diff | geprüft, ohne Befund |
| Stempel-Eingänge, Sensoren und Testmatrix | geprüft, ohne neuen Befund zum reviewed Codecommit |
| Produktionsquellen und veröffentlichte Verträge | Diff geprüft, im dritten Baustein unverändert |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Gebundenes Double ohne seinen vorhandenen Vertragsbeleg.

## Verdikt

**Merge-blockierend:** ja, P-1 bis zur vertragsgeprüften Bindung der Uhr. Keine weitere fachliche Abweichung.

**Übergabe:** Implementer, gezielte Nachschau des Befunds und anschließend unabhängiger Verifier.
F-1 der Slice-Verifikation bleibt offen; die neue Speicherprobe trägt den abgegrenzten dritten Baustein.
