package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.NlsRewrite;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.Statement;

import java.util.List;

public class AddMutipleLinesToFetchportfolioMarketFacingList extends Recipe {

    @Override
    public String getDisplayName() {
        return "Replace portfolio resultList with response mapping loop";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Replace portfolio resultList with response mapping loop";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            @Override
            public J.MethodDeclaration visitMethodDeclaration(
                    J.MethodDeclaration method, ExecutionContext ctx) {

                // Target specific method
                if (!method.getSimpleName().equals("fetchPortfolioMarketFacingList")) {
                    return method;
                }

                if (method.getBody() == null) {
                    return method;
                }

                List<Statement> statements = method.getBody().getStatements();

                // Prevent duplicate insertion
                boolean alreadyAdded = statements.stream()
                        .anyMatch(s -> s.printTrimmed(getCursor())
                                .contains("query.getResultList"));

                if (alreadyAdded) {
                    return method;
                }

                // Code to add
                JavaTemplate template = JavaTemplate.builder(
                                "List<Portfolio> portfolios = query.getResultList();\n" +
                                        "List<PortfolioResponse> responses = new ArrayList<>();\n" +
                                        "for (Portfolio p : portfolios) {\n" +
                                        "    responses.add(new PortfolioResponse(p));\n" +
                                        "}\n" +
                                        "return responses;"
                        )
                        .build();

                J.MethodDeclaration m = template.apply(
                        getCursor(),
                        method.getBody().getCoordinates().lastStatement()
                );

                return m;
            }

        };
    }
}

