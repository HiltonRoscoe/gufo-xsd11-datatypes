package com.hiltonroscoe.gufo.xsd11datatypes;

import com.hiltonroscoe.gufo.harness.eventb.CamilleProject;
import com.hiltonroscoe.gufo.harness.eventb.EventBText;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Datatype assessment is the clause 5 transition. Camille text is the
 * source. The test generates the Rodin save, checks it against the coverage
 * rows, and walks the concrete states. The whiteSpace character rewrite is
 * the sentence the checker rejects.
 */
class EventBBehaviorTest {

    private static final Path ROOT = Path.of(System.getProperty("project.root", ".")).toAbsolutePath();
    private static final String VOCABULARY = "https://hiltonroscoe.com/ns/gufo/eventb-coverage#";
    private static final String REPLACE =
            "literal \u2254 {i\u21a6#x20\u2223i\u2208dom(literal)\u2227literal(i)\u2208{#x9,#xA,#xD}}"
                    + "\u222a{i\u21a6literal(i)\u2223i\u2208dom(literal)\u2227literal(i)\u2209{#x9,#xA,#xD}}";
    private static final String COLLAPSE =
            "literal \u2254 {i\u21a6#x20\u2223contiguous(i)\u2227\u00acedge(i)}";
    private static final String LIST_SEQUENCE = "V \u2254 {i\u21a6item(i)\u2223i\u2208order}";

    private static Path project;

    @BeforeAll
    static void translateCamille() throws Exception {
        project = CamilleProject.generate(ROOT.resolve("eventb/datatype-assessment"));
    }

    @Test
    void reasonedModulesDoNotImportTheEventBVocabulary() throws Exception {
        List<Path> files = new ArrayList<>();
        try (var ontology = Files.list(ROOT.resolve("ontology"))) {
            ontology.filter(path -> path.toString().endsWith(".ttl")).forEach(files::add);
        }
        try (var questions = Files.list(ROOT.resolve("cq"))) {
            questions.filter(path -> path.toString().endsWith(".ttl")).forEach(files::add);
        }
        for (Path file : files) {
            String text = Files.readString(file, StandardCharsets.UTF_8);
            assertFalse(text.contains(VOCABULARY), file + " names the Event-B coverage vocabulary");
            assertFalse(text.contains("eventb/"), file + " points at the Event-B directory");
        }
    }

    @Test
    void assessmentEndsAcceptedExactlyWhenTheLiteralIsInTheLexicalSpace() throws Exception {
        String registry = registry();
        assertDoesNotImportTheDomain(registry);
        assertTrue(registry.contains("event: "));
        Set<String> ids = EventBText.check(project, registry, "xsddt:EventB-");
        for (String id : List.of(
                "xsddt:EventB-assess",
                "xsddt:EventB-accept",
                "xsddt:EventB-reject",
                "xsddt:EventB-replace",
                "xsddt:EventB-collapse",
                "xsddt:EventB-list-sequence",
                "xsddt:EventB-assertions",
                "xsddt:EventB-edition",
                "xsddt:EventB-5_4",
                "xsddt:EventB-prelexical-order",
                "xsddt:EventB-structures-map",
                "xsddt:EventB-appendix-e",
                "xsddt:EventB-unicode")) {
            assertTrue(ids.contains(id), id);
        }
        List<String> variables = List.of("phase", "invalid");
        Set<String> seen = walk(
                project.resolve("DatatypeAssessment_flag.bum"),
                variables,
                state -> "rejected".equals(state.get("phase")) == "TRUE".equals(state.get("invalid")));
        assertEquals(Set.of("pending,FALSE", "accepted,FALSE", "rejected,TRUE"), seen);
        Map<String, EventSpec> events = events(project.resolve("DatatypeAssessment_flag.bum"));
        assertTrue(events.get("accept").guards.contains("inLexical(datatype\u21a6lit)=TRUE"));
        assertTrue(events.get("reject").guards.contains("inLexical(datatype\u21a6lit)=FALSE"));
        assertEquals("assess", events.get("accept").refines);
        assertEquals("assess", events.get("reject").refines);
        Map<String, String> accepted = Map.of("phase", "accepted", "invalid", "FALSE");
        Map<String, String> rejected = Map.of("phase", "rejected", "invalid", "TRUE");
        assertFalse(enabled(events.get("accept"), accepted, variables));
        assertFalse(enabled(events.get("reject"), accepted, variables));
        assertFalse(enabled(events.get("accept"), rejected, variables));
        assertFalse(enabled(events.get("reject"), rejected, variables));
        String camille = camilleText();
        assertFalse(camille.contains("#x20"), "the character rewrite is not weakened into Camille");
        assertFalse(camille.contains("\u2223"), "a comprehension is not weakened into Camille");
        assertRejected(registry, REPLACE);
        assertRejected(registry, COLLAPSE);
        assertRejected(registry, LIST_SEQUENCE);
        String context = Files.readString(project.resolve("XsddtAssessment.buc"), StandardCharsets.UTF_8);
        assertFalse(context.contains("org.eventb.core.identifier=\"preserve\""));
        assertFalse(context.contains("org.eventb.core.identifier=\"replace\""));
        assertFalse(context.contains("org.eventb.core.identifier=\"collapse\""));
    }

