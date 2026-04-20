package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.J;

import java.util.Collections;

public class RemoveCsvWriterSeparatorArgument extends Recipe {

    @Override
    public String getDisplayName() {
        return "Remove CSVWriter separator argument";
    }

    @Override
    public String getDescription() {
        return "Removes the separator argument from CSVWriter constructor calls.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            @Override
            public J.NewClass visitNewClass(
                    J.NewClass newClass, ExecutionContext ctx) {

                newClass = super.visitNewClass(newClass, ctx);

                J.MethodDeclaration enclosingMethod = getCursor().firstEnclosing(J.MethodDeclaration.class);

                if(enclosingMethod == null || !"gridViewWrapperToFile".equals(enclosingMethod.getSimpleName())){
                    return newClass;
                }

                // Match: new CSVWriter(...)
                if (newClass.getClazz() != null
                        && newClass.getClazz().toString().endsWith("CSVWriter")
                        && newClass.getArguments() != null
                        && newClass.getArguments().size() == 2) {

                    // Remove second argument (',')
                    return newClass.withArguments(
                            Collections.singletonList(
                                    newClass.getArguments().get(0)
                            )
                    );
                }

                return newClass;
            }
        };
    }
}

