# Verifikation von Slice 545 am 2026-12-20

**Prüfstand:** `1cc8c89e1`, Zweig `slice-545`, gemeinsame Basis mit main `772bc8430`.
**Rolle:** Verifier, Codex. **Urteil:** Lieferpunkt 3 ist auf diesem Stand teilweise belegt.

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

- Slice-545 §§1–7,
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) und
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  SPEC-401 Nr. 4, SPEC-440 Nr. 2,
  SPEC-441 Nr. 4 f), SPEC-456 Nr. 5, SPEC-457 Nr. 5 und SPEC-542 Anm. 10.
- [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) und
  [ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md).
- AGENTS.md §§3.8, 6, Verifier-Rolle und `v7.0.0` · `regelwerk/modul-11-verification.md`.
  [Erste Nachschau](2026-12-20-slice-545-nachschau.md) und
  [Nachschau zum Positionsnachweis](2026-12-20-slice-545-positionsnachweis-code-nachschau.md).

## Findings

**F-1 · HIGH · Getrennte Belege für eine gemeinsame Abnahmezusage.**
SPEC-401 Nr. 4 h) und Lieferpunkt 3 verlangen nach der Eigenkopie, dass die betroffene Person keine Rolle erhält.
In `ProzessStandwahlPostgresTest` beobachtet „Eigenkopie behaelt die Fremdherkunft“ die Selektion
`ADDED_IDENTITY`, die Markierung am ursprünglichen Ziel und die Folgeinstanz. Der Zielbefehl schreibt ein
Attribut. „Die gueltige Zuweisung folgt nach Eigenkopie“ liest die aktiven Zuweisungen und die Benachrichtigung,
mit zwei zulässigen Delegaten. Für den verlangten Rollenbestand im Schutzfall fehlt damit ein unmittelbarer
E2E-Beleg. Die erste Nachschau benennt die zwei Beobachtungen ausdrücklich. Eine erfolgreiche Ausführung beider
Fälle lässt die Abnahmefrage offen. Das Urteil betrifft die Beleglage.

**F-2 · LOW · Unterschiedliche Literale im produktiven Vergleich.**
Der Plan verlangt auf `advance` dasselbe Literal auf dem in O erreichbaren und dem nur in N erreichbaren Weg.
Die Embedded-Pakete in `ProzessEigenwirkungPakete` verwenden für diese Orakel „belegt“ und „nur-n“.
Die Prozess-Unit verwendet in beiden Fällen „fest“. Auf dem produktiven Weg sind beide Einzelausgänge angelegt,
die dort verlangte Paarung desselben Werts bleibt offen.

## Lieferpunkte und Entscheidungs-Konformität

| Zusage | Nachweis am geprüften Stand |
|---|---|
| 1 · Positions- und Wegbelege beim Versionscommit | Der vorbereitete Objektbefehl bindet Schritt, Instanz, Command und Feldbezüge. Der ursprüngliche JUnit-Rotbeleg auf JDK 21 und 25 meldet fehlendes `processWrite`. Der PG-Fall „Positions- und Wegbelege bleiben nach Bereinigung der Outbox lesbar“ liest die vollständige Herkunft nach Bereinigung erneut. Sein JUnit-XML und der aktuelle Integrationsstempel belegen PASS. |
| 2 · Eigenwirkung in O, fremde Ursprünge in N | `ProcessOwnWritesTest` prüft zwei Felder einer Version, Reihenfolge und Instanzbindung, die gelesene Abwesenheit nach Entfernung, Grundlage und Version der Überlagerung sowie Rückwechsel. Der Fremdformfall prüft die Menge für frische Versionen und die Lesbarkeit von Altversionen mit positivem Feldbeleg. |
| 3 · Produktiver Weg | Gemeinsamer Kopierschritt und Branch, Kontrollfälle zur Zuweisung, fehlender Beleg und erneute Lesung der gespeicherten Rückwechselgrenze sind angelegt. F-1 und F-2 bleiben offen. E2E-Ausführung auf dem Übergabestand ist Closure-Pflicht. |
| [ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md) Nr. 1–2 | Die Herkunftsbindung wird vor der Versionsschreibung geprüft. Writer und Nachberechnung führen die Menge an den Herkunftsport. Der Objektportfall unterscheidet Entfernung, ausdrücklich erneut gesetztes leeres Feld, Replay und ausgelassenes Feld. Der Activity-Fall prüft die bestehende Handler-Methode `execute` mit zwei Eingaben. |
| [ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md) Nr. 3–4 | PERS-CT-20 unterscheidet fehlende Herkunft, fehlende Menge und vollständige leere bzw. nichtleere Mengen. Die Integration liest die gesetzte Position und den Nachbarn nach Outbox-Bereinigung. Der Standwähler prüft Fremdursprung und Rückwechsel mit und ohne Beleg. Damit ist der Restbefund zur fremden Schreibung aus `29eaae108` abgedeckt. |

