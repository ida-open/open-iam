package io.github.pt9912.openiam.blf.model;

import io.github.pt9912.openiam.blf.api.Actor;
import io.github.pt9912.openiam.blf.api.ActorRecord;
import io.github.pt9912.openiam.blf.api.CauseOrigin;
import io.github.pt9912.openiam.blf.api.ProcessDeclarations;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Lokale Relationen des Prozesszustands aus den tatsächlich zugeordneten Quellwerten (SPEC-005 Nr. 7). */
public final class ProcessStateFacts {
    private ProcessStateFacts() { }

    public sealed interface AbortList permits Aborts, InvalidAbortList { }

    public record Aborts(List<String> definitions) implements AbortList {
        public Aborts {
            definitions = List.copyOf(definitions);
        }
    }

    public record InvalidAbortList(String path, String reason) implements AbortList { }

    /** Abbruchliste der Paketdatei mit dem Pfad des ersten Verstoßes. */
    public static AbortList abortList(JsonValue value) {
        if (value == null) {
            return new Aborts(List.of());
        }
        if (!(value instanceof JsonValue.Arr list)) {
            return new InvalidAbortList("$.processAborts", "keine Liste");
        }
        List<String> definitions = new ArrayList<>();
        for (int index = 0; index < list.getItems().size(); index++) {
            String path = "$.processAborts[" + index + "]";
            JsonValue item = list.getItems().get(index);
            if (!(item instanceof JsonValue.Obj entry)) {
                return new InvalidAbortList(path, "kein Objekt");
            }
            for (String field : entry.getFields().keySet()) {
                if (!field.equals("definitionId")) {
                    return new InvalidAbortList(path + "." + field, "unbekanntes Feld");
                }
            }
            JsonValue id = entry.getFields().get("definitionId");
            String idPath = path + ".definitionId";
            if (id == null) {
                return new InvalidAbortList(idPath, "fehlt");
            }
            if (!(id instanceof JsonValue.Str text)) {
                return new InvalidAbortList(idPath, "keine Zeichenkette");
            }
            if (!text.getValue().matches("[a-z][a-z0-9_]{0,63}")) {
                return new InvalidAbortList(idPath, "hat nicht die verlangte Form");
            }
            definitions.add(text.getValue());
        }
        return new Aborts(definitions);
    }

    public sealed interface PublicationCheck permits Publishable, PublicationProblem { }

    public record Publishable() implements PublicationCheck { }

    public record PublicationProblem(String path, String reason) implements PublicationCheck { }

    /** Teilnahme für die beiden tatsächlich gelesenen Prozesslisten. */
    public static PublicationCheck participation(List<String> definitions, List<String> aborts,
                                                 ProcessDeclarations declarations) {
        if (declarations == null && (!definitions.isEmpty() || !aborts.isEmpty())) {
            return new PublicationProblem(definitions.isEmpty() ? "$.processAborts" : "$.processes",
                    "Prozesskern nicht gebunden");
        }
        return new Publishable();
    }

    /** Zulassung auf den gelesenen Definitions-, Fremd- und historischen Mengen. */
    public static PublicationCheck publication(
            List<String> definitions, Set<String> otherDefinitions, List<String> aborts,
            Set<String> historicalDefinitions, ProcessDeclarations declarations) {
        PublicationCheck participation = participation(definitions, aborts, declarations);
        if (participation instanceof PublicationProblem) {
            return participation;
        }
        Set<String> seen = new HashSet<>();
        for (int index = 0; index < definitions.size(); index++) {
            String definition = definitions.get(index);
            String path = "$.processes[" + index + "].id";
            if (!seen.add(definition)) {
                return new PublicationProblem(path, "doppelte Definition");
            }
            if (otherDefinitions.contains(definition)) {
                return new PublicationProblem(path, definition);
            }
        }
        for (int index = 0; index < aborts.size(); index++) {
            if (!historicalDefinitions.contains(aborts.get(index))) {
                return new PublicationProblem("$.processAborts[" + index + "].definitionId", "kein früherer Stand");
            }
        }
        return new Publishable();
    }

    public record StandKey(String tenant, String packageId, String version, String digest) { }

    public record Lifecycle(StandKey key, String status) { }

    public record Receipt(StandKey key, long sequence) { }

    public enum PackageKind { REGULAR, MODEL }

    public record KnownSequence(StandKey key, long sequence) { }

    /** Exakte Zuordnung aus aktivierten Lifecycle- und Entgegennahmedaten, ohne den Paketinhalt. */
    public static KnownSequence activatedSequence(
            StandKey requested, PackageKind kind, Lifecycle lifecycle, Receipt receipt) {
        if (kind != PackageKind.REGULAR || lifecycle == null || receipt == null) {
            return null;
        }
        if (!requested.equals(lifecycle.key()) || !requested.equals(receipt.key())) {
            return null;
        }
        if (!(lifecycle.status().equals("PUBLISHED") || lifecycle.status().equals("RETIRED"))) {
            return null;
        }
        if (receipt.sequence() <= 0) {
            return null;
        }
        return new KnownSequence(requested, receipt.sequence());
    }

