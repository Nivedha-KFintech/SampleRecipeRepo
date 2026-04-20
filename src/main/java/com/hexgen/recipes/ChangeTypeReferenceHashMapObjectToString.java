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

public class ChangeTypeReferenceHashMapObjectToString extends Recipe{

    private static final Set<String> TARGET_CLASSES =
            new HashSet<>(Arrays.asList("ChartPreferences", "UserPreferences"));

    private static final Set<String> TARGET_METHODS =
            new HashSet<>(Arrays.asList("deserializePrefs"));

    @Override
    public String getDisplayName() {
        return "Change TypeReference<HashMap<String, Object>> to <String, String>";
    }

    @Override
    public String getDescription() {
        return "Replaces TypeReference<HashMap<String, Object>> with "
                + "TypeReference<HashMap<String, String>>.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            /* -------------------------------------------------
             * Fix variable declaration type
             * ------------------------------------------------- */
            @Override
            public J.VariableDeclarations visitVariableDeclarations(
                    J.VariableDeclarations variables, ExecutionContext ctx) {

                variables = super.visitVariableDeclarations(variables, ctx);

                J.ClassDeclaration enclosingClass =
                        getCursor().firstEnclosing(J.ClassDeclaration.class);

                if (enclosingClass == null
                        || !TARGET_CLASSES.contains(enclosingClass.getSimpleName())) {
                    return variables;
                }

                J.MethodDeclaration enclosingMethod = getCursor().firstEnclosing(J.MethodDeclaration.class);

                if (enclosingMethod == null || !TARGET_METHODS.contains(enclosingMethod.getSimpleName())) {
                    return variables;
                }

                if (variables.getTypeExpression() == null) {
                    return variables;
                }

                String type = variables.getTypeExpression().toString();

                if ("TypeReference<HashMap<String, Object>>".equals(type)) {
                    return variables.withTypeExpression(
                            TypeTree.build(
                                    "TypeReference<HashMap<String, String>>"
                            )
                    );
                }

                return variables;
            }

            /* -------------------------------------------------
             * Fix anonymous new TypeReference<...>() {}
             * ------------------------------------------------- */
            @Override
            public J.NewClass visitNewClass(
                    J.NewClass newClass, ExecutionContext ctx) {

                newClass = super.visitNewClass(newClass, ctx);

                J.ClassDeclaration enclosingClass =
                        getCursor().firstEnclosing(J.ClassDeclaration.class);

                if (enclosingClass == null
                        || !TARGET_CLASSES.contains(enclosingClass.getSimpleName())) {
                    return newClass;
                }

                J.MethodDeclaration enclosingMethod = getCursor().firstEnclosing(J.MethodDeclaration.class);

                if (enclosingMethod == null || !TARGET_METHODS.contains(enclosingMethod.getSimpleName())) {
                    return newClass;
                }

                if (newClass.getClazz() == null) {
                    return newClass;
                }

                String clazz = newClass.getClazz().toString();

                if ("TypeReference<HashMap<String, Object>>".equals(clazz)) {
                    return newClass.withClazz(
                            TypeTree.build(
                                    " TypeReference<HashMap<String, String>>"
                            ) // Need one space before TypeReference
                    );
                }

                return newClass;
            }
        };
    }
}

