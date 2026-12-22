# Review-Report: slice-315 — 2026-12-22 (Spec-Review des Normpatches R2) <!-- d-check:ignore -->

**Review-Art:** Unabhängiges Review eines Spezifikations-Entwurfs gegen Lastenheft, ADRs und die übrige Spezifikation
(MR-005, Modul 10). <!-- d-check:ignore -->

**Gegenstand:** Patch `315-audit-norm-r2.patch`, SHA-256 (nachgerechnet)
`963ff718fd51605f901e95eecd7af648e3dd224e94143bdb6ad26b915867dced`, auf `611c16baf` (Stand des Zweigs slice-315, nicht
auf dem Hauptzweig). Er ändert allein `spec/specification.md`. <!-- d-check:ignore -->

**Skill:** `.harness/skills/reviewer.md` @ Version 13 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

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

- Lastenheft: [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung),
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i),
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) m),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten).
- [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md),
  [ADR-0155](../plan/adr/0155-vollstaendige-schreiberpruefung-und-ursprung-der-ausnehmung.md),
  [ADR-0157](../plan/adr/0157-zielgebundene-vergleichsform-fuer-ausnehmungen.md).
- Spezifikation mit angewandtem Patch: SPEC-119, 125, 240, 341 Nr. 1, 362 bis 366, 402, 406, 411, 428, 451, 655, 984;
  Sicht: Abschnitt zu ARC-097.
- `AGENTS.md` (Hard Rules).
- Suchausdrücke in Spezifikation, Lastenheft und Sicht: `EXEMPTED`, `LIFTED`, `ACCOUNT_EXEMPTION`, `SOURCE_BLOCK`,
  `MarkEntry`, `SPEC-362 Nr. 6`, `SPEC-428 Nr. 8`, `CAUSES_UNKNOWN`, `desired`, `externalId`, „nicht abgeschlossen“,
  „ohne Treffer“, „Anwenden der Ablage“, „ruhen, solange“, „Rückstand“, `SPEC-166`.
- Keine Gates, keine Testläufe. Der Patch wurde nur in einer eigenen Kopie angewandt.

---

## Verdikt je Festlegung

| Festlegung | Verdikt | Tragende Stelle im Lastenheft |
|---|---|---|
| A Audit beim Anwenden | **trägt**, eine Klarstellung offen (F-1) | [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) e): „Anfordern, Lesen, Zuordnen, Ausnehmen und Aufheben sind … auditiert“; das Ende durch Frist mit dem Auslöser „System“. |
| B Start ohne Modul | **trägt als Lesart** (F-2, F-3) | [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) b): „wendet sie nach einem Restore an“; [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework): „erst danach bedient das Framework Anfragen“. |
| C Aufträge jedes Zustands | **setzt die Operatorentscheidung um**, ein Widerspruch vor dem Einbau zu klären (F-9) | Entscheidung vom 2026-12-22; Änderung von [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) und [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) geht dem Einbau voraus. |
| D `CAUSES_UNKNOWN` | **trägt** | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) m): „Änderungen, deren Urheber mit einem Restore … verloren sind“, bezogen auf Angaben, die bestehen. |
| E Backoff | **trägt** als technische Einzelheit (F-4) | [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung): „der Eintrag wird nachgeholt und der Rückstand gemeldet“. Einen Backoff nennt das Lastenheft nicht. |

Keine der fünf Festlegungen ist mit dem Stand des Codes oder dem Umbauaufwand begründet.

## Antworten auf die Fragen

### 1. Schutz bei fehlendem Modul (B)

Der Schutz hat in der Norm keine Lücke. In ein Ziel schreibt allein der Worker in `open-iam-provisioning`
(SPEC-119 Nr. 3). Eine Komposition mit diesem Modul wendet die Vermerke in SPEC-428 Nr. 3 f) an, und ihre Worker
starten erst nach `READY` (Nr. 3 h)). Ein Prozess ohne das Modul kann das Konto nicht beschreiben, ein Prozess mit dem
Modul erst nach dem Anwenden.

Die Grenze liegt bei einem Prozess, der über den Restore hinweg weiterläuft. SPEC-428 verlangt nach einem Restore die
Initialisierung jeder Instanz (Nr. 6); das bestand schon vorher und ändert der Patch nicht.

