# Review-Report: slice-788 — 2026-12-29

**Review-Art:** Design, unabhängige Nachschau zu F-2 des Code-Reviews von slice-788.

**Gegenstand:** Ausschließlich der Diff an `spec/specification.md` im Prüfstand
`97365b3096d0a5371ccb944e63030d21f982ec24` von slice-788. Der Stand ist auf dem Hauptzweig reproduzierbar mit
`41cce2bb749f78b46a7a2dd505528045bf8da6fe` und dem Austausch allein von `spec/specification.md` durch den
geprüften Git-Blob `a3152bb3545905c023e080984742b98ad0919a9a`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-29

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

- slice-788 §§1–3, P11 bis P13, F-2 des Code-Reviews und die Architekturentscheidung zu diesem Befund.
  AGENTS.md §§3–6, harness/README.md und die Regel für Spezifikationsreviews in `.claude/agents/reviewer.md`.
- [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b) und die Kriterien zur Sperre während eines
  Auftrags und zum ungeklärten Ausgang, [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) d)
  und das Kriterium zur letzten Wiederholung,
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), j), l). ARC-005, ARC-043
  und ARC-222.
- [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md),
  [ADR-0120](../plan/adr/0120-provisionierung-als-optionale-blf-bibliothek.md),
  [ADR-0121](../plan/adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md),
  [ADR-0183](../plan/adr/0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md),
  [ADR-0187](../plan/adr/0187-werte-eines-auftrags-je-versuch.md),
  [ADR-0188](../plan/adr/0188-ergebnisse-des-connectors-mit-grund.md) und
  [ADR-0233](../plan/adr/0233-rueckfrage-an-die-fachdomaene-ohne-antwort.md), insbesondere Entscheidung Nr. 3
  und die Gegenprobe zur Zahl weiterer Versuche. Die Teststufen und Nachweise nach
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) bleiben unberührt.
- Plan- und Code-Review sowie Nachschau zu slice-785, Review zu
  [ADR-0233](../plan/adr/0233-rueckfrage-an-die-fachdomaene-ohne-antwort.md) und das Review zu den Sperren im
  Abschluss vom 25. Dezember, dort F-8 bis F-13. Aufteilung der Folgearbeiten auf slice-541 ZL-13, slice-660,
  slice-674 und slice-802 W2.

**Abgleich der gesamten Spezifikation**

Suche nach `SPEC-301`, `SPEC-119`, `SPEC-165`, `SPEC-210`, `SPEC-451`, `SPEC-674`, `SPEC-677`, `SPEC-679`,
`SEC-31`, `PRV-CT-222`, `PROVISIONING_MAX_ATTEMPTS`, `PROVISIONING_MAX_READ_RETRIES`, `attempts`, `readRetries`,
`retryAfterSuspension`, `retry_after_suspension`, `locks`, `RETRIES_EXHAUSTED`, `DOMAIN_CHECK_FAILED`, `blf_prov_order`,
`iam_provisioning_order`, „Versuchszähler“, „letzte[rn]? zulässige[rn]? Versuch“, „weiterer Versuch“, „Sperre des
Mandanten“ und „Rückfrage ohne Antwort“. Gelesen wurden die geänderten Stellen samt Umfeld, insbesondere
SPEC-301 Nr. 1 f) und Nr. 6 a), SPEC-119 Nr. 3, SPEC-164 bis SPEC-166, SPEC-210, SPEC-451 Nr. 3 und 5,
SPEC-674 Nr. 3 und 4, SPEC-677 Nr. 1 bis 4, 8 und 9, SPEC-679 Nr. 3, dazu die Grenzfälle in SPEC-057 SEC-31 (c),
SPEC-138 Nr. 5, SPEC-139, SPEC-155 PROV-E2E-001 und -005, SPEC-239 Nr. 2 c) und SPEC-682 PRV-CT-221 und -222.

## Findings

