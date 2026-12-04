package io.github.pt9912.openiam.iam.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import io.github.pt9912.openiam.blf.api.PermittedTenants;
import io.github.pt9912.openiam.blf.api.SecurityContext;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/**
 * Ein Java-Aufrufer ruft jede Operation von sieben Driving Ports von {@code open-iam-api} über einen aufzeichnenden
 * Proxy auf (SPEC-104): Eine Operation, die ein Aufrufer nur mit Kotlin-Mitteln erreicht (etwa {@code suspend}),
 * übersetzt hier nicht, und eine Operation, die der Aufrufer nicht erreicht, fehlt in der Menge der aufgezeichneten
 * Aufrufe. Der Test hält außerdem, dass keine Operation dieser Ports und von {@code PrincipalBootstrapPort} eine
 * Voreinstellung trägt und dass {@code SourcePort} allein aus drei Teilen besteht (SPEC-441 Nr. 10 b)).
 *
 * <p>Grenze: {@code PrincipalBootstrapPort} und {@code PermittedTenants.Only} bildet ein Java-Aufrufer nicht
 * ({@code TenantId} ist eine Value Class), sie stehen nicht im Test. Der Proxy prüft die Aufrufbarkeit, keine Wirkung;
 * der Kontext trägt für alle Operationen denselben Mandanten, auch für die der Mandantenverwaltung.
 */
class JavaCallersTest {
    private static final SecurityContext CONTEXT =
            new SecurityContext("p", "USER", "issuer", "t1", null, Set.of(), Instant.EPOCH, "corr");
    private static final UUID ID = UUID.randomUUID();

    private static <T> T recording(Class<T> port, Set<String> calls) {
        return port.cast(Proxy.newProxyInstance(port.getClassLoader(), new Class<?>[] {port}, (proxy, method, args) -> {
            calls.add(method.getName());
            return null;
        }));
    }

    private static Set<String> declared(Class<?> port) {
        Set<String> names = new HashSet<>();
        for (Method method : port.getMethods()) {
            names.add(method.getName());
        }
        return names;
    }

    @Test
    void tenantAdministrationPort() {
        Set<String> calls = new HashSet<>();
        TenantAdministrationPort port = recording(TenantAdministrationPort.class, calls);
        port.transition(CONTEXT, "t2", TenantTransitions.CREATE);
        port.suspendOwn(CONTEXT);
        port.get(CONTEXT, "t2");
        port.list(CONTEXT, PermittedTenants.All.INSTANCE, null, null);
        assertEquals(declared(TenantAdministrationPort.class), calls);
    }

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
        port.identitiesWithoutManager(CONTEXT, null, null);
        assertEquals(declared(OrganisationPort.class), calls);
    }

    @Test
    void identityLifecyclePort() {
        Set<String> calls = new HashSet<>();
        IdentityLifecyclePort port = recording(IdentityLifecyclePort.class, calls);
        port.execute(CONTEXT, ID, new LifecycleCommand(LifecycleTransitions.SET_EXIT_DATE, "c1", 1L, null, null,
                LocalDate.of(2026, 12, 31)));
        port.get(CONTEXT, ID);
        assertEquals(declared(IdentityLifecyclePort.class), calls);
    }

    @Test
    void dormancyPort() {
        Set<String> calls = new HashSet<>();
        DormancyPort port = recording(DormancyPort.class, calls);
        port.list(CONTEXT, ID);
        port.confirm(CONTEXT, ID, List.of(new DormancyConfirmation("e1", 1L)), "c1");
        assertEquals(declared(DormancyPort.class), calls);
    }

    @Test
    void principalLinkPort() {
        Set<String> calls = new HashSet<>();
        PrincipalLinkPort port = recording(PrincipalLinkPort.class, calls);
        PrincipalLinkEntry link = new PrincipalLinkEntry(PrincipalLinkOp.LINK, "iss", "pid", null, ID, null);
        port.change(CONTEXT, "c1", link);
        port.requestChange(CONTEXT, "c2", List.of(link));
        port.approveChange(CONTEXT, "c3", "r1", 1L);
        port.rejectChange(CONTEXT, "c4", "r1", 1L);
        port.withdrawChange(CONTEXT, "c5", "r1", 1L);
        port.get(CONTEXT, "l1");
        port.list(CONTEXT, null, null, null);
        port.listRequests(CONTEXT, PrincipalChangeState.OPEN, null, null);
        assertEquals(declared(PrincipalLinkPort.class), calls);
    }

    @Test
    void sourcePort() {
        Set<String> calls = new HashSet<>();
        SourcePort port = recording(SourcePort.class, calls);
        SourceConfigurationContent content = new SourceConfigurationContent("b1",
                List.of(new SourceColumn("mail", "email", true)), "email", null, null, null, null, null, null, null,
                null, null, null, null);
        port.propose(CONTEXT, "c1", null, content);
        port.change(CONTEXT, "ch1");
        port.approve(CONTEXT, "ch1", "digest", 1L, "c2");
        port.reject(CONTEXT, "ch1", "digest", 1L, "c3");
        port.withdraw(CONTEXT, "ch1", 1L, "c4");
        port.remove(CONTEXT, ID, 1L, "c5");
        port.requestRun(CONTEXT, ID, "c6");
        port.probe(CONTEXT, ID, "c7");
        port.runs(CONTEXT, ID);
        port.report(CONTEXT, "run1", null, null);
        port.release(CONTEXT, "run1", 1L, "c8");
        port.unlink(CONTEXT, ID, ID, 1L, "c9");
        port.liftBlock(CONTEXT, "b1", "c10");
        port.blocks(CONTEXT, null, null);
        assertEquals(declared(SourcePort.class), calls);
    }

    private static final List<Class<?>> PORTS = List.of(TenantAdministrationPort.class, IdentityPort.class,
            OrganisationPort.class, IdentityLifecyclePort.class, DormancyPort.class, PrincipalLinkPort.class,
            PrincipalBootstrapPort.class, SourcePort.class, SourcePortConfiguration.class, SourcePortRuns.class,
            SourcePortLinks.class);

    @Test
    void keineOperationTraegtEineVoreinstellung() throws ClassNotFoundException {
        for (Class<?> port : PORTS) {
            List<Class<?>> carriers = new java.util.ArrayList<>(List.of(port));
            try {
                carriers.add(Class.forName(port.getName() + "$DefaultImpls"));
            } catch (ClassNotFoundException absent) {
                // Ohne Hilfsklasse gibt es dort keine Operation mit Voreinstellung.
            }
            for (Class<?> carrier : carriers) {
                for (Method method : carrier.getDeclaredMethods()) {
                    assertFalse(method.getName().contains("$default"), carrier.getName() + "." + method.getName());
                }
            }
        }
    }

    @Test
    void sourcePortBestehtAusDreiTeilenOhneEigeneOperation() {
        assertEquals(0, SourcePort.class.getDeclaredMethods().length);
        List<Class<?>> parts = List.of(SourcePortConfiguration.class, SourcePortRuns.class, SourcePortLinks.class);
        assertEquals(List.of(6, 5, 3), parts.stream().map(part -> part.getDeclaredMethods().length).toList());
        Set<String> union = new HashSet<>();
        int total = 0;
        for (Class<?> part : parts) {
            total += part.getDeclaredMethods().length;
            for (Method method : part.getDeclaredMethods()) {
                union.add(method.getName());
            }
        }
        assertEquals(total, union.size());
        assertEquals(declared(SourcePort.class), union);
    }
}
