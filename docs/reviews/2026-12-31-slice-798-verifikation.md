# Review-Report: slice-798 — 2026-12-31 · Verifikation

**Review-Art:** Verifikation von DoD, Spezifikation und Plan gegen Code nach Modul 11

**Gegenstand:** `slice-798`, Diff von `main` `a28437292` bis `ad071e20f`; Code und Tests in der Fassung von `d21b0d2c0`

**Skill:** `.claude/agents/verifier.md` @ `ad071e20f` · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-31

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

**Eingangs-Kontext:**

- Plan von `slice-798` §§1 bis 8, Übergaben von `slice-796` (A2), `slice-797` (Q17, Q18) und `slice-799`
- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation)
- `SEC-29` mit Anm. 7 und 8, `E2E-010`, `E2E-020`, SPEC-126, SPEC-300 Nr. 3 und Nr. 6, SPEC-301 Nr. 3, SPEC-302,
  SPEC-385 Nr. 7, SPEC-542 Anm. 10 Nr. 4 bis 7
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- `harness/conventions.md` §Kritikalität von DoD-Punkten; Protokolle des Implementers zu Mutationen und `make gates`

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | M7 verlangt bei M1 und M3 bis M6 „keine Daten eines Mandanten in der Antwort“. Die Fälle zu M1 und M3 bis M5 vergleichen allein den Code der Abweisung, nicht ihren Text. Nennt der Text bei gesperrtem Mandanten dessen Mandantensatz, bleiben alle vier Fälle grün (Probe 2). Die Matrix nennt dazu auch keine Mutation. | `E2E-020`, SPEC-300 Nr. 3 d), SPEC-302; Plan §3 M7; DoD Mandantenkontext | `TenantContextPostgresTest.kt` · „`rejection(call).code`“ im Fall ohne Mandanten und in `assertRejected` | ja — Einzellauf mit Mutation | Erwartung der Zelle ohne Vergleich im Fall |

**Zu V-1.** Es ist eine Lücke im Nachweis, kein Fehler im Code: Beide Stellen, die abweisen, werfen den Code ohne
eigenen Text. Es genügt, die ganze Abweisung aus Code und Text zu vergleichen, wie es `TenantBoundaryPostgresTest` schon
tut, die Mutation aus Probe 2 in die Matrix aufzunehmen und einmal rot zu zeigen. Die Datei liegt unter
`referenzanwendung/`; die Änderung gehört deshalb vor die Closure-Läufe.

## DoD

Kritikalität nach `harness/conventions.md`. „Offen bis zur Closure“ heißt: nach der Übernahme von `slice-567` zu
belegen, kein Mangel des Codes.

| DoD-Punkt | Kritikalität und Grund | Stand | Beleg |
|---|---|---|---|
| Mandantenkontext (M1, M3 bis M7) | sicherheitskritisch: Ein Aufruf ohne oder mit gesperrtem Mandanten erreichte sonst Daten eines Mandanten | nicht vollständig erfüllt | Codes, Wirkungslosigkeit, Anweisungen und Gegenprobe sind belegt und unter Mutation rot. Es fehlt der Vergleich des Textes (V-1) |
| Mandantengrenze (T1 bis T5) | sicherheitskritisch: Verletzung der Grenze zwischen zwei Mandanten | erfüllt | `TenantBoundaryPostgresTest`; T1 bis T5 auf `d21b0d2c0` rot (Proben 9 bis 13) |
| Leserechte (S1 bis S6, S7) | sicherheitskritisch: Offenlegung geschützter Werte oder der Existenz verborgener Objekte | erfüllt | `ObjectReadRightsPostgresTest` für alle fünf Principals, auch B von (5); S7 in `ObjectPortViolationTest` und `OCP-SC-07` an Double und Kern |
| Jede Zelle in ihrer Teststufe und rot; Satztabelle stimmt | wie die Liefer-Punkte | nicht vollständig erfüllt | Für jede Mutation der Matrix liegt ein rotes Protokoll vor. Eine Erwartung aus M7 hat keine (V-1). Die Satztabelle stimmt im Übrigen mit dem Bau überein |
| `@spec` an neuen Fällen; Matrix neu erzeugt | unkritisch: Zuordnung, keine geschützte Entscheidung | Tags erfüllt; Matrix offen bis zur Closure | Tags nennen vorhandene Stellen; `make spec-abdeckung` ohne Befund. Drei Integrationseinheiten stehen als „nicht bewertet“ |
| `make stempel-check` nennt keine Einheit ohne gültigen Stempel | korrektheitskritisch: Ein ungültiger Stempel belegt den Stand nicht | offen bis zur Closure | nennt die Einheiten zu Archiv, Persistenz und Keycloak-Connector, weil das Testkit ihr Eingang ist |
| Alle E2E-Targets auf dem Stand für `main` | sicherheitskritisch: Allein dieser Lauf fährt die neuen Fälle über das Target | offen bis zur Closure | Auslöser: Dateien unter `referenzanwendung/`. Die Verifikation fährt sie nicht |
| `make gates` grün | korrektheitskritisch: Eingang der Freigabe | erfüllt für `d21b0d2c0`; auf dem Endstand offen | Protokoll mit Exit 0. Der gestempelte Inhalt unterscheidet sich von `ad071e20f` allein im zweiten Review-Report |
| Review mit Report | unkritisch: Nachweis der Rolle | erfüllt | Code-Review und Nachschau vom 2026-12-31, kein offener Befund |
| Closure-Notiz, Register, Ausgänge der Risiken, drei Paarungen | unkritisch: Abschlussdokumentation | offen bis zur Closure | §7 leer; §6 nennt vier Risiken, eines schon mit Ausgang |

