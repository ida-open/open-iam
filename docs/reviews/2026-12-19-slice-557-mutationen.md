# Mutationsprotokolle slice-557

Je Mutation: Ersetzung im Quelltext einer Wegwerfkopie des committeten Stands, Exit von `make test` bzw. der
Integrationseinheit (`0` grün, `2` rot) und die Fälle, die rot wurden. Zeilen über 110 Zeichen sind umbrochen und
mit vier Leerzeichen eingerückt fortgesetzt.

## M1

Ergebnis: `make-test=2`

Datei: `MemoryDatabase.kt`

```text
- alt:
            tx.requireOpen()
            commit(tx)
- neu:
            commit(tx)
```

Rote Fälle:

```text
ContractGateTest > jeder Fall jedes Ports besteht gegen das vertragskonforme Testdouble() FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    counter-store COUNTER_ADVANCE_RETURNS_OLD FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    counter-store COUNTER_EXPECTED_AFTER_ADVANCE FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    counter-store ERASE_COUNT_IS_LIMIT FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    counter-store IGNORES_TENANT_READ FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    counter-store IGNORES_TENANT_WRITE FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    counter-store LOCK_NOT_HELD FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    counter-store LOCK_NO_PRIORITY FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    counter-store SCOPE_NOT_CHECKED FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    record-store CASE_INSENSITIVE FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    record-store DELETE_NOTHING FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    record-store DELETE_STALE_VERSION_ACCEPTED FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    record-store ERASE_COUNT_IS_LIMIT FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    record-store ERASE_IGNORES_LIMIT FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    record-store IGNORES_TENANT_READ FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    record-store IGNORES_TENANT_SELECTION FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    record-store IGNORES_TENANT_WRITE FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    record-store IGNORES_TO_BOUND FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    record-store LOCK_NOT_HELD FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    record-store LOCK_NO_PRIORITY FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    record-store LOCK_NO_REENTRY FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    record-store NULLS_FIRST FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    record-store RECORD_AFTER_IGNORED FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    record-store RECORD_AFTER_INCLUSIVE FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    record-store RECORD_COUNT_AFTER FAILED
```

## M2

Ergebnis: `make-test=2`

Datei: `MemoryCounterAndCommandStore.kt`

```text
- alt:
throw tx.aborting(TransactionFailed(TransactionFailed.Kind.CONFLICT))
- neu:
throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
```

Rote Fälle:

```text
ContractGateTest > jeder Fall jedes Ports besteht gegen das vertragskonforme Testdouble() FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    counter-store COUNTER_ADVANCE_RETURNS_OLD FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    counter-store COUNTER_EXPECTED_AFTER_ADVANCE FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    counter-store ERASE_COUNT_IS_LIMIT FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    counter-store IGNORES_TENANT_READ FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    counter-store IGNORES_TENANT_WRITE FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    counter-store LOCK_NOT_HELD FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    counter-store LOCK_NO_PRIORITY FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    counter-store SCOPE_NOT_CHECKED FAILED
stempel: test-blf-testing-jdk21 gelaufen FAIL
    (cacad03607ecf416dabcac420cb5fd63ad05db69a4cf2174527df508e55323d1)
stempel: test-blf-testing-jdk25 gelaufen FAIL
    (96f5abf4d960123dba0df9fd7168b5e98d8d92f3f66b458a14774395fa638c7f)
```

## M3

Ergebnis: `make-test=2`

Datei: `MemoryPseudonymVault.kt`

```text
- alt:
            throw uniqueness(entry.context)
- neu:
            throw tx.aborting(uniqueness(entry.context))
```

Rote Fälle:

```text
ContractGateTest > jeder Fall jedes Ports besteht gegen das vertragskonforme Testdouble() FAILED
PseudonymViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
     pseudonym-vault VAULT_ADDREF_NO_INCREMENT FAILED
PseudonymViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
     pseudonym-vault VAULT_ADDREF_UNKNOWN_SILENT FAILED
PseudonymViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
     pseudonym-vault VAULT_CONTEXT_TENANT_WINS FAILED
PseudonymViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
     pseudonym-vault VAULT_ERASE_ACCEPTS_NEGATIVE_LIMIT FAILED
PseudonymViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
     pseudonym-vault VAULT_ERASE_ACCEPTS_ZERO_LIMIT FAILED
PseudonymViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
     pseudonym-vault VAULT_ERASE_ALL_TENANTS FAILED
PseudonymViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
     pseudonym-vault VAULT_ERASE_COUNT_IS_LIMIT FAILED
PseudonymViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
     pseudonym-vault VAULT_ERASE_IGNORES_LIMIT FAILED
PseudonymViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
     pseudonym-vault VAULT_ERASE_ONE_OVER_LIMIT FAILED
PseudonymViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
     pseudonym-vault VAULT_ERASE_ONE_UNDER_LIMIT FAILED
PseudonymViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
     pseudonym-vault VAULT_ERASE_REJECTS_LIMIT_ONE FAILED
PseudonymViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
     pseudonym-vault VAULT_FAILURE_MESSAGE_LEAKS_SEALED FAILED
PseudonymViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
     pseudonym-vault VAULT_FIND_IGNORES_KEY_ID FAILED
PseudonymViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
     pseudonym-vault VAULT_FIND_THROWS_FOR_UNKNOWN FAILED
PseudonymViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
     pseudonym-vault VAULT_GET_IGNORES_ATTRIBUTE FAILED
PseudonymViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
     pseudonym-vault VAULT_INSERT_ACCEPTS_NEGATIVE_REFS FAILED
PseudonymViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
     pseudonym-vault VAULT_INSERT_ACCEPTS_ZERO_REFS FAILED
PseudonymViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
     pseudonym-vault VAULT_KEEPS_FIRST_LOOKUP_ONLY FAILED
PseudonymViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
     pseudonym-vault VAULT_READ_THROWS_FOR_FOREIGN FAILED
PseudonymViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
     pseudonym-vault VAULT_RELEASE_IGNORES_ATTRIBUTE FAILED
PseudonymViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
     pseudonym-vault VAULT_RELEASE_KEEPS_AT_ZERO FAILED
PseudonymViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
     pseudonym-vault VAULT_RELEASE_REMOVES_AT_ONE FAILED
PseudonymViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
     pseudonym-vault VAULT_RELEASE_UNKNOWN_THROWS FAILED
PseudonymViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
     pseudonym-vault VAULT_RESEAL_KEEPS_OLD_LOOKUPS FAILED
```

## M4

