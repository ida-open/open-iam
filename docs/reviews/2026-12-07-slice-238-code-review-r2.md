# Review-Report: slice-238, Code-Nachschau — 2026-12-07

**Review-Art:** Code. Nachschau der belegten Audit-Formen.

**Gegenstand:** `slice-238`, `baeade50..a696f6b02a5eea6d2e3765cae8385120021537e1`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-07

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

- `slice-238` §3, F-1 bis F-6 des ersten Code-Reviews und die Übergabe an `slice-187`.
- `SPEC-123` d), `SPEC-364` Nr. 5, `SPEC-365` Nr. 5 f), `SPEC-366` Nr. 3, `SPEC-382` Nr. 4,
  `SPEC-408` Nr. 4, 7 d) und 9, `SPEC-483` Nr. 9, `AGENTS.md` §3.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-2 | MEDIUM | Die erfolgreiche Freigabe mit `transition = APPROVE` akzeptiert weiterhin einen Entwurf ohne `derivationId`. Nr. 4 benennt `APPROVE` als Übergang, Nr. 9 schreibt beim Übergang die Gruppe und für die erfolgreiche Freigabe die Kennung vor. Die offenen möglichen Codeformen und die genaue Erfassung abgewiesener Versuche ändern diesen bekannten Fall nicht. | `SPEC-408` Nr. 4, 7 d) und 9 | `AuditSourceAndTargetChanges.kt` · `when (change.transition)` | ja · sonst gültigen `APPROVE` mit `EXECUTED` und fehlender Kennung abweisen | Audit-Feld für belegten Übergang fehlt |
| F-5 | MEDIUM | Der Konstruktor prüft die anfängliche Länge, speichert aber die übergebene Liste direkt. Leert der Aufrufer eine zuvor gültige `MutableList<Byte>`, trägt der Entwurf einen Suchwert mit null Bytes. Auch ein anschließend gebauter `REPLACED`-Entwurf akzeptiert die Liste, da er allein ihre Anwesenheit prüft. | `SPEC-364` Nr. 5, `slice-238` §3 | `AuditSourceAndTargetChanges.kt` · `val accountRef: List<Byte>?`, `require(change.accountRef != null)` | ja · übergebene Liste nach Konstruktion verändern und die 32-Byte-Zusage erneut prüfen | Audit-Suchwert ohne Formgrenze |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-1 und F-3 | Erledigt. Die normalen Gruppen akzeptieren `EXECUTED` und `REJECTED` mit Grund. Die technischen Neuableitungsfälle behalten ihre spezifischen Ergebnisse. Ausgeführte Abbildungsereignisse brauchen eine Version, die Abweisung einer unbekannten Version bleibt darstellbar. |
| F-2, bereits behobene Teilform | `DERIVATION_FAILED` verlangt Quelle der Neuableitung, Subjekt und `QUARANTINED`. `RESUMED` verlangt die Neuableitung und bleibt für die Zieleinstellung wie für die Abbildung zulässig. Die genaue Codeform der Abweisung des eigenen Paars trägt `slice-187`. |
| F-4 und F-6 | Erledigt. Eine ausgeführte Ablösung braucht `INVENTORY_ACTION` an der Identität, Suchwert und bestätigenden Principal. Eine ausgeführte Kontofreigabe weist den Systemakteur ab. Abweisung mit Grund bleibt jeweils darstellbar. |
| F-5, bereits behobene Teilform | Das Feld trägt Bytes. Die Herstellerpflicht für einen HMAC-SHA-256 über zulässige Daten und die spätere Textkodierung sind abgegrenzt. Die Tests halten den anfänglichen Umfang und die Grenzfälle 31 und 33 Bytes. |
| Writer und Kompatibilität | Die Nachschau berührt weder die Writer-Vorprüfung noch die historischen Konstruktoraufrufe und Default-Masken. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Audit-Feld für belegten Übergang fehlt · Audit-Suchwert ohne Formgrenze.

## Verdikt

**Merge-blockierend:** ja. F-2 und F-5 bleiben in den genannten Formen offen.

**Übergabe:** F-2 und F-5 an den Implementer. Die Nachprüfung war statisch, und `git diff --check` meldete
keinen Befund.
