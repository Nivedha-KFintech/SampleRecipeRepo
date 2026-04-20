package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.tree.J;

public class AddCsvWriterLineEndArgument extends Recipe {

    @Override
    public String getDisplayName() {
        return "Add CSVWriter DEFAULT_LINE_END argument";
    }

    @Override
    public String getDescription() {
        return "Adds CSVWriter.DEFAULT_LINE_END as the last argument to CSVWriter constructors.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            final JavaTemplate twoArgTemplate =
                    JavaTemplate.builder(
                            "new CSVWriter(#{any()}, #{any()}, " +
                                    "CSVWriter.DEFAULT_QUOTE_CHARACTER, " +
                                    "CSVWriter.DEFAULT_ESCAPE_CHARACTER, " +
                                    "CSVWriter.DEFAULT_LINE_END)"
                    ).build();

            final JavaTemplate fourArgTemplate =
                    JavaTemplate.builder(
                            "new CSVWriter(#{any()}, #{any()}, #{any()}, #{any()}, " +
                                    "CSVWriter.DEFAULT_LINE_END)"
                    ).build();

            @Override
            public J.NewClass visitNewClass(J.NewClass newClass, ExecutionContext ctx) {

                newClass = super.visitNewClass(newClass, ctx);

                if (newClass.getClazz() == null
                        || !"CSVWriter".equals(newClass.getClazz().toString())
                        || newClass.getArguments() == null) {
                    return newClass;
                }


                J.MethodDeclaration enclosingMethod = getCursor().firstEnclosing(J.MethodDeclaration.class);

                if(enclosingMethod == null || !"createTxt".equals(enclosingMethod.getSimpleName())){
                    return newClass;
                }
                // Case 1: CSVWriter(writer, separator)
                if (newClass.getArguments().size() == 2) {
                    return twoArgTemplate.apply(
                            getCursor(),
                            newClass.getCoordinates().replace(),
                            newClass.getArguments().toArray()
                    );
                }

                // Case 2: CSVWriter(writer, separator, X, Y)
                if (newClass.getArguments().size() == 4) {
                    return fourArgTemplate.apply(
                            getCursor(),
                            newClass.getCoordinates().replace(),
                            newClass.getArguments().toArray()
                    );
                }

                return newClass;
            }
        };
    }
}
