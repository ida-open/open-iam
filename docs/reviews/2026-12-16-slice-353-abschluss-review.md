# Review-Report: slice-353 — 2026-12-16

**Review-Art:** Code-Review gegen Slice-Plan §3 und Repo-Konventionen mit gezielten Nachschauen.

**Gegenstand:** `8d2ae51dc..72c73f7be9ee73fb7f27711c90792abb5c977a58` (13 Dateien).
Upgrade-Fälle `fb7e193a8`, Schema `9e286d8bf`, Offline-Audit `126a600e3`, Nachschau `f05149fae`.
Matrix und Stempel sind durch `72c73f7be` an den geprüften Fachstand gebunden.

**Skill:** `.harness/skills/reviewer.md` @ `3ec2742b8` · <!-- d-check:ignore (Repo-spezifischer Skill) -->
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-16.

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

- `slice-353` §1 bis §3 und `wave-011-testabdeckung` §3 und §5. `SPEC-222`, `SPEC-256`, `SPEC-282`,
  `SPEC-352`, `SPEC-441`, `SPEC-458`, `SPEC-482` und `SPEC-537` bis `SPEC-539`.
  [Spezifikation](../../spec/specification.md)
- `ARC-069` für die Referenzkomposition und die Architekturstellen zu Persistenz und Offline-Audit.
  [Architektur](../../spec/architecture.md)
- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) und
  [LH-QA-34](../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung).
