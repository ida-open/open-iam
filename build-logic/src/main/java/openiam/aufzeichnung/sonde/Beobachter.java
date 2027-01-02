package openiam.aufzeichnung.sonde;

import java.util.Optional;
import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.engine.support.descriptor.ClassSource;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.TestPlan;

/**
 * Meldet der {@link Sonde} Beginn, Ende und Ergebnis jeder Testklasse oberster Ebene. {@code @BeforeAll},
 * {@code @AfterAll} und {@code @Nested} liegen zwischen beiden. Ohne laufende Sonde tut er nichts.
 */
public final class Beobachter implements TestExecutionListener {
    private TestPlan plan;
    private long beginn;
    private int bestanden;
    private int rot;

    @Override
    public void testPlanExecutionStarted(TestPlan testPlan) {
        plan = testPlan;
        Sonde.planBeginnt();
    }

    @Override
    public void executionStarted(TestIdentifier stelle) {
        if (stelle.getParentId().isEmpty()) {
            Sonde.vorbereitungBeginnt();
        }
        klasse(stelle).ifPresent(name -> {
            bestanden = 0;
            rot = 0;
            beginn = System.nanoTime();
            Sonde.klasseBeginnt(name);
        });
    }

    @Override
    public void executionSkipped(TestIdentifier stelle, String grund) {
        klasse(stelle).ifPresent(name -> {
            Sonde.klasseBeginnt(name);
            Sonde.klasseEndet(name, "SKIP", 0, 0);
        });
    }

    @Override
    public void executionFinished(TestIdentifier stelle, TestExecutionResult ergebnis) {
        if (ergebnis.getStatus() == TestExecutionResult.Status.FAILED) {
            rot++;
        } else if (stelle.isTest() && ergebnis.getStatus() == TestExecutionResult.Status.SUCCESSFUL) {
            bestanden++;
        }
        klasse(stelle).ifPresent(name -> Sonde.klasseEndet(name, rot > 0 ? "FAIL" : bestanden > 0 ? "PASS" : "SKIP",
            bestanden, (System.nanoTime() - beginn) / 1_000_000));
        if (stelle.getParentId().isEmpty()) {
            Sonde.vorbereitungEndet();
        }
    }

    @Override
    public void testPlanExecutionFinished(TestPlan testPlan) {
        Sonde.schreiben();
    }

    private Optional<String> klasse(TestIdentifier stelle) {
        if (!(stelle.getSource().orElse(null) instanceof ClassSource quelle)) {
            return Optional.empty();
        }
        boolean innen = plan.getParent(stelle).flatMap(TestIdentifier::getSource)
            .filter(ClassSource.class::isInstance).isPresent();
        return innen ? Optional.empty() : Optional.of(quelle.getClassName());
    }
}
