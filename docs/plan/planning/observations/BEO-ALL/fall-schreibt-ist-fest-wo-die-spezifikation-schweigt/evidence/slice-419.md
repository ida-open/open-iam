**Vorgang:** slice-419
**Fund:** Vier KDoc-Sätze verneinten die Spezifikation, wo eine Stelle besteht: `CauseSetTest` zweimal („legt die
  Spezifikation nicht fest“ zur Textform; `SPEC-454` Nr. 11, `SPEC-451` Nr. 7), `ErrorCodeTest`
  (`PRINCIPAL_KEY_UNAVAILABLE`; `SPEC-501` Nr. 7 c)), `PostgresAuditLogTest` (Spezifikation ohne Stelle; `SPEC-441`
  Nr. 2 g)); ein fünfter fand erst die Verifikation (`EntryTypesTest`, Textform der Eingaben; `SPEC-128`).
  Dazu elf Fälle an acht Stellen, die das Ist festschreiben, wo die Lesart offen ist (Entwurf aus `seal`, `typeId` je
  Art,
  Rollback und Prüfung im Pool, Textform, `limit` unter 1, Abweisung beim Binden, Schemaergänzung, Bereichsregeln der
  Outbox). Die KDocs nennen das Ist; Träger: slice-448.
**Quelle:** [Review](../../../../../../reviews/2026-12-13-slice-419-review.md) F-1, F-2, F-3, Abweichungen 1 bis 6;
[Verifikation](../../../../../../reviews/2026-12-13-slice-419-verifikation.md) V-2, V-4, V-5.
