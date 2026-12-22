# Review-Report: wave-016-Eröffnung R1 — 2026-12-22

**Review-Art:** Plan-Review gegen Regelwerk, Roadmap, bestehende Plan- und Architekturverträge.

**Gegenstand:** W16-Eröffnungs-Patch R1, SHA-256
`0866f8271b5cf1cc3edd6598308649f789b8faec0a73e780a95acd533d789d7f`.
Private Basis und Ergebnis unter `/tmp/w16-eroeffnung-r1`, aus `9d2ee6142` und genehmigter
573-Planfestlegung mit simuliertem 559-Lifecycle. Die tatsächliche 559-Closure ist Voraussetzung der Integration.

**Skill:** `.harness/skills/reviewer.md` @ 12 · **Modell:** Codex · **Datum:** 2026-12-22.

> **Zitier-Form.** Der Report zitiert Kennungen und die zum Prüfstand gehörenden Pfade.
> Baseline-Stellen nennen den Tag und den Pfad im Regelwerk.

**Eingangs-Kontext**

- `AGENTS.md`, `harness/README.md`, `harness/conventions.md`, Reviewer-Skill und
  v7.0.0 · `regelwerk/modul-05-planning-harness.md` sowie `regelwerk/modul-06-roadmap.md`
  §Wellen-Closure-Prozedur und `regelwerk/modul-10-review-harness.md`.
- Vendored `wave.template.md`, R1-Diff, Planner-Übergabe, private Basis und Endfassung der Roadmap,
  Pläne 536–541, 559, 573 und Registersichtung. Tatsächlicher Registerzustand am Stand `2f0691ed5`,
  aktuelle W4-Umplanung zum disjunkten 566-Abschnitt auf `b6c747045`.
- Genehmigte 573-Planfestlegung R2, gemeinsame Nachschau zur freigegebenen
  [ADR-0154](../plan/adr/0154-connector-identitaet-und-version-in-der-zielbindung.md),
  [ADR-0118](../plan/adr/0118-pruefung-der-nachweisprofile-mit-der-kryptographie-des-jdk.md),
  [ADR-0119](../plan/adr/0119-externe-zugriffsentscheidung-als-optionales-blf-modul.md),
  [ADR-0120](../plan/adr/0120-provisionierung-als-optionale-blf-bibliothek.md) und
  [ADR-0121](../plan/adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md).
- Lastenheftanforderungen FA-56 bis FA-63, QA-42/43, zugehörige technische Regeln und insbesondere SPEC-542.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Eröffnung weist einschlägigen bereits offenen Beobachtungen ab drei Belegen lediglich produktbezogene Risiken und die später fällige W4-Closure zu. Insbesondere kann 573 mit den drei weiterhin offenen normativen Beobachtungen vor W4-Closure beginnen und abschließen, ohne dass für deren übergreifende Lücke der bei der Eröffnung verlangte eigene Slice bzw. ein konkret belegter bereits verkörperter Ausgang festliegt. | v7.0.0 · `regelwerk/modul-06-roadmap.md` §Wellen-Closure-Prozedur, Eröffnung Schritt 2 und §Das Beobachtungs-Register | W16 §5, „Die davor noch ausstehende W4-Closure hält ihren vorgeschriebenen Lese-Schritt“ und „die konkreten Risiken aus“; 573 §6, „Der eigenständige Spec-Slice trägt den konkreten vollständigen Normabgleich“. Register: `BEO-ALL/praezisierung-laesst-lesart-offen` (offen, fünf Belege), `BEO-ALL/folgestelle-der-zusage-nicht-benannt` und `BEO-ALL/spezifikation-schraenkt-den-wortlaut-des-lastenhefts-ein` (je offen, drei); auch `BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung` (offen, drei) wird in 539/540/541 als Risiko geführt. | nein – Review der konkreten Träger und tatsächlichen Registerbelege, keine Gate-Zusage. | Schwellenbeobachtung ohne konkreten Träger bei Wellen-Eröffnung |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Wellen-Form, Trigger und Closure | geprüft, ohne weiteren Befund. Flache Wave-Datei in der kopierten Originalvorlage, sieben Abschnitte, kein Status-Feld. Externe Eröffnungsfreigabe nach der schon gesondert bewilligten Vorarbeit 559; kein zukünftiges Ergebnis innerhalb der eröffneten Welle wird als ihr eigener Starttrigger verlangt. Die formale Eröffnung erfordert eine tatsächliche Operatorentscheidung. |
| W16-Slice-Menge und Produktstarts | geprüft, ohne Befund. Acht eindeutige Slice-Zeilen und acht konkrete Welle-Verweise; 536–541 jeweils eigener ausdrücklicher W4-`done/`-Starttrigger neben bisherigem Trigger. 536/539 behalten ihre Dateiübernahmen; 537→538 und 539→540 sowie angenommene einschlägige ADRs einschließlich Restore gelten. 541 setzt beide Spec-Lieferungen 559 und 573 in `done/` voraus. 573 bleibt nach 559 gebunden. |
| Roadmap, Folgeabhängigkeiten und Freigaben | geprüft, ohne Befund. W16 wandert aus den nächsten in die offenen Wellen; die gestrichelte Teilkante von W4 hält alle sechs Produktstarts. W05/06/08/14-Abhängigkeiten und M6/M4/M5 bleiben erhalten. Die auf dem inzwischen fortgeschriebenen Hauptzweig vorhandene 566-Umplanung darf bei der späteren Einpassung nicht entfallen. |
| Ziel, Leistungsumfang und Abnahme | geprüft, ohne Befund. Nachweise, externe Entscheidung/Trust und Bibliotheks-Provisionierung einschließlich LH-63 bleiben zugeordnet; der Wellenmehrwert liegt in gemeinsam integrierter Abnahme. Bestehende IAM-Verträge und Normsätze werden nicht geändert. Die releasebindenden Nachweise bleiben bei 542. Alle sechs Produktpläne behalten die bisherigen DoD-/Datei-/Testfestlegungen. |
| Registersichtung unter der Schwelle | geprüft, ohne weiteren Befund. Die tatsächlichen offenen Einträge und Belege wurden aus den Registry-Dateien gelesen und sachlich auf die betroffenen Slice-Risiken abgebildet. Der fehlende Träger der über der Schwelle liegenden einschlägigen Beobachtungen ist F-1. |
| Patchmechanik | SHA-256 stimmt; `git apply --check --whitespace=error-all` in der privaten Basis bestanden. Grundlage ist die nach der tatsächlichen 559-Closure einzupassende Simulation. Keine Repoänderung, kein Gate-Lauf und kein Produktlauf durch diesen Review. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Schwellenbeobachtung ohne konkreten Träger bei Wellen-Eröffnung.

## Verdikt

**Merge-blockierend:** ja, F-1 betrifft den ausdrücklich vorgeschriebenen Sichtungs-Schritt der Wellen-Eröffnung.
Die vorgezogene formale Eröffnung bei unveränderten W4-Produkttriggern ist als solche tragfähig.
Die gezielte Nachschau prüft die tatsächliche Zuordnung der einschlägigen Schwellenbeobachtungen und die gleichbleibende
Produktstartbindung. Der Review führt keine Gates aus und ersetzt weder Operatorfreigabe noch Verifikation.
