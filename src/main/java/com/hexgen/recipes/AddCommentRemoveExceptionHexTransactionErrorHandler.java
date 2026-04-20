package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.Comment;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.Javadoc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class AddCommentRemoveExceptionHexTransactionErrorHandler extends Recipe {

    @Override
    public String getDisplayName() {
        return "Add constructor Javadoc to HexTransactionErrorHandler";
    }

    @Override
    public String getDescription() {
        return "Safely adds Javadoc to the no-args constructor of HexTransactionErrorHandler";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {

        return new JavaIsoVisitor<ExecutionContext>() {

            @Override
            public J.ClassDeclaration visitClassDeclaration(
                    J.ClassDeclaration classDecl, ExecutionContext ctx) {

                // Scope early: only this class
                if (!"HexTransactionErrorHandler".equals(classDecl.getSimpleName())) {
                    return classDecl;
                }
                return super.visitClassDeclaration(classDecl, ctx);
            }

            @Override
            public J.MethodDeclaration visitMethodDeclaration(
                    J.MethodDeclaration method, ExecutionContext ctx) {

                // Only no-args constructor
                if (method.getSimpleName().equalsIgnoreCase("HexTransactionErrorHandler")) {

                    // Build Javadoc body manually (6.x way)
                    List<Javadoc> body = Collections.singletonList(
                            new Javadoc.Text(
                                    UUID.randomUUID(),
                                    method.getMarkers(),
                                    "\n" +
                                            " * Creates the transaction error handler.\n" +
                                            " *\n" +
                                            " * @param camelContext                 the camel context\n" +
                                            " * @param output                       outer processor that should use this default error handler\n" +
                                            " * @param logger                       logger to use for logging failures and redelivery attempts\n" +
                                            " * @param redeliveryProcessor          an optional processor to run before redelivery attempt\n" +
                                            " * @param redeliveryPolicy             policy for redelivery\n" +
                                            " * @param transactionTemplate          the transaction template\n" +
                                            " * @param retryWhile                   retry while\n" +
                                            " * @param executorService              the {@link ScheduledExecutorService} to be used for redelivery thread pool. Can be <tt>null</tt>.\n" +
                                            " * @param rollbackLoggingLevel         logging level to use for logging transaction rollback occurred\n" +
                                            " * @param onExceptionOccurredProcessor a custom {@link Processor} to process the {@link Exchange} just after an exception was thrown.\n" +
                                            " \n"
                            )
                    );

                    Javadoc.DocComment docComment = new Javadoc.DocComment(UUID.randomUUID(),
                            method.getMarkers(),
                            body,
                            ""
                    );

                    List<Comment> comments = new ArrayList<>();
                    comments.add(docComment);
                    comments.addAll(method.getComments());
                    return method.withComments(comments);

                }  if (method.getThrows() != null && !method.getThrows().isEmpty()) {
                    boolean hasException = method.getThrows().stream()
                            .anyMatch(t -> "Exception".equals(t.toString()));
                    if (hasException) {
                        return method.withThrows(Collections.emptyList());
                    }
                    return method;
                }
                else{
                    return method;
                }
            }
        };
    }
}