Keine DoD-Zeile sagt zu, was §1 ausschließt oder ein Vorgänger als Grenze nennt. Die drei Liefer-Punkte nehmen den
Aufruf mit zwei Mandanten und die Gleichheitsauswahl aus; A2, Q17 und Q18 liegen auf `main` in `done/`.

## Plan gegen Diff

- **Vollständig:** Alle Dateien aus den Tabellen A und B sind im Diff. Kein Hauptcode ist geändert; allein das Testkit
  folgt dem Text zu `OBJECT_REFERENCED`.
- **Kein Überhang:** Außerhalb der Tabellen stehen nur der Plan und die beiden Review-Reports.
- **Spezifikation:** Der Zweig ändert `spec/` nicht und enthält die Fassung von `a28437292`. Die Fixture folgt Anm. 7:
  (1), (2) und (5) lesen A mit Erlaubnis, (4) nicht; ohne Festlegung fehlt der Eintrag, und allein ein Verbot sperrt;
  `object.update` hat jeder der fünf; B ist für (5) nur in Abteilung X lesbar. Die Erwartungen folgen Anm. 8 (a) bis (e)
  und (g), auch der engen Ausnahme für den Canary.
- **Anweisungen in M7:** Der Mitschnitt hängt an den Verbindungen des Vorrats. Die Verbindung für die Modulbindung geht
  daran vorbei. Mit einem Mitschnitt auch an dieser Quelle bleibt alles grün (Probe 1); es entgeht ihm im aufrufenden
  Faden nichts.

## Belege mit Commit

`d7e00e98b`, `83cc988bb`, `ec9081cd0` und `e93a29754` liegen im Zweig, noch nicht auf `main`. Sie kommen dorthin, wenn
der Zweig ohne Rebase und ohne Squash übernommen wird; sonst braucht der Plan andere Commits. Die Dateien, die sich laut
Plan seit `d7e00e98b` und `83cc988bb` im Code ändern, stimmen mit `git diff` überein. Nach der Übernahme von `slice-567`
nennt der Plan auch dessen Dateien; berührt sind dort unter anderem `Basiskomposition.kt` und
`BlfModelComposition.kt`.

## Eigene Proben

Wegwerfkopie von `d21b0d2c0`, je Lauf eigene Datenbank und eigenes Compose-Projekt, zufällige Folge der Testmethoden,
gedeckelt auf 4 GB. Probe 1 fährt die drei Klassen, die übrigen die Klasse der Zelle.