Ergebnis: `make-test=2`

Datei: `MemoryObjectAndRelationStores.kt`

```text
- alt:
        if (tx.memory().get(own) != null) {
            throw tx.aborting(
- neu:
        if (tx.memory().get(own) != null) {
            throw (
```

Rote Fälle:

```text
```

## M5

Ergebnis: `make-test=2`

Datei: `MemoryRecalculationStoreJobs.kt`

```text
- alt:
throw tx.aborting(TransactionFailed(TransactionFailed.Kind.CONFLICT))
- neu:
throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
```

Ursachen aus den Testberichten (JDK 21):

```text
java.lang.AssertionError: FAIL record-store PERS-CT-28 (postgresql): get nach der RecordViolation: execute
    endet mit TransactionFailed statt einer Ausnahme ohne Fehlercode
java.lang.AssertionError: FAIL recalculation-store PERS-CT-28 (memory): Rückkehr nach dem CONFLICT der
    Auftragskennung: execute endet mit normaler Rückkehr statt einer Ausnahme ohne Fehlercode
<failure message="org.opentest4j.AssertionFailedError: PERS-CT-06: update mit veralteter leaseVersion ist true
PERS-CT-28: Rückkehr nach dem CONFLICT der Auftragskennung: execute endet mit normaler Rückkehr statt einer
    Ausnahme ohne Fehlercode ==> expected: <{PERS-CT-06=FAIL}> but was: <{PERS-CT-06=FAIL, PERS-CT-28=FAIL}>"
    type="org.opentest4j.AssertionFailedError">org.opentest4j.AssertionFailedError: PERS-CT-06: update mit
    veralteter leaseVersion ist true
<failure message="org.opentest4j.AssertionFailedError: PERS-CT-06: find mit forUpdate wartet nicht auf die
    Transaktion, die den Auftrag hält
PERS-CT-28: Rückkehr nach dem CONFLICT der Auftragskennung: execute endet mit normaler Rückkehr statt einer
    Ausnahme ohne Fehlercode ==> expected: <{PERS-CT-06=FAIL}> but was: <{PERS-CT-06=FAIL, PERS-CT-28=FAIL}>"
    type="org.opentest4j.AssertionFailedError">org.opentest4j.AssertionFailedError: PERS-CT-06: find mit
    forUpdate wartet nicht auf die Transaktion, die den Auftrag hält
<failure message="org.opentest4j.AssertionFailedError: PERS-CT-06: die Urheber beider Transaktionen sind nicht
     vereinigt erhalten
PERS-CT-28: Rückkehr nach dem CONFLICT der Auftragskennung: execute endet mit normaler Rückkehr statt einer
    Ausnahme ohne Fehlercode ==> expected: <{PERS-CT-06=FAIL}> but was: <{PERS-CT-06=FAIL, PERS-CT-28=FAIL}>"
    type="org.opentest4j.AssertionFailedError">org.opentest4j.AssertionFailedError: PERS-CT-06: die Urheber
    beider Transaktionen sind nicht vereinigt erhalten
<failure message="org.opentest4j.AssertionFailedError: PERS-CT-12: die wiederholte Aktivierungsursache erhielt
     eine zweite Jobkennung
PERS-CT-28: Rückkehr nach dem CONFLICT der Auftragskennung: execute endet mit normaler Rückkehr statt einer
    Ausnahme ohne Fehlercode ==> expected: <{PERS-CT-12=FAIL}> but was: <{PERS-CT-12=FAIL, PERS-CT-28=FAIL}>"
    type="org.opentest4j.AssertionFailedError">org.opentest4j.AssertionFailedError: PERS-CT-12: die
    wiederholte Aktivierungsursache erhielt eine zweite Jobkennung
```

Rote Fälle:

```text
ContractGateTest > jeder Fall jedes Ports besteht gegen das vertragskonforme Testdouble() FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store ACTIVATIONS_INCLUDE_COMPLETED FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store ACTIVATION_DUPLICATE_OVERWRITES FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store ACTIVATION_KEY_WITHOUT_PACKAGE FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store ACTIVATION_STALE_ACCEPTED FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store ACTIVATION_UPDATE_IGNORES_SEQUENCE FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store ACTIVATION_UPDATE_IGNORES_TYPE FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store ADD_OPEN_CAUSE_OVERWRITES FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store ARGUMENT_TENANT_IGNORED FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store ATTACH_EMPTY_KEEPS_ENTRY FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store ATTACH_IGNORES_CHANGE FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store ATTACH_OVERWRITES FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store BLOCKS_AFTER_INCLUSIVE FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store BLOCKS_AFTER_NEEDS_ENTRY FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store BLOCKS_IGNORES_AFTER FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store BLOCKS_IGNORES_LIMIT FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store BLOCKS_OF_IGNORES_OBJECT FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store BLOCK_FIND_IGNORES_ATTRIBUTE FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store BLOCK_FIND_IGNORES_OBJECT FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store BLOCK_PORTABLE_DROPS_FORM FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store BLOCK_PUT_EXPECTED_CREATES FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store BLOCK_PUT_KEEPS_INPUTS FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store BLOCK_PUT_NULL_OVERWRITES FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store BLOCK_PUT_STALE_ACCEPTED FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store BLOCK_REMOVE_IGNORES_ATTRIBUTE FAILED
```

## M6

Ergebnis: `make-test=2`

Datei: `MemoryRecalculationStands.kt`

```text
- alt:
throw tx.aborting(TransactionFailed(TransactionFailed.Kind.CONFLICT))
- neu:
throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
```

Ursachen aus den Testberichten (JDK 21):