    private static void assertRejected(String registry, String formula) {
        IllegalArgumentException rejected = assertThrows(
                IllegalArgumentException.class, () -> EventBText.parseAssignment(formula));
        assertTrue(registry.contains(rejected.getMessage()), rejected.getMessage());
    }

    private static String camilleText() throws Exception {
        StringBuilder text = new StringBuilder();
        try (var paths = Files.list(ROOT.resolve("eventb/datatype-assessment"))) {
            for (Path path : paths.toList()) {
                if (path.toString().endsWith(".camille")) {
                    text.append(Files.readString(path, StandardCharsets.UTF_8));
                }
            }
        }
        return text.toString();
    }

    private static String registry() throws Exception {
        return Files.readString(
                ROOT.resolve("eventb/datatype-assessment-coverage.ttl"), StandardCharsets.UTF_8);
    }

    private static void assertDoesNotImportTheDomain(String registry) {
        assertFalse(registry.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xsddt#"));
        assertFalse(registry.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xsddt#>"));
        assertFalse(registry.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xdm#"));
        assertFalse(registry.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xsdstr#"));
        assertFalse(registry.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xml#"));
        assertFalse(registry.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xml11#"));
        assertFalse(registry.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xmlns#"));
        assertFalse(registry.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xmlns11#"));
    }

    private static Set<String> walk(Path machine, List<String> variables, java.util.function.Predicate<Map<String, String>> glue)
            throws Exception {
        Map<String, EventSpec> specs = events(machine);
        Map<String, String> start = apply(new LinkedHashMap<>(), specs.get("INITIALISATION").actions);
        Set<String> seen = new LinkedHashSet<>();
        ArrayDeque<Map<String, String>> pending = new ArrayDeque<>();
        pending.add(start);
        while (!pending.isEmpty()) {
            Map<String, String> state = pending.remove();
            String key = key(variables, state);
            if (!seen.add(key)) {
                continue;
            }
            assertTrue(glue.test(state), key);
            for (EventSpec event : specs.values()) {
                if (event.label.equals("INITIALISATION") || !enabled(event, state, variables)) {
                    continue;
                }
                pending.add(apply(state, event.actions));
            }
        }
        return seen;
    }

    private static boolean enabled(EventSpec event, Map<String, String> state, List<String> variables) {
        for (String guard : event.guards) {
            if (guard.contains("\u2208") || !guard.contains("=")) {
                continue;
            }
            int eq = guard.indexOf('=');
            String left = guard.substring(0, eq);
            String right = guard.substring(eq + 1);
            if (!variables.contains(left)) {
                continue;
            }
            if (!right.equals(state.get(left))) {
                return false;
            }
        }
        return true;
    }

    private static Map<String, String> apply(Map<String, String> state, List<String> actions) {
        Map<String, String> next = new LinkedHashMap<>(state);
        for (String action : actions) {
            if (action.contains(":\u2208")) {
                throw new AssertionError("concrete action is nondeterministic: " + action);
            }
            int becomes = action.indexOf(" \u2254 ");
            if (becomes < 0) {
                throw new AssertionError("unparsed action " + action);
            }
            next.put(action.substring(0, becomes), action.substring(becomes + " \u2254 ".length()));
        }
        return next;
    }

    private static String key(List<String> variables, Map<String, String> state) {
        return variables.stream().map(state::get).collect(Collectors.joining(","));
    }

    private static Map<String, EventSpec> events(Path file) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(false);
        Document document = factory.newDocumentBuilder().parse(file.toFile());
        Map<String, EventSpec> specs = new LinkedHashMap<>();
        collect(document.getDocumentElement(), specs);
        return specs;
    }

    private static void collect(Element element, Map<String, EventSpec> specs) {
        if (element.getTagName().endsWith(".event")) {
            String label = element.getAttribute("org.eventb.core.label");
            specs.put(label, eventSpec(label, element));
        }
        NodeList children = element.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child instanceof Element nested) {
                collect(nested, specs);
            }
        }
    }

    private static EventSpec eventSpec(String label, Element event) {
        List<String> guards = new ArrayList<>();
        List<String> actions = new ArrayList<>();
        String refines = "";
        NodeList children = event.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (!(child instanceof Element nested)) {
                continue;
            }
            if (nested.getTagName().endsWith(".guard")) {
                guards.add(nested.getAttribute("org.eventb.core.predicate"));
            } else if (nested.getTagName().endsWith(".action")) {
                actions.add(nested.getAttribute("org.eventb.core.assignment"));
            } else if (nested.getTagName().endsWith(".refinesEvent")) {
                refines = nested.getAttribute("org.eventb.core.target");
            }
        }
        return new EventSpec(label, guards, actions, refines);
    }

    private record EventSpec(String label, List<String> guards, List<String> actions, String refines) {
    }
}
