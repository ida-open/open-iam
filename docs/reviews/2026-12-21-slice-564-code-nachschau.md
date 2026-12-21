# Code-Nachschau für slice-564 vom 21. Dezember 2026

**Review-Art:** Code-Nachschau. **Gegenstand:** F-1 bis F-4 des [Erstberichts][review].
**Stand:** Korrektur `77f5d8242` gegenüber `492bcd9ef` auf der Basis `951185099`.
**Skill:** Reviewer v12. **Modell:** GPT-6 (Codex). **Datum:** 2026-12-21.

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

- slice-564 §3 „Nacharbeit aus dem Code-Review“, AGENTS.md §§3–6,
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung).
- [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3 und
  [ADR-0136](../plan/adr/0136-registrierungsunabhaengige-bestandslesung-beim-loeschprotokoll.md).
- Suchausdrücke `requiredPorts`, `DeletionLogArchive`, `LookupKeyProvider`, `lockReplaySubject`,
  `PORT_NOT_CONFIGURED` und `replaySubjectCatalog`. Maßgeblich sind SPEC-125 g) (7) und (8), SPEC-341 Nr. 1 i),
  SPEC-411 Nr. 1, SPEC-428 Nr. 8 und SPEC-441 Nr. 4 a) (5).

## Nachschau des Erstberichts

| Finding | Ausgang | Nachprüfung |
|---|---|---|
| F-1 HIGH | geschlossen | Die öffentliche Factory gibt zusätzlichen Providern standardmäßig keinen gemeinsamen Eigentümer. Die Referenzzuordnung benennt die eigenen Provider. Bei unbekanntem Provider ohne Deklaration meldet der Start die fehlerhafte Konfiguration mit dessen Klasse. Mit expliziter Zuordnung bleibt der Name beim Neustart ohne das Artefakt im Verzeichnis. |
| F-2 HIGH | geschlossen | Die Basis prüft Lookup und beide Archive vor der ersten Datenbankverbindung auch ohne registriertes `identity`. Mit den Bindungen ruft sie `identityArchiveStartup.check()` vor Registrierung und Freigabe auf. Der separate Modellaufbau des Messprofils B ist im Plan ausdrücklich benannt. |
| F-3 HIGH | geschlossen | Die Deklaration nennt die erwartete Teilnehmerklasse unabhängig von der Bindung. Bei passender Deklaration und fehlendem Schlüssel, Nullwert oder unpassender Klasse ergibt `isInstance` falsch. Die Unit-Probe hält die Deklaration fest und unterscheidet den gebundenen Teilnehmer von fehlendem Schlüssel und Nullwert. |
| F-4 LOW | geschlossen | Die sechs im Erstbericht bezeichneten Zeilen in Katalogmigration, Speicher, Typregistratur und Access halten nach dem Umbruch die Grenze von 120 Zeichen ein. |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | Die gemeinsame Factory der vier PostgreSQL-Startfälle übergibt beide Archive und lässt die erforderliche Schlüsselbindung aus. Schon der erste Start endet mit `PORT_NOT_CONFIGURED` für `LookupKeyProvider`, bevor die Fixture Objekt, Kante und Archiveintrag erzeugt. | SPEC-125 g) (7) und (8), SPEC-341 Nr. 1 i) | [Startfixture][replay] Z. 92–93 · `registry = types, identityDeletionArchive = archive`, Z. 56 · `app(url, full, ports).close()` | Ja, `make e2e-embedded`. | Geänderte Pflichtbindung fehlt im Durchstichaufbau |
| N-2 | MEDIUM | Die Fixture schreibt für einen neuen Mandanten eine archivierte UUID ohne zugehöriges Objekt und erwartet `ArchiveRestore`. Die gesperrte Bestandslesung liefert für diese UUID fachlich korrekt leer, der Start kehrt zurück und die erwartete Ausnahme bleibt aus. | SPEC-125 g) (7) und (8) | [Archivfall][principal] Z. 169 · `checked.append(DeletionEntry(tenant, UUID.randomUUID(), now))`, Z. 175 · `assertEquals("ArchiveRestore", missingRestore.port)` | Ja, `make e2e-embedded`. | Erwartete Startgrenze ohne anzuwendenden Archiveintrag |

N-1 betrifft beide Enden einer Relation, den fehlenden Typ sowie die Gegenprobe mit wirklich fehlendem Objekt.
N-2 betrifft den eigenständigen Test der Freigabegrenze bei einer archivierten Löschung im Identity-Profil.
Ein grüner Unitlauf belegt keinen dieser beiden PostgreSQL-Fälle.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Referenzkomposition, Modulentscheid | Gegen F-1 bis F-3 geprüft, ohne weiteren Produktbefund. |
| `ModuleRegistryPostgresTest` | Statisch ohne Befund. Der Fall fügt das Objekt ein, schreibt die Löschung ins Archiv und startet ohne den deklarierten Teilnehmer beziehungsweise ohne das Artefakt neu. Die erwarteten Fehlergegenstände unterscheiden diese Zustände. |
| `ArchiveProbe` und Unit-Sensor | Geprüft, ohne Befund zur dokumentierten Startprüfung. Die Prüfsitzung bedient Katalog- und Tabellenkontrollen. Die leere Mandantenliste beendet die Unit-Startfolge vor einer Archivliste je Mandant. |
| `ReferenzStartarchiv` und Aktivierungstest | Geprüft, ohne Befund zur beschriebenen Bindung. Der Elternprozess übergibt das Clientverzeichnis. Der Kindprozess öffnet mit dessen Vertrauensanker und Zugangsdaten einen eigenen Archivclient. |

## Summary

| Kategorie | Neue offene Findings |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Geänderte Pflichtbindung fehlt im Durchstichaufbau ·
Erwartete Startgrenze ohne anzuwendenden Archiveintrag.

## Verdikt

**Merge-blockierend:** Ja. Beide PostgreSQL-Fälle scheitern aufgrund ihres Aufbaus am geprüften Stand.
Alle vier ursprünglichen Befunde sind geschlossen.

**Übergabe:** N-1 und N-2 an den Implementer. Die statische Prüfung lief in einer eigenen Kopie.
Die Lauf- und DoD-Verifikation bleibt Aufgabe des Verifiers.

[review]: 2026-12-21-slice-564-code-review.md
[replay]:
  ../../referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/ReplayStartupPostgresTest.kt
[principal]: ../../referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/PrincipalIdentityDurchstichTest.kt