```text
java.lang.AssertionError: FAIL record-store PERS-CT-28 (postgresql): get nach der RecordViolation: execute
    endet mit TransactionFailed statt einer Ausnahme ohne Fehlercode
java.lang.AssertionError: FAIL recalculation-store PERS-CT-28 (memory): Rückkehr nach dem CONFLICT der Folge:
    execute endet mit normaler Rückkehr statt einer Ausnahme ohne Fehlercode
<failure message="org.opentest4j.AssertionFailedError: PERS-CT-06: update mit veralteter leaseVersion ist true
PERS-CT-28: Rückkehr nach dem CONFLICT der Folge: execute endet mit normaler Rückkehr statt einer Ausnahme
    ohne Fehlercode ==> expected: <{PERS-CT-06=FAIL}> but was: <{PERS-CT-06=FAIL, PERS-CT-28=FAIL}>"
    type="org.opentest4j.AssertionFailedError">org.opentest4j.AssertionFailedError: PERS-CT-06: update mit
    veralteter leaseVersion ist true
<failure message="org.opentest4j.AssertionFailedError: PERS-CT-06: find mit forUpdate wartet nicht auf die
    Transaktion, die den Auftrag hält
PERS-CT-28: Rückkehr nach dem CONFLICT der Folge: execute endet mit normaler Rückkehr statt einer Ausnahme
    ohne Fehlercode ==> expected: <{PERS-CT-06=FAIL}> but was: <{PERS-CT-06=FAIL, PERS-CT-28=FAIL}>"
    type="org.opentest4j.AssertionFailedError">org.opentest4j.AssertionFailedError: PERS-CT-06: find mit
    forUpdate wartet nicht auf die Transaktion, die den Auftrag hält
<failure message="org.opentest4j.AssertionFailedError: PERS-CT-06: die Urheber beider Transaktionen sind nicht
     vereinigt erhalten
PERS-CT-28: Rückkehr nach dem CONFLICT der Folge: execute endet mit normaler Rückkehr statt einer Ausnahme
    ohne Fehlercode ==> expected: <{PERS-CT-06=FAIL}> but was: <{PERS-CT-06=FAIL, PERS-CT-28=FAIL}>"
    type="org.opentest4j.AssertionFailedError">org.opentest4j.AssertionFailedError: PERS-CT-06: die Urheber
    beider Transaktionen sind nicht vereinigt erhalten
<failure message="org.opentest4j.AssertionFailedError: PERS-CT-12: die wiederholte Aktivierungsursache erhielt
     eine zweite Jobkennung
PERS-CT-28: Rückkehr nach dem CONFLICT der Folge: execute endet mit normaler Rückkehr statt einer Ausnahme
    ohne Fehlercode ==> expected: <{PERS-CT-12=FAIL}> but was: <{PERS-CT-12=FAIL, PERS-CT-28=FAIL}>"
    type="org.opentest4j.AssertionFailedError">org.opentest4j.AssertionFailedError: PERS-CT-12: die
    wiederholte Aktivierungsursache erhielt eine zweite Jobkennung
```

Rote Fälle:

```text
ContractGateTest > jeder Fall jedes Ports besteht gegen das vertragskonforme Testdouble() FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store ACTIVATIONS_INCLUDE_COMPLETED FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store ACTIVATION_DUPLICATE_OVERWRITES FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store ACTIVATION_KEY_WITHOUT_PACKAGE FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store ACTIVATION_STALE_ACCEPTED FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store ACTIVATION_UPDATE_IGNORES_SEQUENCE FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store ACTIVATION_UPDATE_IGNORES_TYPE FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store ADD_OPEN_CAUSE_OVERWRITES FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store ARGUMENT_TENANT_IGNORED FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store ATTACH_EMPTY_KEEPS_ENTRY FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store ATTACH_IGNORES_CHANGE FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store ATTACH_OVERWRITES FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store BLOCKS_AFTER_INCLUSIVE FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store BLOCKS_AFTER_NEEDS_ENTRY FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store BLOCKS_IGNORES_AFTER FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store BLOCKS_IGNORES_LIMIT FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store BLOCKS_OF_IGNORES_OBJECT FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store BLOCK_FIND_IGNORES_ATTRIBUTE FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store BLOCK_FIND_IGNORES_OBJECT FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store BLOCK_PORTABLE_DROPS_FORM FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store BLOCK_PUT_EXPECTED_CREATES FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store BLOCK_PUT_KEEPS_INPUTS FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store BLOCK_PUT_NULL_OVERWRITES FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store BLOCK_PUT_STALE_ACCEPTED FAILED
ContractViolationTest > eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen() >
    recalculation-store BLOCK_REMOVE_IGNORES_ATTRIBUTE FAILED
```

## M7

Ergebnis: `make-test=2`

Datei: `MemoryDatabase.kt`

```text
- alt:
throw abort(failure)
- neu:
throw failure
```

Ursachen aus den Testberichten (JDK 21):

```text
java.lang.AssertionError: FAIL record-store PERS-CT-28 (postgresql): get nach der RecordViolation: execute
    endet mit TransactionFailed statt einer Ausnahme ohne Fehlercode
org.opentest4j.AssertionFailedError: null ==> expected: <true> but was: <false>
```

Rote Fälle:

```text
MemoryLockAbortTest > eine nach der Frist nicht gewaehrte Sperre bricht die Transaktion ab, auch wenn work das
     CONFLICT faengt() FAILED
stempel: test-blf-testing-jdk21 gelaufen FAIL
    (718122a572e21ca2cf0c6025021daceb38443b78d3da84491cd6be9f04b8a135)
stempel: test-blf-testing-jdk25 gelaufen FAIL
    (e9d5b9b165472de2552f8b5afba72b9d0f00215448c66b62afbfb78c1be0f0e9)
```

## P1

Ergebnis: `make-test=0`, `integration=2`

Datei: `PostgresUnitOfWork.kt`

```text
- alt:
            tx.requireOpen()
            commit(connection)
- neu:
            commit(connection)
```

Rote Fälle:

```text
PersistenzVertragsfaelleTest > CounterStore erfüllt den Persistenzvertrag() FAILED
PersistenzVertragsfaelleTest > Objekt- und Relationsverträge gelten mit RESTRICT und ohne ausdrückliche
    Löschaktion() FAILED
PersistenzVertragsfaelleTest > RecordStore erfüllt den Persistenzvertrag auf den Tabellen der Modulressource()
     FAILED
contract-test: Status PASS, 564 Faelle PASS, 0 Faelle FAIL (/Development/ida-open/open-
    iam-557mut/build/reports/contract-test/contract-test.json); blf-testing: 412 Faelle; open-iam-testing: 152
     Faelle; blf-testing uebernommen; open-iam-testing uebernommen
integration: integration-blf-persistence-postgresql-jdk21 gelaufen FAIL
    (0d02402c4643cd5a0f7b7787c53d3a9ac407d3b142ffb0140fcb8f47cb568b9f)
stempel: integration-blf-persistence-postgresql-jdk21 ist FAIL; Stempel stempel/integration-blf-persistence-
    postgresql-jdk21 geloescht
```

## P3

Ergebnis: `make-test=0`, `integration=2`

Datei: `PostgresCounterStore.kt`

```text
- alt:
throw tx.aborting(TransactionFailed(TransactionFailed.Kind.CONFLICT))
- neu:
throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
```

Rote Fälle:

