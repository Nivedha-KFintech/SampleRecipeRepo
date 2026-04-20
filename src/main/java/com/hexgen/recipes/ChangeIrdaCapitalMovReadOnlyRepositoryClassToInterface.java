package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.J;

public class ChangeIrdaCapitalMovReadOnlyRepositoryClassToInterface extends Recipe {

    @Override
    public String getDisplayName() {
        return "Change class to interface";
    }

    @Override
    public String getDescription() {
        return "Converts ClassByRecipe from class to interface.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            @Override
            public J.ClassDeclaration visitClassDeclaration(
                    J.ClassDeclaration classDecl, ExecutionContext ctx) {

                classDecl = super.visitClassDeclaration(classDecl, ctx);

                // ✅ Target only this class
                if (!"IrdaCapitalMovReadOnlyRepository".equals(classDecl.getSimpleName())) {
                    return classDecl;
                }

                // ✅ Correct for your Rewrite version
                return classDecl.withKind(
                        J.ClassDeclaration.Kind.Type.Interface
                );
            }
        };
    }
}

