package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.J;

public class RemoveOrElseNullInFeederManager extends Recipe {

    @Override
    public String getDisplayName() {
        return "Remove specific orElse(null) in FeederManager.pushSecurityExercise";
    }

    @Override
    public String getDescription() {
        return "Removes orElse(null) only from "
                + "securityExercise.findById(payload.getListOfTradeID()) "
                + "inside FeederManager.pushSecurityExercise.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            @Override
            public J.MethodInvocation visitMethodInvocation(
                    J.MethodInvocation method, ExecutionContext ctx) {

                method = super.visitMethodInvocation(method, ctx);

                /* -----------------------------
                 * Class condition
                 * ----------------------------- */
                J.ClassDeclaration enclosingClass =
                        getCursor().firstEnclosing(J.ClassDeclaration.class);

                if (enclosingClass == null
                        || !"FeederManager".equals(enclosingClass.getSimpleName())) {
                    return method;
                }

                /* -----------------------------
                 * Method condition
                 * ----------------------------- */
                J.MethodDeclaration enclosingMethod =
                        getCursor().firstEnclosing(J.MethodDeclaration.class);

                if (enclosingMethod == null
                        || !"pushSecurityExercise"
                        .equals(enclosingMethod.getSimpleName())) {
                    return method;
                }

                /* -----------------------------
                 * Match: .orElse(null)
                 * ----------------------------- */
                if (!"orElse".equals(method.getSimpleName())
                        || method.getArguments().size() != 1
                        || !(method.getArguments().get(0) instanceof J.Literal)
                        || ((J.Literal) method.getArguments().get(0)).getValue() != null) {
                    return method;
                }

                /* -----------------------------
                 * Ensure select is: findById(...)
                 * ----------------------------- */
                if (!(method.getSelect() instanceof J.MethodInvocation)) {
                    return method;
                }

                J.MethodInvocation findById =
                        (J.MethodInvocation) method.getSelect();

                if (!"findById".equals(findById.getSimpleName())
                        || findById.getArguments().size() != 1) {
                    return method;
                }

                /* -----------------------------
                 * Ensure target is: securityExercise.findById(...)
                 * ----------------------------- */
                if (!(findById.getSelect() instanceof J.FieldAccess)) {
                    return method;
                }

                J.FieldAccess fa = (J.FieldAccess) findById.getSelect();

                if (!"securityExercise"
                        .equals(fa.getName().getSimpleName())) {
                    return method;
                }

                return findById;
            }
        };
    }
}
