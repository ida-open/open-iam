# Review-Report: slice-453 Verifikation — 2026-12-17

**Review-Art:** Verifikation (Modul 11) — Konformität gegen die Definition of Done und die Entscheidungen des Plans
(§1, §2, §3, §6), dazu Plan gegen Code; nicht der Diff gegen Plan und Hard Rules, den das Review trägt.

**Gegenstand:** slice-453, Zweig `slice-453`, Code- und Gate-Stand `242b813a3` (Merge von `main` = `64eaa31d3`, der nur
Dokumente bringt). Danach allein der Review-Commit `e508ba3f9`.

**Skill:** keiner — Rollen-Typ `.claude/agents/verifier.md`, frischer Kontext
**Modell:** claude-opus-5-5 · **Datum:** 2026-12-17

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

- slice-453 (Plan am Stand `242b813a3`, DoD, §1, §3, §6), `implement-slice` Schritte 18, 19 und 22
- [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) a) bis i) mit Kriterien,
  [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) (alle Absätze, „Ruhende Beziehungen“,
  §Zeitzone, „Boundary (Zeitzone)“), [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)
- `SPEC-339` Nr. 2, `SPEC-340` Nr. 2 und Nr. 3 c), `SPEC-346` Nr. 1 bis 3, `SPEC-348` Nr. 7 und 7 a), `SPEC-542`
  Anm. 10 Nr. 7, Szenario `IDN-E2E-012`
- Hauptcode `open-iam-identity` (`PrincipalRecords`, `PrincipalKeys`, `RecordDormancy`, `RecordPrincipalIdentity`,
  `RecordIdentityDirectory.zone`), Aufrufer von `isDormant` in `referenzanwendung`; Fixture `IdentityWelt`
- Spec-Nachreview und Review von slice-453 (nur Kopf, Gegenstand und Verdikt gelesen)
- `AGENTS.md` §3 und §6; [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) und b),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5

---

## Findings

Form nach §Output-Schema des Reviewer-Skills, je Finding als Liste (die Tabelle der Vorlage hielte die Zeilengrenze
von 120 Zeichen nicht).

**F-1 · LOW · F3 hält in der Reihenfolge (ohne UTF-8-Form, gewöhnlich) fest, dass der Vergleich den anderen
Principal nicht liest**

- quelle: `implement-slice` Schritt 18, Regel „Legt die zitierte Stelle die Folge nicht fest …“ (seit
  wave-012-teststufen) und Regel zum `@spec`-Tag (seit wave-011-testabdeckung)
- pfad: `IdentityViewGapsTest.kt` · F3 „der Personenvergleich mit einem anderen Principal weist …“, Zeile 196
  `assertEquals(emptyList<String>(), macInputs)` nach `samePerson(record(bad), record(plain))`
- befund: `SPEC-346` Nr. 3 g) sagt für den Principal ohne UTF-8-Form „ohne für ihn `mac` zu fragen“ und für den
  anderen Principal „gilt Nr. 3 a) unverändert, auch über den Suchschlüssel“; die Reihenfolge des Lesens legt sie
  nicht fest. Die Assertion verlangt dagegen, dass auch für den gewöhnlichen Principal kein `mac` gefragt wird, und
  das KDoc nennt es unter `@spec SPEC-346 Nr. 3 g)` als Folge („fragt allein die Reihenfolge (gewöhnlich, ohne
  UTF-8-Form) `mac`“). Probe: Ein spezifikationskonformer Tausch der Lesefolge in `RecordPrincipalIdentity.samePerson`
  (`current.people(second)` vor `current.people(first)`) färbt F3 an Zeile 196 rot.
- verifizierbar: ja — die Probe oben in einem Wegwerfbaum am Stand `242b813a3`
- klasse: Fall schreibt Ist fest, wo die Spezifikation schweigt

**F-2 · INFO · Dritter Punkt von §6 beschreibt einen Zustand des Zweigs, den der Merge von `main` ersetzt hat**

- quelle: Maintainability (Plan gegen Code)
- pfad: Plan von slice-453 §6 · „Im Zweig sind die beiden Dateien des Stempels
  `test-blf-persistence-postgresql-jdk21` entfernt“
- befund: Am Stand `242b813a3` unterscheiden sich beide Dateien nicht von `main`; Stempel und Messdatei stammen aus
  dem Commit `64eaa31d3` von slice-486. Der Satz nennt den Stand vor dem Merge.
- verifizierbar: ja — `git diff main...242b813a3 -- stempel/test-blf-persistence-postgresql-jdk21*` ist leer
- klasse: Zustandssatz des Plans nach Merge nicht nachgezogen