```text
PersistenzVertragsfaelleTest > CounterStore erfüllt den Persistenzvertrag() FAILED
contract-test: Status PASS, 564 Faelle PASS, 0 Faelle FAIL (/Development/ida-open/open-
    iam-557mut/build/reports/contract-test/contract-test.json); blf-testing: 412 Faelle; open-iam-testing: 152
     Faelle; blf-testing uebernommen; open-iam-testing uebernommen
integration: integration-blf-persistence-postgresql-jdk21 gelaufen FAIL
    (1d049db3511bec1e295332039225276d249805ad2cb817d86507853bd406aa0d)
stempel: integration-blf-persistence-postgresql-jdk21 ist FAIL; Stempel stempel/integration-blf-persistence-
    postgresql-jdk21 geloescht
```

## P4

Ergebnis: `make-test=0`, `integration=2`

Datei: `PostgresUnitOfWork.kt`

```text
- alt:
        check(!closed) { "die Transaktion ist beendet" }
        requireOpen()

- neu:
        check(!closed) { "die Transaktion ist beendet" }

```

Datei: `PostgresUnitOfWork.kt`

```text
- alt:
            if (reaches) requireOpen()

- neu:

```

Rote Fälle:

```text
PersistenzVertragsfaelleTest > RecordStore erfüllt den Persistenzvertrag auf den Tabellen der Modulressource()
     FAILED
contract-test: Status PASS, 564 Faelle PASS, 0 Faelle FAIL (/Development/ida-open/open-
    iam-557mut/build/reports/contract-test/contract-test.json); blf-testing: 412 Faelle; open-iam-testing: 152
     Faelle; blf-testing uebernommen; open-iam-testing uebernommen
integration: integration-blf-persistence-postgresql-jdk21 gelaufen FAIL
    (1c36905c93cf1f7171b07daaa6b92fb6fe843130574af5852256493574e7cb68)
stempel: integration-blf-persistence-postgresql-jdk21 ist FAIL; Stempel stempel/integration-blf-persistence-
    postgresql-jdk21 geloescht
```

## P5

Ergebnis: `make-test=2`, `integration=2`

Datei: `PostgresStores.kt`

```text
- alt:
            throw tx.aborting(failure)

- neu:
            throw failure

```

Ursachen aus den Testberichten (JDK 21):

```text
java.lang.AssertionError: FAIL record-store PERS-CT-28 (postgresql): get nach der RecordViolation: execute
    endet mit TransactionFailed statt einer Ausnahme ohne Fehlercode
org.opentest4j.AssertionFailedError: Expected java.lang.IllegalStateException to be thrown, but nothing was
    thrown.
org.opentest4j.AssertionFailedError: null ==> expected: <true> but was: <false>
```

Rote Fälle:

```text
PostgresRecordQueryTest > instabile gesperrte Seite bricht die Transaktion ab, auch wenn work das CONFLICT
    faengt() FAILED
stempel: test-blf-persistence-postgresql-jdk21 gelaufen FAIL
    (dc1dc14d0b667ef05ce2c53f039dd161ce33791a61012735b22019033418f5d3)
stempel: test-blf-persistence-postgresql-jdk25 gelaufen FAIL
    (23e0918e47162b5e5d1620cb3ec7f1d9f8e2f46031054a0d36841005e87d5042)
```

## P6

Ergebnis: `make-test=0`, `integration=2`

Datei: `PostgresRecalculationStore.kt`

```text
- alt:
throw tx.aborting(TransactionFailed(TransactionFailed.Kind.CONFLICT))
- neu:
throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
```

Ursachen aus den Testberichten (JDK 21):

```text
java.lang.AssertionError: FAIL recalculation-store PERS-CT-28 (postgresql-reference): Rückkehr nach dem
    CONFLICT der Auftragskennung: execute endet mit normaler Rückkehr statt einer Ausnahme ohne Fehlercode
java.lang.AssertionError: FAIL recalculation-store PERS-CT-28 (postgresql): Rückkehr nach dem CONFLICT der
    Auftragskennung: execute endet mit normaler Rückkehr statt einer Ausnahme ohne Fehlercode
java.lang.AssertionError: FAIL record-store PERS-CT-28 (postgresql): get nach der RecordViolation: execute
    endet mit TransactionFailed statt einer Ausnahme ohne Fehlercode
org.opentest4j.AssertionFailedError: null ==> expected: <true> but was: <false>
```

Rote Fälle:

```text
AuftragsspeicherUpgradeIntegrationTest > vorhandene Auftragszeile und öffentliche Verträge auf dem additiven
    Referenzschema() FAILED
PersistenzVertragsfaelleTest > RecalculationStore erfüllt den Persistenzvertrag und hält exakte Werte() FAILED
contract-test: Status PASS, 565 Faelle PASS, 0 Faelle FAIL (/Development/ida-open/open-
    iam-557mut/build/reports/contract-test/contract-test.json); blf-testing: 413 Faelle; open-iam-testing: 152
     Faelle; blf-testing uebernommen; open-iam-testing uebernommen
integration: integration-blf-persistence-postgresql-jdk21 gelaufen FAIL
    (fd105818b216b594179b9b0bfaf58f29df4b0cccf81464862b069efcb758a805)
stempel: integration-blf-persistence-postgresql-jdk21 ist FAIL; Stempel stempel/integration-blf-persistence-
    postgresql-jdk21 geloescht
```

## P7

Ergebnis: `make-test=0`, `integration=2`

Datei: `PostgresRecalculationStands.kt`

```text
- alt:
throw tx.aborting(TransactionFailed(TransactionFailed.Kind.CONFLICT))
- neu:
throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
```

Ursachen aus den Testberichten (JDK 21):

```text
java.lang.AssertionError: FAIL recalculation-store PERS-CT-28 (postgresql-reference): Rückkehr nach dem
    CONFLICT der Folge: execute endet mit normaler Rückkehr statt einer Ausnahme ohne Fehlercode
java.lang.AssertionError: FAIL recalculation-store PERS-CT-28 (postgresql): Rückkehr nach dem CONFLICT der
    Folge: execute endet mit normaler Rückkehr statt einer Ausnahme ohne Fehlercode
java.lang.AssertionError: FAIL recalculation-store PERS-CT-28 (postgresql-reference): Rückkehr nach dem
    CONFLICT der Auftragskennung: execute endet mit normaler Rückkehr statt einer Ausnahme ohne Fehlercode
java.lang.AssertionError: FAIL recalculation-store PERS-CT-28 (postgresql): Rückkehr nach dem CONFLICT der
    Auftragskennung: execute endet mit normaler Rückkehr statt einer Ausnahme ohne Fehlercode
org.opentest4j.AssertionFailedError: null ==> expected: <true> but was: <false>
```

