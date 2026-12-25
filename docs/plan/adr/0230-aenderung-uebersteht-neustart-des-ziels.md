# ADR-0230: Eine Änderung gilt erst als erledigt, wenn sie einen Neustart des Ziels übersteht

**Status:** Accepted

**Datum:** 2026-12-25

**Autor:** Claude (Architect)

**Supersedes:** —

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f) und h),
[ADR-0201](0201-warten-auf-ein-belegtes-ziel.md), [ADR-0225](0225-leserecht-des-connectors-belegen.md) — bleiben

**Schärft:** [SPEC-678](../../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek) Nr. 1 und Nr. 2,
`SPEC-677` Nr. 4 und Nr. 7 a), `SPEC-674` Nr. 3, `SPEC-675` Nr. 5 und Nr. 7 f), `SPEC-679` Nr. 2, `SPEC-681`, `SPEC-682`
(`PRV-CT-221`, `PTC-CT-37`), `SPEC-1004`, `SPEC-057` (SEC-541), `SPEC-113` (THR-520)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Manche Ziele, etwa Netzwerkgeräte, führen neben dem wirksamen Stand einen gespeicherten und kehren mit einem Neustart
zu ihm zurück. Die externe Fachdomäne Open NET hat das an SR Linux 26.7.2 gemessen, im Container (hier nicht
nachgeprüft): Mit der Werkseinstellung war ein entzogener Eintrag nach einem harten Neustart wieder da. Mit
eingeschaltetem selbsttätigem Speichern blieb er weg.

Heute ist ein Auftrag `VERIFIED`, sobald ein Lesen den wirksamen Stand bestätigt. Kommt der Eintrag zurück, zeigt das
erst die nächste Bestandsaufnahme, und meist muss die Fachdomäne darüber entscheiden.

**Bedrohung:** Ein Entzug gilt als erledigt, und ein Neustart des Ziels stellt den Zugang ohne Meldung wieder her.

**Kein vorhandenes Ergebnis passt:**

| Ergebnis | Warum nicht |
|---|---|
| `REJECTED` | Sagt, die Änderung wirke nicht, und führt nach `QUARANTINED` |
| `RETRYABLE` aus `apply` | Zählt Versuche; nach der Höchstzahl `QUARANTINED` |
| `UNKNOWN` | Der Ausgang ist bekannt; sperrt die Ressource |
| `UNREADABLE` | Das Lesen gelingt; hielte auch den nächsten Entzug an |

**Technik oder Zusage:** Beides. Dass eine Änderung erst dauerhaft gespeichert als verifiziert gilt, ist eine neue
Zusage und braucht den Satz in
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f). Wie der Connector es meldet
und der Auftrag wartet, ist Technik.

## Entscheidung

Wir wählen: **Der Connector nennt zu jedem Lesen, ob das Gezeigte einen Neustart des Ziels übersteht. Ohne diesen Beleg
wirkt die Änderung, aber der Auftrag bleibt offen.**

1. **Angabe je Lesen:** `PERSISTED`, `TRANSIENT` oder `UNDETERMINED`, belegt durch das Lesen des gespeicherten Stands
   oder eine Zusage des Ziels.
2. **Senden auch ohne dauerhaftes Speichern,** jede Art. Ein Entzug wirkt so sofort. Es bleibt bei der Reihenfolge
   innerhalb einer Sollversion: Der erweiternde Auftrag beginnt erst, wenn der einschränkende verifiziert, also auch
   dauerhaft gespeichert ist.
3. **Warten statt Erfolg:** `RETRYABLE` mit `NOT_PERSISTED`, ohne Zähler, nie `QUARANTINED`. Gemeldet wird es nach fünf
   bis etwa zehn Minuten als eigener Fall, nicht als blockierte Schutzmaßnahme.
4. **Weiter von selbst:** Ist gespeichert, wird der Auftrag ohne neuen Schreibaufruf `VERIFIED`. Hat ein Neustart die
   Änderung zurückgenommen, sendet er sie erneut, spätestens etwa fünf Minuten nachdem das Ziel wieder erreichbar ist.
5. **Kein Speichern für andere:** Speichert ein Aufruf auch fremde, noch ungespeicherte Änderungen, löst der Connector
   ihn dafür nicht aus. Das Speichern stellt der Betreiber ein.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Wie bisher, allein Empfehlung an den Betreiber | Nichts zu bauen | Entzug kann falsch als erledigt gelten; Rückkehr fällt erst bei der Bestandsaufnahme auf |
