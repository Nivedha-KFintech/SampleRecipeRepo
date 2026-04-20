package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.tree.J;

public class ReplaceGenerateMarketPricesBody extends Recipe {

    @Override
    public String getDisplayName() {
        return "Replace generateMarketPrices method body";
    }

    @Override
    public String getDescription() {
        return "Replaces the entire body of generateMarketPrices() with a new implementation including CsvException handling.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            private final JavaTemplate bodyTemplate =
                    JavaTemplate.builder(
                                    "\n" +
                                            "    ThreadLocalRandom rnd = ThreadLocalRandom.current();\n" +
                                            "    NumberFormat formatter = new DecimalFormat(\"#0.00\");\n" +
                                            "\n" +
                                            "    // read csv file\n" +
                                            "    try {\n" +
                                            "        FileReader fileReader = new FileReader(fileName);\n" +
                                            "        CSVReader reader = new CSVReader(fileReader);\n" +
                                            "        List<String[]> list = reader.readAll();\n" +
                                            "        reader.close();\n" +
                                            "        fileReader.close();\n" +
                                            "\n" +
                                            "        List<String> securityCodes = securityListProvider.getSecurityCodes(securityCodeType);\n" +
                                            "\n" +
                                            "        Map<String, MarketData> data = list.stream()\n" +
                                            "                .filter(o -> securityCodes.contains(o[0]))\n" +
                                            "                .map(o -> {\n" +
                                            "                    // get sec, lb, up\n" +
                                            "                    // generate a random number in between\n" +
                                            "                    String price = formatter.format(\n" +
                                            "                            rnd.nextDouble(Double.parseDouble(o[1]), Double.parseDouble(o[2])));\n" +
                                            "                    return getMarketData(o[0], price);\n" +
                                            "                })\n" +
                                            "                .filter(Objects::nonNull)\n" +
                                            "                .collect(Collectors.toMap(marketData -> marketData.getSecurityCode(), o -> o));\n" +
                                            "\n" +
                                            "        provider.updateMarketPrice(data);\n" +
                                            "\n" +
                                            "    } catch (FileNotFoundException e) {\n" +
                                            "        logger.warn(\"no price source file found, exiting\");\n" +
                                            "    } catch (IOException e) {\n" +
                                            "        logger.error(\"error reading file source \", e);\n" +
                                            "    } catch (CsvException e) {\n" +
                                            "    }\n" +
                                            ""
                            )
                            .build();

            @Override
            public J.MethodDeclaration visitMethodDeclaration(
                    J.MethodDeclaration method, ExecutionContext ctx) {

                J.MethodDeclaration m = super.visitMethodDeclaration(method, ctx);

                if (!"generateMarketPrices".equals(m.getSimpleName())
                        || m.getBody() == null) {
                    return m;
                }

                maybeAddImport("com.opencsv.exceptions.CsvException",null,false);
                return bodyTemplate.apply(
                        getCursor(),
                        m.getCoordinates().replaceBody()
                );
            }
        };
    }
}