Rote Fälle:

```text
AuftragsspeicherUpgradeIntegrationTest > vorhandene Auftragszeile und öffentliche Verträge auf dem additiven
    Referenzschema() FAILED
PersistenzVertragsfaelleTest > RecalculationStore erfüllt den Persistenzvertrag und hält exakte Werte() FAILED
contract-test: Status PASS, 565 Faelle PASS, 0 Faelle FAIL (/Development/ida-open/open-
    iam-557mut/build/reports/contract-test/contract-test.json); blf-testing: 413 Faelle; open-iam-testing: 152
     Faelle; blf-testing uebernommen; open-iam-testing uebernommen
integration: integration-blf-persistence-postgresql-jdk21 gelaufen FAIL
    (04614ed38b781ed1d57a5e8348286d973508fcc76f67b5f3b97f2d306aef8164)
stempel: integration-blf-persistence-postgresql-jdk21 ist FAIL; Stempel stempel/integration-blf-persistence-
    postgresql-jdk21 geloescht
```

## P8

Ergebnis: `make-test=0`, `integration=2`

Datei: `PostgresUnitOfWork.kt`

```text
- alt:
        } catch (failure: TransactionFailed) {
            aborted = true
            throw failure

- neu:
        } catch (failure: RuntimeException) {
            aborted = true
            throw failure

```

Ursachen aus den Testberichten (JDK 21):

```text
java.lang.IllegalStateException: die Transaktion ist abgebrochen (SPEC-441 Nr. 2 a))
java.lang.AssertionError: FAIL recalculation-store PERS-CT-28 (postgresql-reference): Rückkehr nach dem
    CONFLICT der Folge: execute endet mit normaler Rückkehr statt einer Ausnahme ohne Fehlercode
java.lang.AssertionError: FAIL recalculation-store PERS-CT-28 (postgresql): Rückkehr nach dem CONFLICT der
    Folge: execute endet mit normaler Rückkehr statt einer Ausnahme ohne Fehlercode
org.opentest4j.AssertionFailedError: null ==> expected: <true> but was: <false>
```

Rote Fälle:

```text
PolicyFristIntegrationTest > nach Ablauf der Frist an einer gesperrten Tabelle laeuft die Transaktion weiter()
     FAILED
PolicyFristIntegrationTest > nach dem Lesefehler an einer umbenannten Tabelle laeuft die Transaktion weiter()
    FAILED
contract-test: Status PASS, 565 Faelle PASS, 0 Faelle FAIL (/Development/ida-open/open-
    iam-557mut/build/reports/contract-test/contract-test.json); blf-testing: 413 Faelle; open-iam-testing: 152
     Faelle; blf-testing uebernommen; open-iam-testing uebernommen
integration: integration-blf-persistence-postgresql-jdk21 gelaufen FAIL
    (9cf3e2d3bf9d3ac75a6ba493fe2197cd8a5fba463b595129bcb8707fcfbb8eed)
stempel: integration-blf-persistence-postgresql-jdk21 ist FAIL; Stempel stempel/integration-blf-persistence-
    postgresql-jdk21 geloescht
```

## N1

Ergebnis: `make-test=2`

Datei: `PostgresUnitOfWork.kt`

```text
- alt:
val RELEASING = setOf("close", "isClosed", "free")
- neu:
val RELEASING = setOf<String>()
```

Ursachen aus den Testberichten (JDK 21):

```text
java.lang.IllegalStateException: die Transaktion ist abgebrochen (SPEC-441 Nr. 2 a))
```

Rote Fälle:

```text
PostgresAbortedTransactionTest > nach dem Abbruch erreicht kein Aufruf die Verbindung() FAILED
stempel: test-blf-persistence-postgresql-jdk21 gelaufen FAIL
    (c80fc11fd49e9cc5b6a5ff06ab656ac285d6d392daba21d358354c12f9a77dd0)
stempel: test-blf-persistence-postgresql-jdk25 gelaufen FAIL
    (84a56f722e6d3d4e830445fe27ff54fd565555fcc5bbbd67195c314e35db12df)
```

## R1

Ergebnis: `make-test=2`

Datei: `PostgresUnitOfWork.kt`

```text
- alt:
        } catch (failure: SQLException) {
            aborted = true
            throw failure
        } catch (failure: TransactionFailed) {
- neu:
        } catch (failure: TransactionFailed) {
```

Ursachen aus den Testberichten (JDK 21):

```text
org.opentest4j.AssertionFailedError: Expected java.lang.IllegalStateException to be thrown, but nothing was
    thrown.
```

Rote Fälle:

```text
PostgresAbortedTransactionTest > der Lesegang der Policy bricht ab ausser nach POLICY_UNAVAILABLE() FAILED
stempel: test-blf-persistence-postgresql-jdk21 gelaufen FAIL
    (f4f18e9d03ccaa018bd286dccaa492e125df70caf525c6c890704cccfb64eded)
stempel: test-blf-persistence-postgresql-jdk25 gelaufen FAIL
    (c54a233ba0ead46d986998364bbc36b757f2821e300bed25ed614e7bc9bdee55)
```

## R2

Ergebnis: `make-test=2`

Datei: `PostgresUnitOfWork.kt`

```text
- alt:
        } catch (failure: TransactionFailed) {
            aborted = true
            throw failure
        } finally {
- neu:
        } finally {
```

Ursachen aus den Testberichten (JDK 21):

```text
org.opentest4j.AssertionFailedError: Expected java.lang.IllegalStateException to be thrown, but nothing was
    thrown.
```

Rote Fälle:

```text
PostgresAbortedTransactionTest > der Lesegang der Policy bricht ab ausser nach POLICY_UNAVAILABLE() FAILED
stempel: test-blf-persistence-postgresql-jdk21 gelaufen FAIL
    (d7f2e85960b98f1c0e4faefc57b77a8f22da4079e8c104389f1c77ba7b4c278d)
stempel: test-blf-persistence-postgresql-jdk25 gelaufen FAIL
    (1a21315222867e43cd60e68664622a9daadf4d151d1f73dd087f183b27d51030)
```

## R3

Ergebnis: `make-test=2`

Datei: `PostgresUnitOfWork.kt`

```text
- alt:
                if (cause is SQLException) aborted = true

- neu:

```

Ursachen aus den Testberichten (JDK 21):

