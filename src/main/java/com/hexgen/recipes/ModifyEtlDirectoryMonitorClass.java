package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.Statement;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class ModifyEtlDirectoryMonitorClass extends Recipe {

    @Override
    public String getDisplayName() {
        return "Remove leafScanner restart block and disable resetScannerEnabled";
    }

    @Override
    public String getDescription() {
        return "Removes leafScanner restart logic from resetScanner() and forces resetScannerEnabled() to return false.";
    }

    private static final Set<String> TARGET_METHODS =
            new HashSet<>(Arrays.asList("resetScanner", "resetScannerEnabled"));

    private final JavaTemplate returnFalseTemplate =
            JavaTemplate.builder("return false;").build();

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            @Override
            public Statement visitStatement(Statement statement, ExecutionContext ctx) {

                J.ClassDeclaration enclosingClass =
                        getCursor().firstEnclosing(J.ClassDeclaration.class);

                if (enclosingClass == null
                        || !"EtlDirectoryMonitor".equals(enclosingClass.getSimpleName())) {
                    return super.visitStatement(statement, ctx);
                }

                if (statement instanceof J.VariableDeclarations) {
                    J.VariableDeclarations vars = (J.VariableDeclarations) statement;

                    boolean isLeafScanner =
                            vars.getVariables().stream()
                                    .anyMatch(v -> "leafScanner".equals(v.getSimpleName()));

                    if (isLeafScanner) {
                        return null;
                    }
                }

                J.MethodDeclaration enclosingMethod =
                        getCursor().firstEnclosing(J.MethodDeclaration.class);

                if (enclosingMethod == null
                        || !TARGET_METHODS.contains(enclosingMethod.getSimpleName())) {
                    return super.visitStatement(statement, ctx);
                }

                /* -----------------------------------------
                 * resetScanner()
                 * ----------------------------------------- */
                if ("resetScanner".equals(enclosingMethod.getSimpleName())) {

                    // Remove leafScanner.stop(); and leafScanner.start();
                    if (statement instanceof J.MethodInvocation) {
                        J.MethodInvocation mi = (J.MethodInvocation) statement;

                        if (mi.getSelect() != null
                                && "leafScanner".equals(mi.getSelect().toString())
                                && ("stop".equals(mi.getSimpleName())
                                || "start".equals(mi.getSimpleName()))) {
                            return null;
                        }
                    }

                    // Remove try { Thread.sleep(...) } catch (...)
                    if (statement instanceof J.Try) {
                        J.Try tryStmt = (J.Try) statement;

                        boolean hasThreadSleep =
                                tryStmt.getBody().getStatements().stream()
                                        .anyMatch(s ->
                                                s instanceof J.MethodInvocation
                                                        && "sleep".equals(
                                                        ((J.MethodInvocation) s)
                                                                .getSimpleName()));

                        if (hasThreadSleep) {
                            return null;
                        }
                    }
                }

                /* -----------------------------------------
                 * resetScannerEnabled()
                 * ----------------------------------------- */
                if ("resetScannerEnabled".equals(enclosingMethod.getSimpleName())
                        && statement instanceof J.Return) {

                    return returnFalseTemplate.apply(
                            getCursor(),
                            statement.getCoordinates().replace()
                    );
                }

                return super.visitStatement(statement, ctx);
            }
        };
    }
}
