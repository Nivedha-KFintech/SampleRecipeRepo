package com.hexgen.recipes;


import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.TypeTree;

import java.util.Collections;

public class ChangeHexPGPUtilClassImplementsToExtends extends Recipe {

    @Override
    public String getDisplayName() {
        return "Change implements DataFormat to extends DefaultDataFormat";
    }

    @Override
    public String getDescription() {
        return "Replaces implements DataFormat with extends DefaultDataFormat in HexPGPUtil";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            @Override
            public J.ClassDeclaration visitClassDeclaration(
                    J.ClassDeclaration classDecl, ExecutionContext ctx) {

                // ✅ Target only HexPGPUtil
                if (!"HexPGPUtil".equals(classDecl.getSimpleName())) {
                    return classDecl;
                }

                // ✅ Remove implements DataFormat
                classDecl = classDecl.withImplements(Collections.emptyList());

                // ✅ Add extends DefaultDataFormat
                TypeTree extendsType = TypeTree.build("DefaultDataFormat");
                classDecl = classDecl.withExtends(extendsType);

                // ✅ Add import
                maybeAddImport("org.apache.camel.support.DefaultDataFormat", null, false);

                return classDecl;
            }
        };
    }

}
