# ADR-0042: Lizenzprüfung der Images und keine Veröffentlichung von Images

**Status:** Proposed

**Datum:** 2026-11-26

**Autor:** Architekturentwurf

**Bezug:** [`LH-QA-18`](../../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin),
[`LH-FA-19`](../../../spec/lastenheft.md#lh-fa-19--software-supply-chain-prüfung-und-nachvollziehbare-release-herkunft),
[`LH-RB-15`](../../../spec/lastenheft.md#lh-rb-15--lizenz-mit),
[ADR-0013](0013-sbom-und-software-supply-chain-security.md),
[ADR-0041](0041-samba-ad-dc-als-testinstanz-fuer-active-directory.md)

**Schärft:** [`SPEC-196`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-070`](../../../spec/specification.md#spec-070--vulnerability-license-policy),
[`SPEC-116`](../../../spec/specification.md#spec-116--supply-chain-negativtestorakel),
[`SPEC-062`](../../../spec/specification.md#spec-062--publikationsmetadaten-und-supply-chain)

## Kontext

Die Lizenzpolitik gilt für veröffentlichte Artefakte und für Images, die der Build erzeugt, und sie sperrt GPL ohne
Classpath-Ausnahme ([`LH-QA-18`](../../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin) b)).
Eine Ausnahme kann eine verbotene Lizenz nicht legitimieren
([`SPEC-071`](../../../spec/specification.md#spec-071--ausnahme--und-risikoakzeptanzvertrag)). Ein Image auf Basis
einer Linux-Distribution bringt Betriebssystempakete unter GPL mit; ohne eigene Regel wäre jedes Release blockiert.

**Belege.** [`belege/0042/`](belege/0042/): In einem per Digest gepinnten JRE-Basis-Image mit 140 Paketen nennen 120
Lizenzdateien die GPL, darunter die von `bash` und `coreutils`. Andere Basis-Images sind nicht untersucht, und die
Aussagen zu den Pflichten bei der Weitergabe sind nicht rechtlich geprüft.

## Entscheidung

1. **Keine Veröffentlichung von Images.** Das Projekt veröffentlicht keine Container-Images. Es liefert Quelltext, die
   veröffentlichten Artefakte und die Beschreibung, wie Images gebaut werden.
2. **Betriebssystempakete des Basis-Images blockieren nicht.** In einem Image des Builds ist die Lizenz eines Pakets der
   Paketverwaltung nicht blockierend, wenn das per Digest gepinnte Basis-Image es mitbringt und Name und Version
   unverändert sind. Der Lizenzbericht weist es mit seiner Lizenz aus.
3. **Alles Übrige bleibt unter der Politik:** eigener Code, eingebundene Bibliotheken, vom Build hinzugefügte oder
   aktualisierte Pakete und alles außerhalb der Paketverwaltung, auch die Laufzeitumgebung der JVM.

Das ist eine Lockerung eines Gates.

**Begründung der Lockerung.** Die Pakete des Basis-Images sind eigenständige Programme und Bibliotheken des
Betriebssystems, die das Projekt weder ändert noch weitergibt. Die Pflichten der GPL knüpfen nach Annahme an das
Weitergeben an. Ohne die Regel wäre ein Image auf einer verbreiteten Linux-Distribution nicht freigebbar.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Keine Images veröffentlichen; Pakete des Basis-Images ausweisen statt sperren (gewählt)** | Keine Weitergabepflichten des Projekts; die Sperre für Code und Bibliotheken bleibt; gewöhnliche Basis-Images sind nutzbar | Wer ein Image will, baut es selbst; GPL im Image bleibt ungesperrt |
| B — Basis-Image ohne GPL-Bestandteile | Keine Änderung der Politik | Ein solches Image mit JVM ist nicht untersucht und nach Annahme nicht oder nur mit eigenem Aufbau verfügbar, den das Projekt pflegen müsste |
| C — Einzelne Ausnahmen je Paket | Jede Abweichung genehmigt | Eine verbotene Lizenz ist nicht ausnahmefähig; über hundert Pakete je Image mit befristeten Genehmigungen |
| D — GPL allgemein zulassen | Keine Sonderregel | GPL-Code könnte in die veröffentlichten Artefakte gelangen; die Zusage MIT wäre nicht verlässlich |
| E — Images veröffentlichen und die Pflichten erfüllen (Quelltext bereitstellen) | Anwender erhalten fertige Images | Dauerhafter Aufwand für Quelltext und Nachweise je Release; keine Anforderung verlangt veröffentlichte Images |

## Konsequenzen

- Positiv: Images auf gewöhnlichen Distributionen sind freigebbar, und der Lizenzbericht macht ihre Pakete sichtbar.
- Positiv: Für eigenen Code und Bibliotheken ändert sich nichts.
- Negativ: Images entstehen beim Bauen und beim Testen; wer eines weitergibt, trägt die Pflichten aus den Lizenzen
  seiner Bestandteile.
- Negativ: Die Ausnahme deckt jede Lizenz eines Pakets des Basis-Images, auch AGPL und SSPL. Die Wahl des Basis-Images
  entscheidet damit mit, was ungesperrt bleibt.
- Negativ: „Unverändert“ wird an Name und Version gemessen; eine Änderung von Dateien eines Pakets ohne neue Version
  erkennt diese Prüfung nicht.
- Negativ: Ein Sicherheitsupdate eines Pakets durch den Build macht es zu einem hinzugefügten Paket, das unter GPL
  sperrt. Updates kommen deshalb über ein neues Basis-Image mit neuem Digest.
- Negativ: Die Laufzeitumgebung der JVM braucht eine dokumentierte Bewertung ihrer Lizenz je Version.
- Folgepflicht: Die Lizenzprüfung ordnet jedes Paket eines Images dem Basis-Image oder dem Build zu.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Lizenzprüfung | `SC-11`: ein Paket des Basis-Images unter GPL ergibt `PASS` mit Ausweis, ein hinzugefügtes unter derselben Lizenz `FAIL` | `make supply-chain-check` |
| Publikationsprüfung | Die Publikationsmatrix führt kein Container-Image | `make publication-check` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- das Projekt Images veröffentlichen oder mitliefern soll;
- eine Prüfung der Rechtslage die Annahme zu den Pflichten nicht bestätigt;
- ein Basis-Image Anwendungsbibliotheken über die Paketverwaltung mitbringt, die eigener Code einbindet.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-26 | Proposed | — |
