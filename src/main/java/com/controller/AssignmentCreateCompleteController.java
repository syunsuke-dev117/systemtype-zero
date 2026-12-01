package com.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

import com.model.AccountLogin.LoginUser;
import com.model.Assignment.Assignment;

@WebServlet("/AssignmentCreateComplete")
public class AssignmentCreateCompleteController extends HttpServlet {
  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException , IOException {

    response.setContentType("text/html; charset=UTF-8");

    // ログイン情報セッションを取り出す
    HttpSession sessionLoginInfo = request.getSession(false);
    // セッションがない(ログインせずに作成完了ページを開いた場合) またloginUserがnullの場合
    if (sessionLoginInfo == null || sessionLoginInfo.getAttribute("loginUser") == null){
      response.sendRedirect(request.getContextPath() + "/Login");
      return;
    }

    // 課題IDセッションを取り出す
    HttpSession sessionAssignmentInfo = request.getSession(false);
    // セッションがない(課題作成せずに作成完了ページを開いた場合) また課題IDがnullの場合
    if (sessionAssignmentInfo == null || sessionAssignmentInfo.getAttribute("assignment_id") == null){
      response.sendRedirect(request.getContextPath() + "/AssignmentCreate");
      return;
    }

    // ログイン情報セッションからloginUserオブジェクトを変数に移す
    LoginUser loginUser = (LoginUser)sessionLoginInfo.getAttribute("loginUser");
    // 課題IDセッションから課題IDを変数に移す
    int assignmentId = (Integer)sessionAssignmentInfo.getAttribute("assignment_id");
    // 課題IDセッションに保存したIDは削除する(古い情報を持ち続けないため)
    sessionAssignmentInfo.removeAttribute("assignment_id");

    /// TODO:課題IDを活用して、LogicとDAOを通して課題問題を表示させる

    // JSPで表示できるようにrequestに入れる
    request.setAttribute("loginUser", loginUser);
    // assignment_create_complete.jspへ転送
    request.getRequestDispatcher("/WEB-INF/assignment_create_complete.jsp").forward(request, response);

  }
}