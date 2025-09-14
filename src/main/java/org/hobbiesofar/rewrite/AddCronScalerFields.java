//package org.hobbiesofar.rewrite;
//
//import org.openrewrite.
//import org.openrewrite.Recipe;
//import org.openrewrite.SourceFile;
//import org.openrewrite.Tree;
//import org.openrewrite.TreeVisitor;
//import org.openrewrite.marker.Markers;
//import org.openrewrite.yaml.YamlIsoVisitor;
//import org.openrewrite.yaml.tree.Yaml;
//import org.openrewrite.yaml.tree.Yaml.Mapping;
//import org.openrewrite.yaml.tree.Yaml.Mapping.Entry;
//import org.openrewrite.yaml.tree.Yaml.Scalar;
//import org.openrewrite.ExecutionContext;
//
//
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Objects;
//
//
//public class AddCronScalerFields extends Recipe{
//    @org.openrewrite.Option(displayName = "Target file name",
//            description = "Recipe only applies to files with this simple name.",
//            example = "kitt.yml", required = true)
//    String targetFile;
//
//
//    @org.openrewrite.Option(displayName = "Scale-up cron",
//            description = "Value for spec.template.metadata.cronScaler.scaleUp.schedule",
//            example = "0 9,21 * * *")
//    String scaleUpCron;
//
//
//    @org.openrewrite.Option(displayName = "Scale-down cron",
//            description = "Value for spec.template.metadata.cronScaler.scaleDown.schedule",
//            example = "0 10,22 * * *")
//    String scaleDownCron;
//
//
//    @org.openrewrite.Option(displayName = "Insert metadata cronScaler after key",
//            description = "Controls ordering inside spec.template.metadata. If blank, appends at end.",
//            example = "labels")
//    @Optional
//    String metadataInsertAfterKey;
//
//
//    @org.openrewrite.Option(displayName = "Insert matchLabels cronScaler after key",
//            description = "Controls ordering inside spec.selector.matchLabels. If blank, appends at end.",
//            example = "app")
//    @Optional
//    String matchLabelsInsertAfterKey;
//}
