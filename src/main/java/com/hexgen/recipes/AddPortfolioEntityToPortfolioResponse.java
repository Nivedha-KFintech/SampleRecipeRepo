package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.tree.J;

public class AddPortfolioEntityToPortfolioResponse extends Recipe {

    @Override
    public String getDisplayName() {
        return "Add portfolioEntity field, constructor, getter and setter to Product POJO";
    }

    @Override
    public String getDescription() {
        return "Adds portfolioEntity field and related methods to Product.java if missing.";
    }

    @Override
    public JavaIsoVisitor<ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            @Override
            public J.ClassDeclaration visitClassDeclaration(
                    J.ClassDeclaration classDecl, ExecutionContext ctx) {

                classDecl = super.visitClassDeclaration(classDecl, ctx);

                if (!"PortfolioResponse".equals(classDecl.getSimpleName())) {
                    return classDecl;
                }

                String bodyText = classDecl.getBody().printTrimmed(getCursor());

                boolean hasField = bodyText.contains("portfolioEntity");
                boolean hasConstructor = bodyText.contains("Product(Portfolio portfolioEntity)");
                boolean hasGetter = bodyText.contains("getPortfolioEntity");
                boolean hasSetter = bodyText.contains("setPortfolioEntity");

                StringBuilder toAdd = new StringBuilder();

                if (!hasField) {
                    toAdd.append("private Portfolio portfolioEntity;\n\n");
                }

                if (!hasConstructor) {
                    toAdd.append(
                            "public PortfolioResponse(Portfolio portfolioEntity) {\n" +
                                    "    this.portfolioEntity = portfolioEntity;\n" +
                                    "}\n\n"
                    );
                }

                if (!hasGetter) {
                    toAdd.append(
                            "public Portfolio getPortfolioEntity() {\n" +
                                    "    return portfolioEntity;\n" +
                                    "}\n\n"
                    );
                }

                if (!hasSetter) {
                    toAdd.append(
                            "public void setPortfolioEntity(Portfolio portfolioEntity) {\n" +
                                    "    this.portfolioEntity = portfolioEntity;\n" +
                                    "}\n"
                    );
                }

                if (toAdd.length() == 0) {
                    return classDecl;
                }

                JavaTemplate template = JavaTemplate.builder(toAdd.toString())
                        .build();

                return template.apply(
                        getCursor(),
                        classDecl.getBody().getCoordinates().lastStatement()
                );
            }

        };
    }
}
