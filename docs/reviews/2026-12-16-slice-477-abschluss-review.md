# Review-Report: Slice 477 — 2026-12-16

**Review-Art:** Code und begleitende Dokumentation gegen den Slice-Plan und die Konventionen.

**Gegenstand:** `slice-477`, Technikcommit `78bdac9bab0bcc7c1618985fb6bad33f9056989f` gegen
`2072bcb569a2565147e3aa47f0e25291c6628525` mit dem auf `main` veröffentlichten Referenzzuschnitt
`a334715c2bb3bbe0df67d70881744edf13e4344d`. Der Coverage-Nachlauf für Slice 474 steht im Vorgängercommit.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · <!-- d-check:ignore (Repo-spezifischer Skill-Pfad) -->
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-16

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

- `slice-477` §1 bis §5 und §8 im Referenzzuschnitt, Welle 011 §5 und Schreibumfang von `slice-454` §3.
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) und d).
- `SPEC-012`, `SPEC-042`, `SPEC-382` Nr. 2 c), d) und f), `SPEC-542` Anm. 10 Nr. 6 b) und Nr. 7 sowie Anm. 12.
  [Spezifikation](../../spec/specification.md)
- `ARC-008`, `ARC-069` und `ARC-082` für Objektport, Referenzkomposition und Autorisierungsschritt.
  [Architektur](../../spec/architecture.md)
