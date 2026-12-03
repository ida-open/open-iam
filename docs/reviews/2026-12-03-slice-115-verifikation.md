# Verifikation slice-115: Spec-Lücke „abgewiesener Wert“ in TGT-CT-12

**Rolle:** Verifier. **Lauf:** gleiche Maschine, anderer Kontext (frischer Kontext, Wegwerfkopie von `origin/main`,
Stand `434a7373`). **Datum:** 2026-12-03.

**Gegenstand:** `slice-115` (`in-progress/`), Bezug [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel). Geprüft: Commits `480f4b59` (erste
Fassung der Zeile), `5e870786` (Zeile und Historie, endgültige Fassung), `db75f12e` (Roadmap), `78432088` (Plan), dazu
die früheren Commits des Slice (Anspruch, Moves, Review-Report `96aec411`).

**Urteil: bestätigt, mit einem MEDIUM-Fund an der Festlegung und zwei LOW-Funden.** Die DoD ist nicht erfüllt, weil
sie nach ihrem eigenen Wortlaut noch offen ist (Review nach der Korrektur, Closure); der Lieferpunkt (1) ist geliefert.

## 1. DoD, Punkt für Punkt

| DoD-Zeile | Beleg | Befund |
|---|---|---|
| (1) Zeile `TGT-CT-12`: je Ziel, ob Fall 1 `notApplicable`; Beleg durch Tabelle; Aussage zu Fall 3 bis 8 bei `keycloak`; kein Port-Vertrag erweitert | `5e870786`: Satz „im ersten Fall führt ein Ziel den abgewiesenen Wert als `notApplicable`, wenn die Abbildung dort kein Feld als `attributes[].target` nennen darf (`SPEC-452` Nr. 2 l))“, Zielliste, Beleg-Satz, `keycloak`-Satz; Port-Operationen unverändert | erfüllt, siehe F-1 zur Zielliste |
| `make docs-check-host` grün | `d-check` des Rezepts (`.harness/state/bin/d-check`, Wegwerfkopie): 1114 Dateien, 0 Befunde, Exit 0. `make docs-check-host` selbst brach in der Wegwerfkopie vorher an `environment-check`/`build-tools-verify` ab (Werkzeug-Ablage der Kopie fehlt), nicht am Gate | erfüllt (Rezept direkt gefahren) |
| Review durchgeführt, Report liegt vor | `docs/reviews/2026-12-03-slice-115.md` liegt vor (Review vor der Korrektur `5e870786`); Kästchen offen | offen, korrekt nicht gehakt; ein Review der korrigierten Fassung fehlt noch |
| Closure-Notiz mit Lerneintrag | §7 „offen bis zur Closure“ | offen, korrekt nicht gehakt |
| Risiken aus §6 mit Ausgang | zwei „bei Closure“, eines „weiter offen“ mit Träger | offen bis Closure |

Kein DoD-Kästchen ist gehakt; es gibt kein Kästchen ohne Beleg.

## 2. Prüfpunkte

- **Regel je Zielfamilie gegen `SPEC-452` Nr. 2 l) und `SPEC-146` Nr. 1.** `azure`, `kubernetes`: Tabellenzeile „jedes
  Attribut“ fest gesperrt, `SPEC-146` Nr. 1 „ausschließlich die Zuordnung Gegenstand“ — stimmt. `keycloak`: nur
  `emailVerified` freischaltbar, alles andere fest gesperrt, also darf die Abbildung ein Feld nennen — Fall 1 wird
  geführt, `emailVerified` stützt das auch für Fall 3 bis 8 — stimmt. `aws-identity-center` (nur `roles` gesperrt) und
  `vault` (nur genannte Felder gesperrt): führen den Fall — folgt der Regel „nur die genannten Felder“. Siehe F-1 für
  `jdbc:postgresql` `ACCOUNTS_AND_ROLES`.
- **Keine Aussage ohne tragende Stelle.** `SPEC-220` Nr. 2, `SPEC-135`, `SPEC-146` Nr. 1, `SPEC-452` Nr. 2 l) lösen auf
  und sagen, was zitiert wird; eine Ausnahme: F-1.
