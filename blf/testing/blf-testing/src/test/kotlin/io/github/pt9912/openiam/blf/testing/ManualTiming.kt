package io.github.pt9912.openiam.blf.testing

/** Dieselben Zeiten auf einer frischen [ManualContractClock]: die Uhr eines Aufbaus gegen Doubles (ADR-0106 Nr. 1 c)). */
internal fun ContractTiming.onManualClock(): ContractTiming = copy(clock = ManualContractClock())
