package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.tree.J;

public class AddBodyToHexCamelPropertiesParser extends Recipe {

    @Override
    public String getDisplayName() {
        return "Add methods to PropertiesParser";
    }

    @Override
    public String getDescription() {
        return "Add methods to PropertiesParser";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            @Override
            public J.ClassDeclaration visitClassDeclaration(
                    J.ClassDeclaration classDecl, ExecutionContext ctx) {

                if (!"HexCamelPropertiesParser".equals(classDecl.getSimpleName())) {
                    return classDecl;
                }

                J.Block body = classDecl.getBody();
                if (body == null) {
                    return classDecl;
                }

                JavaTemplate template = JavaTemplate.builder(
                        "\n" +
                                "     private static final Logger logger = LoggerFactory.getLogger(HexCamelPropertiesParser.class);\n" +
                                "\n" +
                                "    @Autowired\n" +
                                "    HexPropertiesBean hexProperties;\n" +
                                "\n" +
                                "    @Override\n" +
                                "    public String parseUri(String text, PropertiesLookup properties, boolean fallback, boolean keepUnresolvedOptional) throws IllegalArgumentException {\n" +
                                "        return \"\";\n" +
                                "    }\n" +
                                "\n" +
                                "    @Override\n" +
                                "    public String parseProperty(String key, String value, PropertiesLookup properties) {\n" +
                                "        logger.trace(\"parseProperty \" + key + \" -> \" + value);\n" +
                                "        return hexProperties.getUnresolvedProperties().getProperty(key, value);\n" +
                                "    }"

                ).contextSensitive().build();

                maybeAddImport("org.apache.camel.component.properties.PropertiesLookup",null,false);
                maybeAddImport("org.springframework.beans.factory.annotation.Autowired",null,false);
                maybeAddImport("org.slf4j.Logger",null,false);
                maybeAddImport("org.slf4j.LoggerFactory",null,false);


                // 🔑 Let Rewrite handle list replacement internally
                return template.apply(
                        getCursor(),
                        body.getCoordinates().lastStatement()
                );
            }
        };
    }
}