- **Kein ADR, Slice, Welle oder Hash in `spec/`.** Die hinzugefügten Zeilen von `spec/specification.md` des Slice
  tragen keine solche Kennung (Suche über den Diff `480f4b59~1..origin/main`: 0 Treffer).
- **Träger mit Kennung und Trigger.** `db75f12e`: Zeile `wave-006-adapter` der Roadmap nennt den Test von `TGT-CT-12`
  Fall 1, die beiden Kommentar-Dateien und den Trigger („Start dieser Welle, sonst der Code-Slice, der den
  Keycloak-Test baut“); das Drift-Log trägt eine Umplanungszeile mit Begründung. Die Kommentare stehen tatsächlich in
  `KeycloakTargetKindsTest.kt` (Zeilen 563, 621) und `RevocationOutcomeTest.kt` (Zeile 51). Der Träger ist eine
  Welle, kein Slice mit eigener Kennung; das trägt, solange die Welle die Zeile führt.
- **Plan gegen Diff.** Plan §3 nennt `spec/specification.md` (Zeile, Historie), Roadmap (Drift-Log), Review-Report;
  der Diff berührt genau diese plus die Roadmap-Wellenzeile (Träger, Review F-2). Ausdrücklich NICHT (Code, Tests,
  Lastenheft, Sicht, Slice-108-Stellen): nicht berührt. Außerhalb von `docs/`, `spec/`, `stempel/`, `.claude/`,
  `.harness/` und Markdown wurde nichts geändert; die Durchstich-Targets sind nicht gefordert.

## 3. Funde

| Nr. | Schwere | Fund |
|---|---|---|
| F-1 | MEDIUM | Die Zeile sagt `jdbc:postgresql` `ACCOUNTS_AND_ROLES` habe „jedes Feld einer Datenbankrolle fest gesperrt“. Die Tabelle in `SPEC-452` Nr. 2 l) führt dort nur zehn benannte Felder (`LOGIN`, `VALID UNTIL`, `CONNECTION LIMIT`, `PASSWORD`, `SUPERUSER`, `CREATEDB`, `CREATEROLE`, `INHERIT`, `REPLICATION`, `BYPASSRLS`), „Freischaltbar“ ist „—“ — dieselbe Form wie bei `aws-identity-center` und `vault`, die die Zeile aber als „sperrt nur die genannten Felder“ liest und den Fall führen lässt. „Jedes Feld“ steht in der Tabelle nicht (anders als bei `azure`, `kubernetes`: „jedes Attribut“); eine zweite tragende Stelle nennt die Zeile nicht. Die Aussage ist ohne Beleg oder die Lesart ist uneinheitlich. Schlag: Stelle benennen, die für diesen Modus keine freien Attribute zulässt, oder das Ziel in die Gruppe „führt den Fall“ stellen. Der Fund trifft die Spezifikation, nicht den Code; das Ziel hat keinen Test, der es heute trifft. |
| F-2 | LOW | Plan §3, Zielfamilien-Tabelle: Die Zeile `keycloak, scim, …` trägt eine fünfte Zelle (`PROV-E2E-019` (c) …) samt Fließtext hinter der Tabelle; Rendering und Lesbarkeit der Tabelle leiden, sonst kein Inhaltsfehler. |
| F-3 | LOW | Der Review-Report `2026-12-03-slice-115.md` stammt von vor `5e870786`; die korrigierte Zeile (neuer Wortlaut, Tabellenliste, Beleg-Satz) hat kein eigenes Review, das DoD-Kästchen bleibt zu Recht offen. Vor der Closure nötig, kein Mangel des Standes. |

Keine HIGH-Funde. Negativbefund-Belege: Zeilenlänge und Verweise (`d-check`, 0 Befunde), Spec-Richtung (0 Kennungen
nach oben), Träger-Auflösung der Roadmap (Kommentare im Code gegrept).

## 4. Grenzen dieser Verifikation

- `make docs-check-host` lief nicht als Target durch (Werkzeug-Ablage der Wegwerfkopie), sondern als der `d-check`
  des Rezepts; das Ergebnis deckt den Inhalt, nicht die Gate-Kette.
- Gelesen wurden Zeile, Historie, Roadmap-Zeile und die zitierten Spec-Stellen; ob jedes Ziel im Code diese Regel
  hält, ist nicht Gegenstand (kein Code im Slice).
