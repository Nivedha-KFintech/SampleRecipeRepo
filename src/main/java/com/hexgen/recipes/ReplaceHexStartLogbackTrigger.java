package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.tree.J;

public class ReplaceHexStartLogbackTrigger extends Recipe{

    @Override
    public String getDisplayName() {
        return "Replace activeFile size handling block";
    }

    @Override
    public String getDescription() {
        return "Replaces legacy maxFileSize logic with FileSize-based logic inside activeFile exists check.";
    }
    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            private final JavaTemplate replacementTemplate =
                    JavaTemplate.builder(
                                    "if (activeFile.exists() && activeFile.length() > 0) {\n" +
                                            "    String maxFileSize = \"25MB\"; // need to fix this if this file is in use\n" +
                                            "    setMaxFileSize(FileSize.valueOf(\"1\"));\n" +
                                            "    super.isTriggeringEvent(activeFile, event);\n" +
                                            "    setMaxFileSize(FileSize.valueOf(maxFileSize));\n" +
                                            "    return true;\n" +
                                            "}"
                            )
                            .build();

            @Override
            public J.ClassDeclaration visitClassDeclaration(
                    J.ClassDeclaration classDecl, ExecutionContext ctx) {

                if (!"HexStartLogbackTrigger".equals(classDecl.getSimpleName())) {
                    return classDecl;
                }
                return super.visitClassDeclaration(classDecl, ctx);
            }

            @Override
            public J.MethodDeclaration visitMethodDeclaration(
                    J.MethodDeclaration method, ExecutionContext ctx) {

                if (!"isTriggeringEvent".equals(method.getSimpleName())
                ) {
                    return method;
                }
                return super.visitMethodDeclaration(method, ctx);
            }

            @Override
            public J.If visitIf(J.If iff, ExecutionContext ctx) {
                J.If i = super.visitIf(iff, ctx);

                if (i.getIfCondition().toString().trim()
                        .contains("(activeFile.exists() && activeFile.length() > 0)") &&
                        !i.getThenPart().toString().trim().contains("FileSize.valueOf")) {

                    maybeAddImport("ch.qos.logback.core.util.FileSize",null,false);

                    return replacementTemplate.apply(
                            getCursor(),
                            i.getCoordinates().replace()
                    );

                }
                return i;
            }

        };
    }
}