```text
org.opentest4j.AssertionFailedError: Unexpected exception type thrown, expected:
    <java.lang.IllegalStateException> but was: <org.opentest4j.AssertionFailedError>
Caused by: org.opentest4j.AssertionFailedError: createStatement ==> Expected java.lang.IllegalStateException
    to be thrown, but nothing was thrown.
org.opentest4j.AssertionFailedError: Connection.setSavepoint ==> Expected java.lang.IllegalStateException to
    be thrown, but nothing was thrown.
```

Rote Fälle:

```text
PostgresAbortedTransactionTest > jede SQLException an einem beobachteten Objekt bricht die Transaktion ab()
    FAILED
PostgresAbortedTransactionTest > nach dem Abbruch erreicht kein Aufruf die Verbindung() FAILED
stempel: test-blf-persistence-postgresql-jdk21 gelaufen FAIL
    (1693bd6707d8e0f0194b4b4a6b75913a2c3ddab768594ec3755a8c1adbdc9ebf)
stempel: test-blf-persistence-postgresql-jdk25 gelaufen FAIL
    (040b380b0e32eed6b0a7bacfd5de005d31f001514b17539c684ead5b38ca3b5c)
```

## R4

Ergebnis: `make-test=2`

Datei: `PostgresUnitOfWork.kt`

```text
- alt:
            if (method.declaringClass != Any::class.java && method.name !in RELEASING) requireOpen()

- neu:

```

Ursachen aus den Testberichten (JDK 21):

```text
org.opentest4j.AssertionFailedError: Unexpected exception type thrown, expected:
    <java.lang.IllegalStateException> but was: <org.opentest4j.AssertionFailedError>
Caused by: org.opentest4j.AssertionFailedError: createStatement ==> Expected java.lang.IllegalStateException
    to be thrown, but nothing was thrown.
```

Rote Fälle:

```text
PostgresAbortedTransactionTest > nach dem Abbruch erreicht kein Aufruf die Verbindung() FAILED
stempel: test-blf-persistence-postgresql-jdk21 gelaufen FAIL
    (71387e27de9a7f26258afdd571261f7942ed39f43a2049627bd45715ea7991f9)
stempel: test-blf-persistence-postgresql-jdk25 gelaufen FAIL
    (7adf0032ea5fb1c434fe28e6aa68c66624216de3b6ac68bdef5a3a7fcbbd9bf3)
```

## R5

Ergebnis: `make-test=2`

Datei: `PostgresUnitOfWork.kt`

```text
- alt:
        else -> SQL_INTERFACES.get(result.javaClass).takeIf { it.isNotEmpty() }?.let { observe(it, result) }
    ?: result
- neu:
        else -> result
```

Ursachen aus den Testberichten (JDK 21):

```text
org.opentest4j.AssertionFailedError: Unexpected exception type thrown, expected:
    <java.lang.IllegalStateException> but was: <org.opentest4j.AssertionFailedError>
Caused by: org.opentest4j.AssertionFailedError: createStatement ==> Expected java.lang.IllegalStateException
    to be thrown, but nothing was thrown.
org.opentest4j.AssertionFailedError: Statement.execute ==> Expected java.lang.IllegalStateException to be
    thrown, but nothing was thrown.
```

Rote Fälle:

```text
PostgresAbortedTransactionTest > jede SQLException an einem beobachteten Objekt bricht die Transaktion ab()
    FAILED
PostgresAbortedTransactionTest > nach dem Abbruch erreicht kein Aufruf die Verbindung() FAILED
stempel: test-blf-persistence-postgresql-jdk21 gelaufen FAIL
    (bdca03c257fe00828ee7de17357efbdb1870b3c9fae836610cbb8eed0141137a)
stempel: test-blf-persistence-postgresql-jdk25 gelaufen FAIL
    (a685315551b3d71ce720a47b3c12fa1379ab367a292a9846a72f5c9257040018)
```

## R6

Ergebnis: `make-test=2`

Datei: `PostgresUnitOfWork.kt`

```text
- alt:
            if (method.name == "unwrap") requireSql(values.single() as Class<*>)

- neu:

```

Ursachen aus den Testberichten (JDK 21):

```text
org.opentest4j.AssertionFailedError: Expected java.sql.SQLFeatureNotSupportedException to be thrown, but
    nothing was thrown.
```

Rote Fälle:

```text
PostgresAbortedTransactionTest > beobachtete Argumente erreichen die Verbindung als sie selbst, ohne Abbruch
    wird festgeschrieben() FAILED
stempel: test-blf-persistence-postgresql-jdk21 gelaufen FAIL
    (55dc7ec9a16e18a04f3f77c28d26bc4e9e52d24f6704d6841d7373e5ed9152ba)
stempel: test-blf-persistence-postgresql-jdk25 gelaufen FAIL
    (81bab35ee844fad07d3b45efa4a1fd569ac376a0a297966e9423cba13adc32ff)
```

## R7

Ergebnis: `make-test=2`

Datei: `PostgresUnitOfWork.kt`

```text
- alt:
            val values = arguments.orEmpty().map(::unobserved).toTypedArray()
- neu:
            val values = arguments.orEmpty()
```

Ursachen aus den Testberichten (JDK 21):

```text
org.opentest4j.AssertionFailedError: expected: jdk.proxy4.$Proxy41@465308b5<Savepoint.toString> but was:
    jdk.proxy4.$Proxy41@78509083<Savepoint.toString>
```

Rote Fälle:

```text
PostgresAbortedTransactionTest > beobachtete Argumente erreichen die Verbindung als sie selbst, ohne Abbruch
    wird festgeschrieben() FAILED
stempel: test-blf-persistence-postgresql-jdk21 gelaufen FAIL
    (55f3e9dd7c5b9d6d416d2396092f5a388a011769b6c57fe89ad1b6eae9678fe0)
stempel: test-blf-persistence-postgresql-jdk25 gelaufen FAIL
    (676b2ca261b8f791e6e7c3e553dafb5ee59daf49eea2501797f5618c88ec7705)
```

## R8

Ergebnis: `make-test=2`

Datei: `PostgresPolicyDataSource.kt`

```text
- alt:
        (tx as? JdbcTransaction)?.requireOpen()

- neu:

```

Ursachen aus den Testberichten (JDK 21):

```text
org.opentest4j.AssertionFailedError: Unexpected exception type thrown, expected:
    <java.lang.IllegalStateException> but was: <org.opentest4j.AssertionFailedError>
Caused by: org.opentest4j.AssertionFailedError: view ==> Expected java.lang.IllegalStateException to be
    thrown, but nothing was thrown.
```

Rote Fälle:

