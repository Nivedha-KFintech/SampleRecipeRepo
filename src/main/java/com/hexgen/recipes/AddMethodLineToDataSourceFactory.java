package com.hexgen.recipes;

/**
 * Created by 2011627 on 02-12-2025.
 */

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.Statement;

public class AddMethodLineToDataSourceFactory extends Recipe {

    @Override
    public String getDisplayName() {
        return "Insert Method Line to DataSourceFactory";
    }

    @Override
    public String getDescription() {
        return "Adds a call to entityManagerFactory(datasourceSwitch(map)); immediately after infraPropsCache(); inside init() method.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

         //   private final JavaTemplate template = JavaTemplate.builder("entityManagerFactory(datasourceSwitch(map));").build();
//We can add multiple line also
            private final JavaTemplate blockTemplate = JavaTemplate.builder(
                    "entityManagerFactory(datasourceSwitch(map));" +
                            "\ninfraPropsCache();"
            ).build();

            @Override
            public J.Block visitBlock(J.Block block, ExecutionContext ctx) {
                J.Block b = super.visitBlock(block, ctx);

                J.MethodDeclaration enclosingMethod = getCursor().firstEnclosing(J.MethodDeclaration.class);

                if (enclosingMethod == null || !"init".equals(enclosingMethod.getSimpleName())) {
                    return b;
                }
                for (Statement stmt : b.getStatements()) {
                    if (!stmt.toString().contains("infraPropsCache(datasourceSwitch(map))")) {
                        continue;
                    }
                    if (stmt instanceof J.Try) {

                        J.Try tryStmt = (J.Try) stmt;
                        J.Block tryBlock = tryStmt.getBody();

                        if (tryBlock == null) {
                            continue;
                        }
                        for (Statement inner : tryBlock.getStatements()) {
                            if(inner.toString().contains("infraPropsCache(datasourceSwitch(map));")){
                                b = blockTemplate.apply(getCursor(), inner.getCoordinates().replace());
                            }else{
                                continue;
                            }
                            break;
                        }
                    } else {
                        b = blockTemplate.apply(getCursor(), stmt.getCoordinates().replace());
                        break;
                    }
                }

                return b;
            }
        };
    }
}
