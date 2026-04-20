package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.J;

public class RenameFindByIdToFindPortfolioSubReddById extends Recipe {

    @Override
    public String getDisplayName() {
        return "Rename findById to findPortfolioSubReddById";
    }

    @Override
    public String getDescription() {
        return "Renames findById(BigDecimal) to findPortfolioSubReddById(BigDecimal).";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            /* -------------------------------------------------
             * Rename METHOD DECLARATION
             * ------------------------------------------------- */
            @Override
            public J.MethodDeclaration visitMethodDeclaration(
                    J.MethodDeclaration method, ExecutionContext ctx) {

                method = super.visitMethodDeclaration(method, ctx);

                J.ClassDeclaration enclosing =
                        getCursor().firstEnclosing(J.ClassDeclaration.class);

                if (enclosing == null
                        || !"PortfolioBenefitRepository".contains(enclosing.getSimpleName())) {
                    return method;
                }

                if (!"findById".equals(method.getSimpleName())) {
                    return method;
                }

                // Ensure exactly one parameter
                if (method.getParameters().size() != 1) {
                    return method;
                }

                // Rename method
                return method.withName(
                        method.getName().withSimpleName(
                                "findPortfolioSubReddById"
                        )
                );
            }

            /* -------------------------------------------------
             * Rename METHOD INVOCATIONS
             * ------------------------------------------------- */
            @Override
            public J.MethodInvocation visitMethodInvocation(
                    J.MethodInvocation method, ExecutionContext ctx) {

                method = super.visitMethodInvocation(method, ctx);

                J.ClassDeclaration enclosing =
                        getCursor().firstEnclosing(J.ClassDeclaration.class);

                if (enclosing == null
                        || !"PortfolioSubredCancelSearchInDB".contains(enclosing.getSimpleName())) {
                    return method;
                }

                if (!"findById".equals(method.getSimpleName())) {
                    return method;
                }

                // Only when exactly one argument
                if (method.getArguments().size() != 1) {
                    return method;
                }

                return method.withName(
                        method.getName().withSimpleName(
                                "findPortfolioSubReddById"
                        )
                );
            }
        };
    }
}

