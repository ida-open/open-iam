# Review-Report: slice-560 — 2026-12-20

**Review-Art:** Design und Planschnitt
**Gegenstand:** Gemeinsame Erstprüfung des Entwurfs `slice-560-architektur.patch` gegen `98d91439a`, mit dem Vertrag
von Slice 564 in `fbc8c65a7`.
**Skill:** `.harness/skills/reviewer.md`, Version 12 · **Modell:** GPT-6 · **Datum:** 2026-12-20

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

- [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) und
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).
  [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3, 6 und
  7,
  [ADR-0136](https://github.com/ida-open/open-iam/blob/fbc8c65a7df54252610fbdde0111015d7490dbba/docs/plan/adr/0136-registrierungsunabhaengige-bestandslesung-beim-loeschprotokoll.md)
  samt freigegebener Spezifikation R2, Versionsfolge aus Slice 564 §3 und
  [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md).
- SPEC-125 g), SPEC-256, SPEC-279 Nr. 1, SPEC-299 Nr. 1, 2 und 6, SPEC-386 Nr. 6, SPEC-428 Nr. 2 bis 8 und SPEC-441
  Nr. 1, 2 und 9. ARC-008, ARC-009 und ARC-103. AGENTS.md §§3–6, Harness-Konventionen und Reviewer-Rolle.
- Suchausdrücke im Gesamtvertrag umfassten `ModuleRegistry`, `Austragen`, `blf_installation_module`,
  `als erste Anweisung`, `PERSISTENCE_CONNECTIONS`, `PERS-CT-29` und `portId`. Gelesen wurden insbesondere die
  Betriebs- und Lebenszyklusregeln, der Vertragskatalog, die Regeln des Arbeitsvorrats und der Ablauf des Restores.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad · wörtlicher Anker | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Die heutige Deklaration eines Artefakts belegt die Vollständigkeit seiner installierten Tabellen bei Versionswechsel oder Restore nicht. Frühere unterstützte Layouts mit verbleibenden Daten werden im Leerheitsurteil nicht zwingend berücksichtigt. | [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c), [ADR-0136](https://github.com/ida-open/open-iam/blob/fbc8c65a7df54252610fbdde0111015d7490dbba/docs/plan/adr/0136-registrierungsunabhaengige-bestandslesung-beim-loeschprotokoll.md) Kontext und Entscheidung, [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3 und 7 | [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) · „aller registrierten Typen dieses Moduls“ | Derzeit kein entsprechendes Orakel, nach Ergänzung per Integration prüfbar | Vollständigkeit aus aktueller Registrierung abgeleitet |
| F-2 | MEDIUM | Nach einem Bindungsverlust während der Initialisierung verlangt die ADR eine neue Komposition. Der bestehende öffentliche Lebenszyklus kehrt nach dem Fehler nach CREATED zurück und erlaubt denselben Aufrufer auf derselben Komposition erneut. Die beiden Beschreibungen liefern verschiedene Ergebnisse beim zweiten Initialisierungsversuch. | SPEC-428 Nr. 4–5, [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) | [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) · „erst über eine neu initialisierte Komposition“ zusammen mit SPEC-428 Nr. 8 a) „sperrt weiteres Schreiben über diese Komposition“ | Nach Ergänzung als Lebenszyklusfall prüfbar | Zwei Stellen derselben Festlegung ohne Abgleich |
| F-3 | MEDIUM | Bei leerer Modulmenge darf der Port fehlen. Nr. 3 c) verlangt dennoch Binden und Eintragen, Nr. 8 a) den bestätigten Registrierungscommit als Voraussetzung für weiteres Schreiben. Eine zulässige leere Komposition hat ohne Port keinen definierten Weg durch diesen Schritt. | [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), SPEC-428 Nr. 3, 8 | spec/specification.md · „Fehlt bei nichtleerer Modulmenge“ und „Ihre erste geschützte Schreibtransaktion ist die Registrierung“ | Nach Ergänzung als Lebenszyklusfall prüfbar | Randform eines Pflichtports ohne Vertrag |
| F-4 | MEDIUM | Der abschließend formulierte Nachweis in SPEC-441 Nr. 9 nennt den neuen Port nicht, während SPEC-299 Nr. 6 ihm einen Pflichtfall zuteilt. Der neue Fall prüft außerdem nur Transaktionen in beiden Räumen, ohne das zugesagte Verwerfen des Ausschlussversuchs im Mandantenraum oder die idempotente Freigabe als Orakel zu nennen. | [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), SPEC-299 Nr. 2 a), SPEC-441 Nr. 9 | spec/specification.md · „`record-store`, `tenant-registry` und `stand-cause-store`“ und „Je einmal Arbeit in Mandant und Installation“ | Nach Ergänzung durch den öffentlichen Vertragslauf prüfbar | Zwei Stellen derselben Festlegung ohne Abgleich |
| F-5 | MEDIUM | §3 beauftragt die Trennung von Festlegung und Bau. §1, die zweite Lieferzeile in §2 und die Closure-Bedingung in §5 verlangen den Bau weiterhin vom Festlegungsslice. Damit lässt sich der vorgesehene eigenständige Lieferumfang anhand des Plans noch nicht schließen. | AGENTS.md §6, Slice 560 §4 | Slice 560 · „Danach baut der Slice den Weg mit Fall und roter Mutation“ und „Der Planner trennt davon den Bau“ | Durch Planabgleich | DoD und Schnitt widersprechen sich |

