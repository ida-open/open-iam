package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AllowlistPort
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.BindingKind
import io.github.pt9912.openiam.blf.api.BoundObjectCreator
import io.github.pt9912.openiam.blf.api.BrokerVerdict
import io.github.pt9912.openiam.blf.api.BrokerVerification
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.Durability
import io.github.pt9912.openiam.blf.api.Endpoint
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.GrantDecision
import io.github.pt9912.openiam.blf.api.InboundMessage
import io.github.pt9912.openiam.blf.api.InitializationRequest
import io.github.pt9912.openiam.blf.api.IntakeResult
import io.github.pt9912.openiam.blf.api.IssuerRejectionPort
import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.MessageIntakePort
import io.github.pt9912.openiam.blf.api.MessagePublisher
import io.github.pt9912.openiam.blf.api.ModuleObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectCommandPort
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.OperatorBinding
import io.github.pt9912.openiam.blf.api.OperatorBindingPort
import io.github.pt9912.openiam.blf.api.PackageApproval
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.ProcessStepPort
import io.github.pt9912.openiam.blf.api.PseudonymizationRunPort
import io.github.pt9912.openiam.blf.api.ReidentificationPort
import io.github.pt9912.openiam.blf.api.ReidentificationPurpose
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.RelationDeletion
import io.github.pt9912.openiam.blf.api.RelationToRemove
import io.github.pt9912.openiam.blf.api.RuleCatalogPort
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.StepCauseEvaluation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.catalog.RulePackageCatalog
import io.github.pt9912.openiam.blf.catalog.TenantAllowlist
import io.github.pt9912.openiam.blf.engine.BrokerIntakeBinding
import io.github.pt9912.openiam.blf.engine.BrokerKernelRole
import io.github.pt9912.openiam.blf.engine.BrokerMessageIntake
import io.github.pt9912.openiam.blf.engine.BrokerRoleHandler
import io.github.pt9912.openiam.blf.engine.EventProcessing
import io.github.pt9912.openiam.blf.engine.LifecycleWorkAdmission
import io.github.pt9912.openiam.blf.engine.ModuleWriteSession
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.engine.RecalculationCatchup
import io.github.pt9912.openiam.blf.engine.RecalculationRunner
import io.github.pt9912.openiam.blf.engine.RecalculationScheduler
import io.github.pt9912.openiam.blf.engine.RuleActivationWork
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.model.CorrelationIdForm
import io.github.pt9912.openiam.blf.process.ProcessKernel
import io.github.pt9912.openiam.blf.process.ProcessStepAudit
import io.github.pt9912.openiam.blf.security.AdoptOperatorBindings
import io.github.pt9912.openiam.blf.security.pseudonym.DefaultPseudonymizationRuns
import io.github.pt9912.openiam.blf.security.pseudonym.DefaultReidentification
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymKeyWork
import io.github.pt9912.openiam.blf.security.rejection.IssuerRejections
import io.github.pt9912.openiam.iam.api.IamBackgroundWork
import io.github.pt9912.openiam.iam.api.IamBackgroundWorkPort
import io.github.pt9912.openiam.iam.provisioning.OrderProcessor
import java.lang.reflect.Proxy
import java.time.Duration
import java.time.Instant
import java.util.UUID

/**
 * Ports einer Umsetzung, die jeden Aufruf aufzeichnen und scheitern. Während des Baus liefern sie `null`, `false` oder
 * eine leere Liste ohne Aufzeichnung.
 */
internal class Spur {
    val aufrufe = mutableListOf<String>()
    var gebaut = false

    inline fun <reified T : Any> port(): T = port(T::class.java)

    fun <T : Any> port(typ: Class<T>): T =
        typ.cast(Proxy.newProxyInstance(typ.classLoader, arrayOf(typ)) { stellvertreter, methode, argumente ->
            when {
                methode.declaringClass == Any::class.java -> when (methode.name) {
                    "hashCode" -> System.identityHashCode(stellvertreter)
                    "equals" -> stellvertreter === argumente[0]
                    else -> typ.simpleName
                }
                gebaut -> {
                    aufrufe += "${typ.simpleName}.${methode.name}"
                    throw Beruehrt()
                }
                methode.returnType == Boolean::class.java -> false
                List::class.java.isAssignableFrom(methode.returnType) -> emptyList<Any>()
                else -> null
            }
        })

