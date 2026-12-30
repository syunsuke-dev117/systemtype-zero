package com.filter;

import jakarta.servlet.annotation.WebFilter;

// 研修生専用の画面
@WebFilter({"/TraineeLoginSuccess"})
public class TraineeFilter extends RoleCheckFilter {

    private static final String ROLE = "trainee";

    @Override
    protected String requiredRole() {
        return ROLE;
    }
}
