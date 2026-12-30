package io.github.pt9912.openiam.iam.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.pt9912.openiam.blf.api.Actor;
import io.github.pt9912.openiam.blf.api.BindingKind;
import io.github.pt9912.openiam.blf.api.OperatorBinding;
import io.github.pt9912.openiam.blf.api.OperatorBindingPort;
import io.github.pt9912.openiam.blf.api.PermittedTenants;
import io.github.pt9912.openiam.blf.api.SecurityContext;
import io.github.pt9912.openiam.blf.api.TenantId;
import io.github.pt9912.openiam.blf.api.Transaction;
import io.github.pt9912.openiam.blf.api.TransactionScope;
import io.github.pt9912.openiam.blf.api.TypedValue;
import java.io.File;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Proxy;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Stream;
import kotlin.coroutines.Continuation;
import kotlin.jvm.JvmInline;
import org.junit.jupiter.api.Test;

/**
 * Ein Java-Aufrufer ruft jede Operation der Ports von {@code open-iam-api} und
 * {@code OperatorBindingPort} über einen aufzeichnenden Proxy auf und bildet die Parameter mit {@code new} und
 * {@code Set.of}, darunter {@code new TenantId("t1")} und {@code new PermittedTenants.Only(...)}. Eine Operation, die
 * ein Aufrufer nur mit Kotlin-Mitteln erreicht ({@code suspend}, eine {@code @JvmInline} Value Class), übersetzt hier
 * nicht, und eine Operation, die der Aufrufer nicht erreicht, fehlt in der Menge der aufgezeichneten Aufrufe. Eine
 * Operation zählt mit Name und Parametertypen, eine Überladung also einzeln. Dieselbe Probe läuft für die Verträge
 * {@code DormancyRecorder}, {@code AssignmentRevision}, {@code MatchAttributeDirectory},
 * {@code MultiUserTargetPermissions} und {@code UnapprovedAssignments}; sie belegt dort den Parametertyp und
 * {@code suspend}. Die Spezifikation sagt die Java-Nutzbarkeit den Ports zu (SPEC-104) und für einen Vertrag nur diese
 * beiden Punkte.
 *
 * <p>Die Operationen der öffentlichen Interfaces von {@code open-iam-api} tragen keine Voreinstellungen.
 * Dreizehn Ports ohne Teil-Interface tragen höchstens elf Operationen. {@code SourcePort} besteht allein aus
 * drei Teilen. Nicht in der Probe mit Proxy: {@code IdentitySource}, {@code TargetReferencePort} und
 * {@code IamBackgroundWorkPort}. Value Class und {@code suspend} prüft ein Fall über jedes öffentliche Interface
 * des Moduls per Reflection, mit Gegenprobe je Merkmal.
 *
 * <p>Grenze: Der Proxy prüft die Aufrufbarkeit, keine Wirkung; der Kontext trägt für alle Operationen denselben
 * Mandanten, auch für die der Mandantenverwaltung.
 */
class JavaCallersTest {
    private static final SecurityContext CONTEXT =
            new SecurityContext("p", "USER", "issuer", "t1", null, Set.of(), Instant.EPOCH, "corr");
    private static final UUID ID = UUID.randomUUID();

    private static <T> T recording(Class<T> port, Set<String> calls) {
        return port.cast(Proxy.newProxyInstance(port.getClassLoader(), new Class<?>[] {port}, (proxy, method, args) -> {
            calls.add(signature(method));
            return method.getReturnType() == boolean.class ? Boolean.FALSE : null;
        }));
    }

    private static String signature(Method method) {
        return method.getName() + Arrays.toString(method.getParameterTypes());
    }

    private static Set<String> declared(Class<?> port) {
        Set<String> names = new HashSet<>();
        for (Method method : port.getMethods()) {
            if (method.getName().contains("$")) {
                continue; // synthetische Hilfsmethode einer Voreinstellung, keine Operation
            }
            names.add(signature(method));
        }
        return names;
    }

    /** @spec JAV-01 */
    @Test
    void tenantAdministrationPort() {
        Set<String> calls = new HashSet<>();
        TenantAdministrationPort port = recording(TenantAdministrationPort.class, calls);
        port.transition(CONTEXT, "t2", TenantTransitions.CREATE);
        port.suspendOwn(CONTEXT);
        port.get(CONTEXT, "t2");
        port.list(CONTEXT, PermittedTenants.All.INSTANCE, null, null);
        port.list(CONTEXT, new PermittedTenants.Only(Set.of(new TenantId("t1"))), null, null);
        assertEquals(declared(TenantAdministrationPort.class), calls);
    }

