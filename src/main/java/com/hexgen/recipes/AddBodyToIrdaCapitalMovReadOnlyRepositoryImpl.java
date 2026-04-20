package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.tree.J;

public class AddBodyToIrdaCapitalMovReadOnlyRepositoryImpl extends Recipe {

    @Override
    public String getDisplayName() {
        return "Add methods to IrdaCapitalMovReadOnlyRepositoryImpl";
    }

    @Override
    public String getDescription() {
        return "Add methods to IrdaCapitalMovReadOnlyRepositoryImpl";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            @Override
            public J.ClassDeclaration visitClassDeclaration(
                    J.ClassDeclaration classDecl, ExecutionContext ctx) {

                if (!"IrdaCapitalMovReadOnlyRepositoryImpl".equals(classDecl.getSimpleName())) {
                    return classDecl;
                }

                J.Block body = classDecl.getBody();
                if (body == null) {
                    return classDecl;
                }

                JavaTemplate template = JavaTemplate.builder(
                        " Logger logger = LoggerFactory.getLogger(IrdaCapitalMovReadOnlyRepositoryImpl.class);\n" +
                                "\n" +
                                "    @PersistenceContext(unitName = \"entityManagerFactory\")\n" +
                                "    private EntityManager _em;\n" +
                                "\n" +
                                "    @Override\n" +
                                "    public boolean existsRowWithCurrReportDate(String company, String division, LocalDate currReportDate, String updIdentifier) {\n" +
                                "        String queryString = \"select count(1) from IrdaCapitalMov irdaCapitalMov \" +\n" +
                                "                \" where irdaCapitalMov.company      = :company        \"+\n" +
                                "                \" and irdaCapitalMov.division       = :division       \"+\n" +
                                "                \" and irdaCapitalMov.currReportDate = :currReportDate \"+\n" +
                                "                \" and  exists (select 1 from IrdaCapitalMovUpd irdaCapitalMovUpd  \" +\n" +
                                "                            \" where irdaCapitalMovUpd.company      = irdaCapitalMov.company   \" +\n" +
                                "                            \" and irdaCapitalMovUpd.division       = irdaCapitalMov.division  \" +\n" +
                                "                            \" and irdaCapitalMovUpd.portfolio      = irdaCapitalMov.portfolio \" +\n" +
                                "                            \" and irdaCapitalMovUpd.currReportDate = :currReportDate          \" +\n" +
                                "                            \" and irdaCapitalMovUpd.updIdentifier  = :updIdentifier)\";\n" +
                                "\n" +
                                "        Query query = _em.createQuery(queryString);\n" +
                                "        query.setParameter(\"company\", company);\n" +
                                "        query.setParameter(\"division\", division);\n" +
                                "        query.setParameter(\"currReportDate\", currReportDate);\n" +
                                "        query.setParameter(\"updIdentifier\", updIdentifier);\n" +
                                "\n" +
                                "        long count = (long) query.getSingleResult();\n" +
                                "        if (count == 0) return false;\n" +
                                "        else return true;\n" +
                                "    }\n" +
                                "\n" +
                                "    @Override\n" +
                                "    public IrdaCapitalMov fetchRowWithCurrReportDate(String company, String division, LocalDate prevReportDate, String portfolio) {\n" +
                                "\n" +
                                "          String queryString = \"select irdaCapitalMov from IrdaCapitalMov irdaCapitalMov \" +\n" +
                                "                \" where irdaCapitalMov.company      = :company        \"+\n" +
                                "                \" and irdaCapitalMov.division       = :division       \"+\n" +
                                "                \" and irdaCapitalMov.currReportDate = :currReportDate \"+\n" +
                                "                \" and irdaCapitalMov.portfolio      = :portfolio      \";\n" +
                                "\n" +
                                "        Query query = _em.createQuery(queryString);\n" +
                                "        query.setParameter(\"company\", company);\n" +
                                "        query.setParameter(\"division\", division);\n" +
                                "        query.setParameter(\"currReportDate\", prevReportDate);\n" +
                                "        query.setParameter(\"portfolio\", portfolio);\n" +
                                "\n" +
                                "        try {\n" +
                                "            IrdaCapitalMov irdaCapitalMov = (IrdaCapitalMov) query.getSingleResult();\n" +
                                "            return irdaCapitalMov;\n" +
                                "        } catch (NoResultException e) {\n" +
                                "            return null;\n" +
                                "        }\n" +
                                "    }"

                ).contextSensitive().build();

                maybeAddImport("org.joda.time.LocalDate",null,false);
                maybeAddImport("org.springframework.stereotype.Repository",null,false);
                maybeAddImport("org.slf4j.Logger",null,false);
                maybeAddImport("org.slf4j.LoggerFactory",null,false);

                maybeAddImport("javax.persistence.EntityManager",null,false);
                maybeAddImport("javax.persistence.NoResultException",null,false);
                maybeAddImport("javax.persistence.PersistenceContext",null,false);
                maybeAddImport("javax.persistence.Query",null,false);

                // 🔑 Let Rewrite handle list replacement internally
                return template.apply(
                        getCursor(),
                        body.getCoordinates().lastStatement()
                );
            }
        };
    }
}