`INFO` genügt, weil kein Schutz fehlt und kein Eingriff nötig ist. Der absolute Wortlaut des Lastenhefts wird
eingeschränkt gelesen; der Patch weist das als Lesart aus. SPEC-428 Nr. 8 trug die Aufteilung auf Prozesse schon vorher.

### 2. Aufträge jedes Zustands (C)

Der Operator hat am 2026-12-22 entschieden: Das Löschen entfernt Attributwerte und externe Kennungen aus Aufträgen
jedes Zustands, regulär wie nach einem Restore. Die Lücke schließt zuerst eine eigene Änderung des Lastenhefts, danach
wird C ohne die Formulierung „Lesart“ eingebaut. Geprüft ist hier, ob C diese Entscheidung vollständig und ohne Schaden
umsetzt. Die Änderung des Lastenhefts lag beim Review nicht vor.

- **Felder: vollständig.** Personenwerte und Kennungen im Ziel stehen am Auftrag allein in `desired` samt
  Abgleichswert, `externalId`, `stableId` und `verification.externalId`; alle vier nennt C. Die übrigen Felder von
  SPEC-451 sind systemeigene Kennungen, Zustände, Codes, Zeitpunkte, Zuordnungen und `causes`. `TargetPair` und
  `AccountCreation` entfallen mit dem Quellobjekt.
- **Belege: kein verlangter geht verloren.** Ergebnis und Entscheidung stehen als Audit-Ereignis. Am Auftrag bleiben
  Zustand, Versuche, Codes, `causes` und der Zeitpunkt der Verifikation. Nicht mehr ablesbar ist, welches Zielkonto zur
  gelöschten Person gehörte.
- **Offene Deaktivierungen und Entzüge: kein Schaden durch C.** Das reguläre Löschen einer Identität verlangt je Ziel
  einen bestätigten Abschluss, ein nie verwaltetes Paar oder eine ausdrückliche Freigabe (SPEC-125 i)). Ausgenommen ist
  `successfactors`, dessen Konten das System nicht deaktiviert. Beim Anwenden nach einem Restore gelten diese
  Bedingungen nicht; offene Aufträge wurden dort schon vor C verworfen, und die Konten in den Zielen bleiben
  unverändert.
- **Wer alte Werte noch liest:** der Entzug an Zielen, die nur das Ersetzen kennen (`lastVerified`, SPEC-450
  Nr. 2 d)), die Drift-Prüfung, das Streichen einer Client-Rolle und die Prüfung des Klassenwechsels. Alle lesen je
  Paar, und das Paar entfällt in derselben Löschung.
- **Offen vor dem Einbau:** der Auftrag in `IN_PROGRESS` (F-9).

### 3. ADRs

- **[ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 5:
  unberührt.** Die Transaktion führt weiter `unknown`. Der Patch regelt, wann ein Ereignis und eine
  Zählung entstehen; das legt die ADR für Vermerke nicht fest.
- **[ADR-0157](../plan/adr/0157-zielgebundene-vergleichsform-fuer-ausnehmungen.md): unberührt.** Der Patch behält die
  Urheber beim Ergänzen der Kennung und den Fehler vor `READY` bei
  widersprechenden Kennungen bei.
- **[ADR-0155](../plan/adr/0155-vollstaendige-schreiberpruefung-und-ursprung-der-ausnehmung.md): unberührt.** Der
  Akteur im Audit ist das System, `exemptedBy` bleibt leer bzw. erhalten.

Eine Folge-ADR ist nicht nötig.

### 4. Prüfbarkeit

- Fälle: A, B und D in `BES-E2E-054`, C in `PROV-E2E-011`, E in `E2E-026`. Lücken nennt F-5.
- Fehlercodes: kein neuer; `ARCHIVE_CONFIGURATION_INVALID` ist in der Fehlertabelle nachgezogen.
- Tabelle in SPEC-364 Nr. 7 a): geschlossen durch „jeder andere Fall“.
- Historie-Zeile: vorhanden, nennt die geänderten Stellen.
- Decken-Regel: eingehalten; die neuen Zeilen nennen weder ADR noch Slice, Welle oder Commit.