| Nr. | Zelle · Änderung in der Kopie | Exit | Ergebnis |
|---|---|---|---|
| 1 | — · Mitschnitt zusätzlich an der Verbindungsquelle der Modulbindung | 0 | alle 15 Fälle grün |
| 2 | M7 · Text von `TENANT_SUSPENDED` nennt den Mandantensatz | 0 | alle vier Fälle grün: V-1 |
| 3 | M1 · fehlender Mandant fällt auf A zurück | 1 | Fall ohne Mandanten: keine Abweisung |
| 4 | M3 · Prüfung des unbekannten Mandanten entfällt | 1 | `ACCESS_DENIED` statt `TENANT_UNKNOWN` |
| 5 | M4 · Verwaltungskontext gilt für A | 1 | `ACCESS_DENIED` statt `TENANT_CONTEXT_MISSING` |
| 6 | M5 · Sperre wirkt nicht | 1 | keine Abweisung |
| 7 | M5 · Sperre bleibt nach der Aufhebung | 1 | Fall zur Sperre mit `TENANT_SUSPENDED`; zwei weitere Fälle, weil A gesperrt bleibt |
| 8 | M7 · Modell vor dem Mandantensatz gelesen | 1 | Fälle zu unbekanntem und gesperrtem Mandanten: Modelltabellen im Mitschnitt |
| 9 | T1 · Objektspeicher liest ohne Mandanten | 1 | Zugriff aus A gelingt |
| 10 | T2 · Ziel ohne Mandanten, ohne Fremdschlüssel | 1 | Relation nach B gelingt |
| 11 | T3 · Abweisung steht auch in der Kette von B | 1 | Audit von B weicht ab |
| 12 | T4 · Eindeutigkeit über Mandanten hinweg | 1 | Anlage in B scheitert an `code` |
| 13 | T5 · eine Kettenwurzel für alle | 1 | Wurzel von B weicht ab |
| 14 | S2 · erlaubtes Attribut trotz Abweisung geschrieben | 1 | Fälle zu S2 an geänderten Tabellen, dazu drei Lesefälle am dabei geschriebenen Titel |
| 15 | S3 · ohne Regel gilt die Erlaubnis | 1 | keine Abweisung |
| 16 | S5 · eigener Text bei verborgener Quelle | 1 | Text weicht ab |
| 17 | S6 · Ereignis bei einer Abweisung | 1 | beide Fälle zu S2 an geänderten Tabellen |

Damit sind M1, M3 bis M5, M7, T1 bis T5 sowie S2, S3, S5 und S6 auf dem heutigen Stand rot belegt; M6, S1 und S4 haben
die beiden Code-Reviews dort bzw. auf `e93a29754` gezeigt. Seit `e93a29754` ändern sich im Code allein Fixture, Modell
und zwei Testklassen des Slice. S7 hat seinen Rot-Beleg in jedem `make test`: `ObjectPortViolationTest` verlangt für
jede der drei Verletzungen genau `OCP-SC-07`.

## Offen bis zur Closure

In dieser Reihenfolge, nach V-1 und der Übernahme von `main` mit `slice-567`:

1. `make gates`, dabei entstehen die Stempel der Testeinheiten neu.
2. `make integration-test` für die drei genannten Einheiten samt Generator-Einheiten, danach `make spec-abdeckung`.
   Stempel und Matrix in einen Commit; keine Einheit steht mehr als „nicht bewertet“.
3. `make stempel-check` ohne Docker: nennt keine Einheit mehr. Das bestätigt eine kurze Nachverifikation.
4. Auf diesem Commit nacheinander `make e2e-embedded` und `make keycloak-e2e-embedded`, je mit Exit, Commit und
   Ressourcenangaben in §7. Eine spätere Änderung außerhalb der Dokumente und Stempel verlangt beide erneut.
5. `make e2e-report` aus den Nachweisen dieser Läufe, wenn die Closure den Bericht führt; kein DoD-Punkt verlangt ihn.
6. §7, Register, Ausgänge der Risiken; `make gates` auf `main`.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Erwartung der Zelle ohne Vergleich im Fall

## Verdikt

**DoD noch nicht bestätigt.** Mandantengrenze und Leserechte sind bestätigt. Beim Mandantenkontext fehlt der Vergleich
des Antworttextes (V-1). Er geht an den Implementer und passt in denselben Schritt wie die Übernahme von `slice-567`.
Eine Nachverifikation prüft danach allein V-1, die Belege der Closure-Läufe und die Stempel.
