package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.J;

public class ChangeDeleteToDeleteById extends Recipe {

    @Override
    public String getDisplayName() {
        return "Change delete(id) to deleteById(id)";
    }

    @Override
    public String getDescription() {
        return "Replaces savedQueryRepository.delete(id) with deleteById(id).";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            @Override
            public J.MethodInvocation visitMethodInvocation(
                    J.MethodInvocation method, ExecutionContext ctx) {

                method = super.visitMethodInvocation(method, ctx);

                J.MethodDeclaration enclosingMethod = getCursor().firstEnclosing(J.MethodDeclaration.class);

                if(enclosingMethod == null || !"deleteQuery".equals(enclosingMethod.getSimpleName())){
                    return method;
                }
                // Match: delete(...)
                if (!"delete".equals(method.getSimpleName())
                        || method.getArguments().size() != 1) {
                    return method;
                }

                // Match: savedQueryRepository.delete(...)
                if (method.getSelect() instanceof J.FieldAccess) {

                    J.FieldAccess fa = (J.FieldAccess) method.getSelect();

                    if ("savedQueryRepository"
                            .equals(fa.getName().getSimpleName())) {

                        // Rename method to deleteById
                        return method.withName(
                                method.getName().withSimpleName("deleteById")
                        );
                    }
                }

                return method;
            }
        };
    }
}
