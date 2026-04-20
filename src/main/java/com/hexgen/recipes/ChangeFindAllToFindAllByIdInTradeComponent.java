package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.J;

public class ChangeFindAllToFindAllByIdInTradeComponent extends Recipe {

    @Override
    public String getDisplayName() {
        return "Change findAll to findAllById in TradeComponent.on(RejectTradeEvent)";
    }

    @Override
    public String getDescription() {
        return "Renames hexgenUnauth.findAll(...) to findAllById(...) "
                + "only inside TradeComponent.on(RejectTradeEvent).";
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
                        || !"on".equals(enclosingMethod.getSimpleName())
                        || enclosingMethod.getParameters().size() != 1) {
                    return method;
                }

                // Parameter type check: RejectTradeEvent
                J.VariableDeclarations param =
                        (J.VariableDeclarations) enclosingMethod.getParameters().get(0);

                if (param.getTypeExpression() == null
                        || !"RejectTradeEvent"
                        .equals(param.getTypeExpression().toString())) {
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
