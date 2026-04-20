package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.NlsRewrite;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.J;

public class RemoveExistingLineFromFetchPortfolioMarketFacingList extends Recipe {

    @Override
    public String getDisplayName() {
        return "Remove List<PortfolioResponse> portfolioList = query.getResultList(); and return statement";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Remove List<PortfolioResponse> portfolioList = query.getResultList(); and return statement";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            @Override
            public J.VariableDeclarations visitVariableDeclarations(
                    J.VariableDeclarations vd, ExecutionContext ctx) {

                vd = super.visitVariableDeclarations(vd, ctx);

                // Restrict to method (optional but recommended)
                J.MethodDeclaration method =
                        getCursor().firstEnclosing(J.MethodDeclaration.class);

                if (method == null ||
                        !"fetchPortfolioMarketFacingList"
                                .equals(method.getSimpleName())) {
                    return vd;
                }

                if (vd.getTypeExpression() == null ||
                        !"List<PortfolioResponse>"
                                .equals(vd.getTypeExpression().toString())) {
                    return vd;
                }

                if (vd.getVariables().size() != 1) {
                    return vd;
                }

                if (vd.getVariables().get(0).getInitializer() == null ||
                        !vd.getVariables().get(0).getInitializer()
                                .toString().contains("query.getResultList")) {
                    return vd;
                }
                // ✅ DELETE the entire statement
                return null;
            }


            @Override
            public J.Return visitReturn(J.Return ret, ExecutionContext ctx) {
                ret = super.visitReturn(ret, ctx);

                // Restrict to method
                J.MethodDeclaration method =
                        getCursor().firstEnclosing(J.MethodDeclaration.class);

                if (method == null ||
                        !"fetchPortfolioMarketFacingList"
                                .equals(method.getSimpleName())) {
                    return ret;
                }

                // Match: return portfolioList;
                if (ret.getExpression() == null ||
                        !"portfolioList"
                                .equals(ret.getExpression().toString())) {
                    return ret;

                }

                // ✅ Replace ONE return statement with MULTIPLE statements
                return null;
            }
        };
    }
}

