package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.model.ActivityExecutionContext

/**
 * Die Abweisung einer ändernden Operation aus dem Ausführungskontext einer Activity, wie der Kern unmittelbar nach
 * `NOT_INITIALIZED` (SPEC-401 Nr. 3 d)).
 */
internal fun refuseActivity() {
    if (ActivityExecutionContext.isActive()) throw BlfException(ErrorCode.ACCESS_DENIED)
}