    /** @spec JAV-01 */
    @Test
    void identityPort() {
        Set<String> calls = new HashSet<>();
        IdentityPort port = recording(IdentityPort.class, calls);
        port.create(CONTEXT, new IdentityCreation("c1", IdentityKind.PERSON, Map.of(), null, null, null, null, null));
        port.assignResponsible(CONTEXT, ID, ID, 1L, "c2");
        port.serviceIdentities(CONTEXT, ServiceIdentityFilter.ALL, null, null);
        port.responsibilityLosses(CONTEXT, null, null, null);
        port.exitDue(CONTEXT, null, null);
        assertEquals(declared(IdentityPort.class), calls);
    }

    /** @spec JAV-01 */
    @Test
    void organisationPort() {
        Set<String> calls = new HashSet<>();
        OrganisationPort port = recording(OrganisationPort.class, calls);
        port.createUnit(CONTEXT, "c1", "Einheit", null);
        port.renameUnit(CONTEXT, "c2", ID, "Neu", 1L);
        port.moveUnit(CONTEXT, "c3", ID, null, 1L);
        port.deleteUnit(CONTEXT, "c4", ID, 1L);
        port.setUnit(CONTEXT, "c5", ID, null, 1L);
        port.setManager(CONTEXT, "c6", ID, null, 1L);
        port.get(CONTEXT, ID);
        port.units(CONTEXT, null, null);
        port.identitiesWithoutManager(CONTEXT, null, null);
        assertEquals(declared(OrganisationPort.class), calls);
    }

    /** @spec JAV-01 */
    @Test
    void identityLifecyclePort() {
        Set<String> calls = new HashSet<>();
        IdentityLifecyclePort port = recording(IdentityLifecyclePort.class, calls);
        port.execute(CONTEXT, ID, new LifecycleCommand(LifecycleTransitions.SET_EXIT_DATE, "c1", 1L, null, null,
                LocalDate.of(2026, 12, 31)));
        port.get(CONTEXT, ID);
        assertEquals(declared(IdentityLifecyclePort.class), calls);
    }

    /** @spec JAV-01 */
    @Test
    void dormancyPort() {
        Set<String> calls = new HashSet<>();
        DormancyPort port = recording(DormancyPort.class, calls);
        port.list(CONTEXT, ID, null, null);
        port.confirm(CONTEXT, ID, List.of(new DormancyConfirmation(ID, 1L)), "c1");
        assertEquals(declared(DormancyPort.class), calls);
    }

    /** @spec JAV-01 */
    @Test
    void principalLinkPort() {
        Set<String> calls = new HashSet<>();
        PrincipalLinkPort port = recording(PrincipalLinkPort.class, calls);
        PrincipalLinkEntry link = new PrincipalLinkEntry(PrincipalLinkOp.LINK, "iss", "pid", null, ID, null);
        port.change(CONTEXT, "c1", link);
        port.requestChange(CONTEXT, "c2", List.of(link));
        port.approveChange(CONTEXT, "c3", ID, 1L);
        port.rejectChange(CONTEXT, "c4", ID, 1L);
        port.withdrawChange(CONTEXT, "c5", ID, 1L);
        port.get(CONTEXT, ID);
        port.list(CONTEXT, null, null, null);
        port.listRequests(CONTEXT, PrincipalChangeState.OPEN, null, null);
        assertEquals(declared(PrincipalLinkPort.class), calls);
    }

    /** @spec JAV-01 */
    @Test
    void principalBootstrapPort() {
        Set<String> calls = new HashSet<>();
        PrincipalBootstrapPort port = recording(PrincipalBootstrapPort.class, calls);
        port.open(new TenantId("t1"), "o1", Instant.EPOCH);
        port.close(new TenantId("t1"));
        assertEquals(declared(PrincipalBootstrapPort.class), calls);
    }

    /** @spec JAV-01 */
    @Test
    void operatorBindingPort() {
        Set<String> calls = new HashSet<>();
        OperatorBindingPort port = recording(OperatorBindingPort.class, calls);
        OperatorBinding binding = new OperatorBinding(new TenantId("t1"), "b1", BindingKind.SOURCE, "csv", null,
                "/data/in.csv", List.of(), List.of(), null, List.of(), null, null, null);
        port.apply(new TenantId("t1"), List.of(binding), List.of("b0"), new Actor("iss", "pid"));
        assertEquals(declared(OperatorBindingPort.class), calls);
    }