Die drei archivierten roten Eingangspaarungen unterscheiden Kandidatenwert, Urhebermenge und Rückwechsel. Der
Rotlauf des öffentlichen Objektportfalls und der ursprüngliche Writer-Rotlauf liegen jeweils für beide JDKs vor.
§6 nennt die Grenze der Eingangspaarungen und trägt die beiden Risiken mit Ausgang „weiter offen“. Der Lauf
prüfte vorhandene Quellen, Git-Objekte und Laufartefakte und führte den Stempelcheck aus.

## Plan, Sensoren und Closure

- Die Zustands- und Satztabelle lag in `86fd9aada` vor dem ersten Code-Commit `5e2378434` vor.
  Der Ergänzungsplan `e8dea3fac` folgt der Annahme der ADR und liegt vor dem Port-Patch. Er erhält die
  Bestandsherkunft ohne Upgrade. Activity-Laufzeit und produktiver Ausdruck `result` gehören zu den
  ausgeschlossenen Nachbarslices. Die Anwenderdoku beschreibt die Feldübernahme auf der Ereignisgrundlage.
- `make gates` ist für `7027a4e8d` durch Gate-HEAD und Laufprotokoll belegt. Bis zum Prüfstand kam allein
  der Nachschaubericht hinzu. Der Vertragslauf meldet 589 PASS. Der PostgreSQL-JUnit-Bericht nennt drei
  ausgeführte Provenienzfälle ohne Fehler, Auslassungen oder Fehlschläge.
- `make stempel-check` lief in der Verifikation mit Exit 0. Das Integrationsprotokoll meldet fünf Einheiten PASS,
  die Hashes der drei Integrationen und zwei Generatoren stimmen mit den eingecheckten Stempeln überein.
- Der Lauf zur Abdeckungsmatrix meldet 2841 Fälle mit Kennung, 592 Festlegungen ohne Nachweis und null
  Formbefunde. Die Fallliste führt auch den öffentlichen Fall aus `ObjectPositionCommandTest`. Die eingecheckte
  Matrix wurde mit `bb9983896` aktualisiert. Der damalige Merge enthielt Hauptzweig `772bc8430`.
  Der neuere Hauptzweig `b399546e1` ändert unter anderem die Matrix und Provisionierungsfälle. Matrix und
  Belege sind nach Übernahme auf dem tatsächlichen Übergabestand zu prüfen.
- Änderungen an der Referenzanwendung lösen die E2E-Pflicht aus. Für den integrierten Stand fehlen noch die
  seriellen Läufe von `make e2e-embedded` und `make keycloak-e2e-embedded` mit Exit und Commit für §7.
  Das Gate-Protokoll führt den Selbsttest des Berichts. Die E2E-Läufe werden an der Closure koordiniert.
- Review und Nachschauen liegen vor. §7 mit Lerneintrag, Register und Folge-Slices steht aus. Die nächste
  Wellen-Closure trägt gemäß §2 die drei Paarungen.

**Übergabe:** F-1 und F-2 an den Planner und Implementer. Eine vollständige DoD-Bestätigung steht aus.