### 5. Einbau von A, B, D und E ohne C

Ja, A, B, D und E sind ohne C einbaubar. Keine ihrer Stellen verweist auf eine Änderung von C, und `BES-E2E-054` und
`E2E-026` prüfen keine Angaben in Aufträgen.

Bei C bleiben die Änderungen an SPEC-125 d), e) und g), SPEC-240 Nr. 1, SPEC-451 Nr. 1, `PROV-E2E-011` und der Zeile zu
DSGVO Art. 17. Die Historie-Zeile nennt alle fünf Festlegungen; der Satz „Löschen entfernt Zielvorgabe und externe
Kennungen aus Aufträgen jedes Zustands“ samt seinen Stellen gehört zum späteren Einbau. F-1 betrifft A und geht vor
dessen Einbau an den Verfasser.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Tabellenzeilen mit `EXPIRED` nennen keine Ausnahme für den gesperrten Mandanten, und d) sagt, der Ablauf sei „kein Anwenden eines Eintrags“. Wer die Tabelle wörtlich umsetzt, beendet bei der Initialisierung eine Ausnehmung des gesperrten Mandanten; dort dürfen sich Daten allein durch das Anwenden der Ablage ändern, und zeitgesteuerte Übergänge ruhen. | [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b) | `spec/specification.md` · SPEC-364 Nr. 7 a) und d) gegen Nr. 6 „ruhend im gesperrten Mandanten“ | nein — kein Fall führt einen gesperrten Mandanten | Zwei Stellen derselben Festlegung ohne Abgleich |
| F-2 | LOW | SPEC-362 Nr. 6 d) gilt für „jede Kategorie“, also auch für Sperrvermerke der Quellen, Vertrauensstände und die Vermerke von `blf-decision`. Begründet und als Lesart ausgewiesen ist allein die Ausnehmung; [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i) („bevor es Anfragen bedient oder ein Lauf stattfindet“) fehlt. | [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i) | `spec/specification.md` · SPEC-362 Nr. 6 d) „Lesart zu [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) b)“ | nein | Lesart nur für einen Teil des Geltungsbereichs |
| F-3 | LOW | Bindet eine Komposition `DurableMarkArchive` nicht, weil kein Teilnehmer ihn verlangt, kann sie nicht feststellen, ob die Ablage Einträge führt. Der Logeintrag ist dort nicht erfüllbar, und der Text nennt den Fall nicht. | SPEC-411 Nr. 1 | `spec/specification.md` · SPEC-362 Nr. 6 d) „Führt die Ablage solche Einträge“ | nein | Zusage ohne benannte Voraussetzung |
| F-4 | LOW | Der Backoff zählt „je Mandant und Art der Ablage“. Vermerke der Installation (`TRUST_CONFIGURATION`, `TRUST_BLOCK`) tragen keine `tenantId`; ihre Zuordnung fehlt. | SPEC-411 Nr. 1 | `spec/specification.md` · SPEC-411 Nr. 2 | nein | Randform nicht zugeordnet |
| F-5 | LOW | Zum Audit von `SOURCE_BLOCK` und `SOURCE_HOLDBACK` (SPEC-362 Nr. 6 a)) und zur Nutzlast außerhalb der Form (c)) nennt der Patch keinen Fall. `BES-E2E-054` belegt bei c) allein den Widerspruch und erwartet beim Lauf ohne Modul „Audit unverändert“, obwohl der Restore selbst ein Ereignis erfasst. | Maintainability | `spec/specification.md` · SPEC-362 Nr. 6, `BES-E2E-054` | nein | Zusage ohne eigenen Fall |
| F-6 | INFO | Das Löschprotokoll wirkt nur auf Objekte, die noch bestehen. Abgeschlossene Aufträge zu Personen, die vor Einführung dieser Regel gelöscht wurden, behalten ihre Werte. | [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) | `spec/specification.md` · SPEC-125 g) | nein | Altbestand ohne Regel |
| F-7 | INFO | Datensätze abgeschlossener Zuordnungen (`AccountAdoption`) führen ebenfalls `externalId`; beim Löschen der Person nennt die Norm allein offene Zuordnungen. Vorbestehend, gleiche Frage wie C. | [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) | `spec/specification.md` · SPEC-363 Nr. 9, SPEC-364 Nr. 1 | nein | Gleicher Gegenstand an anderer Stelle |
| F-8 | INFO | Ein widersprechender oder ungültiger Vermerk verhindert den Start der ganzen Installation. Einen Ausweg nennt der Text nicht; Vermerke entfernt die Ablage nur beim Löschen des Mandanten. Der Fehler vor `READY` ist durch [ADR-0157](../plan/adr/0157-zielgebundene-vergleichsform-fuer-ausnehmungen.md) entschieden. | [ADR-0157](../plan/adr/0157-zielgebundene-vergleichsform-fuer-ausnehmungen.md) | `spec/specification.md` · SPEC-362 Nr. 6 c) | nein | Betriebsfolge ohne Ausweg |
| F-9 | MEDIUM | Zum Auftrag in `IN_PROGRESS` widersprechen sich zwei Stellen: SPEC-125 e) verwirft ihn „in derselben Transaktion“, SPEC-119 Nr. 3 erst „beim nächsten Compare-and-Set“. Nach der zweiten Fassung bleibt er ohne `desired` in Bearbeitung, und der Abschluss des Workers kann die externe Kennung der gelöschten Person wieder eintragen. `PROV-E2E-011` führt nur `PENDING` bzw. `RETRYABLE`. | SPEC-119 Nr. 3, [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) | `spec/specification.md` · SPEC-125 e) gegen SPEC-119 Nr. 3 | nein — kein Fall mit laufendem Auftrag | Zwei Stellen derselben Festlegung ohne Abgleich |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Herleitung aus Codestand oder Umbauaufwand | geprüft, ohne Befund |
| Decken-Regel in allen hinzugefügten Zeilen | geprüft, ohne Befund |
| `causes` und Zählung: SPEC-125 g) (9), SPEC-402 Nr. 7 und 8, SPEC-406, SPEC-984 Nr. 4 | geprüft, ohne Befund |
| Löschumfang: SPEC-125 d), e), g), SPEC-240 Nr. 1, SPEC-451, Zeile zu DSGVO Art. 17 | geprüft, ohne Befund außer F-9 |
| Streichen einer Client-Rolle, das `desired` und `verification` alter Aufträge liest | geprüft, ohne Befund: Paare, die es nicht mehr gibt, zählen nicht |
| Sicht, Abschnitt zu ARC-097 | geprüft, ohne Widerspruch; „Jede Initialisierung wendet … an“ nennt die Aufteilung auf Prozesse nicht |
| Code und Tests | nicht geprüft, nicht Gegenstand |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 4 |
| INFO | 3 |

