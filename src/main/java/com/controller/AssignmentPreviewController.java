package com.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import com.service.Assignment.Assignment;
import com.service.AssignmentPreview.AssignmentPreviewService;
import com.service.AssignmentQuestion.AssignmentQuestion;

@WebServlet("/AssignmentPreview")
public class AssignmentPreviewController extends HttpServlet {
  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException , IOException {

    response.setContentType("text/html; charset=UTF-8");

    // ログイン・ロールの確認は InstructorFilter が済ませている
    HttpSession session = request.getSession(false);
    Assignment assignment = (Assignment) session.getAttribute("assignment");
    // 課題を作成せずに開いた場合は課題作成画面へ
    if (assignment == null){
      response.sendRedirect(request.getContextPath() + "/AssignmentCreate");
      return;
    }

    // 課題IDを活用して、LogicとDAOを通して課題問題を表示させる
    try{
      List<AssignmentQuestion> listAssignmentPreview = new AssignmentPreviewService().findAssignmentPreview(assignment.getAssignmentId());
      request.setAttribute("listAssignmentPreview", listAssignmentPreview);
    }catch(SQLException e){
      e.printStackTrace();
      response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
      return;
    }
    
    // JSPで表示できるようにrequestに入れる
    request.setAttribute("assignmentTitle", assignment.getAssignmentTitle());
    // 課題IDはPDF用に使うため画面に表示させないけど、セッション領域に保持しておくため
    request.setAttribute("assignmentId", assignment.getAssignmentId());

    // 課題情報セッションに保存したAssignmentオブジェクト領域は削除する(古い情報を持ち続けないため)→課題IDと課題名の領域は他サーブレットで使うため新領域を作成して渡す
    session.removeAttribute("assignment");
    // assignment_create_complete.jspへ転送
    request.getRequestDispatcher("/WEB-INF/assignment_create_complete.jsp").forward(request, response);

  }

}