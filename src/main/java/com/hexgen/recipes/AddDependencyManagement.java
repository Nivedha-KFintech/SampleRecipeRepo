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

public class AddDependencyManagement extends Recipe {

    @Override
    public String getDisplayName() {
        return "Add rewrite-recipe-bom to dependencyManagement";
    }

    @Override
    public String getDescription() {
        return "Adds org.openrewrite.recipe:rewrite-recipe-bom to dependencyManagement in parent pom.xml.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new XmlIsoVisitor<ExecutionContext>() {

            private final AtomicBoolean hasRewriteRecipeBom = new AtomicBoolean(false);

            @Override
            public Xml.Tag visitTag(Xml.Tag tag, ExecutionContext ctx) {

                tag = super.visitTag(tag, ctx);

                // 1️⃣ Detect existing dependency
                if ("artifactId".equals(tag.getName())
                        && "taglibs-standard-spec".equals(tag.getValue().orElse(null))) {
                    hasRewriteRecipeBom.set(true);
                }

                // 2️⃣ Add dependency ONLY under dependencyManagement -> dependencies
                if (!hasRewriteRecipeBom.get()
                        && "dependencies".equals(tag.getName())
                        && isInsideDependencyManagement()) {

                    Xml.Tag specDependency = Xml.Tag.build(
                            "\n<dependency>\n" +
                                    "    <groupId>org.apache.taglibs</groupId>\n" +
                                    "    <artifactId>taglibs-standard-spec</artifactId>\n" +
                                    "    <version>${version.taglibs.standard}</version>\n" +
                                    "</dependency>"
                    );

                    Xml.Tag implDependency = Xml.Tag.build(
                            "\n<dependency>\n" +
                                    "    <groupId>org.apache.taglibs</groupId>\n" +
                                    "    <artifactId>taglibs-standard-impl</artifactId>\n" +
                                    "    <version>${version.taglibs.standard}</version>\n" +
                                    "</dependency>"
                    );

                    Xml.Tag javaxDependency = Xml.Tag.build(
                            "\n<dependency>\n" +
                                    "    <groupId>javax.servlet.jsp</groupId>\n" +
                                    "    <artifactId>javax.servlet.jsp-api</artifactId>\n" +
                                    "    <version>${version.jsp.api}</version>\n" +
                                    "    <scope>provided</scope>\n" +
                                    "</dependency>"
                    );

                    List<Content> content = new ArrayList<>();
                    if (tag.getContent() != null) {
                        content.addAll(tag.getContent());
                    }

                    content.add(specDependency);
                    content.add(implDependency);
                    content.add(javaxDependency);

                    return tag.withContent(content);
                }

                return tag;
            }

            private boolean isInsideDependencyManagement() {
                return getCursor().getPathAsStream()
                        .filter(Xml.Tag.class::isInstance)
                        .map(Xml.Tag.class::cast)
                        .anyMatch(t -> "dependencyManagement".equals(t.getName()));
            }
        };
    }
}