```text
PostgresAbortedTransactionTest > nach dem Abbruch erreicht kein Aufruf die Verbindung() FAILED
stempel: test-blf-persistence-postgresql-jdk21 gelaufen FAIL
    (047e8385b991c2ec3304ce5020279350cdd5226ea34215c7e09868de78f28554)
stempel: test-blf-persistence-postgresql-jdk25 gelaufen FAIL
    (cb93645aef9c5651ce95846514e450307cb75b09ecab846d287bdbe211fcbfea)
```

## R9

Ergebnis: `make-test=2`

Datei: `PostgresStores.kt`

```text
- alt:
            throw tx.aborting(failure)

- neu:
            throw failure

```

Ursachen aus den Testberichten (JDK 21):

```text
org.opentest4j.AssertionFailedError: Expected java.lang.IllegalStateException to be thrown, but nothing was
    thrown.
```

Rote Fälle:

```text
PostgresRecordQueryTest > instabile gesperrte Seite bricht die Transaktion ab, auch wenn work das CONFLICT
    faengt() FAILED
stempel: test-blf-persistence-postgresql-jdk21 gelaufen FAIL
    (43646c141024ac2a02bbf3fbab4427e80e2e92f517726636c5953bf23a6777e9)
stempel: test-blf-persistence-postgresql-jdk25 gelaufen FAIL
    (491421fdf1f7b5dbf008b0298063bc6f68d12fed768e31a218d51d9b4e548313)
```

## V08

Ergebnis: `make-test=2`

Datei: `PostgresPolicyBudget.kt`

```text
- alt:
val TRANSACTION_STATES = setOf("08", "25", "2D", "3B", "40", "57")
- neu:
val TRANSACTION_STATES = setOf("25", "2D", "3B", "40", "57")
```

Ursachen aus den Testberichten (JDK 21):

```text
org.opentest4j.AssertionFailedError: Unexpected exception type thrown, expected:
    <java.lang.IllegalStateException> but was: <org.opentest4j.AssertionFailedError>
Caused by: org.opentest4j.AssertionFailedError: 08006 ==> Unexpected exception type thrown, expected:
    <java.sql.SQLException> but was: <io.github.pt9912.openiam.blf.api.BlfException>
Caused by: io.github.pt9912.openiam.blf.api.BlfException: POLICY_UNAVAILABLE
org.opentest4j.AssertionFailedError: Unexpected exception type thrown, expected: <java.sql.SQLException> but
    was: <io.github.pt9912.openiam.blf.api.BlfException>
```

Rote Fälle:

```text
PostgresAbortedTransactionTest > die Abbruchrichtung im Lesegang der Policy folgt Zustand und Zeitpunkt()
    FAILED
PostgresPolicyBudgetTest > Verbindungsverlust behält die native SQL-Ausnahme auch bei zurückgesetztem
    Savepoint() FAILED
stempel: test-blf-persistence-postgresql-jdk21 gelaufen FAIL
    (68aeecaddd1479c2d7a7b9617903742af4b5c4ec2915429d6ba7d53576818a2d)
stempel: test-blf-persistence-postgresql-jdk25 gelaufen FAIL
    (00d9359477fb13f6607f6150e5b9acb8cffb3c3c147b7715014ff1599dfa537c)
```

## V25

Ergebnis: `make-test=2`

Datei: `PostgresPolicyBudget.kt`

```text
- alt:
val TRANSACTION_STATES = setOf("08", "25", "2D", "3B", "40", "57")
- neu:
val TRANSACTION_STATES = setOf("08", "2D", "3B", "40", "57")
```

Ursachen aus den Testberichten (JDK 21):

```text
org.opentest4j.AssertionFailedError: Unexpected exception type thrown, expected:
    <java.lang.IllegalStateException> but was: <org.opentest4j.AssertionFailedError>
Caused by: org.opentest4j.AssertionFailedError: 25P02 ==> Unexpected exception type thrown, expected:
    <java.sql.SQLException> but was: <io.github.pt9912.openiam.blf.api.BlfException>
Caused by: io.github.pt9912.openiam.blf.api.BlfException: POLICY_UNAVAILABLE
```

Rote Fälle:

```text
PostgresAbortedTransactionTest > die Abbruchrichtung im Lesegang der Policy folgt Zustand und Zeitpunkt()
    FAILED
stempel: test-blf-persistence-postgresql-jdk21 gelaufen FAIL
    (302144291b93cba900247a7b9d42a306aeaec84d464e4cc331e1d16a92c22f43)
stempel: test-blf-persistence-postgresql-jdk25 gelaufen FAIL
    (1b540f38d42288100c0f22609f0086a62ac2ab36fa0c3eb8bd2adb308aa17fc2)
```

## V2c

Ergebnis: `make-test=2`

Datei: `PostgresPolicyBudget.kt`

```text
- alt:
val TRANSACTION_STATES = setOf("08", "25", "2D", "3B", "40", "57")
- neu:
val TRANSACTION_STATES = setOf("08", "25", "2D", "3B", "57")
```

Ursachen aus den Testberichten (JDK 21):

```text
org.opentest4j.AssertionFailedError: Unexpected exception type thrown, expected:
    <java.lang.IllegalStateException> but was: <org.opentest4j.AssertionFailedError>
Caused by: org.opentest4j.AssertionFailedError: 40002 ==> Unexpected exception type thrown, expected:
    <java.sql.SQLException> but was: <io.github.pt9912.openiam.blf.api.BlfException>
Caused by: io.github.pt9912.openiam.blf.api.BlfException: POLICY_UNAVAILABLE
```

Rote Fälle:

```text
PostgresAbortedTransactionTest > die Abbruchrichtung im Lesegang der Policy folgt Zustand und Zeitpunkt()
    FAILED
stempel: test-blf-persistence-postgresql-jdk21 gelaufen FAIL
    (844033770037b9c1a51a9a19c125e6c3d6d8230e14609e1950411b091c0a14d6)
stempel: test-blf-persistence-postgresql-jdk25 gelaufen FAIL
    (ca7197d1a9732a9384f3faf37f41467bba11424e4ae5d919f29b5dcf918fd8f0)
```

## V2d

Ergebnis: `make-test=2`

Datei: `PostgresPolicyBudget.kt`

```text
- alt:
val TRANSACTION_STATES = setOf("08", "25", "2D", "3B", "40", "57")
- neu:
val TRANSACTION_STATES = setOf("08", "25", "3B", "40", "57")
```

Ursachen aus den Testberichten (JDK 21):