## Reparatur und erwarteter Beleg

1. **F-1.** Für das Leerheitsurteil die Quelle der installations- und wiederherstellungsstandbezogenen Zuordnung vom
   Artefakt zu seinen Modultabellen, Objekttypen und Relationslayouts benennen.
   [ADR-0136](https://github.com/ida-open/open-iam/blob/fbc8c65a7df54252610fbdde0111015d7490dbba/docs/plan/adr/0136-registrierungsunabhaengige-bestandslesung-beim-loeschprotokoll.md)
   belegt Typ bzw. Art und Tabellenlayout. Eine vollständige Modulzuordnung sagt sie nicht zu. Unsichere
   Vollständigkeit muss die Austragung verhindern. Ein Altstandsfall und ein vollständig belegter Leerfall
   unterscheiden die Ergebnisse.
2. **F-2.** Den Versuch, seine Bindung und den Zustand der Komposition unterscheiden. Nach fehlgeschlagener
   Initialisierung in CREATED muss ein neuer Versuch gemäß Nr. 5 mit neuer Bindung registrieren können. Für eine zuvor
   betriebsbereite Komposition den Übergang nach Verlust einschließlich Fehlerwirkung, Stopp und Neustart benennen.
   Beide Lebenszyklusfälle belegen, dass die alte Bindung entwertet bleibt.
3. **F-3.** Festlegen, welche Schritte mit leerer Menge entfallen, und einen Bootstrap ohne Pflichtport sowie ohne
   zusätzliche Datenbanksitzung prüfen.
4. **F-4.** Die Portlisten synchronisieren. Die Geltungsraumregel, Idempotenz und der Verlust einer von mehreren
   gemeinsam gehaltenen Bindungen brauchen unterscheidende Orakel. Der externe Testkit-Aufbau muss unabhängige
   Bindungen und Transaktionen auf demselben Bestand bereitstellen.
5. **F-5.** Vor dem Übergang den Bau einem eigenen Plan zuweisen und die beiden Pläne in Ziel, DoD, Trigger und
   Closure konsistent schneiden. Das Bereitstellen des vorliegenden Entwurfs erfordert weder eine Startfreigabe noch
   eine vorgezogene Implementation.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| spec/architecture.md · ARC-103 | Reihenfolge von Transaktionsschutz und Prüfung der ursprünglichen Bindung sowie Freigabe nach Rücknahmen geprüft, ohne weiteren Befund. |
| docs/plan/adr/ · Nebenläufigkeit | Die Reihenfolge „geteilte Transaktionssperren, danach Bestätigung der ursprünglichen Sitzung“ schützt bereits aufgenommene Transaktionen bis zum Ende. Die exklusive Sperre benötigt keine vorhandene Verzeichniszeile. Geprüft, ohne weiteren Befund. |
| docs/plan/planning/ · Migration | Die zusätzliche Sitzung außerhalb des Arbeitsvorrats, die Voraussetzung für den ersten Einsatz des neuen Werkzeugs und die Abhängigkeit von der Lieferung aus 564 sind ausdrücklich benannt. Geprüft, ohne weiteren Befund. |
| spec/lastenheft.md | Die Entscheidung konkretisiert Mandantenlöschung und Adapterverträge. Keine Änderung des Lastenhefts erforderlich. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 4 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Vollständigkeit aus aktueller Registrierung abgeleitet · Zwei Stellen derselben
Festlegung ohne Abgleich · Randform eines Pflichtports ohne Vertrag · DoD und Schnitt widersprechen sich.

## Verdikt

**Merge-blockierend: ja.** F-1 betrifft das Leerheitsurteil vor dem Austragen und die Vollständigkeit der
Mandantenlöschung. F-2 bis F-4 erfordern einen konsistenten öffentlichen Vertrag mit Prüfform. F-5 geht an die Planung
vor Freigabe des Schnitts. [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) bleibt
Proposed. Die Nachschau soll den überarbeiteten Entwurf gemeinsam mit R2 lesen.

**Übergabe:** Architect und Planner. Statischer Design- und Planabgleich. Produktlauf und Gates gehörten nicht zum
Reviewauftrag.
