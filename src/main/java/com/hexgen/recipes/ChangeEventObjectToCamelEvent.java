package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.TypeTree;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class ChangeEventObjectToCamelEvent extends Recipe {

    private static final Set<String> TARGET_METHODS =
            new HashSet<>(Arrays.asList("notify","isEnabled"));

    @Override
    public String getDisplayName() {
        return "Change EventObject to CamelEvent in StartupValidationComponent";
    }

    @Override
    public String getDescription() {
        return "Replaces EventObject parameter type with CamelEvent "
                + "only in StartupValidationComponent for notify and isEnabled methods.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            @Override
            public J.VariableDeclarations visitVariableDeclarations(
                    J.VariableDeclarations variables, ExecutionContext ctx) {

                variables = super.visitVariableDeclarations(variables, ctx);

                // ✅ Class condition
                J.ClassDeclaration enclosingClass =
                        getCursor().firstEnclosing(J.ClassDeclaration.class);

                if (enclosingClass == null
                        || !"StartupValidationComponent".equals(enclosingClass.getSimpleName())) {
                    return variables;
                }

                J.MethodDeclaration enclosingMethod =
                        getCursor().firstEnclosing(J.MethodDeclaration.class);

                if (enclosingMethod == null
                        || !TARGET_METHODS.contains(enclosingMethod.getSimpleName())) {
                    return variables;
                }

                // ✅ Change EventObject → CamelEvent
                if (variables.getTypeExpression() != null
                        && "EventObject".equals(
                        variables.getTypeExpression().toString())) {

                    maybeAddImport("org.apache.camel.spi.CamelEvent",null,false);

                    return variables.withTypeExpression(
                            TypeTree.build("CamelEvent"));
                }

                return variables;
            }
        };
    }
}