    /** Domäne des neuen Wirkbeginnbestands ist die geprüfte Menge der wirksamen Definitionen. */
    public static Map<String, Instant> effectiveAfter(
            Map<String, Instant> previous, List<String> definitions, Instant activatedAt) {
        Map<String, Instant> result = new LinkedHashMap<>();
        for (String definition : definitions) {
            result.put(definition, previous.getOrDefault(definition, activatedAt));
        }
        return Map.copyOf(result);
    }

    public record DefinitionKey(String tenant, String packageId, String definitionId) { }

    public record Origin(Instant activatedAt, Actor actor, Set<CauseOrigin> origins,
                         Set<ActorRecord> actors, boolean unknown) {
        public Origin {
            origins = Set.copyOf(origins);
            actors = Set.copyOf(actors);
        }
    }

    public record MarkerKey(DefinitionKey definition, long belowSequence) { }

    public enum Processing { PENDING, DRAINED }

    public record Marker(MarkerKey key, Origin origin, Processing processing) { }

    /** Die bisherigen Festlegungen bleiben erhalten, jede unterschiedliche Abbruch-ID trägt einen neuen Ursprung. */
    public static Map<MarkerKey, Marker> markersAfter(
            Map<MarkerKey, Marker> previous, StandKey stand, long sequence, List<String> aborts, Origin origin) {
        Map<MarkerKey, Marker> result = new LinkedHashMap<>(previous);
        for (MarkerKey marker : previous.keySet()) {
            DefinitionKey key = marker.definition();
            if (!key.tenant().equals(stand.tenant()) || !key.packageId().equals(stand.packageId())
                    || marker.belowSequence() >= sequence) {
                throw new IllegalArgumentException("Festlegungsbestand passt nicht zum neuen Stand");
            }
        }
        for (String definition : new LinkedHashSet<>(aborts)) {
            DefinitionKey key = new DefinitionKey(stand.tenant(), stand.packageId(), definition);
            MarkerKey marker = new MarkerKey(key, sequence);
            result.put(marker, new Marker(marker, origin, Processing.PENDING));
        }
        return Map.copyOf(result);
    }

    public sealed interface Disposition permits Clear, Unresolved, Marked { }

    public record Clear() implements Disposition { }

    public record Unresolved() implements Disposition { }

    public record Marked(Marker marker) implements Disposition { }

    /** Klassifikation aus den beiden tatsächlichen, geordneten Erstzeilen desselben Definitionsbereichs. */
    public static Disposition disposition(
            StandKey stand, String definitionId, Marker first, KnownSequence sequence, Marker firstAbove) {
        DefinitionKey definition = new DefinitionKey(stand.tenant(), stand.packageId(), definitionId);
        if (first == null) {
            if (firstAbove != null) {
                throw new IllegalArgumentException("Festlegungsbereich passt nicht zur ersten Zeile");
            }
            return new Clear();
        }
        requireMarkerFor(first, definition);
        if (sequence == null) {
            if (firstAbove != null) {
                throw new IllegalArgumentException("Bereich ohne Sequenz");
            }
            return new Unresolved();
        }
        if (!stand.equals(sequence.key()) || sequence.sequence() <= 0) {
            throw new IllegalArgumentException("Sequenz passt nicht zur Instanz");
        }
        if (firstAbove == null) {
            if (first.key().belowSequence() > sequence.sequence()) {
                throw new IllegalArgumentException("Festlegung fehlt im Bereich");
            }
            return new Clear();
        }
        requireMarkerFor(firstAbove, definition);
        if (first.key().belowSequence() > sequence.sequence()
                && (!firstAbove.key().equals(first.key()) || !firstAbove.origin().equals(first.origin()))) {
            throw new IllegalArgumentException("Erste Festlegung passt nicht zum Bereich");
        }
        if (firstAbove.key().belowSequence() <= sequence.sequence()
                || firstAbove.key().belowSequence() < first.key().belowSequence()) {
            throw new IllegalArgumentException("Festlegung außerhalb des Bereichs");
        }
        return new Marked(firstAbove);
    }

    private static void requireMarkerFor(Marker marker, DefinitionKey definition) {
        if (!definition.equals(marker.key().definition()) || marker.key().belowSequence() <= 0) {
            throw new IllegalArgumentException("Festlegung passt nicht zum Definitionsschlüssel");
        }
    }

    /** Zeitgrenze und Trigger des tatsächlich gebundenen aktiven Stands eines normalen Startversuchs. */
    public static boolean startMatches(
            StandKey active, StandKey bound, Trigger trigger, String eventType, String typeId, String relationTypeId,
            String change, Instant occurredAt, Instant effectiveFrom) {
        return active.equals(bound)
                && trigger.getEventType().equals(eventType)
                && (trigger.getTypeId() == null || trigger.getTypeId().equals(typeId))
                && (trigger.getRelationTypeId() == null || trigger.getRelationTypeId().equals(relationTypeId))
                && (trigger.getChange() == null || trigger.getChange().equals(change))
                && !occurredAt.isBefore(effectiveFrom);
    }

    /** Ein gebundener Stand kann fachlich allein mit der tatsächlich geklärten Disposition fortgesetzt werden. */
    public static boolean continues(StandKey bound, StandKey loaded, Disposition disposition) {
        return bound.equals(loaded) && disposition instanceof Clear;
    }
}
