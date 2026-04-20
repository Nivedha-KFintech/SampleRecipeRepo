package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.tree.J;

public class ChangeStopRouteCall extends Recipe {

    @Override
    public String getDisplayName() {
        return "Change hexContext.stopRoute to getRouteController().stopRoute";
    }

    @Override
    public String getDescription() {
        return "Change hexContext.stopRoute to getRouteController().stopRoute";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {

        return new JavaIsoVisitor<ExecutionContext>() {

            @Override
            public J.MethodInvocation visitMethodInvocation(
                    J.MethodInvocation method, ExecutionContext ctx) {

                method = super.visitMethodInvocation(method, ctx);

                J.ClassDeclaration enclosingClass =
                        getCursor().firstEnclosing(J.ClassDeclaration.class);

                if (enclosingClass == null
                        || !"RouteController".equals(enclosingClass.getSimpleName())) {
                    return method;
                }

                String methodName = method.getSimpleName();
                if (!( "stopRoute".equals(methodName)
                        || "startRoute".equals(methodName) )
                        || method.getSelect() == null
                        || method.getArguments().size() != 1) {
                    return method;
                }

                if (!(method.getSelect() instanceof J.Identifier)
                        || !"hexContext".equals(
                        ((J.Identifier) method.getSelect()).getSimpleName())) {
                    return method;
                }

                JavaTemplate template = JavaTemplate.builder(
                        "#{any()}.getRouteController()." + methodName + "(#{any()})"
                ).build();

                return template.apply(
                        getCursor(),
                        method.getCoordinates().replace(),
                        method.getSelect(),
                        method.getArguments().get(0)
                );
            }
        };
    }
}
