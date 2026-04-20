package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.TypeTree;

import java.util.Collections;

public class ImplementsWithPropertiesParser extends Recipe {

    @Override
    public String getDisplayName() {
            return "Implement interface in HexCamelPropertiesParser ";
    }

    @Override
    public String getDescription() {
        return "Adds implements org.apache.camel.component.properties.PropertiesParser to HexCamelPropertiesParser .";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            @Override
            public J.ClassDeclaration visitClassDeclaration(
                    J.ClassDeclaration classDecl, ExecutionContext ctx) {

                // ✅ Target class
                if (!"HexCamelPropertiesParser".equals(classDecl.getSimpleName())) {
                    return classDecl;
                }

                // ✅ Prevent duplicate implements
                if (classDecl.getImplements() != null
                        && classDecl.getImplements().stream()
                        .anyMatch(t -> "PropertiesParser".equals(t.toString()))) {
                    return classDecl;
                }

                // ✅ Add import for interface
                maybeAddImport("org.apache.camel.component.properties.PropertiesParser", null, false);

                // ✅ Create implements type
                TypeTree interfaceType =
                        TypeTree.build("PropertiesParser");

                // ✅ Add to implements list
                if (classDecl.getImplements() == null) {
                    return classDecl.withImplements(
                            Collections.singletonList(interfaceType));
                }

                return classDecl.withImplements(
                        org.openrewrite.internal.ListUtils.concat(
                                classDecl.getImplements(),
                                interfaceType
                        )
                );
            }
        };
    }
}

