package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.tree.J;

public class AddBodyToHexSpringTransactionPolicy extends Recipe {

    @Override
    public String getDisplayName() {
        return "Add fields and constructor to HexSpringTransactionPolicy";
    }

    @Override
    public String getDescription() {
        return "Add fields and constructor to HexSpringTransactionPolicy";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            @Override
            public J.ClassDeclaration visitClassDeclaration(
                    J.ClassDeclaration classDecl, ExecutionContext ctx) {

                if (!"HexSpringTransactionPolicy".equals(classDecl.getSimpleName())) {
                    return classDecl;
                }

                J.Block body = classDecl.getBody();
                if (body == null) {
                    return classDecl;
                }

                JavaTemplate template = JavaTemplate.builder(
                        "\n" +
                                "       private static final Logger logger = LoggerFactory.getLogger(HexSpringTransactionPolicy.class);\n" +
                                "\n" +
                                "        @Override\n" +
                                "        protected TransactionErrorHandler createTransactionErrorHandler(Route route, Processor processor, ErrorHandlerBuilder builder) {\n" +
                                "            //TODO is this required ?? how would this help??\n" +
                                "            super.createTransactionErrorHandler(route, processor, builder);\n" +
                                "            logger.debug(\"creating custom transaction error handler\");\n" +
                                "            TransactionErrorHandlerBuilder txBuilder = (TransactionErrorHandlerBuilder) builder;\n" +
                                "            return new HexTransactionErrorHandler(route.getCamelContext(), processor,\n" +
                                "                    txBuilder.getLogger(), txBuilder.getOnRedelivery(),\n" +
                                "                    txBuilder.getRedeliveryPolicy(), getTransactionTemplate(),\n" +
                                "                    txBuilder.getRetryWhilePolicy(route.getCamelContext()),\n" +
                                "                    txBuilder.getExecutorService(), txBuilder.getRollbackLoggingLevel(),\n" +
                                "                    txBuilder.getOnExceptionOccurred());\n" +
                                "        }\n"

                ).contextSensitive().build();

                maybeAddImport("org.apache.camel.Processor",null,false);
                maybeAddImport("org.apache.camel.Route",null,false);
                maybeAddImport("org.apache.camel.builder.ErrorHandlerBuilder",null,false);
                maybeAddImport("org.apache.camel.spring.spi.SpringTransactionPolicy",null,false);
                maybeAddImport("org.apache.camel.spring.spi.TransactionErrorHandler",null,false);
                maybeAddImport("org.apache.camel.spring.spi.TransactionErrorHandlerBuilder",null,false);
                maybeAddImport("org.slf4j.Logger",null,false);
                maybeAddImport("org.slf4j.LoggerFactory",null,false);


                // 🔑 Let Rewrite handle list replacement internally
                return template.apply(
                        getCursor(),
                        body.getCoordinates().lastStatement()
                );
            }
        };
    }
}

