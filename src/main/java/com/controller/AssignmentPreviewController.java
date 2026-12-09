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

import com.service.AccountLogin.LoginUser;
import com.service.Assignment.Assignment;
import com.service.AssignmentPreview.AssignmentPreview;
import com.service.AssignmentPreview.AssignmentPreviewService;

@WebServlet("/AssignmentPreview")
public class AssignmentPreviewController extends HttpServlet {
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
    if (sessionAssignmentInfo == null || sessionAssignmentInfo.getAttribute("assignment") == null){
      response.sendRedirect(request.getContextPath() + "/AssignmentCreate");
      return;
    }

    // ログイン情報セッションからloginUserオブジェクトを変数に移す
    LoginUser loginUser = (LoginUser)sessionLoginInfo.getAttribute("loginUser");
    // 課題情報セッションからAssignmentオブジェクトを変数に移す
    Assignment assignment = (Assignment)sessionAssignmentInfo.getAttribute("assignment");

    // 課題IDを活用して、LogicとDAOを通して課題問題を表示させる
    try{
      loadListAssignmentPreview(request, assignment.getAssignmentId());
    }catch(SQLException e){
      e.printStackTrace();
      response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
      return;
    }
    
    // JSPで表示できるようにrequestに入れる
    request.setAttribute("loginUser", loginUser);
    request.setAttribute("assignmentTitle", assignment.getAssignmentTitle());
    // 課題IDはPDF用に使うため画面に表示させないけど、セッション領域に保持しておくため
    request.setAttribute("assignmentId", assignment.getAssignmentId());

    // 課題情報セッションに保存したAssignmentオブジェクト領域は削除する(古い情報を持ち続けないため)→課題IDと課題名の領域は他サーブレットで使うため新領域を作成して渡す
    sessionAssignmentInfo.removeAttribute("assignment");
    // assignment_create_complete.jspへ転送
    request.getRequestDispatcher("/WEB-INF/assignment_create_complete.jsp").forward(request, response);

  }

  // AssignmentPdfControllerでも同じ処理が入っている→クラス化した方が良さそう
  private void loadListAssignmentPreview(HttpServletRequest request, int assignmentId) throws SQLException {
    // プレビュー用のデータリストを取ってくる
    List<AssignmentPreview> listAssignmentPreview = new AssignmentPreviewService().findAssignmentPreview(assignmentId);
    request.setAttribute("listAssignmentPreview", listAssignmentPreview);
  }
}