package com.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/TraineeLoginSuccess")
public class TraineeLoginSuccessController extends HttpServlet {
  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException , IOException {

    response.setContentType("text/html; charset=UTF-8");
    // ログイン・ロールの確認は TraineeFilter が済ませている
    // login_result_successへ転送
    request.getRequestDispatcher("/WEB-INF/trainee_login_result_success.jsp").forward(request, response);

  }
}