    /**
     * Gleiche Werte sind gleich und haben gleiche Hashwerte, verschiedene Werte sind verschieden. Die Klasse ist final,
     * ein {@code null} aus Java endet mit einer Ausnahme, und {@code isValid} nimmt die Zeichen {@code [A-Za-z0-9_-]}
     * mit einer Länge von 1 bis 64 an und weist ein Leerzeichen, ein anderes Zeichen, die Länge 0 und die Länge 65 ab.
     * Nicht geprüft: welche Ausnahme das {@code null} und eine ungültige Form im Konstruktor auslösen. Die Spezifikation
     * nennt dort keine Art, und das Ist ist die Festlegung: Eine Ausnahme genügt.
     *
     * @spec SPEC-300 Nr. 2 b) TenantId als finale Klasse mit Wertgleichheit, ein null aus Java ist ein Programmfehler
     * @spec SPEC-301 Nr. 1 a) Bezeichner aus A-Za-z0-9_- mit 1 bis 64 Zeichen, ein Leerzeichen gehört nicht dazu
     */
    @Test
    void tenantIdIsAClassWithValueEquality() {
        assertEquals(new TenantId("t1"), new TenantId("t1"));
        assertEquals(new TenantId("t1").hashCode(), new TenantId("t1").hashCode());
        assertEquals("t1", new TenantId("t1").getValue());
        assertNotEquals(new TenantId("t1"), new TenantId("t2"));
        assertTrue(java.lang.reflect.Modifier.isFinal(TenantId.class.getModifiers()));
        assertThrows(RuntimeException.class, () -> new TenantId(null));
        assertTrue(TenantId.isValid("a"));
        assertTrue(TenantId.isValid("a".repeat(64)));
        assertTrue(TenantId.isValid("Az09_-"));
        assertFalse(TenantId.isValid(""));
        assertFalse(TenantId.isValid("a".repeat(65)));
        assertFalse(TenantId.isValid("a b"));
        assertFalse(TenantId.isValid("a.b"));
    }

    /** @spec JAV-01 */
    @Test
    void sourcePort() {
        Set<String> calls = new HashSet<>();
        SourcePort port = recording(SourcePort.class, calls);
        SourceConfigurationContent content = new SourceConfigurationContent("b1",
                List.of(new SourceColumn("mail", "email", true)), "email", null, null, null, null, null, null, null,
                null, null, null, null);
        port.propose(CONTEXT, "c1", null, content);
        port.change(CONTEXT, ID);
        port.approve(CONTEXT, ID, "digest", 1L, "c2");
        port.reject(CONTEXT, ID, "digest", 1L, "c3");
        port.withdraw(CONTEXT, ID, 1L, "c4");
        port.remove(CONTEXT, ID, 1L, "c5");
        port.sources(CONTEXT, null, null);
        port.requestRun(CONTEXT, ID, "c6");
        port.probe(CONTEXT, ID, "c7");
        port.runs(CONTEXT, ID, null, null);
        port.report(CONTEXT, ID, null, null);
        port.heldValues(CONTEXT, ID, null, null);
        port.release(CONTEXT, ID, 1L, "c8");
        port.unlink(CONTEXT, ID, ID, 1L, "c9");
        port.liftBlock(CONTEXT, ID, "c10");
        port.blocks(CONTEXT, null, null);
        assertEquals(declared(SourcePort.class), calls);
    }

    private static final Transaction TX = () -> TransactionScope.Installation.INSTANCE;
    private static final TenantId TENANT = new TenantId("t1");
    private static final Actor ACTOR = new Actor("iss", "pid");
    private static final List<ApprovalStage> STAGES = List.of(new ApprovalStage(ApprovalStageKind.OWNERS, 1, null));

    /** @spec JAV-01 */
    @Test
    void roleCatalogPort() {
        Set<String> calls = new HashSet<>();
        RoleCatalogPort port = recording(RoleCatalogPort.class, calls);
        RoleDefinitionInput definition = new RoleDefinitionInput("r", "d", List.of("p"), List.of(ACTOR), null, null,
                null, null, Map.of());
        port.propose(CONTEXT, null, ChangeKind.CREATE, definition, null, "c1");
        port.decide(CONTEXT, ID, ApprovalDecision.APPROVE, 1L, "c2");
        port.withdraw(CONTEXT, ID, 1L, "c3");
        port.change(CONTEXT, ID);
        port.get(CONTEXT, ID);
        port.list(CONTEXT, null, null);
        assertEquals(declared(RoleCatalogPort.class), calls);
    }

    /** @spec JAV-01 */
    @Test
    void roleAssignmentPort() {
        Set<String> calls = new HashSet<>();
        RoleAssignmentPort port = recording(RoleAssignmentPort.class, calls);
        port.assign(CONTEXT, ID, ID, null, Instant.EPOCH, "c1");
        port.revoke(CONTEXT, ID, ID, 1L, "c2");
        port.assignments(CONTEXT, ID, null, null);
        assertEquals(declared(RoleAssignmentPort.class), calls);
    }

