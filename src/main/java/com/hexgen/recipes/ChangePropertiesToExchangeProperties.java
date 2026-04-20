package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.TypeTree;

public class ChangePropertiesToExchangeProperties extends Recipe {

    @Override
    public String getDisplayName() {
        return "Change @Properties to @ExchangeProperties in SmartComponentRouter.route";
    }

    @Override
    public String getDescription() {
        return "Replaces @Properties with @ExchangeProperties only in "
                + "SmartComponentRouter.route method parameters.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            @Override
            public J.Annotation visitAnnotation(
                    J.Annotation annotation, ExecutionContext ctx) {

                annotation = super.visitAnnotation(annotation, ctx);

                // ✅ Class condition
                J.ClassDeclaration enclosingClass =
                        getCursor().firstEnclosing(J.ClassDeclaration.class);

                if (enclosingClass == null
                        || !"SmartComponentRouter".equals(enclosingClass.getSimpleName())) {
                    return annotation;
                }

                // ✅ Method condition
                J.MethodDeclaration enclosingMethod =
                        getCursor().firstEnclosing(J.MethodDeclaration.class);

                if (enclosingMethod == null
                        || !"route".equals(enclosingMethod.getSimpleName())) {
                    return annotation;
                }

                // ✅ Rename annotation
                // ✅ Rename annotation (@Properties → @ExchangeProperties)
                if ("Properties".equals(annotation.getSimpleName())) {
                    return annotation.withAnnotationType(
                            TypeTree.build("ExchangeProperties")
                    );
                }

                return annotation;
            }
        };
    }
}