    class Beruehrt : RuntimeException()
}

/** Eine Liste, die jede Lesung durch die Umsetzung vermerkt. */
internal class Leseprobe<T>(private val inhalt: List<T>) : AbstractList<T>() {
    var gelesen = false
        private set

    override val size: Int get() = inhalt.size.also { gelesen = true }
    override fun get(index: Int): T = inhalt[index].also { gelesen = true }
    override fun isEmpty() = inhalt.isEmpty().also { gelesen = true }
    override fun iterator() = inhalt.iterator().also { gelesen = true }
}

/**
 * Ein Aufruf von [operation] des Ports. [log] sind die Felder der Abweisung neben dem Code. [ohneKontext] ist der Code
 * außerhalb des Kontexts, [antwort] ein Ergebnis ohne Portzugriff; fehlt beides, erreicht der Aufruf einen Port. [liste] liest die Umsetzung erst nach der Sperre.
 */
internal class Aufruf<P>(
    val operation: String,
    val eingabe: String,
    val log: String,
    val ohneKontext: ErrorCode? = null,
    val antwort: Any? = null,
    val liste: Leseprobe<*>? = null,
    val ruf: (P) -> Any?,
)

/** Eine Umsetzung mit allen ändernden Operationen ihres Ports in [aufrufe] und den lesenden in [lesend]. */
internal class Umsetzung<P : Any>(
    val klasse: Class<*>,
    val port: Class<P>,
    val mitBereitschaft: Boolean = true,
    val name: String = klasse.simpleName + "/" + port.simpleName,
    val bau: Spur.(bereit: Boolean) -> P,
    val lesend: List<Aufruf<P>> = emptyList(),
    val aufrufe: () -> List<Aufruf<P>>,
) {
    /** [ruf] an einer frischen Umsetzung; das Ergebnis, die Ausnahme und die berührten Ports. */
    fun rufen(bereit: Boolean, aufruf: Aufruf<P>, umgebung: (() -> Any?) -> Any? = { it() }): Ausgang {
        val spur = Spur()
        val port = spur.bau(bereit)
        spur.gebaut = true
        val ergebnis = runCatching { umgebung { aufruf.ruf(port) } }
        return Ausgang(ergebnis.getOrNull(), ergebnis.exceptionOrNull(), spur.aufrufe.toList())
    }

    override fun toString() = name
}

internal class Ausgang(val ergebnis: Any?, val ausnahme: Throwable?, val ports: List<String>)

/** Alle produktiven Umsetzungen mit ändernden Operationen (SPEC-401 Nr. 3 d)). */
internal object ActivityPorts {
    const val TENANT = "mandant-a"
    const val INSTALLATION = "installation-1"

    /** Verletzt die Form jeder Kennung: Typ, Merkmal, Befehl, Korrelation, Bindung, Paket und Digest. */
    private const val OHNE_FORM = "Ohne Form"
    private val tenant = TenantId(TENANT)
    private val id = UUID(0, 1)
    private val uhr = Clock { Instant.EPOCH }
    private val kontext = SecurityContext(
        "person", "USER", "https://issuer.example", TENANT, null, emptySet(), Instant.EPOCH, UUID(0, 2).toString(),
    )

    /** Ergebnis der Weckarbeit eines Mandanten, solange kein Wecker gebunden ist. */
    private val ohneWecker = WorkResult(0, false)

    /** Einträge des Beobachters in der Form des Systemloggers. */
    val beobachtet = mutableListOf<String>()

    val bindung = OperatorBinding(
        tenant, "ziel-1", BindingKind.TARGET, "keycloak", targetId = "ziel-1",
        endpoints = listOf(Endpoint("https", "ziel.example", 443)), secretRefs = listOf(SecretRef("ziel", "zugang")),
    )

