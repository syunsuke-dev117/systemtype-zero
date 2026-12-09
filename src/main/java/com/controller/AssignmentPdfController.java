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
import com.service.AssignmentPdf.AssignmentPdfService;
import com.service.AssignmentPreview.AssignmentPreview;
import com.service.AssignmentPreview.AssignmentPreviewService;

import java.util.Base64;

@WebServlet ("/AssignmentPdf")
public class AssignmentPdfController extends HttpServlet{
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException , IOException, NumberFormatException {
        response.setContentType("text/html; charset=UTF-8");

        int assignmentId;
        try{
            // hiddenの値を取得
            assignmentId = Integer.parseInt(request.getParameter("assignment_id"));

            HttpSession session = request.getSession(false);
            // セッションがない(ログインせずに他の第三者が開いた場合) loginUserがnullの場合
            if (session == null || session.getAttribute("loginUser") == null){
                response.sendRedirect(request.getContextPath() + "/Login");
                return;
            }
            LoginUser loginUser = (LoginUser)session.getAttribute("loginUser");

            // 講師以外のものがアクセスしないようにする
            if(!"instructor".equals(loginUser.getRole())){
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

             // 1. 既存のLogic, DAOから課題ごとの問題を抽出する
            List<AssignmentPreview> listAssignment = loadListAssignmentPreview(assignmentId);

            // 課題ごとの問題をPDF化する
            byte[] assignmentPdf = new AssignmentPdfService().assignmentPdf(listAssignment);
            
            // byte[]のままはjspに書けないため、文字列に変換する必要がある
            // Base64ライブラリを活用する
            String pdfStr = Base64.getEncoder().encodeToString(assignmentPdf);
            request.setAttribute("pdf_str", pdfStr);

        }catch(NumberFormatException e){
            e.getStackTrace();
            // 不正なリクエスト：400エラー
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }catch(SQLException e){
            e.printStackTrace();
            // DB関連エラー：500エラー
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }
        
        // pdf_screenへ転送
        request.getRequestDispatcher("/WEB-INF/pdf_screen.jsp").forward(request, response);
         

    }

    // 戻り型は違えど、ほぼ同じ処理がAssignmentPreviewControllerにある。共通しているため別途クラスを作成してから呼び出す方が良い。名前もふさわしいものに変える。
    private List<AssignmentPreview> loadListAssignmentPreview(int assignmentId) throws SQLException {
        // データリストを取ってくる
        List<AssignmentPreview> listAssignmentPreview = new AssignmentPreviewService().findAssignmentPreview(assignmentId);
        return listAssignmentPreview;
    }
}
