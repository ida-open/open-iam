import io.github.pt9912.openiam.blf.api.Call
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.PolicyPort
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.Subject
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenceSettings
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.blf.policy.GrantPolicy
import java.lang.reflect.Proxy
import java.sql.DriverManager
import java.time.Instant
import java.util.Properties

/** Eine Anwendung mit Policy und Persistenzadapter; sie braucht keine Datenbank. */
fun main() {
    val policy: PolicyPort = GrantPolicy(listOf(Grant("ding.lesen", "object.read", "ding")))
    check(frage(policy, "ding.lesen") == Outcome.ALLOW)
    check(frage(policy, "anderes") == Outcome.DENY)

    // Die Ableitung liest das Grundschema des Adapters mit dessen YAML-Bibliothek.
    val schema = PostgresSchema.derive(emptyList(), Thread.currentThread().contextClassLoader, emptyList())
    check(schema.toByteArray().isNotEmpty() && PersistenceSettings().connections > 0)
    check(DriverManager.drivers().anyMatch { it.javaClass.name == "org.postgresql.Driver" }) { "JDBC-Treiber fehlt" }
    // blf-policy bindet Regeln und Engine allein zur Laufzeit.
    listOf("rules.RuleChecker", "engine.EventProcessing").forEach { Class.forName("io.github.pt9912.openiam.blf.$it") }

    val angabe = Properties()
    checkNotNull(PolicyPort::class.java.getResourceAsStream("/META-INF/open-iam/modules/blf-policy.properties")).use(angabe::load)
    println("policy ALLOW DENY, Treiber geladen, Version ${angabe.getProperty("version")}")
}

private fun frage(policy: PolicyPort, recht: String): Outcome {
    val sicht = Proxy.newProxyInstance(PolicyReadView::class.java.classLoader, arrayOf(PolicyReadView::class.java)) { _, methode, _ ->
        error("Diese Policy liest nicht: ${methode.name}")
    } as PolicyReadView
    val aufruf = Call(Instant.EPOCH, setOf(recht), "probe")
    val subjekt = Subject(Principal("probe", "p1", null), emptySet())
    return policy.decide(sicht, PolicyRequest(TenantId("probe"), "object.read", subjekt, aufruf, Resource(ResourceKind.ANY_OF_TYPE, "ding"))).outcome
}
