# Review-Report: slice-459 — 2026-12-16

**Review-Art:** Code-Review gegen Slice-Plan §3 und Repo-Konventionen.

**Gegenstand:** `6af075040..8ccab5715566c3e3502d4d2e1cba00f991b30992` (sieben Dateien).
Tag-Erstsichtung auf `49196a1d`, KDoc-Nachschau auf `b2d361efd` und Matrixabgleich auf `8ccab5715`.

**Skill:** `.harness/skills/reviewer.md` @ `3ec2742b8` · <!-- d-check:ignore (Repo-spezifischer Skill) -->
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-16.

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

- `slice-459` §1 und §3, `SPEC-187` Nr. 13, `SPEC-253` Nr. 7 bis 10 und Nr. 12 d), `SPEC-076` d),
  `SPEC-542` Anm. 10 Nr. 6 bis 8 und `SPEC-545` Anm. 12. [Spezifikation](../../spec/specification.md)
- `ARC-063` für Typmodule und `ARC-069` für die Referenzkomposition. [Architektur](../../spec/architecture.md)
- [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) und
  [LH-QA-23](../../spec/lastenheft.md#lh-qa-23--sicherheit-sicherheitsgrenzen-und-secret-redaktion).
- [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und 5,
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §3.7 und §3.8, Reviewer-Berichte für Slice 351, 352 und 432.

---

## Findings

Die Klassifikation folgt `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

### F-1 · LOW · KDoc-Reichweite des beobachteten Falls

- **Quelle:** `AGENTS.md` §3.7, `SPEC-187` Nr. 13 b) und c).
- **Pfad:** `DateiSecretProviderTest.kt` auf `49196a1d`, Anker `Fehlende, nicht lesbare oder ungültig kodierte`
  und `Die Meldung zur abgewiesenen Gerätedatei nennt Referenz und Pfad`.
- **Befund:** Der erste Fall legt ein Verzeichnis, einen fehlenden Pfad und eine Datei mit ungültigem UTF-8 vor.
  Der Gerätefall prüft die Meldung bei vorhandenem `/dev/zero` und bricht sonst per Annahme ab.
- **Verifizierbar:** Nein. Der Matrixtest prüft die Form des Tags. Die Reichweite ergibt sich aus dem Testkörper.
- **Klasse:** Tag-Reichweite.
- **Nachschau:** Geschlossen auf `b2d361efd`. Das KDoc nennt den fehlenden Pfad, das Verzeichnis und
  ungültiges UTF-8. Die Meldung zur Gerätedatei ist an deren Vorhandensein gebunden. Die Warnungsprobe
  nennt den Ausschluss ihres Prüfwerts.

## Geltung der Belege

- **Dateiprovider.** Die 15 `SPEC-187`-Tags binden die vier JSON-Arten, den äußeren Leerraum, die geprüften
  Dateifehler, den Meldungsinhalt und den Tausch auf demselben Pfad. `assertUnavailable` vergleicht Referenz
  und Pfad, schließt den Prüfwert aus und prüft `cause == null`. Die Logprobe prüft genau eine
  Warnung mit Referenz und Pfad und ohne Prüfwert. Der vorhandene direkte Portaufruf ohne Pfad beobachtet
  `SecretUnavailable`. `BasiskompositionTest` hat einen getrennten Fall für `PORT_NOT_CONFIGURED` bei fehlender
  Provider-Anbindung vor dem Zugriff auf die Datenhaltung.
- **Typartefakte.** Die acht `SPEC-253`-Tags binden registrierte Typkennungen, konkrete Attribute und
  Relationsdefinitionen, die Markierungssicht sowie Registrierung und Snapshot der Erweiterungen. Die
  Erweiterungsprobe prüft vier zulässige Typen und die Abweisung für `org_unit`. Die Markierungsprobe prüft
  die gespeicherten Kennzeichen. Das Verhalten der späteren Ports und Löschoperationen hat eigene Träger.
- **Technische Proben.** Die Byteobergrenze behält einen technischen Kommentar. `DdlFixtureCoreTest` und
  `RealmRechteKopplungTest` prüfen Kopplungen. `CompositionReadProbe` liefert Testdaten. `SPEC-076` d)
  erklärt den Testort in `TypartefakteTest`. `make architecture-check` prüft die Modulabhängigkeiten.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `referenzanwendung/src/test/` | Geprüft. Testkörper, Teststufen und Kopplungsfälle sind unverändert. |
| Scope nach §1 und §3 | Geprüft, ohne Befund. Keine neue Zuordnung in Fällen ohne vorgängige Kennung. |

## Laufbelege

- Der reguläre Nachlauf auf dem KDoc-Stand `b2d361efd` endete um 09:54:04 MEZ mit Exit 0. Die gesicherten
  XML-Berichte weisen auf JDK 21 und 25 je 16 Dateiprovider- und acht Typartefaktfälle ohne Fehler und
  ohne Übersprung aus. Der bedingte Gerätedateifall lief auf beiden JDKs.
- Die erzeugte Matrix auf `8ccab5715` stimmt bytegenau mit dem Nachlauf überein. Dieser meldete 2.329 Fälle
  mit Kennung, 506 Festlegungen ohne Nachweis und 0 Formbefunde. Die Fallliste zeigt 15 Unit-PASS für
  `SPEC-187` und acht für `SPEC-253` in den beiden Testdateien. In der Matrix steigen die Unit-Spalten
  auf 15 und 79. Der bestehende E2E-Fall zu `SPEC-187` bleibt in seiner Spalte erhalten.
  Seit dem Unit-PASS steht `SPEC-187` allein in der gemeinsamen Falltabelle.
- Beide Unit-PASS-Stempel und der Messstempel wurden am gelaufenen Eingang aktualisiert. Der Messstempel
  behält den Zeilenbefund. Die Coverage-Ausgabe weist 422/1187 Zeilen (35,5 %) bei Untergrenze 35 aus.
  Die Matrix zeigt unverändert drei Integrationseinheiten mit `Einheit PASS`.
- `git diff --check` ohne Befund. Der begonnene Vollgate-Lauf auf `8ccab5715` meldete für die Doku
  2.764 Dateien und 0 Befunde. Er startete um 09:54:28 MEZ. Sein endgültiger Exit ist zum Reviewzeitpunkt
  ausstehend und gehört zum getrennten Verifikationsbeleg. Der Reviewer hat die vorhandenen Belege gelesen.

Der Pfad unter `referenzanwendung/` löst `make e2e-embedded` und `make keycloak-e2e-embedded` nach
`SPEC-542` Anm. 10 Nr. 7 aus. Die Closure verankert die beiden seriellen Läufe am Lieferstand.

## Summary

| Kategorie | Gefunden |
|---|---:|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1, behoben |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Tag-Reichweite.

## Verdikt

**Merge-blockierend:** nein. F-1 ist am geprüften Stand geschlossen.

**Übergabe:** Der Verifier prüft den Abschluss des Vollgates und die DoD. Die Closure hält die E2E-Belege fest.
