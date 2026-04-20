package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.NlsRewrite;
import org.openrewrite.Recipe;
import org.openrewrite.java.JavaVisitor;
import org.openrewrite.java.tree.J;

import java.util.Collections;

/**
 * Created by 2011627 on 28-11-2025.
 */
public class RemoveMethodArgument extends Recipe{
    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Remove method argument";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Remove infraPropsCache method argument";
    }

    @Override
    public JavaVisitor<ExecutionContext> getVisitor() {
        return new JavaVisitor<ExecutionContext>() {

            @Override
            public J visitMethodDeclaration(J.MethodDeclaration method, ExecutionContext ctx) {
                // match method name
                if (method.getSimpleName().equals("infraPropsCache")
                        && method.getParameters().size() == 1) {

                    // remove the parameter
                    return method.withParameters(Collections.emptyList());
                }
                return super.visitMethodDeclaration(method, ctx);
            }
        };
    }
}
