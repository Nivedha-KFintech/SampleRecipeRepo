package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.Comment;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.Javadoc;

import java.util.List;
import java.util.stream.Collectors;

public class RemoveCommentHexTransactionErrorHandler extends Recipe {

    @Override
    public String getDisplayName() {
        return "Remove Javadoc from HexTransactionErrorHandler constructor";
    }

    @Override
    public String getDescription() {
        return "Remove Javadoc from HexTransactionErrorHandler constructor";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            @Override
            public J.MethodDeclaration visitMethodDeclaration(
                    J.MethodDeclaration method, ExecutionContext ctx) {

                J.ClassDeclaration enclosing =
                        getCursor().firstEnclosing(J.ClassDeclaration.class);

                if (enclosing == null ||
                        !"HexTransactionErrorHandler".equals(enclosing.getSimpleName())) {
                    return method;
                }

                // Remove Javadoc completely
                List<?> commentsWithoutJavadoc = method.getComments().stream()
                        .filter(c -> !(c instanceof Javadoc))
                        .collect(Collectors.toList());

                return method.withComments((List<Comment>) commentsWithoutJavadoc);
            }
        };
    }
}
