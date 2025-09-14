//package org.hobbiesofar.rewrite;
//import org.openrewrite.ExecutionContext;
//import org.openrewrite.Recipe;
//import org.openrewrite.TreeVisitor;
//import org.openrewrite.yaml.YamlVisitor;
//import org.openrewrite.yaml.tree.Yaml;
//
//import java.util.Arrays;
//import java.util.List;
//
//public class AddCronScalerConfig extends Recipe {
//
//    // Configurable properties for easy editing
//    private static final String TARGET_FILE = "kitt.yml";
//    private static final String SCALE_UP_SCHEDULE = "0 9,21 * * *";
//    private static final String SCALE_DOWN_SCHEDULE = "0 10,22 * * *";
//    private static final boolean SCALE_UP_RUN_DEFAULT = false;
//    private static final boolean SCALE_DOWN_RUN_DEFAULT = false;
//
//    @Override
//    public String getDisplayName() {
//        return "Add CronScaler configuration to Kubernetes Deployment";
//    }
//
//    @Override
//    public String getDescription() {
//        return "Adds cronScaler configuration to spec.template.metadata and spec.selector.matchLabels in Kubernetes Deployment YAML";
//    }
//
//    @Override
//    protected TreeVisitor<?, ExecutionContext> getSingleSourceApplicableTest() {
//        return new YamlVisitor<ExecutionContext>() {
//            @Override
//            public Yaml visitDocument(Yaml.Document document, ExecutionContext ctx) {
//                // Only apply to kitt.yml files
//                if (getCursor().firstEnclosing(Yaml.Documents.class) != null) {
//                    String sourcePath = getCursor().firstEnclosing(Yaml.Documents.class)
//                            .getSourcePath().toString();
//                    if (sourcePath.endsWith(TARGET_FILE)) {
//                        // Check if it's a Deployment
//                        Yaml.Mapping root = document.getBlock().as();
//                        if (root != null) {
//                            for (Yaml.Mapping.Entry entry : root.getEntries()) {
//                                if ("kind".equals(getKeyValue(entry)) &&
//                                        "Deployment".equals(getScalarValue(entry.getValue()))) {
//                                    return document;
//                                }
//                            }
//                        }
//                    }
//                }
//                return null;
//            }
//        };
//    }
//
//    @Override
//    public TreeVisitor<?, ExecutionContext> getVisitor() {
//        return new AddCronScalerVisitor();
//    }
//
//    private static class AddCronScalerVisitor extends YamlVisitor<ExecutionContext> {
//
//        @Override
//        public Yaml visitMapping(Yaml.Mapping mapping, ExecutionContext ctx) {
//            Yaml.Mapping m = (Yaml.Mapping) super.visitMapping(mapping, ctx);
//
//            // Check if we're at spec.template.metadata level
//            if (isTemplateMetadata(getCursor())) {
//                m = addCronScalerToTemplateMetadata(m);
//            }
//
//            // Check if we're at spec.selector.matchLabels level
//            if (isSelectorMatchLabels(getCursor())) {
//                m = addCronScalerToMatchLabels(m);
//            }
//
//            return m;
//        }
//
//        private boolean isTemplateMetadata(Cursor cursor) {
//            // Navigate up the cursor path to check if we're at spec.template.metadata
//            List<String> path = Arrays.asList("metadata", "template", "spec");
//            Cursor current = cursor;
//
//            for (String segment : path) {
//                current = current.getParent();
//                if (current == null || !(current.getValue() instanceof Yaml.Mapping.Entry)) {
//                    return false;
//                }
//                Yaml.Mapping.Entry entry = current.getValue();
//                if (!segment.equals(getKeyValue(entry))) {
//                    return false;
//                }
//            }
//            return true;
//        }
//
//        private boolean isSelectorMatchLabels(Cursor cursor) {
//            // Navigate up the cursor path to check if we're at spec.selector.matchLabels
//            List<String> path = Arrays.asList("matchLabels", "selector", "spec");
//            Cursor current = cursor;
//
//            for (String segment : path) {
//                current = current.getParent();
//                if (current == null || !(current.getValue() instanceof Yaml.Mapping.Entry)) {
//                    return false;
//                }
//                Yaml.Mapping.Entry entry = current.getValue();
//                if (!segment.equals(getKeyValue(entry))) {
//                    return false;
//                }
//            }
//            return true;
//        }
//
//        private Yaml.Mapping addCronScalerToTemplateMetadata(Yaml.Mapping mapping) {
//            // Check if cronScaler already exists
//            for (Yaml.Mapping.Entry entry : mapping.getEntries()) {
//                if ("cronScaler".equals(getKeyValue(entry))) {
//                    return mapping; // Already exists, don't add again
//                }
//            }
//
//            // Create the cronScaler structure for template metadata
//            String cronScalerYaml = String.format(
//                    "cronScaler:\n" +
//                            "  scaleUp:\n" +
//                            "    schedule: %s\n" +
//                            "  scaleDown:\n" +
//                            "    schedule: %s",
//                    SCALE_UP_SCHEDULE,
//                    SCALE_DOWN_SCHEDULE
//            );
//
//            // Parse and add the new entry
//            Yaml.Documents docs = YamlParser.builder().build()
//                    .parse(cronScalerYaml)
//                    .findFirst()
//                    .orElseThrow(() -> new IllegalStateException("Failed to parse cronScaler YAML"));
//
//            Yaml.Mapping cronScalerMapping = (Yaml.Mapping) docs.getDocuments().get(0).getBlock();
//            Yaml.Mapping.Entry cronScalerEntry = cronScalerMapping.getEntries().get(0);
//
//            List<Yaml.Mapping.Entry> newEntries = new ArrayList<>(mapping.getEntries());
//            newEntries.add(cronScalerEntry);
//
//            return mapping.withEntries(newEntries);
//        }
//
//        private Yaml.Mapping addCronScalerToMatchLabels(Yaml.Mapping mapping) {
//            // Check if cronScaler already exists
//            for (Yaml.Mapping.Entry entry : mapping.getEntries()) {
//                if ("cronScaler".equals(getKeyValue(entry))) {
//                    return mapping; // Already exists, don't add again
//                }
//            }
//
//            // Create the cronScaler structure for matchLabels
//            String cronScalerYaml = String.format(
//                    "cronScaler:\n" +
//                            "  scaleUp:\n" +
//                            "    run: %b\n" +
//                            "  scaleDown:\n" +
//                            "    run: %b",
//                    SCALE_UP_RUN_DEFAULT,
//                    SCALE_DOWN_RUN_DEFAULT
//            );
//
//            // Parse and add the new entry
//            Yaml.Documents docs = YamlParser.builder().build()
//                    .parse(cronScalerYaml)
//                    .findFirst()
//                    .orElseThrow(() -> new IllegalStateException("Failed to parse cronScaler YAML"));
//
//            Yaml.Mapping cronScalerMapping = (Yaml.Mapping) docs.getDocuments().get(0).getBlock();
//            Yaml.Mapping.Entry cronScalerEntry = cronScalerMapping.getEntries().get(0);
//
//            List<Yaml.Mapping.Entry> newEntries = new ArrayList<>(mapping.getEntries());
//            newEntries.add(cronScalerEntry);
//
//            return mapping.withEntries(newEntries);
//        }
//    }
//
//    private static String getKeyValue(Yaml.Mapping.Entry entry) {
//        if (entry.getKey() instanceof Yaml.Scalar) {
//            return ((Yaml.Scalar) entry.getKey()).getValue();
//        }
//        return null;
//    }
//
//    private static String getScalarValue(Yaml value) {
//        if (value instanceof Yaml.Scalar) {
//            return ((Yaml.Scalar) value).getValue();
//        }
//        return null;
//    }
//}
