package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.TypeTree;

import java.util.Collections;

public class ImplementsIrdaCapitalMovRepositoryCustomToIrdaCapitalMovReadOnlyRepositoryImplClass extends Recipe {

    @Override
    public String getDisplayName() {
        return "Implement interface in IrdaCapitalMovReadOnlyRepositoryImpl ";
    }

    @Override
    public String getDescription() {
        return "Implement interface in IrdaCapitalMovReadOnlyRepositoryImpl ";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            @Override
            public J.ClassDeclaration visitClassDeclaration(
                    J.ClassDeclaration classDecl, ExecutionContext ctx) {

                // ✅ Target class
                if (!"IrdaCapitalMovReadOnlyRepositoryImpl".equals(classDecl.getSimpleName())) {
                    return classDecl;
                }

                // ✅ Prevent duplicate implements
                if (classDecl.getImplements() != null
                        && classDecl.getImplements().stream()
                        .anyMatch(t -> "IrdaCapitalMovRepositoryCustom".equals(t.toString()))) {
                    return classDecl;
                }

                // ✅ Add import for interface
                maybeAddImport("com.hexgen.orm.IrdaCapitalMov", null, false);

                // ✅ Create implements type
                TypeTree interfaceType =
                        TypeTree.build("IrdaCapitalMovRepositoryCustom");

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