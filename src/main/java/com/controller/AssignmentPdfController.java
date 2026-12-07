package com.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

import com.model.AccountLogin.LoginUser;

@WebServlet ("/AssignmentPdf")
public class AssignmentPdfController extends HttpServlet{
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException , IOException, NumberFormatException {
        response.setContentType("text/html; charset=UTF-8");

        int assignmentId;
        try{
            // hiddenの値を取得
            assignmentId = Integer.parseInt(request.getParameter("assignment_id"));
        }catch(NumberFormatException e){
            e.getStackTrace();
            // 不正なリクエスト：400エラー
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }

        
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



        // TODO: LogicとDAO作成


        // account_create_successへ転送
        request.getRequestDispatcher("/WEB-INF/account_create_success.jsp").forward(request, response);
         

    }
}
