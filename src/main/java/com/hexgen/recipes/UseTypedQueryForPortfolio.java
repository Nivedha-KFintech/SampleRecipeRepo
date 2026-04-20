package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.NlsRewrite;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.TypeTree;

public class UseTypedQueryForPortfolio extends Recipe {

    @Override
    public String getDisplayName() {
        return "Replace Query with TypedQuery<Portfolio>";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Replace Query with TypedQuery<Portfolio>";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            @Override
            public J.VariableDeclarations visitVariableDeclarations(
                    J.VariableDeclarations variables, ExecutionContext ctx) {

                variables = super.visitVariableDeclarations(variables, ctx);
                // 🔒 Restrict to specific method
                J.MethodDeclaration method =
                        getCursor().firstEnclosing(J.MethodDeclaration.class);

                if (method == null ||
                        !"fetchPortfolioMarketFacingList"
                                .equals(method.getSimpleName())) {
                    return variables;
                }

                if (variables.getTypeExpression() == null) {
                    return variables;
                }

                if (variables.getVariables().size() != 1) {
                    return variables;
                }

                J.VariableDeclarations.NamedVariable var =
                        variables.getVariables().get(0);

                if (!(var.getInitializer() instanceof J.MethodInvocation)) {
                    return variables;
                }

                J.MethodInvocation mi =
                        (J.MethodInvocation) var.getInitializer();

                if (!"createQuery".equals(mi.getSimpleName())) {
                    return variables;
                }

                String type = variables.getTypeExpression().toString();

                if ("Query".equals(type) || "javax.persistence.Query".equals(type)) {
                    return variables.withTypeExpression(
                            TypeTree.build(
                                    "TypedQuery<Portfolio>"
                            )
                    );
                }

                return variables;
            }
        };
    }
}

