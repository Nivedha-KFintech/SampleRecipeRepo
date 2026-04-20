package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.J;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class RemoveEndpointInjectRef extends Recipe {

    private static final Set<String> TARGET_CLASSES =
            new HashSet<>(Arrays.asList("P0Router", "P1Router","GateKeeper","ArchiveManager","P1ExceptionHandler","AbstractHexGenFixComponent"));


    @Override
    public String getDisplayName() {
        return "Remove ref attribute from @EndpointInject in specific class";
    }

    @Override
    public String getDescription() {
        return "Rewrites @EndpointInject(ref = \"value\") to @EndpointInject(\"value\") "
                + "only inside some specific class.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            @Override
            public J.Annotation visitAnnotation(
                    J.Annotation annotation, ExecutionContext ctx) {

                annotation = super.visitAnnotation(annotation, ctx);

                // ✅ Class condition
//                J.ClassDeclaration enclosingClass =
//                        getCursor().firstEnclosing(J.ClassDeclaration.class);
//
//                if (enclosingClass == null
//                        || !TARGET_CLASSES.contains(enclosingClass.getSimpleName())) {
//                    return annotation;
//                }

                // ✅ Match @EndpointInject(ref = "...")
                if (!"EndpointInject".equals(annotation.getSimpleName())
                        || annotation.getArguments() == null
                        || annotation.getArguments().size() != 1) {
                    return annotation;
                }

                if (annotation.getArguments().get(0) instanceof J.Assignment) {

                    J.Assignment assignment =
                            (J.Assignment) annotation.getArguments().get(0);

                    if (assignment.getVariable() instanceof J.Identifier
                            && "ref".equals(
                            ((J.Identifier) assignment.getVariable()).getSimpleName())
                            && assignment.getAssignment() instanceof J.Literal) {

                        // ✅ Convert to positional argument
                        return annotation.withArguments(
                                Collections.singletonList(
                                        assignment.getAssignment()));
                    }
                }

                return annotation;
            }
        };
    }
}