| B — Ohne dauerhaftes Speichern nichts schreiben | Einfach | Auch Entzüge stehen, der Zugang bleibt offen |
| C — Allein Entzüge senden, Anlagen und Änderungen abweisen | Kein unfertiger Zugang | Jede abgewiesene braucht danach eine Entscheidung; kein Sicherheitsgewinn, weil ein Neustart eine Anlage nur entfernt |
| D — Der Connector speichert selbst | Kein Betreiber nötig | Speichert auch fremde Änderungen |
| E — Eigener Endzustand „wirksam, nicht dauerhaft“ | Deutlich sichtbar | Neuer Zustand in Übergängen, Datenhaltung und Lesesicht; niemand prüft danach weiter |
| **F — Angabe je Lesen, Auftrag wartet (gewählt)** | Entzug wirkt sofort, wird nach einem Neustart von selbst wiederholt und gilt erst belegt als erledigt | Ein Lesen mehr je Prüfung; Aufträge bleiben offen, bis gespeichert ist |

## Konsequenzen

- Positiv: Gilt für jedes solche Ziel, ohne Wissen über das Produkt.
- Negativ, akzeptiert: Speichert das Ziel nie oder ist es nicht belegbar, bleiben alle Aufträge offen und gemeldet. Ein
  erweiternder derselben Sollversion wartet auf den einschränkenden und wird nicht gesendet. Stilllegen lässt sich die
  Bindung dann allein mit Rest, durch zwei Personen unter der manuellen Sperre; das gibt die wartenden Entzüge auf.
- Negativ, akzeptiert: Zwischen einem Neustart und dem nächsten Versuch besteht der Zugang wieder.
- Grenze, akzeptiert: Setzt jemand das Ziel auf eine ältere Sicherung zurück, sagt die Angabe nichts. Das zeigt die
  Bestandsaufnahme als Abweichung; für eine Schutzmaßnahme entfernt die Bibliothek den Inhalt dann ohne Rückfrage.
- Grenze: `iam` ist nicht erfasst, auch Keycloak nicht. Ist die Datenbank oder das Verzeichnis hinter einem Ziel so
  eingestellt, dass es Änderungen vor dem dauerhaften Speichern bestätigt, kann ein verifizierter Entzug nach einem
  Absturz zurückgenommen sein. Das ist offen und im Bedrohungsregister geführt.
- Vor dem Bau entsteht kein Umbau: `blf-provisioning-api` gibt es noch nicht.

## Fitness Function

| Mutation | Rot in | Target |
|---|---|---|
| `TRANSIENT` oder `UNDETERMINED` gilt als `VERIFIED` (je eine) | `PRV-CT-221`, Warten | `make contract-test` |
| Warten zählt als Versuch oder endet in `QUARANTINED` (je eine) | `PRV-CT-221`, Warten | `make contract-test` |
| Beim Warten wird jedes Mal geschrieben | `PRV-CT-221`, Warten | `make contract-test` |
| Zurückgekehrter Inhalt wird nicht erneut entzogen | `PRV-CT-221`, Neustart | `make contract-test` |
| Unlesbares Ziel während des Wartens zählt als lesende Wiederholung | `PRV-CT-221`, Neustart | `make contract-test` |
| Zähler beginnen nach einem Verlust nicht neu | `PRV-CT-221`, Neustart | `make contract-test` |
| Verlorene Anlage gilt als Abweichung | `PRV-CT-221`, Neustart | `make contract-test` |
| Angabe ohne Nachweis `PTC-CT-37` zählt | `PRV-CT-221`, Ohne Nachweis | `make contract-test` |
| Connector nennt `PERSISTED` allein wegen der Schreibbestätigung | `PTC-CT-37` (b) | `make contract-test` |
| Connector nennt `PERSISTED` allein wegen der jetzt richtigen Einstellung | `PTC-CT-37` (c) | `make contract-test` |
| Verschwiegener Inhalt im gespeicherten Stand gilt als gleich | `PTC-CT-37` (e) | `make contract-test` |

## Re-Evaluierungs-Trigger

- Eine Fachdomäne meldet, dass eine Änderung mit `PERSISTED` einen Neustart nicht überstand.
- Eine Fachdomäne meldet ein Ziel, das seinen gespeicherten Stand weder zeigt noch zusagt.

Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-25 | Proposed, Anlass ist eine Messung von Open NET | — |
| 2026-12-25 | Nach Review ergänzt: Neustart ohne Zähler, Ausgang durch Stilllegung, Reihenfolge, Grenze zu `iam` | Review vom 2026-12-25; der Verweis verfällt mit seinem Ziel |
| 2026-12-25 | Accepted durch den Operator | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-0230`.
