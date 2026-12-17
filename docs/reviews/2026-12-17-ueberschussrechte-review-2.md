# Review-Report: Nachschau zu Überschussrechten und Schadensradius — 2026-12-17

**Review-Art:** Nachschau nach [MR-005](../../harness/conventions/MR-005-spec-review.md) zum Report
`2026-12-17-ueberschussrechte-review.md`; sie prüft allein die Korrekturen, neu Auffallendes steht im Bericht

**Gegenstand:** Zweig `ueberschussrechte` nach dem Rebase auf `cd6661d8a`, `git diff fb8dfe8cb..HEAD` mit den Commits
`848e3c717` (`THR-100`, `TB-19`, `DF-30`, Historie-Zeile; Betreiberanleitung; Hinweis zum Registry-Upgrade) und
`c11dcb6d1` (slice-546 in `open/`). Zusätzlich gelesen: `355809809` für die Auflösung des Konflikts in der Historie.

**Skill:** `.harness/skills/reviewer.md` @ Version 12
**Modell:** claude-opus-5-5 · **Datum:** 2026-12-17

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

**Eingangs-Kontext:** der erste Report; `SPEC-049`, `SPEC-095` f), `SPEC-112` (Tabellen der Boundaries und Flüsse),
`SPEC-137` Nr. 5, `SPEC-139`, `SPEC-144` Nr. 8 und Nr. 9, `SPEC-165`, `SPEC-212` samt „Grenzen je Ziel“ und dem Satz
zu Microsoft Active Directory, OpenBao und Vault Enterprise, `SPEC-501` Nr. 2, `SPEC-505` Nr. 2 c), die Definition
eines Versuchs im Provisionierungsablauf; `Referenzschema.kt` und die Aufrufer seiner Verbindungen; Version des
PostgreSQL-Treibers in `gradle/libs.versions.toml`; `AGENTS.md` (Hard Rules).

---

## Ausgang je Finding

| Finding | Ausgang | Beleg |
|---|---|---|
| F-1 HIGH | geschlossen | `THR-100` nennt gegen entwendete Zugangsdaten allein den Widerruf im Ziel; die Anleitung sagt ausdrücklich, dass das Entfernen aus der Secret-Verwaltung dagegen nicht hilft. |
| F-2 MEDIUM | geschlossen | `CREDENTIALS_INVALID` oder `INSUFFICIENT_RIGHTS` je nach Antwort des Ziels, `RETRYABLE` bei scheiterndem `resolve` mit `SPEC-095` f) (2). Die Aussage der Anleitung „wiederholt die Aufträge, bis er wieder auflösbar ist“ stimmt: Ein Versuch zählt erst mit einem schreibenden Aufruf, ein Scheitern von `resolve` davor verbraucht keinen. |
| F-3 MEDIUM | geschlossen | Siehe Frage 2 unten. Der Radius ist bei jedem Ziel gleich zu `SPEC-212`; die Restlücke in der Spalte der Wirkungen ist N-1. |
| F-4 MEDIUM | geschlossen durch Ausgang | slice-546 in `open/` trägt den Bau; der Hinweis warnt bis dahin. Siehe Frage 4. |
| F-5 LOW | geschlossen | `SPEC-137` Nr. 5 und `SPEC-095` f) (1) stehen an den Aussagen; beide tragen sie. |
| F-6 LOW | geschlossen | `THR-100` und die Tabelle erfassen das Konto für Verweise (`SPEC-501` Nr. 2) und die Quelle SAP SuccessFactors (`SPEC-505` Nr. 2 c), `DF-21`). |
| F-7 INFO | geschlossen | `355809809` fügt in der Historie allein die eigene Zeile hinter den Zeilen zu 0.108.0 und 0.108.1 an; keine Zeile von `main` fehlt oder ist geändert. |
| F-9 INFO | geschlossen | `TB-19` und `DF-30`, siehe Frage 3. |

## Prüffragen