    private fun Spur.objekte(
        bereit: Boolean = true, moduleCreations: List<ModuleObjectCreation> = emptyList(),
    ) = ObjectComponent(
        port(), port(), port(), port(), port(), port(), emptyList(), uhr, ledger = port(), counters = port(),
        relations = port(), initialized = { bereit }, moduleCreations = moduleCreations,
    )

    private fun Spur.regeln() = RuleStands(port(), ProcessDeclarations(emptyList()))

    private fun Spur.runner(bereit: Boolean) = RecalculationRunner(
        if (bereit) port() else ModuleWriteSession(port(), null), port(), port(), port(), regeln(), objekte(), uhr,
        port(), port(),
    )

    private fun Spur.auftraege() = OrderProcessor(
        port(), port(), port(), port(), emptyList(), uhr, port(), port(), port(),
    )

    private fun Spur.kern(bereit: Boolean) = ProcessKernel(
        port(), port(), port(), port(), port<StepCauseEvaluation>(), emptyList(), ProcessStepAudit(port()), uhr,
        ledger = port(), counters = port(),
        state = { if (bereit) LifecycleState.READY else LifecycleState.INITIALIZING },
    )

    private fun Spur.abweisungen(bereit: Boolean, installation: String? = INSTALLATION) =
        IssuerRejections(port(), port(), port(), installation, uhr, { bereit })

    fun Spur.betreiber(bereit: Boolean) =
        AdoptOperatorBindings(port(), port(), port(), port(), port(), uhr, emptyMap(), null, { bereit })

    fun Spur.eingang(bereit: Boolean): BrokerMessageIntake {
        val zustand = LifecycleWorkAdmission().apply { transitionTo(LifecycleState.READY) }
        val beobachter = object : ObservabilityPort by port() {
            override fun log(entry: LogEntry) {
                val felder = entry.fields.toSortedMap().entries.joinToString(" ") { "${it.key}=${it.value}" }
                beobachtet += "${if (entry.level.name == "WARN") "WARNING" else entry.level.name} ${entry.message} $felder"
            }
        }
        val rollen = mapOf(BrokerKernelRole.PROCESS to port<BrokerRoleHandler>())
        val bindung = BrokerIntakeBinding(
            INSTALLATION, ProcessDeclarations(emptyList()), InitializationRequest(), rollen,
        )
        val sender = object : MessagePublisher by port() {
            override fun verify(request: BrokerVerification) = BrokerVerdict.VERIFIED
        }
        return BrokerMessageIntake(bindung, port(), port(), uhr, beobachter, zustand).apply {
            if (bereit) {
                verifyBroker(sender, Durability.REQUIRED)
                startWorkers()
            }
        }
    }

    /** Eigene und fremde Arbeit je mit zulässigem und unzulässigem Geltungsraum. */
    private fun arbeiten(eigene: BackgroundWork): List<Aufruf<BackgroundWorkPort>> =
        paare(eigene, BackgroundWork.CLEANUP) { arbeit, raum -> { it.runDue(arbeit, raum) } }

    private fun iamArbeiten(): List<Aufruf<IamBackgroundWorkPort>> =
        paare(IamBackgroundWork.PROVISIONING_ORDER, IamBackgroundWork.SOURCE_RUN) { arbeit, raum ->
            { it.runDue(arbeit, raum) }
        }

    private fun <W : Enum<W>, P> paare(
        eigene: W, fremde: W, ruf: (W, WorkScope) -> (P) -> Any?,
    ): List<Aufruf<P>> = listOf(eigene, fremde).flatMap { arbeit ->
        raeume.map { (raum, feld) ->
            val zulaessig = arbeit == eigene && raum != WorkScope.Installation
            Aufruf(
                "runDue", "$arbeit in $raum", "operation=$arbeit$feld",
                if (zulaessig) null else ErrorCode.SCHEMA_VALIDATION_FAILED,
                ohneWecker.takeIf { arbeit == BackgroundWork.PROCESS_WAKE && raum is WorkScope.Tenant },
                ruf = ruf(arbeit, raum),
            )
        }
    }

