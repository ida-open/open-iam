package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.AllowlistPort
import io.github.pt9912.openiam.blf.api.AuditChainStore
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.PolicyPort
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.RuleCatalogPort
import io.github.pt9912.openiam.blf.api.SchemaQueryPort
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.engine.EngineLimits
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenceSettings
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.referenzanwendung.komposition.Referenzwerte
import java.sql.Connection
import java.time.Instant

/** Schlüssel eines Teils der Anwendung mit dessen Ports [type]; [name] steht in der Meldung, wenn das Teil fehlt. */
class Teil<T : Any>(val name: String, val type: Class<T>)

/**
 * Laufende Anwendung, gegen die eine Fixture spricht: ein [Ausschnitt] oder die [VolleAnwendung]. Der Zugang zu den Ports
 * eines Teils ist je eine Erweiterung; gehört sie zu einem Teil, das die Anwendung nicht führt, endet der Zugriff mit
 * dessen Namen.
 */
interface Aufbau : AutoCloseable {
    operator fun <T : Any> get(teil: Teil<T>): T
}

/** Gebaute Teile unter ihren Schlüsseln. Ein Teil entsteht beim ersten Zugriff und steht danach fest. */
class Teile {
    private val content = LinkedHashMap<Teil<*>, Lazy<Any>>()

    fun <T : Any> add(teil: Teil<T>, value: () -> T) {
        check(content.put(teil, lazy(value)) == null) { "Teil ${teil.name} ist doppelt" }
    }

    fun <T : Any> get(teil: Teil<T>): T =
        teil.type.cast((content[teil] ?: error("Teil ${teil.name} gehört nicht zu dieser Anwendung")).value)
}

/**
 * Angaben einer Fixture an ihre Anwendung, gleich für jeden [Aufbau]. Ohne [registry] gelten die Speicher des
 * Bestandsaufbaus, ohne [policy] die [grants]. Mit [tenantModel] entscheidet das aktive Modell des Mandanten. Ohne
 * [pseudonymKeys] gibt es keinen Schlüsselport, auch wenn ein Typ pseudonymisierte Attribute führt.
 */
class Grundlage(
    val connections: () -> Connection,
    val registry: TypeRegistry? = null,
    val grants: Collection<Grant> = Referenzwerte.GRANTS,
    val clock: Clock = Clock(Instant::now),
    val policy: PolicyPort? = null,
    val tenantModel: Boolean = false,
    val legacyKeys: (TenantId) -> List<AllowlistEntry> = { emptyList() },
    val limits: EngineLimits = EngineLimits(),
    val observability: ObservabilityPort? = null,
    val persistence: PersistenceSettings = PersistenceSettings(),
    val lease: (() -> Connection) -> () -> Connection = { it },
    val pseudonymKeys: PseudonymKeyProvider? = null,
)

/** Wie eine Fixture ihre Anwendung startet. */
interface Bauart {
    /** Typen, die dieser Aufbau neben denen der Fixture verlangt. */
    val types: List<Class<*>> get() = emptyList()

    fun start(basis: Grundlage): Aufbau
}

val DATENHALTUNG = Teil("Datenhaltung", Datenports::class.java)
val REGELKATALOG = Teil("Regelkatalog", Katalogports::class.java)

class Datenports(val unitOfWork: UnitOfWork, val tenants: TenantRegistry, val auditChain: AuditChainStore)

class Katalogports(val allowlistPort: AllowlistPort, val rules: RuleCatalogPort, val schemaQueries: SchemaQueryPort)

val Aufbau.unitOfWork get() = this[DATENHALTUNG].unitOfWork
val Aufbau.tenants get() = this[DATENHALTUNG].tenants
val Aufbau.auditChain get() = this[DATENHALTUNG].auditChain
val Aufbau.allowlistPort get() = this[REGELKATALOG].allowlistPort
val Aufbau.rules get() = this[REGELKATALOG].rules
val Aufbau.schemaQueries get() = this[REGELKATALOG].schemaQueries