    /** @spec JAV-01 */
    @Test
    void accessOfferPort() {
        Set<String> calls = new HashSet<>();
        AccessOfferPort port = recording(AccessOfferPort.class, calls);
        AccessOfferDefinitionInput definition = new AccessOfferDefinitionInput("n", "d", "rel", true, STAGES,
                null, null, "resp", null, Map.of("x_a", new TypedValue.Text("v")));
        port.propose(CONTEXT, null, ChangeKind.CREATE, definition, null, "c1");
        port.decide(CONTEXT, ID, ApprovalDecision.REJECT, 1L, "c2");
        port.withdraw(CONTEXT, ID, 1L, "c3");
        port.get(CONTEXT, ID);
        port.list(CONTEXT, null, null);
        assertEquals(declared(AccessOfferPort.class), calls);
    }

    /** @spec JAV-01 */
    @Test
    void accessGrantPort() {
        Set<String> calls = new HashSet<>();
        AccessGrantPort port = recording(AccessGrantPort.class, calls);
        port.revoke(CONTEXT, ID, 1L, "c1");
        assertEquals(declared(AccessGrantPort.class), calls);
    }

    /** @spec JAV-01 */
    @Test
    void accessRequestPort() {
        Set<String> calls = new HashSet<>();
        AccessRequestPort port = recording(AccessRequestPort.class, calls);
        port.submit(CONTEXT, new AccessRequestSubmission(AccessRequestKind.ASSIGN, ID, ID, null, null, "why", null,
                null), "c1");
        port.decide(CONTEXT, ID, ApprovalDecision.APPROVE, null, null, 1L, "c2");
        port.withdraw(CONTEXT, ID, 1L, "c3");
        port.get(CONTEXT, ID);
        port.list(CONTEXT, null, null, null);
        port.catalog(CONTEXT, ID, "s", List.of(new CatalogFilter("x_a", new TypedValue.Text("v"))), null, null);
        port.catalogTargets(CONTEXT, ID, ID, null, null, null);
        AccessBundle bundle = new AccessBundle(ID, "why", List.of(new BundleItem(ID, null, null, null, null)));
        port.previewBundle(CONTEXT, bundle);
        port.submitBundle(CONTEXT, bundle, "c4");
        port.withdrawBundle(CONTEXT, ID, "c5");
        assertEquals(declared(AccessRequestPort.class), calls);
    }

    /** @spec JAV-01 */
    @Test
    void sodExceptionPort() {
        Set<String> calls = new HashSet<>();
        SodExceptionPort port = recording(SodExceptionPort.class, calls);
        port.approve(CONTEXT, ID, "pkg", "rule", "why", Instant.EPOCH, "c1");
        port.conflicts(CONTEXT, null, null);
        assertEquals(declared(SodExceptionPort.class), calls);
    }

    /** @spec JAV-01 */
    @Test
    void recertificationPort() {
        Set<String> calls = new HashSet<>();
        RecertificationPort port = recording(RecertificationPort.class, calls);
        port.create(CONTEXT, new CampaignDefinition(List.of(ID), null, null, List.of(ACTOR), Instant.EPOCH, false),
                "c1");
        port.start(CONTEXT, ID, 1L, "c2");
        port.previewStart(CONTEXT, ID, null, null);
        port.decideStart(CONTEXT, ID, ApprovalDecision.APPROVE, "digest", 1L, "c3");
        port.withdrawStart(CONTEXT, ID, 1L, "c4");
        port.decide(CONTEXT, ID, ID, RecertificationDecision.CONFIRM, null, 1L, "c5");
        port.get(CONTEXT, ID);
        port.report(CONTEXT, ID, null, null);
        assertEquals(declared(RecertificationPort.class), calls);
    }

    /** @spec JAV-01 */
    @Test
    void deputyPort() {
        Set<String> calls = new HashSet<>();
        DeputyPort port = recording(DeputyPort.class, calls);
        port.appoint(CONTEXT, ID, ID, null, Instant.EPOCH, "c1");
        port.end(CONTEXT, ID, 1L, "c2");
        port.get(CONTEXT, ID);
        port.list(CONTEXT, ID, null, null);
        assertEquals(declared(DeputyPort.class), calls);
    }

    /** @spec JAV-01 */
    @Test
    void accessReportPort() {
        Set<String> calls = new HashSet<>();
        AccessReportPort port = recording(AccessReportPort.class, calls);
        port.byIdentity(CONTEXT, ID, null, null);
        port.byRole(CONTEXT, ID, null, null);
        port.byOffer(CONTEXT, ID, null, null);
        port.export(CONTEXT, new AccessReportFilter(ID, null, null));
        assertEquals(declared(AccessReportPort.class), calls);
    }