    private val raeume = listOf(
        WorkScope.Tenant(tenant) to " tenant_id=$TENANT", WorkScope.AllTenants to "",
        WorkScope.Installation to " scope=installation",
    )

    /**
     * Gültiger Kontext, fehlender Mandant und je eine Angabe außerhalb ihrer Form. Im Log steht allein ein Mandant in
     * seiner Form.
     */
    private val kontexte = listOf(
        Triple("gültig", kontext, null),
        Triple("ohne Mandant", kontext.copy(tenantId = null), ErrorCode.TENANT_CONTEXT_MISSING),
        Triple("Mandant ohne Form", kontext.copy(tenantId = "kein Mandant"), ErrorCode.TENANT_UNKNOWN),
        Triple("Korrelation ohne Form", kontext.copy(correlationId = OHNE_FORM), ErrorCode.SCHEMA_VALIDATION_FAILED),
    )

    private fun <P> befehl(
        port: String, operation: String, log: String = "$port.$operation", ruf: (P, SecurityContext) -> Any?,
    ): List<Aufruf<P>> = kontexte.map { (name, angabe, code) ->
        val feld = if (angabe.tenantId == TENANT) " tenant_id=$TENANT" else ""
        Aufruf(operation, name, "operation=$log$feld", code) { ruf(it, angabe) }
    }

    private fun objektbefehle(): List<Aufruf<ObjectCommandPort>> {
        val port = "ObjectCommandPort"
        return befehl<ObjectCommandPort>(port, "create") { p, k ->
            p.create(k, ObjectCreation("c1", "person", emptyMap()))
        } + befehl(port, "update") { p, k ->
            p.update(k, ObjectUpdate("c1", "person", id, 1, emptyMap()))
        } + befehl(port, "delete") { p, k ->
            p.delete(k, ObjectDeletion("c1", "person", id, 1))
        } + befehl(port, "createRelation") { p, k ->
            p.createRelation(k, RelationCreation("c1", "member_of", id, id))
        } + befehl(port, "deleteRelation") { p, k ->
            p.deleteRelation(k, RelationDeletion("c1", "member_of", id, 1))
        } + objektformen()
    }

    /** Je Formprüfung eines Objektbefehls eine Eingabe, die allein an ihr scheitert. */
    private fun objektformen(): List<Aufruf<ObjectCommandPort>> {
        val merkmale = mapOf(OHNE_FORM to ObjectValue.DateTime(Instant.EPOCH))
        val hinzu = listOf(RelationAddition(OHNE_FORM, id))
        val weg = listOf(RelationToRemove(OHNE_FORM, id, 1))
        val anlage = ObjectCreation("c1", "person", emptyMap())
        val aenderung = ObjectUpdate("c1", "person", id, 1, emptyMap())
        val loeschung = ObjectDeletion("c1", "person", id, 1)
        val beziehung = RelationCreation("c1", "member_of", id, id)
        val trennung = RelationDeletion("c1", "member_of", id, 1)
        return listOf<Triple<String, String, (ObjectCommandPort) -> Any?>>(
            Triple("create", "commandId") { it.create(kontext, anlage.copy(commandId = OHNE_FORM)) },
            Triple("create", "typeId") { it.create(kontext, anlage.copy(typeId = OHNE_FORM)) },
            Triple("create", "Merkmal") { it.create(kontext, anlage.copy(properties = merkmale)) },
            Triple("create", "Relationstyp") { it.create(kontext, anlage.copy(relations = hinzu)) },
            Triple("update", "commandId") { it.update(kontext, aenderung.copy(commandId = OHNE_FORM)) },
            Triple("update", "typeId") { it.update(kontext, aenderung.copy(typeId = OHNE_FORM)) },
            Triple("update", "Merkmal") { it.update(kontext, aenderung.copy(properties = merkmale)) },
            Triple("update", "neuer Relationstyp") { it.update(kontext, aenderung.copy(addRelations = hinzu)) },
            Triple("update", "entfernter Relationstyp") { it.update(kontext, aenderung.copy(removeRelations = weg)) },
            Triple("delete", "commandId") { it.delete(kontext, loeschung.copy(commandId = OHNE_FORM)) },
            Triple("delete", "typeId") { it.delete(kontext, loeschung.copy(typeId = OHNE_FORM)) },
            Triple("createRelation", "commandId") { it.createRelation(kontext, beziehung.copy(commandId = OHNE_FORM)) },
            Triple("createRelation", "Relationstyp") {
                it.createRelation(kontext, beziehung.copy(relationTypeId = OHNE_FORM))
            },
            Triple("deleteRelation", "commandId") { it.deleteRelation(kontext, trennung.copy(commandId = OHNE_FORM)) },
            Triple("deleteRelation", "Relationstyp") {
                it.deleteRelation(kontext, trennung.copy(relationTypeId = OHNE_FORM))
            },
        ).map { (operation, angabe, ruf) ->
            Aufruf(
                operation, "$angabe ohne Form", "operation=ObjectCommandPort.$operation tenant_id=$TENANT",
                ErrorCode.SCHEMA_VALIDATION_FAILED, ruf = ruf,
            )
        }
    }

