package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaVisitor;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.TypeTree;

public class ChangeStartConsumerReturnType extends Recipe {

    @Override
    public String getDisplayName() {
        return "Change startConsumer return type to void ";
    }

    @Override
    public String getDescription() {
        return "Changes startConsumer from boolean to void and removes return statement.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {

        return new JavaVisitor<ExecutionContext>() {

            @Override
            public J visitMethodDeclaration(J.MethodDeclaration method, ExecutionContext ctx) {

                J.ClassDeclaration enclosingClass =
                        getCursor().firstEnclosing(J.ClassDeclaration.class);

                if (enclosingClass != null
                        && "HexRoutePolicy".equals(enclosingClass.getSimpleName())
                        && "startConsumer".equals(method.getSimpleName())) {
                    method = method.withReturnTypeExpression(
                            TypeTree.build(" void")
                    );
                }
                return super.visitMethodDeclaration(method, ctx);
            }

            @Override
            public J visitReturn(J.Return returnStmt, ExecutionContext ctx) {

                J.MethodDeclaration enclosingMethod =
                        getCursor().firstEnclosing(J.MethodDeclaration.class);

                J.ClassDeclaration enclosingClass =
                        getCursor().firstEnclosing(J.ClassDeclaration.class);

                // ✅ ensure both class & method match
                if (enclosingClass == null
                        || enclosingMethod == null
                        || !"HexRoutePolicy".equals(enclosingClass.getSimpleName())
                        || !"startConsumer".equals(enclosingMethod.getSimpleName())) {
                    return returnStmt;
                }

                // ✅ return expr; → expr;
                return returnStmt.getExpression()
                        .withPrefix(returnStmt.getPrefix());
            }
        };
    }
}
