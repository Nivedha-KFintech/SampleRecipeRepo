package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.TypeTree;

public class ExtendIrdaCapitalMovReadOnlyRepositoryWithIReadOnlyRepository extends Recipe{

    @Override
    public String getDisplayName() {
        return "Extend IrdaCapitalMovReadOnlyRepository with IReadOnlyRepository";
    }

    @Override
    public String getDescription() {
        return "Adds extends IReadOnlyRepository to IrdaCapitalMovReadOnlyRepository";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            @Override
            public J.ClassDeclaration visitClassDeclaration(
                    J.ClassDeclaration classDecl, ExecutionContext ctx) {

                if (!"IrdaCapitalMovReadOnlyRepository".equals(classDecl.getSimpleName())) {
                    return classDecl;
                }

                if (classDecl.getExtends() != null) {
                    return classDecl;
                }

                maybeAddImport(
                        "com.hexgen.core.orm.finders.IReadOnlyRepository",null,false
                );
                maybeAddImport(
                        "com.hexgen.orm.IrdaCapitalMov",null,false
                );
                maybeAddImport(
                        "org.joda.time.LocalDate",null,false
                );
                maybeAddImport(
                        "java.math.BigDecimal",null,false
                );

                TypeTree extendType =
                        TypeTree.build("IReadOnlyRepository<IrdaCapitalMov, BigDecimal>");

                return classDecl.withExtends(extendType);
            }
        };
    }
}

