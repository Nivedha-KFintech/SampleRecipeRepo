package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.J;

public class ChangeFindAllToFindAllByIdHoldingManagerImpl extends Recipe {

    @Override
    public String getDisplayName() {
        return "Change findAll to findAllById in HoldingManagerImpl.convertMasterDOToMarketFeedChangedDO";
    }

    @Override
    public String getDescription() {
        return "Rename findAll(...) to findAllById(...) "
                + "only inside TradeComponent.convertMasterDOToMarketFeedChangedDO.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            @Override
            public J.MethodInvocation visitMethodInvocation(
                    J.MethodInvocation method, ExecutionContext ctx) {

                method = super.visitMethodInvocation(method, ctx);


                /* -----------------------------
                 * Method condition
                 * ----------------------------- */
                J.MethodDeclaration enclosingMethod =
                        getCursor().firstEnclosing(J.MethodDeclaration.class);

                if (enclosingMethod == null
                        || !"convertMasterDOToMarketFeedChangedDO".equals(enclosingMethod.getSimpleName())) {
                    return method;
                }

                /* -----------------------------
                 * Match findAll(...)
                 * ----------------------------- */
                if ("findAll".equals(method.getSimpleName())
                        && method.getArguments().size() == 1) {

                    return method.withName(
                            method.getName().withSimpleName("findAllById")
                    );
                }

                return method;
            }
        };
    }
}

