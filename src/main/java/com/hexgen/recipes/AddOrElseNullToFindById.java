package com.hexgen.recipes;


import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.tree.J;

public class AddOrElseNullToFindById extends Recipe {

    @Override
    public String getDisplayName() {
        return "Add orElse(null) to findById calls";
    }

    @Override
    public String getDescription() {
        return "Wraps findById(...) calls with .orElse(null), preserving chained method calls.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            final JavaTemplate orElseTemplate =
                    JavaTemplate.builder("#{any()}.orElse(null)")
                            .build();

            @Override
            public J.MethodInvocation visitMethodInvocation(
                    J.MethodInvocation method, ExecutionContext ctx) {

                method = super.visitMethodInvocation(method, ctx);

                // Match: findById(...)
                if (!"findById".equals(method.getSimpleName())) {
                    return method;
                }

                // Already has .orElse(...)
                if (getCursor().getParentOrThrow().getValue() instanceof J.MethodInvocation) {
                    J.MethodInvocation parent =
                            (J.MethodInvocation) getCursor().getParentOrThrow().getValue();

                    if ("orElse".equals(parent.getSimpleName())) {
                        return method;
                    }
                }

                // Replace: findById(...) → findById(...).orElse(null)
                return orElseTemplate.apply(
                        getCursor(),
                        method.getCoordinates().replace(),
                        method
                );
            }
        };
    }
}

