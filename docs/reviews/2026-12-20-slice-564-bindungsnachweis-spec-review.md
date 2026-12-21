# Review-Report: slice-564 — 2026-12-20

**Review-Art:** Design, gemeinsamer Abgleich von Proposed-ADR und Spezifikationsänderung.
**Gegenstand:** slice-564, Basis `a55198f92`, R1, SHA-256
`141d7e68852764bd36d6ac3e473477ef4ba95d92ce65e25c2a397ed019916a3d`.
**Skill:** Reviewer v12 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-20.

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

- slice-564, AGENTS.md §§3–6, [Lastenheft][lh]
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-34](../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) und
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten).
- [Architektur][arc] ARC-002/097,
  [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) Nr. 4 und 7 b),
  [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3.
- Suchausdrücke: `MutationParticipant.lock`, `ObjectStoreDeletions`, `PERS-CT-22`,
  `INSTALLATION_CONFIGURATION_INVALID`, `replaySubjectCatalog`, `blf_installation_`, `UNAVAILABLE`.
- Gelesen: SPEC-078/120/125/256/282/300/341/386/428/440/441/470. Vorreview: slice-558, gemeinsames Review
  [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) bis
  [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md).

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Bei einer wiederhergestellten Identität verlangt die Fitness Function null Teilnehmeraufrufe bis zum Bindungsfehler. Der vorgeschriebene frühere Teilnehmeraufruf `lock` wählt aber anhand von `MutationTargets.objectTypeId` die Revisionssperren. Der Eintrag enthält keinen Typ, die gesperrte Lesung liefert ihn erst danach. Mit leerem Typ bleiben die Identitätssperren aus, mit vorgezogener Objektzeilensperre kehrt sich die Sperrfolge um. | [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) Nr. 4, SPEC-125 g) (7), SPEC-341 Nr. 1 c), SPEC-386 Nr. 6 | [ADR][new] · „Vor dem ersten Teilnehmeraufruf“; [Spec][spec] · „Nach den vorgelagerten Sperren nach SPEC-125“; [Teilnehmer][locks] · „targets.objectTypeId == IDENTITY && targets.deletesObject“ | nein, statischer Vertragsabgleich | Sperrplanung benötigt Ergebnis der späteren Lesung |
| F-2 | MEDIUM | Fehlt nach Restore die Katalogtabelle, ist der Nachweis unvollständig. Die neue Regel ergibt `INSTALLATION_CONFIGURATION_INVALID`, der PostgreSQL-Fehler der fehlenden Tabelle nach SPEC-441 Nr. 2 h) (5) und e) dagegen `PERSISTENCE_UNAVAILABLE`. SPEC-120 führt den neuen Auslöser ebenfalls nicht. | [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), SPEC-120/441 | [Spec][spec] · „Ein unvollständiger Bestandsnachweis ist“ und „Jeder andere Fehler der Verbindung oder der Datenhaltung ist“ | nein, statischer Vertragsabgleich | Zwei Stellen derselben Festlegung ohne Abgleich |
| F-3 | MEDIUM | Der Migrationsfall beschreibt eine fehlende Einrichtung. Ein falscher Einrichtungsnachweis aus den Unterlagen der aktuellen Version bleibt dabei ungetestet: Der Sicherungsstand enthält zusätzlich eine frühere, noch belegte Typtabelle. Fehlt sie im eingespielten Katalog, kann die Suche fälschlich `null` liefern. Kein Fall fordert die Ablehnung dieser Übernahme bei sonst gültigen Unterlagen. | [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit), [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), SPEC-256 Nr. 1 b) | [ADR][new] · „Älterer Stand mit vollständig belegten Layouts“; [Spec][spec] · „des tatsächlich installierten Ausgangsstands“ | nein, Aufbau und Beobachtung fehlen | Tragende Stelle ohne Fall |
| F-4 | MEDIUM | Der öffentliche Aufbau von PERS-CT-22 liefert einen Speicher mit fest registrierten Typen und Arten. Der neue Fall setzt zwei verschiedene Registrierungen auf demselben Bestand voraus. Der Entwurf legt die dafür erforderlichen Aufbaubedingungen für Drittadapter nicht fest. Ein Lauf mit nur einer Registrierung sieht den Unterschied nicht. | [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), SPEC-078/441 Nr. 9 | [Spec][spec] · „zusätzlich `lockReplaySubject` bei eingeschränkter Registrierung“; [Testkit][kit] · „factory] liefert je Fall einen frischen Aufbau“ | nein, statischer Abgleich des öffentlichen Aufbaus | Öffentlicher Vertragsfall ohne ausführbaren Aufbau |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| spec, Mandant und fachliche Auswahl | Geprüft, ohne Befund. Quelle, Ziel, Selbstkante, leere Menge, vorhandenes Objekt und fremder Mandant sind unterschieden. |
| docs/plan/adr, Zuständigkeit | Geprüft, ohne Befund. Schemaangaben liegen im Installationskatalog, Instanzkennungen in den Fachtabellen. Restore und Bereitstellung sind außerhalb des Starts verortet. |
| spec, Portaufteilung | Geprüft, ohne Befund. 14 Operationen, jede einem Teil zugeordnet. Die Versionsentscheidung bei inkompatibler Erweiterung ist als Lieferpflicht benannt. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 3 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Sperrplanung benötigt Ergebnis der späteren Lesung ·
Zwei Stellen derselben Festlegung ohne Abgleich · Tragende Stelle ohne Fall ·
Öffentlicher Vertragsfall ohne ausführbaren Aufbau.

## Verdikt

**Merge-blockierend:** ja. Sperrfolge, Fehlervertrag und Prüfaufbau sind vor der Operatorvorlage offen.
**Übergabe:** Architect, danach unabhängige Nachschau. Statisch geprüft.

[new]: ../plan/adr/0136-registrierungsunabhaengige-bestandslesung-beim-loeschprotokoll.md
[spec]: ../../spec/specification.md
[lh]: ../../spec/lastenheft.md
[arc]: ../../spec/architecture.md
[old]: ../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md
[bind]: ../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md
[locks]:
  ../../iam/application/open-iam-identity/src/main/kotlin/io/github/pt9912/openiam/iam/identity/IdentityMutationParticipant.kt
[kit]: ../../blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ObjectStoreContract.kt
