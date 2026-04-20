package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.Statement;

import java.util.List;
import java.util.stream.Collectors;

public class ReplaceHexTransactionErrorHandler extends Recipe {

    @Override
    public String getDisplayName() {
        return "Add logger field, debug line, import statement to HexTransactionErrorHandler";
    }

    @Override
    public String getDescription() {
        return "Adds Logger field, logger.debug(\"custom process\"),import statement to process method.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor()    {

        return new JavaIsoVisitor<ExecutionContext>() {

            private final JavaTemplate loggerFieldTemplate =
                    JavaTemplate.builder(
                                    "private static final Logger logger = " +
                                            "LoggerFactory.getLogger(HexTransactionErrorHandler.class);"
                            )
                            .imports(
                                    "org.slf4j.Logger",
                                    "org.slf4j.LoggerFactory"
                            )
                            .build();

            private final JavaTemplate loggerStatementTemplate =
                    JavaTemplate.builder("logger.debug(\"custom process\");")
                            .build();

            @Override
            public J.ClassDeclaration visitClassDeclaration(
                    J.ClassDeclaration classDecl, ExecutionContext ctx) {

                if (!"HexTransactionErrorHandler".equals(classDecl.getSimpleName())) {
                    return super.visitClassDeclaration(classDecl, ctx);
                }

                boolean loggerExists = classDecl.getBody().getStatements().stream()
                        .filter(J.VariableDeclarations.class::isInstance)
                        .map(J.VariableDeclarations.class::cast)
                        .anyMatch(v ->
                                v.getVariables().get(0).getSimpleName().equals("logger")
                        );

                if (!loggerExists) {
                    classDecl = loggerFieldTemplate.apply(
                            getCursor(),
                            classDecl.getBody().getCoordinates().firstStatement()
                    );
                }

                return super.visitClassDeclaration(classDecl, ctx);
            }

            @Override
            public J.MethodDeclaration visitMethodDeclaration(
                    J.MethodDeclaration method, ExecutionContext ctx) {

                J.ClassDeclaration enclosing =
                        getCursor().firstEnclosing(J.ClassDeclaration.class);

                if (enclosing == null
                        || !"HexTransactionErrorHandler".equals(enclosing.getSimpleName())) {
                    return method;
                }

                if (method.isConstructor()) {

                    // 1️⃣ Remove constructor parameter
                    List<Statement> newParams = method.getParameters().stream()
                            .filter(p ->
                                    !p.toString().contains("ExceptionPolicyStrategy")
                            )
                            .collect(Collectors.toList());

                    method = method.withParameters(newParams);

                    // 2️⃣ Remove argument from super(...)
                    if (method.getBody() != null) {
                        method = method.withBody(
                                method.getBody().withStatements(
                                        method.getBody().getStatements().stream()
                                                .map(st -> {
                                                    if (st instanceof J.MethodInvocation) {
                                                        J.MethodInvocation mi = (J.MethodInvocation) st;
                                                        if ("super".equals(mi.getSimpleName())) {
                                                            return mi.withArguments(
                                                                    mi.getArguments().stream()
                                                                            .filter(arg ->
                                                                                    !arg.toString().equals("exceptionPolicyStrategy")
                                                                            )
                                                                            .collect(Collectors.toList())
                                                            );
                                                        }
                                                    }
                                                    return st;
                                                })
                                                .collect(Collectors.toList())
                                )
                        );
                    }


                    return method;
                }


                if (!"process".equals(method.getSimpleName())
                        || method.getParameters().size() < 0
                        || method.getBody() == null) {
                    return method;
                }

                boolean alreadyPresent = method.getBody().getStatements().stream()
                        .anyMatch(s ->
                                s.toString().contains("logger.debug(\"custom process\")")
                        );

                if (alreadyPresent) {
                    return method;
                }

                maybeAddImport("org.slf4j.Logger",null,false);
                maybeAddImport("org.slf4j.LoggerFactory",null,false);
                return loggerStatementTemplate.apply(
                        getCursor(),
                        method.getBody().getCoordinates().firstStatement()
                );
            }
        };
    }
}