**F-3 · INFO · Die Commits mit der Lesart nennen die Anforderung zur Authentisierung nicht**

- quelle: `AGENTS.md` §5 Nr. 1
- pfad: Commits `87e03d197`, `0c9aeeaac`, `9200f1e4e` · Betreff nennt je allein die Anforderung zum Lebenszyklus
- befund: `SPEC-346` Nr. 3 g) begründet die Lesart ab `0c9aeeaac` mit Buchstabe a) der Anforderung zur
  Authentisierung; die Commits, die die Lesart setzen, nennen allein die zum Lebenszyklus. Der Hook verlangt eine
  Kennung und schlägt deshalb nicht an.
- verifizierbar: nein — kein Gate prüft die Vollständigkeit der Kennungen eines Commits
- klasse: Berührte Anforderung fehlt in der Commit-Nachricht

## Negativbefunde

Je Bereich ein Punkt (die Tabelle der Vorlage hielte die Zeilengrenze nicht).

- **DoD 1 Entscheidung — bestätigt.** `SPEC-339` Nr. 2 nennt je Satz den Gegenstand (Zeile in `iam_tenant_time_zone`
  → `PERSISTENCE_UNAVAILABLE`; Konfiguration `LIFECYCLE_TIME_ZONE` → `LIFECYCLE_CONFIGURATION_INVALID`); das folgt
  dem Lebenszyklus im Lastenheft (§Zeitzone, „Boundary (Zeitzone)“: „bei der Konfiguration abgewiesen“), und
  `RecordIdentityDirectory.zone` entspricht dem ersten Satz. `IDN-E2E-012` nennt „in der Konfiguration“; `grep` nach
  „unbekannte Zeitzone“ in `spec/` findet keine weitere Stelle ohne Gegenstand. `SPEC-346` Nr. 3 g) trägt Lesart A,
  vermerkt als Lesart mit Authentisierung a) und Lebenszyklus „Ruhende Beziehungen“ (Links im Eingangs-Kontext);
  Authentisierung a) bis i) und alle Absätze des Lebenszyklus nennen keine Kodierung eines Principals, die Fassung
  verengt und erweitert keinen Buchstaben. Historie-Zeile vom 2026-12-17 vorhanden; Spec-Text ohne ADR, Slice oder
  Welle.
- **DoD 2 Angleichung — bestätigt, mit F-1.** F1 bis F7 tragen je `@spec SPEC-346 Nr. 3 g)`; der Hauptcode ist
  unverändert (`git diff main...242b813a3` ohne `src/main`). Aufbau je Fall gegen die Spezifikation nachgerechnet:
  F1 ein Eintrag zu `ROLE_OWNER`/`role-a` → Schlüssel geprüft (`readableKeyIds`), dann Schlüsselbildung →
  `ACCESS_DENIED` ohne `mac`; F2 Einträge nur zu `role-b` bzw. `ROLE_APPROVER` (je ein Merkmal daneben) → kein
  Suchschlüssel → `false`, kein Port; F3 Zeile mit Aussteller und Kennung → Nr. 3 a) ohne `mac`, danach Zeile ohne
  Aussteller und Kennung → `mac` für den gewöhnlichen Principal mit `["principal-link", tenantId, issuer,
  principalId]` (Nr. 2); F4 gleiches Paar → dieselbe Person ohne Zeile; F5 und F6 → `find` → `ACCESS_DENIED`;
  F7 Overlay `first` → `second`, Person je Identität sie selbst → `{first:{first}}` vorher, `{second:{second}}`
  nachher (`SPEC-348` Nr. 7 a)). `assignedIdentity` und `resolve` trägt der Fall „ein Principal ohne UTF-8-Form wird
  mit ACCESS_DENIED abgewiesen …“ (Tag unverändert).
- **Mutationen — selbst gefahren** in einem Wegwerfbaum am Stand `242b813a3`, je allein `IdentityViewGapsTest`
  (11 Fälle), je Exit 1: M1 (Prüfung in `PrincipalRecords.find` entfällt) → rot F3, F5, F6 und der Fall zu
  `resolve`; M2 (Prüfung in `PrincipalKeys.key` entfällt) → rot F1; M4 (Gegenlesart in `RecordDormancy.isDormant`)
  → rot F1 und F2; M5 (Overlay in `ActorMembershipView.link` entfällt) → rot F7. Je Mutation genau die Fälle, die
  §3 nennt. Dazu die Probe zu F-1. Baum und Zweig danach entfernt.