    private fun modulanlage(): List<Aufruf<BoundObjectCreator>> {
        val feld = "operation=IdentityPort.create tenant_id=$TENANT"
        val code = ErrorCode.SCHEMA_VALIDATION_FAILED
        return befehl<BoundObjectCreator>("", "create", log = "IdentityPort.create") { p, k ->
            p.create(k, "c1", emptyMap())
        } + Aufruf("create", "commandId ohne Form", feld, code) { it.create(kontext, OHNE_FORM, emptyMap()) } +
            Aufruf("create", "Merkmal ohne Form", feld, code) {
                it.create(kontext, "c1", mapOf(OHNE_FORM to ObjectValue.DateTime(Instant.EPOCH)))
            }
    }

    private fun regelbefehle(): List<Aufruf<RuleCatalogPort>> = befehl<RuleCatalogPort>(
        "RuleCatalogPort", "submit",
    ) { p, k ->
        val freigabe = PackageApproval(
            INSTALLATION, TransactionScope.Tenant(tenant), "paket", "1.0.0", "0".repeat(64), "1", null, null,
        )
        p.submit(k, byteArrayOf(1), freigabe)
    } + befehl("RuleCatalogPort", "activate") { p, k -> p.activate(k, "paket", "1.0.0", "0".repeat(64)) } + listOf(
        Aufruf("submit", "Freigabe ohne Form", "operation=RuleCatalogPort.submit tenant_id=$TENANT") {
            val freigabe = PackageApproval(
                INSTALLATION, TransactionScope.Tenant(tenant), OHNE_FORM, OHNE_FORM, OHNE_FORM, OHNE_FORM, null, null,
            )
            it.submit(kontext, byteArrayOf(), freigabe)
        },
        Aufruf("activate", "Paket ohne Form", "operation=RuleCatalogPort.activate tenant_id=$TENANT") {
            it.activate(kontext, OHNE_FORM, OHNE_FORM, OHNE_FORM)
        },
    )

    private fun rueckfuehrung(): List<Aufruf<ReidentificationPort>> {
        val port = "ReidentificationPort"
        val merkmale = Leseprobe(listOf("phone"))
        val grund = ReidentificationPurpose.SECURITY_INCIDENT
        return befehl<ReidentificationPort>(port, "request") { p, k ->
            p.request(k, "person", id, listOf("phone"), grund, "c1")
        } + befehl(port, "read") { p, k -> p.read(k, id) } + befehl(port, "decide") { p, k ->
            p.decide(k, id, GrantDecision.APPROVE, "c1")
        } + befehl(port, "execute") { p, k -> p.execute(k, id) } + Aufruf(
            "request", "Merkmale als Leseprobe", "operation=ReidentificationPort.request tenant_id=$TENANT",
            liste = merkmale,
        ) { it.request(kontext, "person", id, merkmale, grund, "c1") } + rueckfuehrungsformen()
    }

