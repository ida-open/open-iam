# Review-Report: slice-317 · ADR-0152 R2 — 2026-12-22

**Review-Art:** Gezielte unabhängige Nachschau des gemeinsamen Design-/Spec-/Plan-Reviews R1.

**Gegenstand:** [ADR-0152](../plan/adr/0152-gebundener-tresoreintrag-bei-mutationen.md) Proposed und gemeinsamer
Entwurf R2 in `/tmp/317-vaultbindung-r2.g6Tu3l/` .

**Skill:** `.harness/skills/reviewer.md` @ Version 12 ·
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-22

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

- R1-Review vom selben Tag (`/tmp/2026-12-22-slice-317-adr-0152-spec-plan-review.md`), F-1.
- Feste zusammengesetzte Basis `base/` aus 00ed7c1be und ab254a46c, einschließlich freigegebener
  [ADR-0151](../plan/adr/0151-aufrufgebundene-standursachen-der-prozessauswertung.md) /Spec R2. Der rekursive
  Dateivergleich zwischen den R1-/R2-Basisbäumen bestätigt Gleichheit.
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), SPEC-236 Nr. 8 j),
  SPEC-441 Nr. 2 c), SPEC-500, [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md) /0060/0106, Plan 317
  §3. Konkrete bestehende Vertragsquellen `PseudonymVaultContract` , `PseudonymVaultSubject` , `PseudonymContracts`
  , `PersistenzVertragsfaelleTest` , `ContractTiming` , `ContractClock` , `MemoryDatabase` , `MemoryUnitOfWork` und
  `PostgresUnitOfWork` .
- SHA-Prüfung aller drei Patches und `git apply --check` auf fester Basis erfolgreich. Gesamtpatch
  `8e3c183c070e49c80a32c42876b03ccb9ea4b425643ccfc74e3c0c5c383ad3f2` , Spec/ADR
  `07743d7d2c2200aaa841aae0a3398c980f01f04b2552870151e4c9b75e8765d5` , Plan
  `746c518640b3b36b01c62f0fd5cfe6041a2f8c0f70b6454935d72dfe525d1743` .

## Findings

Keine neuen Findings. Ergebnis der gezielten Nachschau des R1-Befunds:

| ID | Ausgang | Nachgeprüfte Korrektur |
|---|---|---|
| F-1 (MEDIUM) | geschlossen | SPEC-500 VLT-CT-07 verlangt zwei tatsächlich zeitlich überlappende reguläre Transaktionen, beobachtet die Eintragsbindung bis Commit und bis Abbruch und den Abschluss der schon begonnenen zweiten gebundenen Lesung innerhalb einer endlichen Frist. Die vollständige neue bzw. erhaltene Suchschlüsselmenge, Siegelung und Referenzzahl sind im Orakel benannt. Die ADR-Fitness-Function und der konkrete Plan 317 übernehmen die gleiche Prüfpflicht. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Zeitlicher Eintragsvertrag | Geprüft, ohne Befund. Der Fall beobachtet die tatsächliche Bindung und den vollständigen Stand nach dem Ende der vorausgehenden Transaktion. Beide regulären Ausgänge sind vorgeschrieben. |
| Konkret gebundene Prüfform | Geprüft, ohne Befund. `ContractTiming` trägt `waitWindow`, `deadline` und `ContractClock`, mit vorhandener manueller und Wandzeitform. Der Plan verpflichtet zu einer gemeinsamen gesteuerten Zeitform für `MemoryDatabase` und `PseudonymVaultSubject`. Die bestehende PostgreSQL-Vertragsbindung in `PersistenzVertragsfaelleTest` führt die echte PostgreSQL-UnitOfWork und den Vault unter eingeschränktem Anwendungslogin. Beide führen den gemeinsamen Vertragsfall mit derselben Prüfung aus. |
| Umfang und Erhalt | Geprüft, ohne Befund. Der rekursive Vergleich der R1-/R2-Entwürfe zeigt ausschließlich die Ergänzung der VLT-CT-07-Prüfung in SPEC-500, der entsprechenden Fitness Function in [ADR-0152](../plan/adr/0152-gebundener-tresoreintrag-bei-mutationen.md) und der konkreten Prüfanbindung im Plan 317 §3. Die §2-Lieferpunkte aller drei Pläne und die sechs bisherigen VLT-CT-Zeilen stimmen bytegenau mit der festen Basis überein. Alle R1-Normfestlegungen, Produkt-, Sicherheits-, PG-/E2E-Pflichten und Folgeslice-Übergaben bleiben erhalten. |

## Summary

| Kategorie | Anzahl offen |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen. Die in R1 festgestellte Klasse „Tragende zeitliche Zusage ohne
hinreichende Prüfform“ ist geschlossen.

## Verdikt

**Merge-blockierend:** nein. F-1 ist in der gemeinsamen R2-Fassung behoben. Der Entwurf ist aus Review-Sicht zur
Operator-Freigabe bereit. Die tatsächliche Implementierung, reguläre Vertragsprüfung und Produktverifikation bleiben
gemäß den geprüften Plänen geschuldet.

**Übergabe:** Architect und Operator. Statische unabhängige Nachschau der festen Fassung ohne Produktänderung oder
Produktlauf.
