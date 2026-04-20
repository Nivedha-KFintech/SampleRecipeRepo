package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.xml.XmlIsoVisitor;
import org.openrewrite.xml.tree.Xml;

public class RemoveLeafScannerBean extends Recipe{

    @Override
    public String getDisplayName() {
        return "Remove leafScanner Spring bean";
    }

    @Override
    public String getDescription() {
        return "Removes the Spring XML bean with id='leafScanner'.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new XmlIsoVisitor<ExecutionContext>() {

            @Override
            public Xml.Tag visitTag(Xml.Tag tag, ExecutionContext ctx) {
                Xml.Tag t = super.visitTag(tag, ctx);

                // Only remove <bean id="leafScanner" ...>
                if ("bean".equals(t.getName())
                        && t.getAttributes().stream()
                        .anyMatch(a ->
                                "id".equals(a.getKey().getName())
                                        && "leafScanner".equals(a.getValue().getValue()))) {
                    return null; // 🚀 remove entire bean
                }

                return t;
            }
        };
    }
}