    /** Je Formprüfung der Rückführung eine Eingabe; sie steht erst hinter der Auflösung des Principals. */
    private fun rueckfuehrungsformen(): List<Aufruf<ReidentificationPort>> {
        val grund = ReidentificationPurpose.SECURITY_INCIDENT
        return listOf<Triple<String, String, (ReidentificationPort) -> Any?>>(
            Triple("request", "commandId") { it.request(kontext, "person", id, listOf("phone"), grund, OHNE_FORM) },
            Triple("request", "typeId") { it.request(kontext, OHNE_FORM, id, listOf("phone"), grund, "c1") },
            Triple("request", "Merkmal") { it.request(kontext, "person", id, listOf(OHNE_FORM), grund, "c1") },
            Triple("decide", "commandId") { it.decide(kontext, id, GrantDecision.APPROVE, OHNE_FORM) },
        ).map { (operation, angabe, ruf) ->
            Aufruf(operation, "$angabe ohne Form", "operation=ReidentificationPort.$operation tenant_id=$TENANT", ruf = ruf)
        }
    }

    private fun bindungen(): List<Aufruf<OperatorBindingPort>> {
        val feld = "operation=applyOperatorBindings tenant_id=$TENANT"
        val liste = Leseprobe(listOf(bindung))
        val entfernt = Leseprobe(listOf("ziel-2"))
        return listOf(
            Aufruf("apply", "Bindungen als Leseprobe", feld, liste = liste) { it.apply(tenant, liste, emptyList(), null) },
            Aufruf("apply", "entfernte als Leseprobe", feld, liste = entfernt) {
                it.apply(tenant, listOf(bindung), entfernt, null)
            },
            Aufruf("apply", "entfernte Kennung ohne Form", feld) {
                it.apply(tenant, listOf(bindung), listOf(OHNE_FORM), null)
            },
            Aufruf("apply", "doppelte Bindung", feld) { it.apply(tenant, listOf(bindung, bindung), emptyList(), null) },
        )
    }

    private fun uebergaben() = listOf(
        TransactionScope.Tenant(tenant) to "tenant_id=$TENANT", TransactionScope.Installation to "scope=installation",
    ).map { (raum, feld) ->
        Aufruf<AllowlistPort>("apply", "$raum", "operation=applyAllowlist $feld") { it.apply(raum, emptyList()) }
    }

    private fun nachrichten(): List<Aufruf<MessageIntakePort>> {
        val feld = "operation=MessageIntakePort.receive"
        val rolle = "blf_${INSTALLATION}_process"
        val lesbar = nachricht("ObjectChanged.v2")
        return listOf(
            Aufruf("receive", "lesbare Nachricht", feld) { it.receive(rolle, lesbar) },
            Aufruf("receive", "unbekannter Typ", feld) { it.receive(rolle, nachricht("Unbekannt.v1")) },
            Aufruf("receive", "ohne Kopffelder", feld) {
                it.receive(rolle, InboundMessage("ObjectChanged.v2", emptyMap(), byteArrayOf()))
            },
            Aufruf("receive", "fremdes Abonnement", feld, antwort = IntakeResult.RETRY) { it.receive("fremd", lesbar) },
        )
    }

    private fun nachricht(typ: String) =
        InboundMessage(typ, mapOf("messageId" to id.toString(), "tenantId" to TENANT), "{}".toByteArray())

    private fun schritt() = listOf(
        Aufruf<ProcessStepPort>("advance", "Instanz", "operation=ProcessStepPort.advance tenant_id=$TENANT") {
            it.advance(ProcessExecutionRef(tenant, id, "korrelation"))
        },
    )

