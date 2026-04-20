package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.tree.J;

import java.util.Comparator;

public class AddAnnotationToIrdaCapitalMovReadOnlyRepositoryImpl extends Recipe {

    @Override
    public String getDisplayName() {
        return "Add @Repository annotation";
    }

    @Override
    public String getDescription() {
        return "Adds @Repository annotation to IrdaCapitalMovReadOnlyRepositoryImpl.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            @Override
            public J.ClassDeclaration visitClassDeclaration(
                    J.ClassDeclaration classDecl, ExecutionContext ctx) {

                // ✅ ALWAYS call super first and reassign
                classDecl = super.visitClassDeclaration(classDecl, ctx);

                // ✅ Target only this class
                if (!"IrdaCapitalMovReadOnlyRepositoryImpl".equals(classDecl.getSimpleName())) {
                    return classDecl;
                }

                // ✅ Avoid duplicate annotation
                if (classDecl.getLeadingAnnotations().stream()
                        .anyMatch(a -> "Repository".equals(a.getSimpleName()))) {
                    return classDecl;
                }


                // ✅ Apply template and RETURN the result
                return JavaTemplate.builder("@Repository")
                        .build()
                        .apply(
                                getCursor(),
                                classDecl.getCoordinates().addAnnotation(
                                        Comparator.comparing(J.Annotation::getSimpleName)
                                )
                        );
            }
        };
    }
}
