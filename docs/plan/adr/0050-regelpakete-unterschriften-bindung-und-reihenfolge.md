# ADR-0050: Regelpakete: zwei Unterschriften, Bindung, Reihenfolge der Stände und Audit der Installation

**Status:** Accepted

**Datum:** 2026-12-02

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-14`](../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
[`LH-QA-13`](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
[`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[`LH-FA-36`](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[`LH-QA-08`](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
[ADR-0009](0009-zentraler-business-logic-catalog.md),
[ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md),
[ADR-0023](0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md),
[ADR-0048](0048-zuordnung-der-principals-zweite-person-und-startzustand.md),
[ADR-0003](0003-deklarative-ausdruckssprache.md)

**Schärft:** [`ARC-019`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-025`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-056`](../../../spec/architecture.md#1-komponenten-übersicht),
[`LH-FA-14.a`](../../../spec/specification.md#lh-fa-14a--sicherer-regelpaket-lifecycle),
[`SPEC-027`](../../../spec/specification.md#spec-027--regelpaket),
[`SPEC-041`](../../../spec/specification.md#spec-041--regelpaket-freigabenachweis),
[`SPEC-044`](../../../spec/specification.md#4-fehler-codes-und-logging-felder),
[`SPEC-045`](../../../spec/specification.md#4-fehler-codes-und-logging-felder),
[`SPEC-185`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-336`](../../../spec/specification.md#spec-336--übernahme-der-freigeberschlüssel),
[`SPEC-350`](../../../spec/specification.md#spec-350--fehlercodes-der-principal-zuordnung-und-der-unterschriften),
[`SPEC-352`](../../../spec/specification.md#spec-352--audit-der-installation),
[`SPEC-354`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-463`](../../../spec/specification.md#spec-463--paketdatei-digest-und-unterschriften),
[`SPEC-464`](../../../spec/specification.md#spec-464--beispiel-eines-regelpakets)

## Kontext

[`LH-FA-14`](../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) verlangt für jede
Änderung eines Regelpakets, auch eines Berechtigungsmodells, die Unterschriften von Ersteller und Freigebendem; wer das
ist, folgt allein aus den Schlüsseln. Ein Stand wird nur dort angenommen, wofür er unterschrieben ist, die Reihenfolge
der Stände vergibt das Framework, und ein früherer wird nicht erneut aktiviert. Ein gültig unterschriebener alter oder
für eine andere Umgebung bestimmter Stand ist sonst ein Angriffsweg, auch wenn derselbe Schlüssel mehrfach zugelassen
ist. Das Berechtigungsmodell der Installation gehört keinem Mandanten, seine Ereignisse brauchen trotzdem eine
Absicherung
([`LH-QA-13`](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität)).
Der Nachweis läuft ohne Netzdienst.

## Entscheidung

Wir wählen **zwei losgelöste Unterschriften über ein Tupel, das Rolle, Installation, Geltungsbereich, Paket, Version und
Inhalt bindet, eine vom Framework vergebene, nur vorwärts aktivierbare Reihenfolge der Stände und eine eigene
Audit-Kette der Installation**.

1. **Wer unterschrieben hat, sagen die Schlüssel.** Ersteller und Freigebender sind die Principals, die die übernommene
   Allowlist den Schlüsseln zuordnet; Angaben im Paket zählen nicht. Schlüssel und Principals sind verschieden, bei
   Paketen eines Mandanten auch Identität und Person, soweit zugeordnet
   ([ADR-0048](0048-zuordnung-der-principals-zweite-person-und-startzustand.md)). Übergabe und Audit der Allowlist
   folgen [ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md).
2. **Bindung.** Jede Unterschrift deckt ihre Rolle, die vom Betreiber festgelegte Kennung der Installation, den
   Mandanten bzw. die Installation, Paket, Version und Digest. Geprüft wird bei Entgegennahme, Aktivierung und Laden
   ([`SPEC-041`](../../../spec/specification.md#spec-041--regelpaket-freigabenachweis)). Bei der Aktivierung ist
   jeder unterschreibende Schlüssel zum Zeitpunkt der Aktivierung gültig; der Zeitpunkt, den die Unterschrift selbst
   nennt, genügt nicht. Scheitert die Prüfung beim Laden, steht jeder abgewiesene Vorgang im Audit.
3. **Zwei Schritte am Katalog.** Der Driving Port `RuleCatalogPort` trennt Entgegennehmen und Aktivieren.
   Entgegengenommen wird ein Stand nur mit gültiger Unterschrift des Erstellers; das Framework hält dabei fest, wer zu
   diesem Zeitpunkt hinter jedem Schlüssel stand.
4. **Reihenfolge.** Die erste Entgegennahme vergibt eine fortlaufende Nummer je Mandant bzw. Installation. Aktiviert
   wird nur ein Stand hinter jedem je aktivierten desselben Pakets, beim Berechtigungsmodell des Modells; ein aktiver
   Stand endet allein durch die Aktivierung eines späteren, beides in einer Transaktion. Zurück führt nur ein neuer
   Stand mit neuer Version und neuen Unterschriften.
5. **Audit.** Entgegennahmen und Aktivierungen stehen in der Kette des Mandanten
   ([ADR-0023](0023-audit-aufbewahrung-und-manipulationserkennung.md)), die des Modells der Installation in einer
   eigenen Kette der Installation mit eigenen Schlüsseln und denselben Regeln der Aufbewahrung und Prüfung
   ([`SPEC-352`](../../../spec/specification.md#spec-352--audit-der-installation)).
6. **Datei, Digest und unterschriebene Bytes.** Ein Paket ist eine JSON-Datei ohne Zahlen und `null` mit geschlossener
   Feldmenge. Das Framework bildet den Digest selbst über ihre kanonische Form nach RFC 8785 und speichert diese Form;
   unterschrieben wird die kanonische Form eines Arrays aus Zeichenketten mit Rolle, Bindung, Paket, Version, Digest und
   Zeitpunkt ([`SPEC-463`](../../../spec/specification.md#spec-463--paketdatei-digest-und-unterschriften)). Beides lässt
   sich ohne das Framework nachrechnen
   ([`SPEC-464`](../../../spec/specification.md#spec-464--beispiel-eines-regelpakets)). Die Datei nennt Typen ohne
   Snapshot-Version; geprüft wird gegen die registrierten Snapshots.

## Verglichene Alternativen

Für den Nachweis der Freigabe:

| Option | Pro | Contra |
|---|---|---|
| **A — Zwei Unterschriften über ein gebundenes Tupel (gewählt)** | Beim Laden ohne Netz und ohne Vertrauen in den Weg des Pakets prüfbar; keine Rolle, keine Installation und kein Mandant ist austauschbar | Zwei Schlüssel je Änderung; Pakete sind je Installation und Mandant zu unterschreiben, auch bei gleichem Inhalt |
| B — Eine Unterschrift des Freigebenden, der Ersteller steht als Angabe im Paket | Ein Schlüssel weniger; einfacher Ablauf | Die Angabe zum Ersteller ist nicht nachweisbar; wer freigibt, kann allein erstellen; widerspricht [`LH-FA-14`](../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) |
| C — Freigabe als berechtigte Handlung zweier Principals im Framework, ohne Unterschriften | Keine Schlüsselverwaltung; Rechte und Audit wie bei anderen Entscheidungen | Herkunft und Inhalt sind beim Laden nicht prüfbar; wer die Datenhaltung ändern kann, ändert auch die Freigabe |
| D — Zwei Unterschriften nur über den Digest | Ein Nachweis gilt in Test und Produktion; kein erneutes Unterschreiben | Ein für eine Umgebung oder einen Mandanten freigegebener Stand wirkt überall, wo der Schlüssel zugelassen ist; die Rollen sind vertauschbar |

Für die Reihenfolge der Stände:

| Option | Pro | Contra |
|---|---|---|
| **A — Nummer des Frameworks bei erster Entgegennahme, nur vorwärts (gewählt)** | Kein Rückfall auf einen älteren, gültig unterschriebenen Stand; unabhängig von Angaben der Ersteller | Ein Rückweg braucht eine neue Version und neue Unterschriften, auch im Notfall |
| B — Versionsnummer oder Zeitstempel aus dem Paket | Kein Zähler im Framework; Reihenfolge schon vor der Übergabe bekannt | Der Ersteller bestimmt die Reihenfolge; Angaben im Paket sind nach [`LH-FA-14`](../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) nicht maßgeblich |
| C — Jeder freigegebene Stand ist jederzeit wieder aktivierbar | Rückkehr ohne neue Unterschriften | Wer aktivieren darf, stellt allein ein entzogenes Recht oder eine gelockerte Regel wieder her |

Für das Audit der Installation:

| Option | Pro | Contra |
|---|---|---|
| **A — Eigene Kette mit eigenen Schlüsseln (gewählt)** | Ereignisse ohne Mandant sind abgesichert; Löschen oder Sperren eines Mandanten berührt sie nicht | Eine weitere Kette, weitere Schlüssel und eine weitere Prüfung im Betrieb |
| B — In der Kette eines ausgezeichneten Mandanten oder jedes Mandanten | Kein weiterer Kettentyp | Die Ereignisse gehören keinem Mandanten; der Mandant sähe Daten der Installation, und sein Löschen träfe ihre Spur |
| C — Nur Protokollierung ohne Kette | Geringster Aufwand | Nachträgliche Änderungen wären nicht erkennbar, entgegen [`LH-QA-13`](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) |

Für Digest und unterschriebene Bytes:

| Option | Pro | Contra |
|---|---|---|
| **A — Kanonische Form nach RFC 8785 über eingeschränktes JSON (gewählt)** | Umformatieren ändert den Stand nicht; mit verbreiteten Werkzeugen nachrechenbar | Zahlen stehen als Text; ein eigenes, wenn auch kleines Tupelformat |
| B — Digest über die Bytes der Datei | Nichts zu kanonisieren | Jede Umformatierung wäre ein neuer Stand mit neuen Unterschriften |
| C — Volles JSON mit Zahlen und einem Signaturumschlag wie JWS | Übliche Werkzeuge für Umschläge | Zahlendarstellungen sind nicht mit jedem Werkzeug gleich nachrechenbar; der Umschlag brächte Verfahren mit, die die Allowlist nicht führt |

Für den Bezug auf die Typen:

| Option | Pro | Contra |
|---|---|---|
| **A — Typen ohne Version, Prüfung gegen die registrierten Snapshots (gewählt)** | Eine verträgliche Typänderung verlangt keine neuen Unterschriften | Eine unverträgliche fällt erst beim Prüfen oder Laden auf und sperrt dann |
| B — Snapshot-Versionen im Paket festschreiben | Der geprüfte Stand ist eindeutig | Jede Typänderung verlangte neue Unterschriften jedes Pakets |
| C — Keine Prüfung gegen Typen vor der Auswertung | Einfach | Fehler zeigten sich erst bei einer Mutation |

Zum Ablauf eines Schlüssels:

| Option | Pro | Contra |
|---|---|---|
| **A — Gültig zum Zeitpunkt der Unterschrift und der Aktivierung (gewählt)** | Eine zurückdatierte Unterschrift eines abgelaufenen Schlüssels aktiviert nichts | Ein unterschriebener Stand ist nach Ablauf eines Schlüssels nicht mehr aktivierbar |
| B — Allein zum Zeitpunkt der Unterschrift | Einmal Unterschriebenes bleibt aktivierbar | Den Zeitpunkt setzt der Unterzeichner selbst |

## Konsequenzen

- Positiv: Ersteller, Freigebender, Geltungsbereich und Reihenfolge eines Stands sind ohne Netz prüfbar und im Audit.
- Negativ: Auch eine kleine Änderung braucht zwei Schlüsselinhaber, im Berechtigungsmodell jeder Stand.
- Negativ: Wer die Allowlist ändern lässt, bestimmt, wer aktivierbare Stände erzeugt; das Ändern der Liste liegt
  außerhalb des Frameworks.
- Negativ: Ein freigegebener, noch nicht aktivierter Stand bleibt aktivierbar, solange beide Schlüssel gültig sind und
  kein später entgegengenommener aktiv geworden ist, beim Berechtigungsmodell ohne Erlaubnis der Policy.
- Negativ: Ein manipulierter aktiver Stand erzeugt je abgewiesenem Vorgang ein Audit-Ereignis.
- Negativ: Zwei Installationen mit derselben Kennung unterscheidet das Framework nicht.
- Negativ: Nach einem Restore kann ein abgelöster Stand wieder aktiv oder aktivierbar sein, und ein verlorener gilt bei
  erneuter Übergabe als neu.
- Negativ: Das Modell der Installation kennt keine Identitäten; dort sind allein Schlüssel und Principals verschieden.
- Folgepflicht: Der Betreiber legt je Installation eine eigene Kennung fest und verwahrt die Schlüssel der Kette der
  Installation.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Regelpaket-E2E | `REG-E2E-001`, `REG-E2E-002` ([`SPEC-466`](../../../spec/specification.md#spec-466--regeln-regelpaket-und-ereignisse-im-nachweis)) | `make e2e-embedded`, `make e2e-distributed` |
| Framework-E2E | `E2E-022`: Unterschriften, Bindung, Reihenfolge, Restore und eine veränderte Kette der Installation; `E2E-023`: Prozessdefinitionen nur mit Freigabe | `make e2e-embedded`, `make e2e-distributed` |
| Sicherheitsfall | `SEC-02`: veränderter Inhalt, abgelaufener Schlüssel und Audit beim Laden | `make security-negative-test` |
| Sicherheitsfälle | `SEC-41`: vertauschte, wiederverwendete und unvollständige Unterschriften, fremde Bindung, früherer Stand; `SEC-36`: Übernahme der Allowlist | `make security-negative-test` |
| Prüfoperation | Die Prüfung der Ketten nennt Befunde der Installation ([`SPEC-352`](../../../spec/specification.md#spec-352--audit-der-installation) Nr. 4) | `make audit-chain-verify` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- das Lastenheft mehr als zwei Unterschriften, eine Rückkehr zu früheren Ständen oder eine Freigabe ohne Unterschriften
  verlangt oder zulässt;
- ein Stand aktiv wird, den eine Person allein erstellt und freigegeben hat oder der für eine andere Installation oder
  einen anderen Mandanten unterschrieben ist (Messgröße: ein Fall);
- Betreiber mehrere Installationen mit derselben Kennung führen müssen;
- ein zugelassenes Signaturverfahren
  ([`SPEC-185`](../../../spec/specification.md#3-defaults-und-konstanten)) nicht mehr als sicher gilt;
- zu Nr. 3: ein Stand wird aktiv, dessen Entgegennahme die Unterschrift des Erstellers oder die Zuordnung eines
  Schlüssels zu einer Person nicht festgehalten hat (Messgröße: ein Fall);
- zu Nr. 5: ein Ereignis des Modells der Installation außerhalb der Kette der Installation steht oder deren Prüfung
  ([`SPEC-352`](../../../spec/specification.md#spec-352--audit-der-installation) Nr. 4) eine Veränderung nicht meldet
  (Messgröße: ein Fall).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-28 | Proposed | — |
| 2026-12-02 | Nachzug nach Durchsicht, weiter Proposed: `ARC-025` in `Schärft:`, die Entscheidung legt deren Inhalt fest; Re-Evaluierungs-Trigger zu Nr. 5 | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-02 | Re-Evaluierungs-Trigger zu Nr. 3 ergänzt, weiter Proposed | Review-Report [`2026-12-02-adr-paket-kern.md`](../../reviews/2026-12-02-adr-paket-kern.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-02 | Accepted nach Durchsicht in getrenntem Kontext ohne HIGH und Freigabe des Operators | Review-Berichte [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) und des Pakets (kern) — die Verweise verfallen mit den Berichten, die Entscheidung bleibt gültig |