    private fun sammelarbeit(ohneKennung: Boolean): List<Aufruf<BackgroundWorkPort>> =
        listOf(BackgroundWork.ISSUER_REJECTION_SUMMARY, BackgroundWork.CLEANUP).flatMap { arbeit ->
            raeume.map { (raum, feld) ->
                val gueltig = arbeit == BackgroundWork.ISSUER_REJECTION_SUMMARY && raum == WorkScope.Installation
                val code = when {
                    ohneKennung -> ErrorCode.INSTALLATION_CONFIGURATION_INVALID
                    gueltig -> null
                    else -> ErrorCode.SCHEMA_VALIDATION_FAILED
                }
                Aufruf("runDue", "$arbeit in $raum", "operation=$arbeit$feld", code) { it.runDue(arbeit, raum) }
            }
        }

    private fun abweisung(code: ErrorCode?) = listOf(
        Aufruf<IssuerRejectionPort>(
            "record", "Aussteller", "operation=IssuerRejectionPort.record scope=installation", code,
        ) { it.record("https://issuer.example", "person", tenant, "korrelation") },
    )

    private val prozessarbeiten = listOf(
        BackgroundWork.PROCESS_STEP, BackgroundWork.PROCESS_WAKE, BackgroundWork.PROCESS_ABORT,
        BackgroundWork.PROCESS_CLEANUP,
    )

    private val laeufeLesend = listOf<Aufruf<PseudonymizationRunPort>>(
        Aufruf("list", "gültig", "") { it.list(kontext, null, null) },
        Aufruf("read", "gültig", "") { it.read(kontext, id) },
    )

