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

public class AddDependencyToHexgenCustomizationApi extends Recipe {

    @Override
    public String getDisplayName() {
        return "Add opencsv dependency to hexgen-customization-api/pom.xml";
    }

    @Override
    public String getDescription() {
        return "Adds com.opencsv:opencsv dependency to hexgen-customization-api/pom.xml.";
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

                    Xml.Tag dependency = Xml.Tag.build(
                            "\n<dependency>\n" +
                                    "    <groupId>com.opencsv</groupId>\n" +
                                    "    <artifactId>opencsv</artifactId>\n" +
                                    "</dependency>"
                    );

                    List<Content> newContent = new ArrayList<>();
                    if (tag.getContent() != null) {
                        newContent.addAll(tag.getContent());
                    }
                    newContent.add(dependency);

                    return tag.withContent(newContent);
                }

                return tag;
            }
        };
    }
}