1. **F-1 bis F-7 und F-9:** alle geschlossen (Tabelle oben).
2. **Radius gleich zu `SPEC-212`:** ja, bei allen Zielen. `THR-100` definiert den Radius jetzt als Bereich der
   Pflichtkonfiguration zusammen mit jeder Wirkung der Spalte „Nicht begrenzt“ und zählt die Überschreitungen auf
   (LDAP mit `SPEC-144` Nr. 8 und Nr. 9, Active Directory, Kubernetes, Vault, JDBC `ACCOUNTS_AND_ROLES`); die Ziele
   ohne zugesagte Begrenzung stimmen mit `SPEC-212` überein, einschließlich Microsoft Active Directory, OpenBao und
   Vault Enterprise. Die Spalte „Schadensradius“ der Anleitung sagt dasselbe je Zeile.
3. **`TB-19` und `DF-30`:** passen zum Schema. `TB-19` hat Kennung, Richtung mit Port und Scope `Beide` wie `TB-11`
   und `TB-18`; `DF-30` hat Kennung, Fluss, Boundary `TB-19` und Daten mit Verweis auf `SPEC-095` f). Nach `SPEC-049`
   Nr. 1 a) nennt `THR-100` den Fluss und deckt damit beide ab.
4. **slice-546:** tragfähig. Er nennt alle Stellen, an denen eine Adresse aus der Umgebung zur Verbindung wird
   (`RegistryTextUpgrade` und `ObjectVersionProvenanceUpgrade` erhalten ihre Verbindungen allein aus
   `Referenzschema.kt`), grenzt `AuditChainVerification` richtig aus und hat einen Negativfall über Meldung und
   Ursachenkette. Der Hinweis auf `~/.pgpass` bzw. `PGPASSFILE` stimmt für den gepinnten Treiber 42.7.7: Der Treiber
   liest die Kennwortdatei, wenn die Adresse kein Kennwort trägt, aus `PGPASSFILE` oder an der Standardstelle unter
   Linux; die Prüfung der Dateirechte leistet er nicht, deshalb ist „lesbar allein für das Betriebskonto“ zu Recht eine
   Anweisung an den Betrieb. `gradle.sh` lässt `PGPASSFILE` und `HOME` durch.
5. **Neue Widersprüche:** keine. Neu aufgefallen ist allein N-1.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | LOW | Die Spalte „Was sie dort kann, ohne dass das Ziel es abweist“ lässt bei zwei Zielen Wirkungen der Spalte „Nicht begrenzt“ aus: bei Kubernetes das Binden nicht benannter Rollen mit einer Teilmenge der eigenen Rechte und das Erben der Bindung durch ein gleichnamig neu angelegtes Dienstkonto, bei Vault das Anlegen von Gruppen mit dem Präfix und die Wirkung einer Zuordnung zu einer erst später angelegten Policy. Das Nachschlagen derselben Datei nennt beides; der Radius ist davon nicht berührt. | `SPEC-212` „Grenzen je Ziel“ | `docs/user/betrieb-rechte-im-ziel.md` · „leere Rollen binden, die später Regeln erhalten“; „`metadata` jeder anderen Entity schreiben. Für OpenBao“ | nein — Review | Schadensradius enger als die Spalte „Nicht begrenzt“ |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/specification.md` (`THR-100`, `TB-19`, `DF-30`, Historie) | geprüft, ohne Befund; Decken-Regel eingehalten |
| `docs/user/betrieb-rechte-im-ziel.md` | geprüft, Befund allein N-1 |
| `docs/referenzanwendung/registry-text-upgrade.md` | geprüft, ohne Befund |
| slice-546 | geprüft, ohne Befund |
| Zeilenlänge und Links | `make docs-check-host` nach dem Schreiben dieses Reports: 0 Befunde |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Schadensradius enger als die Spalte „Nicht begrenzt“ (nur in der Spalte der
Wirkungen, ein zweites Auftreten der Klasse aus dem ersten Report)

## Verdikt

**Merge-blockierend:** nein. Alle Findings des ersten Reports sind geschlossen; F-4 durch slice-546 als Ausgang. N-1 ist
LOW und gehört zur Klasse von F-3. Deshalb verlangt der Report ihre vollständige Abdeckung statt einer
Einzelkorrektur: Jede Zeile der Spalte der Wirkungen nennt alles, was ihre Spalte „Nicht begrenzt“ in `SPEC-212` nennt,
nicht allein Kubernetes und Vault. Das geht an den Verfasser, ohne den Merge zu blockieren. Dieser Report ersetzt keine
Verifikation.