- [ADR-0097](../plan/adr/0097-postgresql-hash-regeln-fuer-gewoehnlichen-objekttext.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §3.7, §3.8 und §4. Abgrenzungen der Reviews von Slice 340, 351, 352 und 459.

---

## Findings

Die Klassifikation folgt `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

### F-1 · LOW · Tag-Reichweite

- **Quelle:** `AGENTS.md` §3.7 und
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5.
- **Pfad:** `RegistryTextUpgradeTest.kt` auf `fb7e193a8`, Anker `Der Plan bindet die Ausgangs- und Zielschemadatei` und
  `Eine Pflichtspalte eignet sich nicht für die nullable Zielprojektion`. `AuditOfflinePruefungTest.kt` auf `126a600e3`,
  Anker `Der Port unterscheidet leere geladene und ungeladene Schlüsselbestände`.
- **Befund:** Der Plankonstruktor berechnet die Prüfsummen. Die Gegenprobe zur Pflichtspalte prüft die technische
  Abweisung des Projektionseingangs. Die TSV-Probe liest Schlüsselzustände direkt; `SPEC-222` Nr. 4 g) regelt den
  Bericht des Prüfvorgangs.
- **Verifizierbar:** Nein. Die Formprüfung erkennt gültige Kennungen, die Reichweite ergibt sich aus den Assertionen.
- **Klasse:** Tag-Reichweite.
- **Nachschau:** Geschlossen auf `9e286d8bf` und `f05149fae`. Technische Fälle tragen beschreibende KDocs. Die positive
  Projektion, die Bindung im Installer und die ausgeführten Berichtsauswertungen behalten ihre fallbezogenen Tags.

### F-2 · MEDIUM · Ausgangszustand

- **Quelle:** `SPEC-222` Nr. 4 e) bis h) und `SPEC-352` Nr. 4.
- **Pfad:** `AuditOfflinePruefungTest.kt` auf `126a600e3`, Anker `ChainVerification(null, VerificationResult.OK)` und
  die Scope-Zeilen für `werkstatt` und `INSTALLATION` in `evaluate`.
- **Befund:** Bei bekannten Sequenzen setzte der Test geladene leere Schlüsselbestände und allein `NOTICE` für die
  Werkstatt sowie `OK` ohne Prüfgrenzen für die Installation voraus. Der produktive Prüfport meldet bei diesen
  Sequenzen ohne passende Schlüssel oder ohne erreichbare Prüfpunkte andere Befunde.
- **Verifizierbar:** Nein. Der Sensor prüft die Ausgabe der gewählten Portantwort. Die Gültigkeit des Ausgangszustands
  ergibt sich aus dem Schlüsselbestand und dem Prüfvertrag.
- **Klasse:** Ausgangszustand.
- **Nachschau:** Geschlossen auf `f05149fae`. Die beiden Bestände mit bekannter Sequenz enthalten eigene öffentliche
  Ed25519-Schlüssel. Der Installationsbericht hat eigene Prüfgrenzen. Die Schlüsselbestands- und Meldungsorakel wählen
  den Geltungsraum ausdrücklich. Anzahl und Menge werden gemeinsam geprüft, wo die Reihenfolge offen ist.

## Geltung der Belege

- **Versionswechsel.** Der direkte Planfall berechnet die vier Digests aus realen Datei-Inhalten und vergleicht DDL
  und Tabelle. Bei passendem Auftrag erreicht der reale Installer einmal den Verbindungslieferanten. Je eine einzeln
  abweichende Dateibindung und der fehlende Konvertierungsbeleg führen zur Abweisung davor. Die Herkunftsprojektion
  vergleicht zwei geeignete Historien in Namensreihenfolge, Primärschlüssel und Zielspalte. Abweichende Namen und
  Schlüssel schärfen das Auswahlorakel. Die technische Pflichtspaltenprobe endet vor Ausgabe der Projektionsdateien.
- **Schemaeingänge.** Modulmenge samt Anzahl, vollständige Legacy-Tabellenmenge und neutrale Dateiform sind beobachtbar.
  Bei fehlender DDL benennt `NoSuchFileException` das erwartete Dateiziel vor dem Verbindungsbezug. Die bestehenden
  `DdlFixtureCoreTest`-Fälle prüfen die Byte-Gleichheit der Registry- und Berechnungsstand-Fixtures. Adapter und
  Produktdurchstiche tragen die tatsächliche Installation.
- **Offline-Audit.** `run` bindet weiterhin die von `AuditVerificationComposition` gelesene Mandantenliste, ihren
  produktiven `AuditVerifier` und denselben öffentlichen Schlüsselbestand. Der schmale Auswertungseinstieg beobachtet
  bekannte und fehlende Sequenzen, JSON je Geltungsraum und Rangfolge der Status 1, 2 und 0. Die getrennte TSV-Einheit
  prüft Schlüsselwert und Geltung, leere und fehlende Bestände sowie die Abweisung des gesamten ungültigen Bestands.
  Der Produktlauf trägt Audit-Lesebild und Prüfung der Kette.
- **Nachweisgrenze.** Die direkte Beobachtung exklusiver Sperrwirkung und erfolgreichen SQL-NULL-Erhalts im
  Text-Upgrade bleibt am PostgreSQL-Träger offen. §7 weist diese Grenze und den Abstand zum 80-%-Ziel der Welle aus.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `referenzanwendung/src/main/` | Produktbindung, Scope, Statuspriorität und Ausgabe geprüft, ohne Befund. |
| `referenzanwendung/src/test/` | Alle drei Fallgruppen und Normtags geprüft, ohne offenen Befund. |
| Harness-Sensor und Messregeln | Target-Zeile und Sensorbeschreibung aktualisiert, Nenner vollständig. |
| Matrix, Stempel und Coverage-Konfiguration | Erwartete Unit-Deltas und nachgewiesene Sperrklinke geprüft. |

## Laufbelege

- Der reguläre Fachlauf auf `f05149fae` endete um 10:28:54 MEZ mit Exit 0. Die XML-Berichte weisen für JDK 21
  und JDK 25 je sieben Upgrade-, zwei Schema-, sieben Offline-Audit- und zehn bestehende DDL-Fälle aus, alle
  ohne Fehler oder Übersprung. Dokumentations- und Architekturprüfung meldeten 0 Befunde.
- Die nach `72c73f7be` übernommene Matrix stimmt bytegenau mit dem abgelegten Sensorprodukt überein. Gemeldet
  sind 2.338 Fälle mit Kennung, 505 Festlegungen ohne Nachweis und 0 Formbefunde. Die neuen Unit-PASS-Zuordnungen
  sind `SPEC-222` +4, `SPEC-256` +4, `SPEC-352` +3 und `SPEC-458` +1. Alle drei Integrationseinheiten zeigen
  `Einheit PASS`. Die abgelegten Unit-Stempel gehören zu diesem Nachlauf.
- Das Modul erreicht 597/1.187 Zeilen (50,2 %). Die Sperrklinke führt 50 % in `SPEC-539`, seiner Historie und
  `tools/repo/coverage/untergrenzen.txt`. Der volle Nenner und `SPEC-538` bleiben gültig. Bis 80 % sind
  353 Zeilen offen. `git diff --check` meldet 0 Befunde.
- Der exakte technische Lauf von `make gates` auf `72c73f7be` begann um 10:29:18 MEZ. Sein endgültiger Exit
  ist zum Reviewzeitpunkt ausstehend und gehört zum getrennten Verifikationsbeleg. Der Reviewer hat die festen
  Git-Stände und vorhandenen Laufbelege lesend abgeglichen.

Der Pfad unter `referenzanwendung/` löst `make e2e-embedded` und `make keycloak-e2e-embedded` nach
`SPEC-542` Anm. 10 Nr. 7 aus. Die Closure verankert die beiden seriellen Läufe am Lieferstand.

## Summary

| Kategorie | Gefunden |
|---|---:|
| HIGH | 0 |
| MEDIUM | 1, behoben |
| LOW | 1, behoben |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Tag-Reichweite · Ausgangszustand.

## Verdikt

**Merge-blockierend:** nein. F-1 und F-2 sind am geprüften Stand geschlossen.

**Übergabe:** Der Verifier prüft den Abschluss des Vollgates und die DoD. Die Closure hält die E2E-Belege fest.