    /** @spec JAV-01 */
    @Test
    void provisioningOrderPort() {
        Set<String> calls = new HashSet<>();
        ProvisioningOrderPort port = recording(ProvisioningOrderPort.class, calls);
        port.read(CONTEXT, ID);
        port.list(CONTEXT, new OrderFilter("t", ProvisioningOrderState.QUARANTINED, null), null, null);
        port.decide(CONTEXT, ID, OrderDecision.RESUME, 1L, "c1");
        port.resumeTarget(CONTEXT, "t", "c2");
        port.releasableTargets(CONTEXT, ID);
        port.confirmAccountRelease(CONTEXT, ID, List.of("t"), "c3");
        assertEquals(declared(ProvisioningOrderPort.class), calls);
    }

    /** @spec JAV-01 */
    @Test
    void inventoryPort() {
        Set<String> calls = new HashSet<>();
        InventoryPort port = recording(InventoryPort.class, calls);
        List<AssignmentEntry> entries = List.of(new AssignmentEntry("ext", ID));
        port.request(CONTEXT, "t", "c1");
        port.report(CONTEXT, "t", null, null);
        port.previewAssignment(CONTEXT, "t", entries);
        port.assign(CONTEXT, "t", entries, "digest", "c2");
        port.exempt(CONTEXT, "t", "ext", "why", null, "c3");
        port.liftExemption(CONTEXT, ID, 1L, "c4");
        port.exemptions(CONTEXT, "t", null, null);
        assertEquals(declared(InventoryPort.class), calls);
    }

    /** @spec JAV-01 */
    @Test
    void targetMappingPort() {
        Set<String> calls = new HashSet<>();
        TargetMappingPort port = recording(TargetMappingPort.class, calls);
        TargetMapping mapping = new TargetMapping(1, Map.of(), List.of(), List.of(), List.of(), false);
        port.read(CONTEXT, "t");
        port.openChange(CONTEXT, "t");
        port.readDerivation(CONTEXT, "t", null, null);
        port.proposeMapping(CONTEXT, "t", mapping, 1L, "c1");
        port.approve(CONTEXT, ID, 1L, "c2");
        port.reject(CONTEXT, ID, 1L, "c3");
        port.withdraw(CONTEXT, ID, 1L, "c4");
        port.resumeDerivation(CONTEXT, ID, "c5");
        assertEquals(declared(TargetMappingPort.class), calls);
    }

    /** @spec JAV-01 */
    @Test
    void targetAdoptionPort() {
        Set<String> calls = new HashSet<>();
        TargetAdoptionPort port = recording(TargetAdoptionPort.class, calls);
        port.read(CONTEXT, "t");
        port.openChange(CONTEXT, "t");
        port.readDerivation(CONTEXT, "t", null, null);
        port.proposeAutomaticAdoption(CONTEXT, "t", 1L, "c1");
        port.disableAutomaticAdoption(CONTEXT, "t", "c2");
        port.approve(CONTEXT, ID, 1L, "c3");
        port.reject(CONTEXT, ID, 1L, "c4");
        port.withdraw(CONTEXT, ID, 1L, "c5");
        port.resumeDerivation(CONTEXT, ID, "c6");
        assertEquals(declared(TargetAdoptionPort.class), calls);
    }

    /** @spec SPEC-104 kein Parametertyp des Vertrags ist eine JvmInline Value Class, keine Operation ist suspend */
    @Test
    void dormancyRecorder() {
        Set<String> calls = new HashSet<>();
        DormancyRecorder recorder = recording(DormancyRecorder.class, calls);
        recorder.record(TX, TENANT, ID, DormantLinkKind.ROLE_OWNER, ID.toString(), ACTOR);
        recorder.remove(TX, TENANT, DormantLinkKind.ROLE_OWNER, ID.toString());
        assertEquals(declared(DormancyRecorder.class), calls);
    }

    /** @spec SPEC-104 kein Parametertyp des Vertrags ist eine JvmInline Value Class, keine Operation ist suspend */
    @Test
    void assignmentRevision() {
        Set<String> calls = new HashSet<>();
        AssignmentRevision revision = recording(AssignmentRevision.class, calls);
        revision.advance(TX, TENANT, List.of(ID));
        revision.lock(TX, TENANT, List.of(ID));
        assertEquals(declared(AssignmentRevision.class), calls);
    }

