package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.xml.XmlIsoVisitor;
import org.openrewrite.xml.tree.Content;
import org.openrewrite.xml.tree.Xml;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public class AddDependencyToHexgenCommonsLibFeeder extends Recipe {

    @Override
    public String getDisplayName() {
        return "Add dependency to Hexgen-Commons-Lib-Feeder";
    }

    @Override
    public String getDescription() {
        return "Add CometD dependency to Hexgen-Commons-Lib-Feeder";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new XmlIsoVisitor<ExecutionContext>() {

            private final AtomicBoolean hasOpenCsv = new AtomicBoolean(false);

            @Override
            public Xml.Tag visitTag(Xml.Tag tag, ExecutionContext ctx) {

                tag = super.visitTag(tag, ctx);

                // ✅ Detect existing dependency
                if ("artifactId".equals(tag.getName())
                        && "opencsv".equals(tag.getValue().orElse(null))) {
                    hasOpenCsv.set(true);
                }

                // ✅ Add dependency under <dependencies>
                if (!hasOpenCsv.get() && "dependencies".equals(tag.getName())) {

                    Xml.Tag apiClientdependency = Xml.Tag.build(
                            "  <dependency>\n" +
                                    "            <groupId>org.cometd.java</groupId>\n" +
                                    "            <artifactId>cometd-java-api-client</artifactId>\n" +
                                    "        </dependency> "
                    );

                    Xml.Tag annotationClientdependency = Xml.Tag.build(
                            "  <dependency>\n" +
                                    "            <groupId>org.cometd.java</groupId>\n" +
                                    "            <artifactId>cometd-java-annotation-client</artifactId>\n" +
                                    "        </dependency> "
                    );

                    List<Content> newContent = new ArrayList<>();
                    if (tag.getContent() != null) {
                        newContent.addAll(tag.getContent());
                    }
                    newContent.add(apiClientdependency);
                    newContent.add(annotationClientdependency);

                    return tag.withContent(newContent);
                }

                return tag;
            }
        };
    }
}


