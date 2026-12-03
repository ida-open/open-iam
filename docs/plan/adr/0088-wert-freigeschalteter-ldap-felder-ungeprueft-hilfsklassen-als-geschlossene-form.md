# ADR-0088: Wert freigeschalteter LDAP-Felder bleibt ungeprüft, Hilfsklassen als geschlossene Form

**Status:** Proposed

**Datum:** 2026-12-03

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[`LH-FA-29`](../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel),
[ADR-0018](0018-provisionierungsziele-connector-vertrag.md)

**Schärft:** [`ARC-052`](../../../spec/architecture.md#arc-052),
[`SPEC-452`](../../../spec/specification.md#spec-452--abbildung-eines-ziels-schema),
[`SPEC-144`](../../../spec/specification.md#spec-144--ldap-operationen-abgleich-paginierung-und-verweise),
[`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR) und §Bedrohung, Grenze, Ausgang.

---

## Kontext

Grenze ist der LDAP-Connector ([`ARC-052`](../../../spec/architecture.md#arc-052)) zum Verzeichnis. Die Abbildung eines
Ziels kann beim Anlegen eines Eintrags zusätzliche Objektklassen schreiben
([`SPEC-452`](../../../spec/specification.md#spec-452--abbildung-eines-ziels-schema) Nr. 2 m),
[`SPEC-144`](../../../spec/specification.md#spec-144--ldap-operationen-abgleich-paginierung-und-verweise) Nr. 10); damit
werden Felder wie `uidNumber`, `homeDirectory` und `sshPublicKey` zulässig. Zwei Gegenstände:

**1. Bedrohung `THR-098` (Register,
[`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister)).** Wer das Quellattribut eines
freigeschalteten Felds ändern darf, setzt für neue Einträge `uidNumber` 0, die `gidNumber` einer privilegierten Gruppe,
eine Shell oder einen eigenen Schlüssel; ein nachgelagerter Dienst (Anmeldung, Dateirechte) wertet das aus. Das System
prüft den Wert eines freigeschalteten Felds nicht. Minderung der Bedrohung geschieht davor: Das Feld braucht die
Freischaltung durch eine zweite Person, die in der offenen Änderung und im Audit steht
(
[`SPEC-408`](../../../spec/specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme)
Nr. 2 e)).
Der Wert selbst bleibt ungeprüft; dieser Ausgang ist *akzeptiert*.

**2. Hilfsklassen und Entscheidung 22 von [ADR-0018](0018-provisionierungsziele-connector-vertrag.md).** Entscheidung 22
sperrt Strukturfelder fest, darunter `objectClass`. Die Hilfsklassen heben diese Sperre nicht auf: `objectClass` bleibt
als Feld, Abgleichsmerkmal und Kennzeichen gesperrt, auch mit Eintrag in `releasedFields`; daneben steht
`auxiliaryClasses` als geschlossene Form. Das ist eine Schärfung von Entscheidung 22 (wie eine Strukturklasse gesperrt
bleibt und eine Klasse trotzdem freischaltbar ist), keine Änderung.

Lastenheft: [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) e) legt die Rechtegrenze auf Zuordnungen
außerhalb der Positivliste, den Geltungsbereich und nicht verwaltete Zielobjekte; ein Wertebereich für Felder gehört
nicht zur Zusage, und Hilfsklassen widersprechen keinem Kriterium. Diese ADR liest das Lastenheft so und braucht keinen
Change Request (Option A des Architects). Verlangt der Operator stattdessen die Zusage im Lastenheft (Option B),
folgt ein Change Request mit Version-Bump und danach eine Folge-ADR mit `supersedes`, falls ein Wertebereich
verlangt wird; diese ADR bleibt bis dahin gültig.

## Entscheidung

Wir wählen **(1) hinnehmen und (2) geschlossene Positivliste neben der gesperrten `objectClass`**.

