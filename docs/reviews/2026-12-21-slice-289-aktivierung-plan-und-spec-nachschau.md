# Review-Report: slice-289 — Aktivator, Wirkbeginn und Altbestandsübergang — Nachschau 2026-12-21

**Review-Art:** Design- und Plan-Review, gezielte Nachschau der R1-Befunde.

**Gegenstand:** Eingefrorene Patches `spec-sicht-r2.patch` und `plan-r5.patch`, Basis `main` `edae4598f`.
SHA-256 Spec-/Sichtpatch: `2165510c3db2d22ae2be78a8140b8ebf294adb714e4e52080709475634543fc9`.
SHA-256 Planpatch: `50f40f98c5014f71b524d7d30ebfa973e3ef79e3e5b74973502489e6ad1a0518`.

**Skill:** `.harness/skills/reviewer.md` Version 12 · **Modell:** GPT-6 · **Datum:** 2026-12-21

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

R1-Review F-1 bis F-5, finaler Patchstand, unveränderter Eingangs-Kontext des R1-Reviews. Besonders gelesen:
SPEC-005 Nr. 4 und Nr. 6, SPEC-041 e), SPEC-440 Nr. 6 und SPEC-402 Nr. 1/2, SPEC-441 Nr. 3 b),
[LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-07](../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich),
[LH-FA-34](../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
[LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität).

---

## Findings

Alle fünf Befunde des R1-Reviews sind geschlossen. Keine weiteren Findings im geprüften Umfang.

## Negativbefunde

- **F-1.** SPEC-005 Nr. 4 a) hält je weiterer Festlegung einen eigenen Datensatz und wählt für die Instanz den
  kleinsten sie erfassenden Grenzstand. Die erste wirksame Festlegung bleibt in Actor, Urhebermenge und Zeit
  maßgeblich; die spätere erfasst auch Instanzen jüngeren Stands. Die Auswahl folgt dem Abbruch ab Aktivierung
  nach [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)
  und der nachvollziehbaren Audit-Herkunft nach
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit). Sie lässt die einmal eingetretene
  Wirkung, gebundenen Stände und Restore-Regel bestehen. Die Architektur-Sicht nennt den Actor der ersten
  erfassenden Festlegung. §3 benennt die regulären weiteren Aktivierungen vor Verarbeitung und zwei wartende
  Instanzen verschiedener gebundener Stände. Das Actor-Orakel verwendet verschiedene Principals, wie im
  R1-Finding festgehalten. Der Prüfbericht hält je Instanz genau ein Audit und den tatsächlichen zugehörigen
  Aktivator fest. Der geänderte interne Port, der echte Teilnehmer und der vorhandene Prozessdurchstich
  tragen den Fall.
- **F-2.** §3 prüft aufeinanderfolgende unterschiedliche Clock-Ablesungen innerhalb derselben Aktivierung. Die
  bei der Gültigkeitsprüfung tatsächlich verwendete Zeit wird festgehalten und gegen den Teilnehmerwert
  verglichen. Getrennte reguläre Übergabe-, Aktivierungs- und Verarbeitungszeiten sowie persistierter Wirkbeginn
  und Abbruchmarke bleiben zusätzliche Beobachtungen. Die vorhandene uhrgebundene Katalogprüfung und der
  PostgreSQL-Durchstich geben diesem Vergleich einen konkreten Träger.
- **F-3.** Lieferpunkt 2 führt die Einrichtung des alten Entwicklungsstands einschließlich Gegenfällen aus §3.
  Der Plan behält drei Lieferpunkte und bindet die externen Einrichtungsfälle und die regulären Produktfälle
  ausdrücklich an die DoD.
- **F-4.** Die Datei-Tabelle benennt den externen Installer, Integrationsfall und Generatorpfad. Die überholte
  Ankündigung ihrer Ergänzung ist entfallen. Die zugehörigen Sensoren und Betriebsdokumente sind in §3 verankert.
- **F-5.** §3 hält bei einer oder beiden vorhandenen Zieltabellen an und fordert unveränderte Fach- und DDL-Daten.
  Beide Fälle sind im PostgreSQL-Prüfweg aufgeführt. Bei unbekanntem Commit-Ausgang bleiben Anwendungen
  angehalten. Der dokumentierte externe Wiederanlauf erhält die alte Datenhaltung, arbeitet auf einer separaten
  Wiederherstellung des gesicherten Ausgangsstands und lässt die Umschaltung erst bei geprüftem Erfolg zu.
  Das entspricht dem beobachtbaren Stopppfad aus dem vorhandenen Berechnungsstand-Installer.
- **Abgrenzung des Übergangs.** Der normative Spec-/Sichtpatch enthält die Herkunfts- und Zeitpräzisierung
  sowie die erste wirksame Abbruchfestlegung. Die im Plan beschriebene Altbestandsvorprüfung ist ein externer
  einmaliger Einrichtungsweg für den Entwicklungsbestand ohne belastbare Wirkbeginne. Die Prüfung erhält
  historische Stände, gebundene Instanzen und vorhandene Daten. Bei einer aktiven Definition unbekannten
  Wirkbeginns wird keine historische Zeit erfunden. Die Wahl eines getrennten Bestands oder einer fachlich
  freigegebenen Folgeaktivierung liegt beim Betreiber. Die Pflichten aus
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) und
  [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)
  bleiben für den neu gebauten Stand in Kraft. Diesen Einrichtungsweg kann der Operator gesondert freigeben.
- **Bestätigte Prüfsicht.** Die SHA-256-Prüfung beider finaler Patches und `git apply --check --whitespace=error-all`
  auf `main` `edae4598f` und im Worktree von slice-289 enden mit Exit 0. Die geänderten Prosazeilen liegen bei
  höchstens 120 Zeichen. Keine Änderungen an den Arbeitsbäumen in der Nachschau.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Freigabefähig.** Der eingefrorene Spec-/Sichtpatch R2 ist mit dem Lastenheft und den bestehenden ADRs
vereinbar. Der Planpatch R5 legt einen konkret ausführbaren regulären Abnahmeweg für Herkunft, Zeit,
Abbruchfestlegungen und den begrenzten externen Altbestandsübergang fest. Die Betriebsgrenze des
Entwicklungsbestands bedarf der Entscheidung des Operators. Der neue Port erfordert keine neue
Architekturentscheidung oder Änderung einer angenommenen ADR. Die getrennte unabhängige Verifikation des
gebauten und integrierbaren Stands einschließlich der geltenden DoD-Nachweise bleibt fällig.

Reines Dokumentenreview. Keine Produktänderung und kein Testlauf.