    /** @spec SPEC-104 kein Parametertyp des Vertrags ist eine JvmInline Value Class, keine Operation ist suspend */
    @Test
    void multiUserTargetPermissions() {
        Set<String> calls = new HashSet<>();
        MultiUserTargetPermissions contract = recording(MultiUserTargetPermissions.class, calls);
        contract.permissions(TX, TENANT, null);
        contract.serviceAccountIdentities(TX, TENANT, Set.of("p"));
        assertEquals(declared(MultiUserTargetPermissions.class), calls);
    }

    /** @spec SPEC-104 kein Parametertyp des Vertrags ist eine JvmInline Value Class, keine Operation ist suspend */
    @Test
    void unapprovedAssignments() {
        Set<String> calls = new HashSet<>();
        UnapprovedAssignments contract = recording(UnapprovedAssignments.class, calls);
        contract.exists(TX, TENANT, Set.of("p"), Set.of(ID));
        assertEquals(declared(UnapprovedAssignments.class), calls);
    }

    /** @spec SPEC-104 kein Parametertyp des Vertrags ist eine JvmInline Value Class, keine Operation ist suspend */
    @Test
    void matchAttributeDirectory() {
        Set<String> calls = new HashSet<>();
        MatchAttributeDirectory directory = recording(MatchAttributeDirectory.class, calls);
        directory.protection(TX, TENANT);
        assertEquals(declared(MatchAttributeDirectory.class), calls);
    }

    private static final List<Class<?>> NEW_PORTS = List.of(RoleCatalogPort.class, RoleAssignmentPort.class,
            AccessOfferPort.class, AccessGrantPort.class, AccessRequestPort.class, SodExceptionPort.class,
            RecertificationPort.class, DeputyPort.class, AccessReportPort.class, ProvisioningOrderPort.class,
            InventoryPort.class, TargetMappingPort.class, TargetAdoptionPort.class);

    /**
     * Die dreizehn Ports der Liste sind die Auswahl des Falls; keiner trägt ein Teil-Interface, die Zählung ist die der
     * Operationen, die das Interface selbst deklariert. Der Fall verlangt nur, dass die Liste von
     * {@code AccessRequestPort} nicht leer ist; für die übrigen Ports bleibt eine leere Liste grün. Eine Zahl für einen
     * einzelnen Port legt SPEC-181 nicht fest und der Fall nicht.
     *
     * @spec SPEC-181 höchstens elf Operationen je Interface, gezählt an dreizehn Ports ohne Teil-Interface
     */
    @Test
    void keinPortTraegtMehrAlsElfOperationen() {
        for (Class<?> port : NEW_PORTS) {
            assertTrue(declared(port).size() <= 11, port.getName() + ": " + declared(port).size());
        }
        assertFalse(declared(AccessRequestPort.class).isEmpty());
    }

    /**
     * Die Prüfung liest die im jeweiligen Interface oder in seiner Kotlin-Hilfsklasse deklarierten Methoden.
     * Außerhalb des Moduls geerbte Operationen erfasst sie nicht.
     *
     * @spec SPEC-301 Nr. 8 TenantAdministrationPort ohne Voreinstellung eines Parameters
     * @spec SPEC-301 Nr. 3 c) permitted von list ohne Voreinstellung
     * @spec SPEC-314 Nr. 8 die neun Ports nach Nr. 1 ohne Voreinstellung eines Parameters
     * @spec SPEC-341 Nr. 10 keine Voreinstellung eines Parameters an den Ports und Verträgen des Moduls
     */
    @Test
    void keineOperationTraegtEineVoreinstellung() throws Exception {
        List<Class<?>> interfaces = publicInterfaces();
        assertTrue(interfaces.containsAll(List.of(TenantAdministrationPort.class, IdentityPort.class,
                RoleAssignmentPort.class, SourcePortRuns.class, ApplySession.class)), interfaces.toString());
        for (Class<?> port : interfaces) {
            assertEquals(Set.of(), defaultMethods(port), port.getName());
        }
    }

    /** @spec SPEC-341 Nr. 10 Gegenprobe an einer Operation mit voreingestelltem Parameter */
    @Test
    void diePruefungErkenntEineVoreinstellung() {
        assertEquals(Set.of("take$default"), defaultMethods(GestellteVoreinstellung.class));
        assertEquals(Set.of("direct$default", "helper$default"), defaultMethods(GestellteTraeger.class));
    }

    /** Verschiedene Namen machen beide Fundorte unabhängig vom Ausgabeformat des Kotlin-Compilers sichtbar. */
    private interface GestellteTraeger {
        static int direct$default() { return 1; }

        final class DefaultImpls {
            static int helper$default() { return 2; }
        }
    }