**F-2 des Code-Reviews ist behoben.** SPEC-165 und SPEC-119 Nr. 3 beziehen die beiden Ausnahmen auf dieselbe
reguläre Höchstzahl. SPEC-301 Nr. 6 a) (1) gilt für jede Fachdomäne. Die Ausnahme nach SPEC-677 Nr. 2 h) (2) gilt
ausschließlich außerhalb von `iam`. Die Verweise decken beide Ausnahmen ab.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Außerhalb von `iam` muss der Worker auch nach einem Neustart unterscheiden, ob die einmalige Ausnahme wegen einer unbeantworteten Rückfrage schon verbraucht ist. Die Felder des Vertrags von `OrderStore` und des Datensatzes benennen keinen dauerhaften Beleg dafür, sobald ein anderer Grund das Warten abgelöst hat. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f), j), [ADR-0233](../plan/adr/0233-rueckfrage-an-die-fachdomaene-ohne-antwort.md) Nr. 3, SPEC-677 Nr. 2 h) (2) | `spec/specification.md` · „erhält er diesen Versuch bis zum Zurücksetzen des Versuchszählers nur einmal“, „attempts: Int, readRetries: Int, retryAfterSuspension: Boolean“ | Nein, PRV-CT-222 prüft die erneute Rückfrage im weiteren Versuch ohne eine dazwischenliegende Mandantensperre. | Verbrauch einer Ausnahme im gespeicherten Zustand nicht unterscheidbar |

**Gegenprobe zu F-1.** Ein Auftrag einer Fachdomäne außer `iam` hat mehrere Operationen. In A unterbricht
je eine Mandantensperre den achten und den neunten gezählten Versuch. In B bleibt in Versuch 8 nach einer
Schreiboperation eine Fachantwort aus. Nach der Antwort unterbricht eine Mandantensperre Versuch 9. In beiden
Verläufen kann nach dem Aufheben und einem vorübergehenden Lesefehler derselbe Stand vorliegen. Der Worker lädt
`attempts = 9`, `retryAfterSuspension = true` und den Grund des Lesefehlers. `results` hält je Operation den letzten
Ausgang, `waitingSince` den Beginn eines laufenden Wartens. Die Sperrzeiträume des Mandanten nennen keine
Aufträge oder früheren Leases. Wirft die Rückfrage nach einem Schreiben in Versuch 10 erneut, steht dem Auftrag
in A nach Antwort Versuch 11 zu. In B greift die Quarantäne nach PRV-CT-222. Die fachliche Regel ist eindeutig.
Die Lücke betrifft ihre Abbildung im Vertrag der Bibliothek.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/lastenheft.md` und `spec/architecture.md` als Maßstab | geprüft, ohne Befund. Wiederaufnahme über `RECONCILING`, Nachweis sicherer Fortsetzung bei offenem Aufruf und Prüfung vor jedem Schreiben bleiben maßgeblich. |
| `spec/specification.md`, SPEC-301, SPEC-119, SPEC-165 | geprüft, ohne Befund. Beginn der Sperre im halboffenen Leaseintervall, mehrere Sperren einer Übernahme und Unterbrechung eines weiteren Schreibversuchs sind unterscheidbar. Eine rein lesende Übernahme schafft keinen neuen Anspruch. |
| `spec/specification.md`, SPEC-451 und IAM-Anteil des Datensatzes | geprüft, ohne Befund. Bestätigt das Lesen die vollständige Wirkung des achten Versuchs, bleibt der Zähler bei acht. Bei Restbedarf zählt erst die nächste Freigabe neun. Die Regel für `UNKNOWN` ohne `PROCEED` bleibt erhalten. |
| `spec/specification.md`, SPEC-210 und Übergänge | geprüft, ohne Befund. Eine weitere Übernahme oder ein vorübergehender Lesefehler verbraucht den ausstehenden Schreibversuch nicht. Die eigene Grenze der lesenden Wiederholungen und die Quarantäne bleiben wirksam. |
| `spec/specification.md`, SPEC-677, Geltungsbereich und Historie | geprüft, ohne Befund. Die Ausnahme bei einer Rückfrage ist einmalig je Zählerlauf. Die Decken-Regel ist eingehalten. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Verbrauch einer Ausnahme im gespeicherten Zustand nicht unterscheidbar

## Verdikt

**Merge-blockierend:** nein. F-1 betrifft den künftigen Bibliotheksvertrag außerhalb von `iam`. Die Entscheidung
und die Prüfform für die beiden Ausnahmen liegen vor. Der Diff widerspricht weder Lastenheft noch ADR.

**Übergabe:** F-1 an Architektur und Planung für slice-802 W2 in Verbindung mit slice-541 ZL-13, die Klasse an
die Closure von slice-788. Der Review erfolgte in einer Archivkopie des Commits. `git show --check` blieb ohne
Befund. Die Gegenprobe ist ein Abgleich der Normtexte. Implementierung, Gates und DoD waren nicht Gegenstand
dieser Nachschau.
