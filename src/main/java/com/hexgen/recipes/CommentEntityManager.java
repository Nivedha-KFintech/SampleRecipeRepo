package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.Statement;

/**
 * Created by 2011627 on 02-12-2025.
 */
public class CommentEntityManager extends Recipe {

    @Override
    public String getDisplayName() {
        return "Comment entityManagerFactory calling line";
    }

    @Override
    public String getDescription() {
        return "Comment entityManagerFactory calling line";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            private final JavaTemplate template = JavaTemplate.builder("//entityManagerFactory(dataSource);").build();
            //We can add multiple line also
//            private final JavaTemplate blockTemplate = JavaTemplate.builder(
//                    "infraPropsCache();" +
//                            "\nentityManagerFactory(datasourceSwitch(map));"
//            ).build();

            @Override
            public J.Block visitBlock(J.Block block, ExecutionContext ctx) {
                J.Block b = super.visitBlock(block, ctx);

                J.MethodDeclaration enclosingMethod =
                        getCursor().firstEnclosing(J.MethodDeclaration.class);

                if (enclosingMethod == null ||
                        !"infraPropsCache".equals(enclosingMethod.getSimpleName())) {
                    return b;
                }
                for (Statement stmt : b.getStatements()) {

                    if (stmt.toString().trim().contains("entityManagerFactory(dataSource)")) {
                        b = template.apply(getCursor(), stmt.getCoordinates().replace());
                        break; // only once
                    }
                }
                return b;
            }
        };
    }
}