    private static Set<String> defaultMethods(Class<?> port) {
        List<Class<?>> carriers = new ArrayList<>(List.of(port));
        try {
            carriers.add(Class.forName(port.getName() + "$DefaultImpls", false, port.getClassLoader()));
        } catch (ClassNotFoundException absent) {
            // Der Compiler kann die Hilfsmethoden direkt am Interface ablegen.
        }
        Set<String> findings = new HashSet<>();
        for (Class<?> carrier : carriers) {
            for (Method method : carrier.getDeclaredMethods()) {
                if (method.getName().endsWith("$default")) {
                    findings.add(method.getName());
                }
            }
        }
        return findings;
    }

    /**
     * @spec SPEC-441 Nr. 10 b) Vereinigung der Teile, ohne Namen und Reihenfolge der Operationen
     * @spec SPEC-366 Nr. 10 SourcePort aus den Teilen SourcePortConfiguration, SourcePortRuns und SourcePortLinks
     */
    @Test
    void sourcePortBestehtAusDreiTeilenOhneEigeneOperation() {
        assertEquals(0, SourcePort.class.getDeclaredMethods().length);
        List<Class<?>> parts = List.of(SourcePortConfiguration.class, SourcePortRuns.class, SourcePortLinks.class);
        assertEquals(List.of(7, 6, 3), parts.stream().map(part -> part.getDeclaredMethods().length).toList());
        Set<String> union = new HashSet<>();
        int total = 0;
        for (Class<?> part : parts) {
            total += part.getDeclaredMethods().length;
            for (Method method : part.getDeclaredMethods()) {
                union.add(signature(method));
            }
        }
        assertEquals(total, union.size());
        assertEquals(declared(SourcePort.class), union);
    }

