# Verifikations-Report: slice-602 — Ziel nur mit handelndem Principal entfernen — 2026-12-25

**Review-Art:** Verifikation — Stand gegen DoD, Plan, Spezifikation und Entscheidungen
(`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** `slice-602`, Zweig `slice-602`, Stand `7a0b6217c`, `main` `89b70d7e1` eingemischt. Code, Tests und
Skripte sind seit `c643bbf71` unverändert; danach kamen allein Stempel, `docs/`, `spec/` und `harness/README.md`.

**Skill:** Rolle Verifier, ohne eigene Skill-Datei · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code statt als Link. Ein `pfad`-Feld auf den **geprüften Gegenstand** ist
> davon nicht betroffen.

**Eingangs-Kontext:**

- Plan von `slice-602`, Code-Review vom selben Tag, Bericht des Implementers; Pläne von `slice-603` und `slice-563`
- SPEC-357 Nr. 2 bis Nr. 4, SPEC-440 Nr. 6 d) und g), SPEC-382 Nr. 4, SPEC-368, SPEC-101, SPEC-542 Anm. 10 Nr. 5 bis 7
- [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung)
- [ADR-0161](../plan/adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) Nr. 1,
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- `harness/conventions.md` §Kritikalität von DoD-Punkten

---

## Kritikalität

- **Prüfung: sicherheitskritisch.** Entfiele sie, bliebe unbekannt, wer den Schutz eines Merkmals beendet hat, und diese
  Person könnte danach über einen Prozess gewinnen. Bliebe nach einer Abweisung etwas zurück, gälten Bindungen, die
  niemand übernommen hat.
- **Grenzen der Pflicht: korrektheitskritisch.** Eine Pflicht an falscher Stelle hielte nach einem Restore Entzüge auf.
- **Anleitung: unkritisch** für die Entscheidung selbst.

## DoD

| Punkt | Verdikt | Beleg |
|---|---|---|
| Prüfung | erfüllt | P1, P2, P6 bis P9 grün, rot unter ihren Mutationen; eigene Probe an PostgreSQL mit zwei entfernten Zielen |
| Grenzen der Pflicht | erfüllt | P3, P4, P5 ebenso |
| Anleitung | erfüllt | beide Seiten nennen Pflicht, Restore, übrige Liste und Empfehlung; dazu V-1 |
| Satztabelle, jede Zelle rot unter ihrer Mutation | erfüllt | Tabellen unten; P5 mit der im Plan genannten Besonderheit |
| `@spec` und Matrix | erfüllt | in der Kopie neu erzeugt: 0 Befunde, bytegleich |
| `make stempel-check` ohne ungültige Integrations- oder Generator-Einheit | erfüllt | selbst gerechnet, ohne Docker |
| E2E an der Closure | offen | `OperatorBindingPostgresTest.kt` ist ein Auslöser; alle E2E-Targets sind nötig |
| `make gates` grün | erfüllt auf `e023271a0` | der Nachweis nennt diesen Commit; seither allein Dokumentation; auf `main` offen |
| Review | erfüllt | nicht blockierend; F-1 und F-2 sind eingearbeitet und hier geprüft |
| Closure-Notiz, Register, Ausgang des Risikos | offen | §6 und §7 „bei der Closure“ |
| Drei Paarungen | offen | Sache der Wellen-Closure |

Keine Zeile der DoD sagt zu, was §1 ausschließt.

## Zellen

| Zelle | Eigene Mutationen | Ergebnis |
|---|---|---|
| P1 | Prüfung entfällt; `issuer` bzw. `principalId` nicht geprüft; `isEmpty`; ganzer Systemkontext verglichen; `system` nicht geprüft; je Zeichenklasse; U+0000 im `issuer` zugelassen bzw. in `principalId` verboten | alle rot |
| P2 | allein Kennungen mit Stand; allein die erste Kennung; Ersatz befreit die Übergabe | alle rot |
| P3 | bei jeder Übergabe; bei jeder nicht leeren `removedBindingIds`; Ersatz gilt als Entfernen | alle rot |
| P4 | Principal vor der Form; vor der Vollständigkeit; vor den Belegungen | alle rot, die letzte allein am Fall der fremden `SecretRef` |
| P5 | Principal vor dem Mandanten und ohne dessen zweite Prüfung; `WARN` erst nach dem Mandanten | beide rot |
| P6 | übrige Liste übernommen; Belegungen bleiben; Prüfung erst nach dem Schreiben; Prüfung allein bei einem Ziel; Ereignis fehlt, doppelt oder mit falschem Grund; falscher Fehlercode; Zugang gesperrt; Rechtezähler erhöht | alle rot |
| P7 | Fehler beim Erfassen verschluckt | rot |
| P8 | `causes` ohne Urheber; allein das erste Ziel mit Urheber; allein das erste Ziel gemeldet; `actor` bei `EXECUTED` stets System | alle rot |
| P9 | Angabe ungeprüft bei `EXECUTED` bzw. `REJECTED`; stets System bei `REJECTED`; `WARN` fehlt, nennt den Wert, je Versuch, ohne `changedBy`, ohne `operation`, ohne `tenant_id`, allein bei Änderung, mit Stufe `INFO` | alle rot |
| SPEC-440 Nr. 6 d) | Surrogat, U+FDD0 bis U+FDEF, Nichtzeichen am Ende der Ebenen nicht geprüft; Grenze U+FDEF und Nichtzeichen oberhalb von U+FFFF ausgelassen | je rot in `ChainedAuditWriterTest` und `ActingPrincipalTest` |

55 Mutationen, je einzeln. 54 sind rot an der Aussage ihrer Zelle oder ihres Falls. „Principal vor dem Mandanten“
allein färbt P3, P4 und den Vertrag, nicht P5, wie Plan und Review sagen: Die Abweisung prüft den Mandanten erneut, das
Ergebnis bleibt gleich. Fünf Mutationen der Zeichenregel an ihren Rändern hält allein `ActingPrincipalTest`.

Ohne Mutation sind die drei Klassen der Betreiberübergabe und `DrivingViolationTest` auf JDK 21 und 25 grün, je 992
Fälle.

## PostgreSQL

Eigener Container, allein `OperatorBindingPostgresTest` (6 Fälle), dazu in der Kopie eine Probe: drei Ziele, die
Übergabe entfernt zwei, ändert das dritte und fügt eines hinzu.

- **Abweisung:** viermal, mit fehlendem `changedBy`, Aussteller `system`, U+0000 im `issuer` und Surrogat in
  `principalId`. Belegungen, Version, Stand, entfernte Ziele und Rechtezähler bleiben jedes Mal gleich, je Übergabe
  entsteht ein `REJECTED`, und der Zugang zum bisherigen Ziel besteht weiter.
- **Danach:** Ein anderer Mandant bindet die neue `SecretRef`. Mit Principal gelingt dieselbe Übergabe, auch mit U+0000
  in `principalId`; das Ereignis nennt ihn.
- **Mutationen:** Prüfung entfällt, übrige Liste übernommen und Belegungen bleiben färben den Fall des Slices und die
  Probe rot. Fehlendes Ereignis, falscher Grund, „allein bei einem Ziel“ und der erhöhte Rechtezähler färben hier nur
  die Probe; im Slice halten sie die Einheitsfälle, wie der Plan es vorsieht.
- „Prüfung erst nach dem Schreiben“ bleibt hier grün: Die Transaktion rollt alles zurück. Rot wird sie an P6.
- U+0000 im `issuer` zuzulassen ergäbe `PERSISTENCE_UNAVAILABLE`. Der Ausschluss in SPEC-357 Nr. 2 ist also nötig.

## Sätze der Festlegung

| Satz | Urteil |
|---|---|
| SPEC-357 Nr. 2: Abweisung mit denselben Folgen, Vorrang der übrigen Prüfungen | stimmt |
| Nr. 2: wann `changedBy` niemanden nennt | stimmt; `isNotBlank` deckt den Leerraum genau, auf beiden JDKs über alle Codepunkte verglichen |
| Nr. 2: `actor`, Angabe nicht im Ereignis, Übergabe ohne Entfernen bleibt gültig | stimmt |
| Nr. 2: genau ein `WARN` ohne den Wert | stimmt, auch beim fehlenden und gesperrten Mandanten und nach einem Konflikt |
| Nr. 3 und Nr. 4: Ereignis, `causes`, je Ziel einmal, Rechtezähler | stimmt; Identität und Person trägt `slice-603` |
| Nr. 4: „Die Anwenderdokumentation nennt beides und empfiehlt …“ | teilweise, V-1 |
| SPEC-440 Nr. 6 d) | stimmt; Audit und Principal nutzen dieselbe Prüfung |
| SPEC-382 Nr. 4: für einen Principal ausgeschlossene Zeichen | dieselbe Menge wie `ActingPrincipal`; die Prüfung an den Driving Ports trägt `slice-748` |
| [ADR-0161](../plan/adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) Nr. 1 und Einheitsfälle der Fitness Function | erfüllt |

Die Ausnahmen der Satztabelle stimmen: `TargetBindingParticipant` und `DOMAIN_TARGET` gibt es im Code nicht, und
`slice-603` nennt `CAU-E2E-21` a) bis d), `BES-E2E-009` und die Auflösung der Identität.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | LOW | Die Anleitung empfiehlt einen Principal mit zugeordneter Identität, sagt aber nicht, warum: Ohne Zuordnung ist später allein dieser Principal ausgeschlossen, nicht die Person. SPEC-357 Nr. 4 verlangt den Satz. Die DoD nennt ihn nicht, und kein Folge-Slice führt ihn | SPEC-357 Nr. 4 | `docs/user/ziele-und-quellen.md` · „Ein Ziel entfernen“, Schritt 2 | nein — Lesart | Satz der Festlegung ohne Träger |

**Vorschlag zu V-1:** Die Folge wird erst mit der Schutzlage wirksam. Deshalb den Satz in die Doku-Zeile der DoD von
`slice-563` aufnehmen, die schon das Negativ zum beendeten Schutz trägt. Oder gleich in Schritt 2 ergänzen: „Ohne
Zuordnung erkennt das Framework später nur diesen Principal wieder, nicht die Person.“

## Plan gegen Code

- Alle Dateien aus §3 sind geändert, keine weitere außer Stempeln und Review.
- `794ab3a58` ist ein reiner Move; `umzugsbilanz` endet mit 0 Befunden.
- Der Principal kam in bestehenden Fällen allein zu Übergaben, die ein Ziel entfernen; ihre übrigen Prüfungen sind
  unverändert. Der Ausgang des Risikos aus §6 kann „entfallen“ lauten.
- Dokumentprüfung (`make docs-check-host`) auf dem Stand: 0 Befunde.

## Selbst gefahren

Wegwerfkopie von `7a0b6217c`, danach gelöscht; eigener Container entfernt. Mutationen umschaltbar in der Kopie, ein
Build. `make test`, `make gates` und die E2E-Targets liefen hier nicht. Unmittelbar nach dem Lauf an PostgreSQL war ein
fremder E2E-Lauf (`openiam-durchstich-3763712-1551`) aktiv; beide können sich kurz überschnitten haben. Vor dem Start
lief keiner.

## Verdikt

**Bestätigt, nicht blockierend.** Alle drei Liefer-Punkte sind gebaut und belegt.

## Ausstehend für die Closure

1. Merge nach `main`, dann alle E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit.
2. `make gates` auf `main`.
3. V-1: Satz ergänzen oder `slice-563` zuweisen.
4. §7 mit Lerneintrag und Beobachtungs-Register, Ausgang des Risikos aus §6.
5. Dieser Report unter `docs/reviews/`, Häkchen der DoD.

**Nachtrag:** V-1 ist im selben Commit wie dieser Bericht in `docs/user/ziele-und-quellen.md` ergänzt.