    val alle: List<Umsetzung<*>> = listOf(
        Umsetzung(
            ObjectComponent::class.java, ObjectCommandPort::class.java, bau = { objekte(it) },
            aufrufe = ::objektbefehle,
        ),
        Umsetzung(
            ObjectComponent::class.java, BoundObjectCreator::class.java, bau = { bereit ->
                lateinit var anlage: BoundObjectCreator
                objekte(bereit, listOf(ModuleObjectCreation("person", "IdentityPort.create") { anlage = it }))
                anlage
            },
            aufrufe = ::modulanlage,
        ),
        Umsetzung(
            RulePackageCatalog::class.java, RuleCatalogPort::class.java, bau = { bereit ->
                val liste = TenantAllowlist(port(), port(), port(), port(), uhr, INSTALLATION, { bereit })
                RulePackageCatalog(
                    port(), port(), port(), port(), emptyList(), null, uhr, INSTALLATION, liste, port(),
                )
            },
            aufrufe = ::regelbefehle,
        ),
        Umsetzung(
            TenantAllowlist::class.java, AllowlistPort::class.java,
            bau = { bereit -> TenantAllowlist(port(), port(), port(), port(), uhr, INSTALLATION, { bereit }) },
            aufrufe = ::uebergaben,
        ),
        Umsetzung(
            AdoptOperatorBindings::class.java, OperatorBindingPort::class.java, bau = { betreiber(it) },
            aufrufe = ::bindungen,
        ),
        Umsetzung(
            BrokerMessageIntake::class.java, MessageIntakePort::class.java, bau = { eingang(it) },
            aufrufe = ::nachrichten,
        ),
        Umsetzung(
            EventProcessing::class.java, BackgroundWorkPort::class.java, bau = { bereit ->
                EventProcessing(port(), port(), port(), port(), port(), uhr, { bereit }, false, null)
            },
        ) { arbeiten(BackgroundWork.EVENT_PROCESSING) },
        Umsetzung(
            RecalculationCatchup::class.java, BackgroundWorkPort::class.java, bau = { bereit ->
                val planung = RecalculationScheduler(regeln(), port(), uhr)
                RecalculationCatchup(
                    port(), port(), port(), port(), port(), port(), planung, uhr, { bereit }, Duration.ofDays(1),
                )
            },
        ) { arbeiten(BackgroundWork.RECALCULATION_CATCHUP) },
        Umsetzung(
            RuleActivationWork::class.java, BackgroundWorkPort::class.java, bau = { bereit ->
                RuleActivationWork(
                    port(), port(), port(), port(), { _, _, _, _ -> null }, uhr, port(), { bereit }, port(),
                )
            },
        ) { arbeiten(BackgroundWork.RULE_ACTIVATION) },
        Umsetzung(
            RecalculationRunner::class.java, BackgroundWorkPort::class.java, bau = { runner(it) },
        ) { arbeiten(BackgroundWork.RECALCULATION) },
        Umsetzung(
            RecalculationRunner::class.java, BackgroundWorkPort::class.java, name = "RecalculationRunner/gebunden",
            bau = { bereit -> runner(true).admittedWhen { bereit } },
        ) { arbeiten(BackgroundWork.RECALCULATION) },
        Umsetzung(
            ProcessKernel::class.java, BackgroundWorkPort::class.java, bau = { kern(it) },
        ) { prozessarbeiten.flatMap(::arbeiten) },
        Umsetzung(ProcessKernel::class.java, ProcessStepPort::class.java, bau = { kern(it) }, aufrufe = ::schritt),
        Umsetzung(
            IssuerRejections::class.java, BackgroundWorkPort::class.java, bau = { abweisungen(it) },
        ) { sammelarbeit(ohneKennung = false) },
        Umsetzung(
            IssuerRejections::class.java, BackgroundWorkPort::class.java, name = "IssuerRejections/Arbeit ohne Kennung",
            bau = { abweisungen(it, installation = null) },
        ) { sammelarbeit(ohneKennung = true) },
        Umsetzung(
            IssuerRejections::class.java, IssuerRejectionPort::class.java, bau = { abweisungen(it) },
        ) { abweisung(null) },
        Umsetzung(
            IssuerRejections::class.java, IssuerRejectionPort::class.java, name = "IssuerRejections/Port ohne Kennung",
            bau = { abweisungen(it, installation = null) },
        ) { abweisung(ErrorCode.INSTALLATION_CONFIGURATION_INVALID) },
        Umsetzung(
            PseudonymKeyWork::class.java, BackgroundWorkPort::class.java, bau = { bereit ->
                PseudonymKeyWork(port(), port(), port(), port(), emptyList(), port(), port(), uhr, { bereit })
            },
        ) { arbeiten(BackgroundWork.PSEUDONYMIZATION_RUN) },
        Umsetzung(
            DefaultReidentification::class.java, ReidentificationPort::class.java, bau = { bereit ->
                DefaultReidentification(
                    port(), port(), port(), null, port(), port(), uhr, port(), port(), port(), port(), null,
                    { bereit }, CorrelationIdForm(), null,
                )
            },
            aufrufe = ::rueckfuehrung,
        ),
        Umsetzung(
            DefaultPseudonymizationRuns::class.java, PseudonymizationRunPort::class.java, bau = { bereit ->
                DefaultPseudonymizationRuns(
                    port(), port(), port(), port(), uhr, port(), port(), { bereit }, CorrelationIdForm(),
                )
            },
            lesend = laeufeLesend,
        ) {
            befehl<PseudonymizationRunPort>("PseudonymizationRunPort", "resume") { p, k -> p.resume(k, id, "c1") } + Aufruf(
                "resume", "commandId ohne Form", "operation=PseudonymizationRunPort.resume tenant_id=$TENANT",
            ) { it.resume(kontext, id, OHNE_FORM) }
        },
        Umsetzung(
            OrderProcessor::class.java, IamBackgroundWorkPort::class.java, mitBereitschaft = false,
            bau = { auftraege() }, aufrufe = ::iamArbeiten,
        ),
        Umsetzung(
            OrderProcessor::class.java, IamBackgroundWorkPort::class.java, name = "OrderProcessor/gebunden",
            bau = { bereit -> auftraege().admittedWhen { bereit } }, aufrufe = ::iamArbeiten,
        ),
    )

    /** Angaben zum Handelnden: fehlend, mit Principal und ohne; nur die letzte löst die Warnung aus. */
    val handelnde = listOf(null, Actor("https://issuer.example", "person"), Actor("system", "nicht-uebernehmen"))
    val ohnePrincipal = handelnde.last()
}
