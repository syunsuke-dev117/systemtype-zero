package com.filter;

import jakarta.servlet.annotation.WebFilter;

// 講師専用の画面・API
@WebFilter({"/AssignmentCreate", "/AssignmentPreview", "/AssignmentPdf", "/QuestionSearch"})
public class InstructorFilter extends RoleCheckFilter {

    private static final String ROLE = "instructor";

    @Override
    protected String requiredRole() {
        return ROLE;
    }
}
