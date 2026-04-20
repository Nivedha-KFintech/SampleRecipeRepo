package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.TypeTree;

import java.util.List;
import java.util.stream.Collectors;

public class RemovePropertiesResolverFromHexPropertiesBean extends Recipe {

    @Override
    public String getDisplayName() {
        return "Remove PropertiesResolver from HexPropertiesBean";
    }

    @Override
    public String getDescription() {
        return "Removes implements PropertiesResolver and the resolveProperties method "
                + "from HexPropertiesBean.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            @Override
            public J.ClassDeclaration visitClassDeclaration(
                    J.ClassDeclaration classDecl, ExecutionContext ctx) {

                classDecl = super.visitClassDeclaration(classDecl, ctx);

                if (!"HexPropertiesBean".equals(classDecl.getSimpleName())
                        || classDecl.getImplements() == null) {
                    return classDecl;
                }

                List<TypeTree> updated =
                        classDecl.getImplements().stream()
                                .filter(t -> !"PropertiesResolver".equals(t.toString()))
                                .collect(Collectors.toList());

                return updated.isEmpty()
                        ? classDecl.withImplements(null)
                        : classDecl.withImplements(updated);
            }

            @Override
            public J.MethodDeclaration visitMethodDeclaration(
                    J.MethodDeclaration method, ExecutionContext ctx) {

                method = super.visitMethodDeclaration(method, ctx);

                // Class condition
                J.ClassDeclaration enclosingClass =
                        getCursor().firstEnclosing(J.ClassDeclaration.class);

                if (enclosingClass == null
                        || !"HexPropertiesBean".equals(enclosingClass.getSimpleName())) {
                    return method;
                }

                // Remove the overridden method
                if ("resolveProperties".equals(method.getSimpleName())) {
                    return null; // removes method + @Override
                }

                return method;
            }
        };
    }
}