```text
org.opentest4j.AssertionFailedError: Unexpected exception type thrown, expected:
    <java.lang.IllegalStateException> but was: <org.opentest4j.AssertionFailedError>
Caused by: org.opentest4j.AssertionFailedError: 2D000 ==> Unexpected exception type thrown, expected:
    <java.sql.SQLException> but was: <io.github.pt9912.openiam.blf.api.BlfException>
Caused by: io.github.pt9912.openiam.blf.api.BlfException: POLICY_UNAVAILABLE
```

Rote Fälle:

```text
PostgresAbortedTransactionTest > die Abbruchrichtung im Lesegang der Policy folgt Zustand und Zeitpunkt()
    FAILED
stempel: test-blf-persistence-postgresql-jdk21 gelaufen FAIL
    (b3d3aae547d4c5cb1b4c6930e5d0fd7735d9532fca36e53068cc250145a02d68)
stempel: test-blf-persistence-postgresql-jdk25 gelaufen FAIL
    (a59af3f9f2d529d112e0813933a971188999802556b8a24f44ebbec01a56eac0)
```

## V2f

Ergebnis: `make-test=2`

Datei: `PostgresPolicyBudget.kt`

```text
- alt:
return reading && state.take(2) !in TRANSACTION_STATES &&
- neu:
return state.take(2) !in TRANSACTION_STATES &&
```

Ursachen aus den Testberichten (JDK 21):

```text
org.opentest4j.AssertionFailedError: Unexpected exception type thrown, expected:
    <java.lang.IllegalStateException> but was: <org.opentest4j.AssertionFailedError>
Caused by: org.opentest4j.AssertionFailedError: Unexpected exception type thrown, expected:
    <java.sql.SQLException> but was: <io.github.pt9912.openiam.blf.api.BlfException>
Caused by: io.github.pt9912.openiam.blf.api.BlfException: POLICY_UNAVAILABLE
```

Rote Fälle:

```text
PostgresAbortedTransactionTest > die Abbruchrichtung im Lesegang der Policy folgt Zustand und Zeitpunkt()
    FAILED
stempel: test-blf-persistence-postgresql-jdk21 gelaufen FAIL
    (c14cc85a39b569e1ca2a2b02c7aa4ad453c71a1acf43d25f788b14ce27b165e3)
stempel: test-blf-persistence-postgresql-jdk25 gelaufen FAIL
    (83c97da968ff7feb74ee6283cc3cb6eeac5d856f7787b26578f6718ec3ddb5f8)
```

## V2g

Ergebnis: `make-test=2`

Datei: `PostgresPolicyBudget.kt`

```text
- alt:
 &&
            PostgresUnitOfWork.classify(failure).kind != TransactionFailed.Kind.CONFLICT

- neu:


```

Ursachen aus den Testberichten (JDK 21):

```text
org.opentest4j.AssertionFailedError: Unexpected exception type thrown, expected:
    <java.lang.IllegalStateException> but was: <org.opentest4j.AssertionFailedError>
Caused by: org.opentest4j.AssertionFailedError: 55P03 ==> Unexpected exception type thrown, expected:
    <java.sql.SQLException> but was: <io.github.pt9912.openiam.blf.api.BlfException>
Caused by: io.github.pt9912.openiam.blf.api.BlfException: POLICY_UNAVAILABLE
```

Rote Fälle:

```text
PostgresAbortedTransactionTest > die Abbruchrichtung im Lesegang der Policy folgt Zustand und Zeitpunkt()
    FAILED
stempel: test-blf-persistence-postgresql-jdk21 gelaufen FAIL
    (b778ef9843afa3480a425506232e55512002b19e6755473a65b42925206a6c24)
stempel: test-blf-persistence-postgresql-jdk25 gelaufen FAIL
    (5d4030273189e7952ae06d809bbd57c21e9baf1e27677ab5ccb433e60258a25c)
```

## V3B

Ergebnis: `make-test=2`

Datei: `PostgresPolicyBudget.kt`

```text
- alt:
val TRANSACTION_STATES = setOf("08", "25", "2D", "3B", "40", "57")
- neu:
val TRANSACTION_STATES = setOf("08", "25", "2D", "40", "57")
```

Ursachen aus den Testberichten (JDK 21):

```text
org.opentest4j.AssertionFailedError: Unexpected exception type thrown, expected:
    <java.lang.IllegalStateException> but was: <org.opentest4j.AssertionFailedError>
Caused by: org.opentest4j.AssertionFailedError: 3B001 ==> Unexpected exception type thrown, expected:
    <java.sql.SQLException> but was: <io.github.pt9912.openiam.blf.api.BlfException>
Caused by: io.github.pt9912.openiam.blf.api.BlfException: POLICY_UNAVAILABLE
```

Rote Fälle:

```text
PostgresAbortedTransactionTest > die Abbruchrichtung im Lesegang der Policy folgt Zustand und Zeitpunkt()
    FAILED
stempel: test-blf-persistence-postgresql-jdk21 gelaufen FAIL
    (e48fdc4008044d3563fe2df56708e3e5da4e87d55567c1f8969548de427495cc)
stempel: test-blf-persistence-postgresql-jdk25 gelaufen FAIL
    (2263107a1a01d57e28135dc5b9f2079fb44c80cdc0fbf1b4b6329886c70dec78)
```

## V57

Ergebnis: `make-test=2`

Datei: `PostgresPolicyBudget.kt`

```text
- alt:
val TRANSACTION_STATES = setOf("08", "25", "2D", "3B", "40", "57")
- neu:
val TRANSACTION_STATES = setOf("08", "25", "2D", "3B", "40")
```

Ursachen aus den Testberichten (JDK 21):

```text
org.opentest4j.AssertionFailedError: Unexpected exception type thrown, expected:
    <java.lang.IllegalStateException> but was: <org.opentest4j.AssertionFailedError>
Caused by: org.opentest4j.AssertionFailedError: 57P01 ==> Unexpected exception type thrown, expected:
    <java.sql.SQLException> but was: <io.github.pt9912.openiam.blf.api.BlfException>
Caused by: io.github.pt9912.openiam.blf.api.BlfException: POLICY_UNAVAILABLE
```

Rote Fälle:

```text
PostgresAbortedTransactionTest > die Abbruchrichtung im Lesegang der Policy folgt Zustand und Zeitpunkt()
    FAILED
stempel: test-blf-persistence-postgresql-jdk21 gelaufen FAIL
    (96c21c42faf9173a19ad4453c004f2740b4b2961132edc8cc8b1735d2967cc90)
stempel: test-blf-persistence-postgresql-jdk25 gelaufen FAIL
    (9988ce0594ccd8167205b4c789bd5794e7274494b926813e510e8b2cd1cd0ccb)
```