1. **Wertprüfung.** Das System prüft den Wert eines freigeschalteten Felds nicht (`THR-098`, akzeptiert). Warum
   tragbar: Dasselbe gilt schon für jedes freischaltbare Feld, etwa `sshPublicKeys` und `posixAccounts` bei `google`;
   die Freischaltung steht in der offenen Änderung und im Audit, eine zweite Person gibt sie frei (`THR-052`), und die
   Betreiberanleitung nennt die Wirkung. Wer das Quellattribut ändern darf, bestimmt den Wert.
2. **Hilfsklassen.** `auxiliaryClasses` nennt allein `posixAccount` und `ldapPublicKey`; jede Klasse gilt erst mit der
   Freischaltung `objectClass:<Name>` in `releasedFields`. `extensibleObject`, jede andere Klasse und jede
   Strukturklasse sind gesperrt, `objectClass` bleibt als Feld gesperrt. Strukturfelder bleiben fest gesperrt wie in
   Entscheidung 22; ihre Einordnung ändert sich nicht.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — hinnehmen, Freigabe und Anleitung tragen es | keine neue Mechanik und Fehlerklasse; gleiche Lage wie bei jedem freischaltbaren Feld; der Zweck der Freischaltung bleibt | ein Wert wie `uidNumber` 0 geht durch, wenn die freigebende Person die Wirkung nicht sieht |
| B — Wertebereich je Feld in der Abbildung (etwa `uidNumber` ab einer Untergrenze) | fängt die auffälligsten Werte ab | mehr Mechanik und eine neue Fehlerklasse; Bereiche gelten je Betrieb verschieden, jeder Default trifft einen Betrieb falsch; schützt nicht vor `gidNumber` einer Gruppe im erlaubten Bereich, Shell oder Schlüssel |
| C — `uidNumber` und `gidNumber` auch mit Hilfsklasse sperren | schließt die Bedrohung | der Zweck der Hilfsklasse `posixAccount` entfällt; der Slice liefert nichts |
| **D — gewählt für 2: geschlossene Positivliste neben gesperrter `objectClass`** | Sperre aus Entscheidung 22 bleibt; Klassen sind prüfbar beim Vorlegen und Freigeben; `extensibleObject` hebt keine Sperre auf | jede weitere Klasse braucht eine Fortschreibung der Spezifikation |
| E — `objectClass` freischaltbar machen (Entscheidung 22 lockern) | beliebige Klassen ohne Fortschreibung | hebt die Sperre für Strukturfelder auf; `extensibleObject` und `shadowAccount` kämen durch eine einzelne Freigabe |

## Konsequenzen

- Positiv: Hilfsklassen sind nutzbar, ohne dass eine Klasse mit Wirkung auf Zustand, Anmeldung oder Mitgliedschaft
  hineinkommt; keine neue Mechanik für Werte.
- Negativ: Der Wert eines freigeschalteten Felds geht ungeprüft ins Verzeichnis; die Verantwortung für die Wirkung
  liegt bei der freigebenden Person und beim Betreiber der nachgelagerten Dienste.
- Folgepflicht: Die Spezifikation führt `THR-098` als „Nicht verhindert“ (steht dort); `SPEC-452` Nr. 2 m) bleibt die
  Stelle der Liste. Kein Folge-Slice.

## Fitness Function (falls maschinell prüfbar)

Keine neue. Gegenstand 2 trägt die vorhandene Prüfung der Pflichtfälle `SEC-118` und `SEC-120` (Register
[`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel)); die Fälle sind
Zeilen des Registers, ihr Code kommt mit dem Connector. Gegenstand 1 ist ein *akzeptiertes Negativ*: Ein Verzicht
auf Prüfung lässt sich nicht als rot werdender Fall fassen; die Eigenschaft, dass kein Fall den Wert prüft, ist im
Register vermerkt.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein über das Framework angelegter Eintrag `uidNumber` 0 oder die `gidNumber` einer privilegierten Gruppe trägt
  (Messgröße: ein Fall), oder
- das Lastenheft einen Wertebereich für freischaltbare Felder verlangt, oder
- eine dritte Hilfsklasse in die Tabelle von `SPEC-452` Nr. 2 m) (1) aufgenommen werden soll (gilt für Gegenstand 2).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-03 | Proposed | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