**Finding-Klassen dieses Laufs:** Zwei Stellen derselben Festlegung ohne Abgleich · Lesart nur für einen Teil des
Geltungsbereichs · Zusage ohne benannte Voraussetzung · Randform nicht zugeordnet · Zusage ohne eigenen Fall ·
Altbestand ohne Regel · Gleicher Gegenstand an anderer Stelle · Betriebsfolge ohne Ausweg

## Verdikt

**Merge-blockierend:** A, B, D und E nein; C ja, bis F-9 geklärt ist.

F-1 ist MEDIUM und blockiert abweichend vom Regelfall nicht: SPEC-364 Nr. 7 d) verweist auf
Nr. 6, und dort ruht der Ablauf im gesperrten Mandanten. Eine Lesart ohne Widerspruch zum Lastenheft besteht also, und
eine abgelaufene Ausnehmung gibt im gesperrten Mandanten kein Konto frei, weil seine Aufträge ruhen. Der Befund geht vor
dem Einbau an den Verfasser, weil der Implementer die Tabelle umsetzt.

F-9 blockiert den Einbau von C, nicht den der übrigen Festlegungen; C wartet ohnehin auf das Lastenheft.

F-2 bis F-5 gehen an den Verfasser oder einen Folge-Slice, F-6 bis F-8 zur Kenntnis an den Operator.

**Übergabe:** Findings gehen an den Verfasser des Normpatches, die Finding-Klassen in die Closure des Slice. Der Report
ersetzt keine Verifikation.
