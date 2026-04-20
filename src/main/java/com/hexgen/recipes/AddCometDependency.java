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

public class AddCometDependency extends Recipe {

    @Override
    public String getDisplayName() {
        return "Add CometD to dependencyManagement";
    }

    @Override
    public String getDescription() {
        return "Adds CometD to dependencyManagement in parent pom.xml.";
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
                        && "cometd-java-api-client".equals(tag.getValue().orElse(null))) {
                    hasRewriteRecipeBom.set(true);
                }

                // 2️⃣ Add dependency ONLY under dependencyManagement -> dependencies
                if (!hasRewriteRecipeBom.get()
                        && "dependencies".equals(tag.getName())
                        && isInsideDependencyManagement()) {

                    Xml.Tag javaApiClientDependency = Xml.Tag.build(
                            "<dependency> \n" +
                                    "    <groupId>org.cometd.java</groupId>\n" +
                                    "    <artifactId>cometd-java-api-client</artifactId>\n" +
                                    "    <version>${version.cometd}</version>\n" +
                                    "</dependency>"
                    );

                    Xml.Tag annotationServerDependency = Xml.Tag.build(
                            "        <dependency>\n" +
                                    "                <groupId>org.cometd.java</groupId>\n" +
                                    "                <artifactId>cometd-java-annotation-server</artifactId>\n" +
                                    "                <version>${version.cometd}</version>\n" +
                                    "            </dependency>"
                    );

                    Xml.Tag clientCommonDependency = Xml.Tag.build(
                            "        <dependency>\n" +
                                    "                <groupId>org.cometd.java</groupId>\n" +
                                    "                <artifactId>cometd-java-client-common</artifactId>\n" +
                                    "                <version>${version.cometd}</version>\n" +
                                    "            </dependency>"
                    );

                    Xml.Tag javaCommonDependency = Xml.Tag.build(
                            "        <dependency>\n" +
                                    "                <groupId>org.cometd.java</groupId>\n" +
                                    "                <artifactId>cometd-java-common</artifactId>\n" +
                                    "                <version>${version.cometd}</version>\n" +
                                    "            </dependency>"
                    );

                    Xml.Tag websocketJavaxDependency = Xml.Tag.build(
                            "        <dependency>\n" +
                                    "                <groupId>org.cometd.java</groupId>\n" +
                                    "                <artifactId>cometd-java-client-websocket-javax</artifactId>\n" +
                                    "                <version>${version.cometd}</version>\n" +
                                    "            </dependency>"
                    );


                    List<Content> content = new ArrayList<>();
                    if (tag.getContent() != null) {
                        content.addAll(tag.getContent());
                    }

                    content.add(javaApiClientDependency);
                    content.add(annotationServerDependency);
                    content.add(clientCommonDependency);
                    content.add(javaCommonDependency);
                    content.add(websocketJavaxDependency);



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