- **DoD 3 Gates — bestätigt.** Gate-Nachweis `.harness/state/gates-passed.head` = `242b813a3`, Hash des Arbeitsbaums
  gleich `gates-passed.diffsha`. Selbst gefahren: `make stempel-check` Exit 0, „Selbstprobe und Stempel gueltig“,
  keine Integrations- oder Generator-Einheit ohne gültigen Stempel; `make spec-abdeckung` Exit 0, „0 Befunde“, Matrix
  unverändert (`SPEC-346` 34 → 41, sieben neue Tags). Die Stempel von `open-iam-identity` und `referenzanwendung`
  sind committet.
- **DoD 4 Review — liegt vor** (`e508ba3f9`, nicht merge-blockierend). Spec-Nachreview nennt `87e03d197` und
  `0c9aeeaac`, das Review `9200f1e4e`; jeder Spec-Commit ist unabhängig gelesen.
- **DoD 5 Doku — bestätigt, nichts nachzuziehen.** Kein Satz unter `docs/user/`, `docs/developer/`,
  `docs/referenzanwendung/` oder in `spec/architecture.md` nennt die geänderten Ausgänge; der Hauptcode ändert sich
  nicht.
- **DoD 6 bis 9 — offen, Sache der Closure.** Closure-Notiz, Register, Ausgänge der Risiken aus §6 und die drei
  Paarungen stehen noch aus; kein Befund am Stand der Verifikation.
- **Plan gegen Code — ohne Befund außer F-2.** Die geänderten Dateien sind genau die drei Zeilen von §3;
  „Fall → Ziel“ nennt den entfallenen Fall mit seinem Namen auf `main`, Ziel F1 und Rest F3, F5, F6 mit den Namen im
  Code; die Mengenaussage zu `isDormant` (einziger Aufrufer `Basiskomposition` ruft `assignedIdentity` vorher) stimmt.
- **Kopf des Plans — vollständig.** „Berührte Spec-Stellen“ nennt `SPEC-339` Nr. 2, `IDN-E2E-012`, `SPEC-346`
  Nr. 3 g) und die Historie, genau die Stellen des Diffs; die in g) zitierten Stellen stehen unter „Gelesen wurden“.
- **DoD gegen „Ausdrücklich NICHT“ und Vorgänger-Grenzen — ohne Befund.** Kein Lastenheft im Diff, E1 bis E8 aus
  slice-413 und G1 bis G13 aus slice-416 unberührt; keine DoD-Zeile sagt zu, was §1 ausschließt.
- **E2E — nicht gefahren, kein Auslöser.** Der Diff berührt keinen Pfad nach `SPEC-542` Anm. 10 Nr. 7 (kein
  `referenzanwendung/`, kein Skript unter `tools/repo/`).

**Frage an den Menschen (Lesart, kein Befund):** `SPEC-346` Nr. 3 g) liest Buchstabe a) der Authentisierung so, dass
ein Principal ohne UTF-8-Form dort, wo keine Zeile und kein Suchschlüssel nötig ist, wie jeder Principal endet:
`isDormant` ohne Ruheeintrag zu Art und `ref` ergibt `false`, `samePerson` mit sich selbst `true`. Die Gegenlesart
wäre `ACCESS_DENIED` vor jedem Lesen in allen Operationen. Nach außen ändert sie nichts, weil der einzige Weg zur
Ruhenssicht den Principal vorher über `assignedIdentity` abweist; sie änderte Hauptcode von `open-iam-identity` und
die Stempel. Gilt die Lesart? Ein Change Request entsteht nur bei abweichender Antwort.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Fall schreibt Ist fest, wo die Spezifikation schweigt · Zustandssatz des Plans nach
Merge nicht nachgezogen · Berührte Anforderung fehlt in der Commit-Nachricht

## Verdikt

**Merge-blockierend:** nein. Die Liefer-Punkte 1 bis 3 der DoD sind am Code bestätigt, M1 und M2 rot gesehen. F-1
schließt der Implementer im Slice (Schritt 22): Die Assertion nach `samePerson(record(bad), record(plain))` prüft
allein, dass keine Eingabe für den Principal ohne UTF-8-Form an `mac` geht, und das KDoc nennt nur diese Folge.
F-2 bekommt seinen Ausgang in der Closure (§6), F-3 trägt die Closure-Nachricht.

**Übergabe:** Findings gehen an den Implementer bzw. den Planner der Closure; die **Finding-Klassen** gehen in die
Slice-Closure §7 und von dort in den Zähler. Die Frage zur Lesart stellt die Closure-Notiz dem Menschen.
