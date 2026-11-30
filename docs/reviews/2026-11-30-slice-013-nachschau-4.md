# Review-Report: slice-013-review-autorisierung-audit-mandanten — 2026-11-30, Nachschau 4

**Review-Art:** Spec-Review, gezielte Prüfung nach Ende-Regel 7. Gegenstand sind allein die Änderungen nach der
Verifikation. Kein volles Review, keine DoD-Prüfung.

**Gegenstand:** Arbeitskopie auf `ab8cdcd` (`main`), nicht festgeschriebene Änderungen. Nach dem Verifikationsbericht
geändert (Änderungszeiten): drei Dateien unter `spec/`, drei Anleitungen unter `docs/user/`, der Slice-Plan und
[ADR-0029](../plan/adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md).

**Skill:** `.harness/skills/reviewer.md` Version 4 @ `ab8cdcd`
**Modell:** claude-sonnet-5-5 · **Datum:** 2026-11-30

**Eingangs-Kontext:**

- Plan `slice-013-review-autorisierung-audit-mandanten` mit „Vierte Korrektur nach der Verifikation“
- Verifikationsbericht und Bericht der Nachschau 3
- [`LH-FA-24`](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
  [`LH-FA-06`](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), `SPEC-236`,
  `SPEC-240`, `SPEC-241`, `SPEC-480`, `SPEC-495`, `SPEC-497`, `SEC-27`, `SEC-82`, `ARC-055`, `ARC-056`
- [ADR-0029](../plan/adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md) (`Proposed`)
- Entscheidungen des Nutzers laut Auftrag: Schlüssel behalten, bis der Wechsel nachweisbar ist; Anheben bis 4096
  erlaubt, nie unter 2048

## Gegenstand 1: Vernichtung des alten Tresorschlüssels

Kein HIGH und kein MEDIUM. Schritt 5 der Anleitung verlangt dasselbe wie `SPEC-241` Nr. 3: Wechsel erfasst, je
rückführbarem Attribut ein seit der Erfassung entstandener Lauf `COMPLETED`, keiner offen oder in `QUARANTINED`. Weil
die Erfassung über keinen Port feststellbar ist, führt die Anleitung zum Behalten; das ist die Entscheidung des
Nutzers. Kompromittierung, Sicherungen, Quarantäne, nicht mehr rückführbare Attribute und das Löschen eines Mandanten
erlauben keine frühere Vernichtung. `betrieb-restore.md`, `mandanten-verwalten.md` und `eigenen-adapter-schreiben.md`
widersprechen dem nicht.

## Findings

### HIGH

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| NS4-H-1 | HIGH | In einer Komposition, die den OIDC-Adapter nicht an die Initialisierung übergibt, wirkt eine Anhebung ab der Konstruktion, ohne Eintrag im Bericht und ohne Audit-Ereignis. Das Lastenheft sagt beides für jede Abweichung von 3000 Bit ohne Ausnahme zu, und keine Stelle des Lastenhefts nennt die Grenze. | [`LH-FA-24`](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) i), [`LH-FA-06`](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f), `SPEC-480` Nr. 6 b) gegen d) | `spec/specification.md` · „eine Anhebung wirkt ab der Konstruktion“; `spec/lastenheft.md` · „erzeugt ein Audit-Ereignis, nie eine stille Lockerung“; `docs/plan/adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md` · „weil das Warten auf den Nachweis sie nur schwächen würde“; `docs/user/komposition.md` · „eine Anhebung wirkt sofort“ | nein, erst am Code | Zusage durch benannte Betriebsart aufgehoben |

Versagen zu NS4-H-1: Eine Anwendung setzt für Aussteller K `rsaMinBits = 4096` und meldet den Adapter nicht als
Teilnehmer an. Tokens mit 3072 Bit werden abgewiesen. Der Bericht der Initialisierung nennt keine Abweichung, weder das
Audit der Installation noch das eines Mandanten trägt `SECURITY_POLICY_RELAXED`, auch nicht bei später angelegten
Mandanten. Eine Umsetzung nach dem Wortlaut des Lastenhefts dürfte die Anhebung so nicht wirken lassen, eine nach
`SPEC-480` Nr. 6 d) muss es (`SEC-82` (h), „auch ohne Übergabe“).

Zur benannten Grenze des Bearbeiters: Sie bricht die Zusage. Der Halbsatz „nie eine stille Lockerung“ schränkt „steht
im Bericht der Initialisierung und erzeugt ein Audit-Ereignis“ nicht auf Lockerungen ein, und `SPEC-480` Nr. 6 selbst
führt jeden Wert ungleich 3000 als Abweichung. Nach dem Leitfaden steht eine benannte Grenze hinter den HIGH-Kriterien
zurück, wenn sie eine Zusage aufhebt. Das gilt auch, obwohl die Richtung strenger ist, kein Recht bestehen bleibt und
die Anleitung die Anmeldung als Teilnehmer verlangt: Das Audit bleibt lückenhaft. Aus demselben Weg folgt nach dem Text,
dass dort auch ein Wert über 4096 oder eine Anhebung ohne Begründung nicht abgewiesen wird, weil die Abweisung an der
Initialisierung hängt (`SPEC-480` Nr. 1 b)) und Nr. 6 d) „den strengeren“ Wert nimmt.

