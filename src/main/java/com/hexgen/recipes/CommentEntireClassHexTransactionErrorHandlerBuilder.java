package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaVisitor;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.Space;

import java.util.Collections;

public class CommentEntireClassHexTransactionErrorHandlerBuilder extends Recipe {

    @Override
    public String getDisplayName() {
        return "Comment entire Java file for a specific class";
    }

    @Override
    public String getDescription() {
        return "Comments the entire Java source file when it contains the specified class.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {

        return new JavaVisitor<ExecutionContext>() {

            @Override
            public J.CompilationUnit visitCompilationUnit(
                    J.CompilationUnit cu, ExecutionContext ctx) {

                boolean containsTargetClass =
                        cu.getClasses().stream()
                                .anyMatch(c ->
                                        "HexTransactionErrorHandlerBuilder"
                                                .equals(c.getSimpleName())
                                );

                if (!containsTargetClass) {
                    return cu;
                }

                // Convert entire source to a block comment
                String originalSource = cu.printAll();

                Space commentedPrefix = Space.build(
                        "/*\n" + originalSource + "\n*/",
                        Collections.emptyList()
                );

                return cu
                        .withPrefix(commentedPrefix)
                        .withPackageDeclaration(null)
                        .withImports(Collections.emptyList())
                        .withClasses(Collections.emptyList());
            }
        };
    }
}