    /** Die öffentlichen Interfaces des Moduls {@code open-iam-api}, aus seinem Klassenverzeichnis oder Archiv gelesen. */
    private static List<Class<?>> publicInterfaces() throws Exception {
        Path location = Path.of(ApplySession.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        List<String> entries = new ArrayList<>();
        if (Files.isDirectory(location)) {
            try (Stream<Path> files = Files.walk(location)) {
                files.map(file -> location.relativize(file).toString().replace(File.separatorChar, '/'))
                        .forEach(entries::add);
            }
        } else {
            try (JarFile jar = new JarFile(location.toFile())) {
                jar.stream().map(JarEntry::getName).forEach(entries::add);
            }
        }
        List<Class<?>> interfaces = new ArrayList<>();
        for (String entry : entries) {
            if (!entry.endsWith(".class") || entry.endsWith("module-info.class")) {
                continue;
            }
            String name = entry.substring(0, entry.length() - ".class".length()).replace('/', '.');
            Class<?> type = Class.forName(name, false, ApplySession.class.getClassLoader());
            if (type.isInterface() && !type.isAnnotation() && Modifier.isPublic(type.getModifiers())) {
                interfaces.add(type);
            }
        }
        return interfaces;
    }

    /**
     * Die Merkmale der Operationen, die {@code type} selbst deklariert, die ein Java-Aufrufer nicht erreicht: ein Name,
     * den Kotlin wegen einer Value Class in Parameter oder Rückgabe verändert ({@code -}), ein Parameter- oder
     * Rückgabetyp mit einer {@code @JvmInline} Value Class, auch als Typargument, und {@code suspend} (letzter Parameter
     * {@code Continuation}). Synthetische Methoden und Hilfsmethoden einer Voreinstellung ({@code $}) zählen nicht.
     */
    private static List<String> javaUnreachable(Class<?> type) {
        List<String> findings = new ArrayList<>();
        for (Method method : type.getDeclaredMethods()) {
            if (method.isSynthetic() || method.getName().contains("$")) {
                continue;
            }
            String where = type.getName() + "." + method.getName();
            if (method.getName().contains("-")) {
                findings.add(where + ": Name");
            }
            Class<?>[] parameters = method.getParameterTypes();
            if (parameters.length > 0 && parameters[parameters.length - 1] == Continuation.class) {
                findings.add(where + ": suspend");
            }
            for (Type parameter : method.getGenericParameterTypes()) {
                if (inline(parameter)) {
                    findings.add(where + ": Parameter " + parameter.getTypeName());
                }
            }
            if (inline(method.getGenericReturnType())) {
                findings.add(where + ": Rückgabe " + method.getGenericReturnType().getTypeName());
            }
        }
        return findings;
    }

    private static boolean inline(Type type) {
        if (type instanceof Class<?> raw) {
            return raw.isArray() ? inline(raw.getComponentType()) : raw.isAnnotationPresent(JvmInline.class);
        }
        if (type instanceof ParameterizedType parameterized) {
            return inline(parameterized.getRawType())
                    || Arrays.stream(parameterized.getActualTypeArguments()).anyMatch(JavaCallersTest::inline);
        }
        if (type instanceof WildcardType wildcard) {
            return Arrays.stream(wildcard.getUpperBounds()).anyMatch(JavaCallersTest::inline)
                    || Arrays.stream(wildcard.getLowerBounds()).anyMatch(JavaCallersTest::inline);
        }
        if (type instanceof GenericArrayType array) {
            return inline(array.getGenericComponentType());
        }
        return false;
    }

    /**
     * Jedes öffentliche Interface von {@code open-iam-api}, Port oder Vertrag, aus dem Bestand des Moduls und nicht aus
     * einer Liste: Kein Parameter- oder Rückgabetyp einer Operation ist eine {@code @JvmInline} Value Class, auch nicht
     * als Typargument, und keine Operation ist {@code suspend}. Der Fall verlangt, dass der Bestand vier bekannte
     * Interfaces enthält. Grenze: Die Operationen, die ein Interface von einem Interface außerhalb des Moduls erbt,
     * prüft er nicht; Typen von Eigenschaften der Datentypen prüft er nicht.
     *
     * @spec SPEC-104 kein Typ in der Signatur eines Ports oder eines Vertrags ist eine JvmInline Value Class und keine Operation ist suspend, je öffentlichem Interface von open-iam-api
     */
    @Test
    void keinOeffentlichesInterfaceTraegtEineValueClassOderSuspend() throws Exception {
        List<Class<?>> interfaces = publicInterfaces();
        assertTrue(interfaces.containsAll(List.of(SourcePort.class, SourcePortRuns.class, ApplySession.class,
                DormancyRecorder.class)), interfaces.toString());
        List<String> findings = new ArrayList<>();
        for (Class<?> type : interfaces) {
            findings.addAll(javaUnreachable(type));
        }
        assertEquals(List.of(), findings);
    }

    /**
     * Gegenprobe der Prüfung je Merkmal an gestellten Kotlin-Interfaces des Testquellsatzes: die Value Class als
     * Parameter (veränderter Name), als Rückgabe ohne und mit {@code null} (je Operation ein Befund), als Typargument
     * eines Parameters, als Typargument der Rückgabe ohne veränderten Namen, als Feld, in einem Platzhalter nach
     * oben und nach unten, in einem generischen Feld und als generische Value Class in der Rückgabe mit {@code null},
     * und eine Operation mit {@code suspend} ergeben je einen Befund; ein Interface mit {@code String} und
     * {@code List<String>} ergibt keinen. So wird jeder Zweig der Prüfung unter seiner Streichung rot.
     * Grenze: Eine Typvariable mit der Value Class als Schranke erkennt die Prüfung nicht.
     *
     * @spec SPEC-104 Gegenprobe: JvmInline Value Class als Parameter, Rückgabe und Typargument und eine suspend-Operation werden erkannt
     */
    @Test
    void diePruefungErkenntJedesMerkmalAnEinemGestelltenInterface() {
        assertTrue(javaUnreachable(GestellterParameter.class).stream().anyMatch(it -> it.endsWith(": Name")),
                javaUnreachable(GestellterParameter.class).toString());
        assertEquals(2, javaUnreachable(GestellteRueckgabe.class).stream()
                .map(it -> it.substring(0, it.indexOf(':'))).distinct().count(),
                javaUnreachable(GestellteRueckgabe.class).toString());
        assertTrue(javaUnreachable(GestelltesTypargument.class).stream().anyMatch(it -> it.contains(": Parameter ")),
                javaUnreachable(GestelltesTypargument.class).toString());
        assertEquals(List.of(GestellteListenrueckgabe.class.getName()
                        + ".give: Rückgabe java.util.List<" + GestellterWert.class.getName() + ">"),
                javaUnreachable(GestellteListenrueckgabe.class));
        List<String> forms = javaUnreachable(GestellteTypformen.class);
        assertEquals(Set.of("array", "upper", "lower", "genericArray"), forms.stream()
                .filter(it -> it.contains(": Parameter "))
                .map(it -> it.substring(GestellteTypformen.class.getName().length() + 1, it.indexOf(':')))
                .collect(java.util.stream.Collectors.toSet()), forms.toString());
        List<String> wrapped = javaUnreachable(GestellteHuellenrueckgabe.class);
        assertTrue(wrapped.stream().anyMatch(it -> it.contains(": Rückgabe ")), wrapped.toString());
        assertTrue(javaUnreachable(GestelltSuspend.class).stream().anyMatch(it -> it.endsWith(": suspend")),
                javaUnreachable(GestelltSuspend.class).toString());
        assertEquals(List.of(), javaUnreachable(GestelltJava.class));
    }
}