### MEDIUM

Keine.

### LOW

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| NS4-L-1 | LOW | `SEC-82` verlangt „`tokenKeyDeviations` nennt allein I“ und in (h) „nennt K“, ohne zu sagen, ob K einen eigenen Aufbau hat; ob die Audit-Erwartung in (h) auch für den Lauf ohne Übergabe gilt, bleibt offen. (h) steht vor (f). | `SPEC-057` | `spec/specification.md` · „auch ohne Übergabe; je ein `SECURITY_POLICY_RELAXED` mit `issuer:<K>`“ | nein | Szenario mit widersprüchlichen Vorbedingungen |
| NS4-L-2 | LOW | Das Kriterium heißt „Untergrenze“ und prüft auch die Obergrenze 4096. | [`LH-FA-24`](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) | `spec/lastenheft.md` · „**Negative (Untergrenze):** Gegeben: Ein Wert unter 2048 Bit oder über 4096 Bit“ | nein | Überschrift nicht nachgezogen |
| NS4-L-3 | LOW | `slice-029` beschreibt noch die frühere Anleitung, in §1 und im Risiko in §6. | Maintainability | `docs/plan/planning/open/slice-029-schluesselwechsel-vernichtung-sperre.md` · „Die Anwenderdokumentation erlaubt die Vernichtung nach Läufen nach der Aktivierung“; „Bis zur Umsetzung kann eine Vernichtung nach der Anleitung Klartext kosten“ | nein | Folge-Slice nicht nachgezogen |

### INFO

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| NS4-I-1 | INFO | §1 verweist für die zu bestätigenden Festlegungen auf Berichte an den Nutzer, die als Artefakt nicht benannt sind; im Repo führt sie der Verifikationsbericht unter V-4. | `modul-08-agentenrollen.md` | `docs/plan/planning/in-progress/slice-013-review-autorisierung-audit-mandanten.md` · „in den Berichten an den Nutzer als zu bestätigen genannt“ | nein | Übergabe ohne benanntes Artefakt |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/user/pseudonymisierung.md` und übrige Anleitungsstellen zur Vernichtung | geprüft, ohne Befund |
| `spec/lastenheft.md` — Anheben in i), Kriterien, [`LH-FA-06`](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f), Glossar, Historie | geprüft, ohne Befund über NS4-H-1 und NS4-L-2 hinaus |
| `spec/specification.md` — `SPEC-091`, `SPEC-480` Nr. 1 und Nr. 6 a) bis c), e), `SPEC-497`, `SPEC-123`, `SPEC-251`, `SPEC-428` | geprüft, ohne Befund |
| `spec/specification.md` — `PSEUDO-E2E-017` in beiden Reihen der Zuordnung | geprüft, ohne Befund |
| `spec/specification.md` — entfernter doppelter Wortlaut in `SPEC-495` und in der Fehlerzeile; Untergrenze 1 s bleibt erfasst | geprüft, ohne Befund |
| `spec/architecture.md` — `ARC-055`, `ARC-056`, Teilnehmer der Initialisierung | geprüft, ohne Befund |
| `docs/plan/adr/` — 0029 | geprüft, ohne Befund über NS4-H-1 hinaus |
| `docs/user/komposition.md`, `docs/user/betrieb-transportabsicherung.md` — Mindestlänge | geprüft, ohne Befund über NS4-H-1 hinaus |
| `docs/referenzanwendung/` — Schlüssellänge | geprüft, ohne Befund |
| `docs/plan/planning/` — §1 und §3 des Slice | geprüft, ohne Befund über NS4-I-1 hinaus |

**Grenzen:** Kein Code, kein Netz, keine Container; die Probe P1 ist nicht wiederholt. Was nach der Verifikation nicht
geändert wurde, ist nicht geprüft. Die Änderungen sind über Änderungszeiten, den Plan und den Auftrag abgegrenzt; ein
Zwischenstand zum Vergleich liegt nicht vor.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 0 |
| LOW | 3 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Zusage durch benannte Betriebsart aufgehoben · Szenario mit widersprüchlichen
Vorbedingungen · Überschrift nicht nachgezogen · Folge-Slice nicht nachgezogen · Übergabe ohne benanntes Artefakt

## Verdikt

**Merge-blockierend:** ja — NS4-H-1. Nach Ende-Regel 7 wird allein er behoben; danach gilt Ende-Regel 5 mit einer
Korrektur und einer letzten Nachschau allein dazu.

**Übergabe:** NS4-H-1 geht an den Autor der Korrekturen. Widerspricht er der Einstufung, läuft der Konflikt-Pfad mit
diesem Bericht als Übergabe-Artefakt über den Architect. Der Report ersetzt keine Verifikation.
