package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.tree.J;

public class UpdateReadOnlyRepositoryMethods extends Recipe {

    @Override
    public String getDisplayName() {
        return "Replace findOne with findById in IReadOnlyRepository";
    }

    @Override
    public String getDescription() {
        return "Replaces T findOne(ID id) with Optional<T> findById(BigDecimal id).";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            final JavaTemplate replacement =
                    JavaTemplate.builder(
                                    "Optional<T> findById(BigDecimal id);"
                            )
                            .build();

            @Override
            public J.MethodDeclaration visitMethodDeclaration(
                    J.MethodDeclaration method, ExecutionContext ctx) {

                method = super.visitMethodDeclaration(method, ctx);

                // ✅ Class condition
                J.ClassDeclaration enclosing =
                        getCursor().firstEnclosing(J.ClassDeclaration.class);

                if (enclosing == null
                        || !"IReadOnlyRepository".equals(enclosing.getSimpleName())) {
                    return method;
                }

                // ✅ Replace only findOne(...)
                if ("findOne".equals(method.getSimpleName())) {

                    maybeAddImport("java.util.Optional",null,false);
                    maybeAddImport("java.math.BigDecimal",null,false);

                    return replacement.apply(
                            getCursor(),
                            method.getCoordinates().replace()
                    );
                }

                return method;
            }
        };
    }
}
