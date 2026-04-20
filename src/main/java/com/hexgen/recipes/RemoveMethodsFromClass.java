package com.hexgen.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.NlsRewrite;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.J;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class RemoveMethodsFromClass extends Recipe {
    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Remove findById method in repository";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Remove findById method in repository";
    }

    private static final Set<String> TARGET_CLASSES =
            new HashSet<>(Arrays.asList("CmsCashflowRepository", "JobMasterDataRepository","DataIntegrityChecklistRepository",
                    "GlBankJrnlRepository","HoldingDtlAdjustRepository","HoldingDtlRepository","InvUnitHoldingRepository","IrdaRepsF1FinalRepository",
                    "RatingMasterRepository","SecurityExerciseRepository","EtlDirectoryMonitor"));

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<ExecutionContext>() {

            @Override
            public J.MethodDeclaration visitMethodDeclaration(
                    J.MethodDeclaration method, ExecutionContext ctx) {

                method = super.visitMethodDeclaration(method, ctx);

                // ✅ Class condition
                J.ClassDeclaration enclosing =
                        getCursor().firstEnclosing(J.ClassDeclaration.class);

                if (enclosing == null
                        || !TARGET_CLASSES.contains(enclosing.getSimpleName())) {
                    return method;
                }

                if(enclosing.getSimpleName().equals("CmsCashflowRepository") || enclosing.getSimpleName().equals("JobMasterDataRepository")){
                    if ("findById".equals(method.getSimpleName())) {
                        return null;
                    }
                }

                if(enclosing.getSimpleName().equals("DataIntegrityChecklistRepository")){
                    if ("findListByTransDate".equals(method.getSimpleName())) {
                        return null;
                    }
                }

                if(enclosing.getSimpleName().equals("GlBankJrnlRepository")){
                    if ("findByTransId".equals(method.getSimpleName())) {
                        return null;
                    }
                }

                if(enclosing.getSimpleName().equals("HoldingDtlAdjustRepository")){
                    if ("findByCompanyAndDivisionAndPortfolioAndInvestCategoryAndHoldTypeAndSecurityType".equals(method.getSimpleName())) {
                        return null;
                    }
                }

                if(enclosing.getSimpleName().equals("HoldingDtlRepository")){
                    if ("findByCompanyAndDivisionAndPortfolioAndInvestCategoryAndHoldTypeAndSecurityType".equals(method.getSimpleName())) {
                        return null;
                    }
                }

                if(enclosing.getSimpleName().equals("InvUnitHoldingRepository")){
                    if ("findInvUnitHoldingLotDtlByPortfolio".equals(method.getSimpleName())) {
                        return null;
                    }
                }

                if(enclosing.getSimpleName().equals("IrdaRepsF1FinalRepository")){
                    if ("findByPortfolio".equals(method.getSimpleName())) {
                        return null;
                    }
                }

                if(enclosing.getSimpleName().equals("RatingMasterRepository")){
                    if ("findByRatingAndRatingRank".equals(method.getSimpleName())) {
                        return null;
                    }
                }

                if(enclosing.getSimpleName().equals("SecurityExerciseRepository")){
                    if ("findByTransId".equals(method.getSimpleName())) {
                        return null;
                    }
                }

                if(enclosing.getSimpleName().equals("EtlDirectoryMonitor")){
                    if ("setLeafScanner".equals(method.getSimpleName())) {
                        return null;
                    }

                    if ("getLeafScanner".equals(method.getSimpleName())) {
                        return null;
                    }
                }

                return method;
            }
        };
    }
}
