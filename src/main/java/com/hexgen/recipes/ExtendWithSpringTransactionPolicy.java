package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.TypeTree;

public class ExtendWithSpringTransactionPolicy extends Recipe{

    @Override
    public String getDisplayName() {
        return "Extend HexSpringTransactionPolicy with SpringTransactionPolicy";
    }

    @Override
    public String getDescription() {
        return "Adds extends SpringTransactionPolicy to HexSpringTransactionPolicy";
    }
    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            @Override
            public J.ClassDeclaration visitClassDeclaration(
                    J.ClassDeclaration classDecl, ExecutionContext ctx) {

                if (!"HexSpringTransactionPolicy".equals(classDecl.getSimpleName())) {
                    return classDecl;
                }

                if (classDecl.getExtends() != null) {
                    return classDecl;
                }

                maybeAddImport(
                        "org.apache.camel.spring.spi.SpringTransactionPolicy",null,false
                );

                TypeTree extendType =
                        TypeTree.build("SpringTransactionPolicy");

                return classDecl.withExtends(extendType);
            }
        };
    }
}
