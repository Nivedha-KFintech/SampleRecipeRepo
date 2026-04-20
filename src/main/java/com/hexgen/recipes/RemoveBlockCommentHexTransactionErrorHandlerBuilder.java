package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.Comment;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.Space;

import java.util.List;
import java.util.stream.Collectors;

public class RemoveBlockCommentHexTransactionErrorHandlerBuilder extends Recipe{

    @Override
    public String getDisplayName() {
        return "Remove block comment above class";
    }

    @Override
    public String getDescription() {
        return "Removes block comments (/* */) that appear directly above a class declaration.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {

        return new JavaIsoVisitor<ExecutionContext>() {

            @Override
            public J.ClassDeclaration visitClassDeclaration(
                    J.ClassDeclaration classDecl, ExecutionContext ctx) {

                if (!"HexTransactionErrorHandlerBuilder".equals(classDecl.getSimpleName())) {
                    return classDecl;
                }

                Space prefix = classDecl.getPrefix();

                if (prefix.getComments().isEmpty()) {
                    return classDecl;
                }

                List<Comment> remainingComments =
                        prefix.getComments().stream()
                                .filter(c -> !c.isMultiline()) // remove /* */
                                .collect(Collectors.toList());

                if (remainingComments.size() == prefix.getComments().size()) {
                    return classDecl;
                }

                return classDecl.withPrefix(
                        prefix.withComments(remainingComments)
                );
            }
        };
    }
}