- Kern- und Policygrenze, Verträge, Stempel und Matrix.
  [ADR-0043](../plan/adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md),
  [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §3.7, §3.8, §4 und §6. Abgrenzung zu `slice-350`, `slice-377`, `slice-378` und `slice-474`.
  Vorbefund zur Reichweite von Beschreibung und Orakel. [Review Slice 469](2026-12-16-slice-469-abschluss-review.md)

---

## Findings

Die Einordnung folgt `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der erste Referenzplan beanspruchte einen Vorher-/Nachher-Vergleich samt Historie, Relationen und Neuberechnung. Die Referenz-Fixture bindet vier Schreibgrenzen der regulären Anlage ohne Relation. | `AGENTS.md` §3.7 und `slice-477` §3 | erster Referenz-Planentwurf · „Vorher-/Nachher-Orakel“ | ja · Abgleich der Konstruktion von `ObjectComponent` mit den Testports | Beschreibung reicht über das Orakel hinaus |
| F-2 | LOW | Der veröffentlichte Referenzplan beschreibt Aufrufzähler. Der geprüfte Unit-Test beobachtet die Nullaufrufe mit `AssertionError` an den vier Ports. | `slice-477` §3 | Satztabelle und Absatz zum Unit-Orakel · „Aufrufzähler“ | ja · Abgleich der vier Testports und der Assertions | Beschreibung reicht über das Orakel hinaus |

F-1 ist mit dem Referenzzuschnitt geschlossen. §1 bis §3, Sensor und Tags beschreiben die vier Portgrenzen der
konkreten Anlage. Die beim früheren Modulzuschnitt beobachteten Speicherzustände gehören zur getrennten Vorprobe.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Objektport und Autorisierung | Geprüft, ohne offenen Codebefund. Der öffentliche `ObjectCommandPort.create` führt in `ObjectComponent` über `MutationAuthorizationStep.beginMutation` und `completeMutation` zur produktiven Klasse `IdentityReadAuthorization` aus `ReferenceIdentityReads.kt` und dem produktiven `DefaultAuthorizationStep`. Die Referenzkomposition bindet dieselben Klassen in `Basiskomposition`. Die Identity-Fixture liefert die Zuordnung für den beobachteten Mandanten und Actor. Der Fall beobachtet die an den Resolver übergebenen Werte für Actor, Identitätsangabe und Aufrufzeit. |
| Aktiver Principal und Policy-Abweisung | Geprüft, ohne Befund. Eine neue gültige Anlage ohne Relation erreicht genau eine Policy-Frage mit der zugeordneten aktiven Identität. Das Orakel erfasst dieselbe Mandantentransaktion an Zuordnung und Lesesicht sowie Aktion `object.create`, Ressource `NEW`, Typ und vorgeschlagene Werte. Die synthetische Policy antwortet mit `DENY`. |
| Inaktive Identität | Geprüft, ohne Befund. Die Zuordnung liefert für den regulären Principal eine vorhandene inaktive Person. `DefaultAuthorizationStep` weist sie nach der Auflösung vor einer Policy-Frage ab. Die grundsätzlich erlaubende Fixture-Policy beobachtet null Fragen. Geteilter Rechtezähler und Mandantenlesung, ein frischer Ledgerschlüssel und die erwartete Auflösung sind je Fall beobachtet. |
| Fehler und fachliche Schreibgrenzen | Geprüft, ohne offenen Codebefund. Beide Anlagefälle beobachten die genaue Klasse `BlfException`, Code und Nachricht `ACCESS_DENIED` sowie leere Ursache und unterdrückte Ausnahmen. Objekt-Insert, Ledger-Put, Event-Writer und Audit-Append sind die vier Prüfgrenzen. Die normale Anlage ohne Relation weist in beiden Pfaden vor der gemeinsamen Schreibverarbeitung ab. |
| Tags und Sensorbindung | Geprüft, ohne offenen Befund. Die Fall-KDocs tragen `SPEC-012` und benennen ihre beiden Ursachengruppen und die gemeinsame Fehler- und Mutationsgrenze. `SPEC-046` verweist auf `SPEC-012`. Die Querverträge `SPEC-042` und `SPEC-382` sowie REST-Transport und native Persistenzwirkung haben eigene Träger. Die `make test`-Vertragszelle umfasst 199 Zeichen. Sensor und Fall-KDocs beschreiben denselben Prüfumfang. |
| Schreibscope und E2E-Auslöser | Am tatsächlichen Technikdiff geprüft. Der neue Unit-Pfad liegt in `referenzanwendung/`. Die Produktionsquellen, der Unit-Quellsatz von `blf-testing`, `blf-security` und die Persistenzpfade von `slice-350` und `slice-474` liegen außerhalb dieses Diff. Der Referenzpfad löst `SPEC-542` Anm. 10 Nr. 7 aus. Nach Nr. 6 b) sind alle E2E-Targets auf dem Lieferstand nach dem letzten Abgleich mit `main` und vor der Zusammenführung auszuführen. |

### Laufbelege

Der ungetaggte Unit-Vorablauf am Referenzzuschnitt endete um 18:11:20 MEZ mit Exit 0. Die XML-Suiten
`referenzanwendung.komposition.ObjectPortAuthorizationTest` weisen auf JDK 21 und JDK 25 jeweils zwei
bestandene Fälle ohne Auslassungen und Fehler aus. Der anschließende Lauf mit Tags führt die Referenz-Units
auf beiden JDKs mit `PASS`. Nach dem getrennten Coverage-Nachlauf endeten Coverage und Matrix um 18:15:02 MEZ
mit Exit 0. Die Referenzanwendung hält 982/1.218 Unit-Zeilen (80,6 %) bei 80 % Untergrenze.
Gegen die veröffentlichte Matrix sinkt die Zahl der Festlegungen ohne Nachweis von 493 auf 492.
Allein `SPEC-012` wechselt zu zwei bestandenen Unit-Fällen. Zugänge und Befunde sind leer.
Integration, E2E und Vertrag liefern für diese Matrixzeile keinen zusätzlichen Eintrag.
Der Vollgate-Beleg enthält den Start auf dem Technikcommit. Die Verifikation bindet den Abschluss und die E2E-Läufe.

### Getrennter Coverage-Nachlauf für Slice 474

Der erste Lauf mit Tags endete in `make coverage-check` mit Exit 2. Die JaCoCo-Kennung von
`PostgresOutboxStore` im übernommenen Persistenz-Coverage-Stempel lautete `55dcb418543acc8e`.
Die übersetzte Klasse auf dem geprüften Quellstand erforderte `3461421ea43db672`. Der Prüflauf
erneuerte den Coverage-Beleg durch eine explizite JDK-21-Stichprobe mit beobachtetem `PASS`.
Der Nutzwert für PostgreSQL-Persistenz beträgt 2.234/3.247 Zeilen und 1.342/1.990 Zweige.
Damit verbleiben 364 Zeilen bis 80 %. Die Untergrenze beträgt 65 %.

`2072bcb56` ändert ausschließlich zwei `.abdeckung`-Dateien. Beim Persistenz-Beleg ändert sich die genannte
Klassenkennung mitsamt den vom Testlauf beobachteten Sonden. Der Test-Rezepthash bleibt gleich. Der zweite
Eintrag stellt den bytegleichen ursprünglichen Coverage-Beleg von `blf-testing` aus `e64c3e35d` wieder her.
Der zugehörige Unit-Stempel ist ebenfalls bytegleich. Die unabhängige Reproduktion hält der Verifier fest.
Diese Coverage-Korrektur gehört zu Slice 474. Der nachfolgende Technikdiff von Slice 477 trägt ausschließlich
den Referenz-Unit-Test, seine Sensoren und SPEC-Bindung sowie die erzeugten Referenz-Stempel.

## Summary

| Kategorie | Anzahl | Offen am geprüften Quellstand |
|---|---:|---:|
| HIGH | 0 | 0 |
| MEDIUM | 1 | 0 |
| LOW | 1 | 1 |
| INFO | 0 | 0 |

**Finding-Klassen dieses Laufs:** Beschreibung reicht über das Orakel hinaus.

## Verdikt

**Merge-blockierend:** nein im statischen Code-Review. F-1 ist geschlossen. F-2 betrifft die Bezeichnung
des Unit-Orakels im Plan.

**Übergabe:** Der Reviewer hält Code, Plan, Vereinbarungen und Hard Rules gegeneinander. Der Verifier
bindet DoD, Matrix, tatsächliche Lauf- und Stempelquittungen sowie die E2E-Läufe an den Lieferstand.
