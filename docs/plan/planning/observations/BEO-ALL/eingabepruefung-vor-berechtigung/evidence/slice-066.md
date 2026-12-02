**Vorgang:** slice-066
**Fund:** `RulePackageCatalog.submit` rief `checkForm` vor der Berechtigung; ohne `rulepackage.submit` und mit falscher
Form des Nachweises kam `SCHEMA_VALIDATION_FAILED` (F-3). Behoben: Berechtigung zuerst, der Fall ist unter der
Umstellung rot.
