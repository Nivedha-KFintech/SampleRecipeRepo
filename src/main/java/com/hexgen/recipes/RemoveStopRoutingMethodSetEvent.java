package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.J;

public class RemoveStopRoutingMethodSetEvent extends Recipe {

    @Override
    public String getDisplayName() {
        return "Remove event.getIn().setFault(true)";
    }

    @Override
    public String getDescription() {
        return "Removes event.getIn().setFault(true) method call.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            @Override
            public J.MethodInvocation visitMethodInvocation(
                    J.MethodInvocation method, ExecutionContext ctx) {

                method = super.visitMethodInvocation(method, ctx);

                // ✅ Class condition
                J.ClassDeclaration enclosingClass =
                        getCursor().firstEnclosing(J.ClassDeclaration.class);

                if (enclosingClass == null
                        || !"EtlS3ObjectFilter".equals(enclosingClass.getSimpleName())) {
                    return method;
                }

                // ✅ Method condition
                J.MethodDeclaration enclosingMethod =
                        getCursor().firstEnclosing(J.MethodDeclaration.class);

                if (enclosingMethod == null
                        || !"stopRouting".equals(enclosingMethod.getSimpleName())) {
                    return method;
                }


                if ("setFault".equals(method.getSimpleName())
                        && method.getArguments().size() == 1
                        && method.getArguments().get(0) instanceof J.Literal
                        && Boolean.TRUE.equals(
                        ((J.Literal) method.getArguments().get(0)).getValue())
                        && method.getSelect() instanceof J.MethodInvocation
                        && "getIn".equals(
                        ((J.MethodInvocation) method.getSelect()).getSimpleName())
                ) {
                    // ❌ remove: event.getIn().setFault(true);
                    return null;
                }

                return method;
            }
        };
    }
}