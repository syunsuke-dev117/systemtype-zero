package com.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

import com.service.AccountCreate.CommonAccountCreateService;
import com.service.AccountCreate.InstructorCreateService;
import com.service.AccountCreate.TraineeCreateService;

@WebServlet("/AccountCreate")
public class AccountCreateController extends HttpServlet {
  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException , IOException {
    response.setContentType("text/html; charset=UTF-8");
    // account_create.jspへ転送
    request.getRequestDispatcher("/WEB-INF/account_create.jsp").forward(request, response);
  }

  // ブラウザからIDとパスワードの入力フォームが送信された際に処理する
  @Override 
  protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException , IOException {
    request.setCharacterEncoding("UTF-8");
    // 共通クラスのオブジェ生成
    CommonAccountCreateService cl = new CommonAccountCreateService();

    // ブラウザからのユーザ識別値・名前・パスワード/確認用パスワードを取得する
    String user          = request.getParameter("user");
    String account_name  = request.getParameter("account_name");
    String accountPw     = request.getParameter("account_pw");
    String accountPwVc   = request.getParameter("account_pw_vc");

    // ユーザ識別変数 userの中身 から講師 or 研修生を判断する
    // 比較の際はオブジェクトの住所じゃなく中身の判断なのでequals()を使う
    if("instructor".equals(user)){

      try{

        // AccountCreateLogicを間に挟んで、確認用パスワードと一致するか検証
        boolean isPwMatch = cl.validatePassword(accountPw, accountPwVc);
        // 不一致
        if(!isPwMatch){
          request.setAttribute("msgError", "パスワードが一致しません");
          request.getRequestDispatcher("/WEB-INF/account_create.jsp").forward(request, response);
          return;
        }

      }catch(IllegalArgumentException e){
        request.setAttribute("msgError", e.getMessage());
        request.getRequestDispatcher("/WEB-INF/account_create.jsp").forward(request, response);
        return;
      }

      // 一致ならここにくる
      // パスワードをハッシュ化させて、DBに保存する。返り値は識別ID
      try{
          int accountId = new InstructorCreateService().registerAccount(account_name, accountPw);

          if(accountId != -1){
            // 作成したIDの情報をセッションに保存する
            HttpSession session = request.getSession();
            session.setAttribute("account_id", accountId);
            // フォーム再読み込みの二重登録防止
            response.sendRedirect(request.getContextPath() + "/AccountSuccess");
            return; 
          }else{
            request.getRequestDispatcher("/WEB-INF/account_create_fail.jsp").forward(request, response);
            return;
          }
      }catch(IllegalArgumentException e){
        request.setAttribute("msgError", e.getMessage());
        request.getRequestDispatcher("/WEB-INF/account_create.jsp").forward(request, response);
        return;
        
      }catch(SQLException e){
          // SQLエラー関連はログに詳細を記したい
          e.printStackTrace();
          // ブラウザ側は500エラーと表示
          response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
          return;
      }

    }else if("trainee".equals(user)){

      try{

        // TraineeCreateLogicを間に挟んで、確認用パスワードと一致するか検証
        boolean isPwMatch = cl.validatePassword(accountPw, accountPwVc);
        // 不一致
        if(!isPwMatch){
          request.setAttribute("msgError", "パスワードが一致しません");
          request.getRequestDispatcher("/WEB-INF/account_create.jsp").forward(request, response);
          return;
        }

      }catch(IllegalArgumentException e){
        request.setAttribute("msgError", e.getMessage());
        request.getRequestDispatcher("/WEB-INF/account_create.jsp").forward(request, response);
        return;
      }

      // 一致ならここにくる
      // パスワードをハッシュ化させて、DBに保存する。返り値は識別ID
      try{
          int accountId = new TraineeCreateService().registerAccount(account_name, accountPw);

          if(accountId != -1){
            // 作成したIDの情報をセッションに保存する
            HttpSession session = request.getSession();
            session.setAttribute("account_id", accountId);
            // フォーム再読み込みの二重登録防止
            response.sendRedirect(request.getContextPath() + "/AccountSuccess");
            return;
          }else{
            request.getRequestDispatcher("/WEB-INF/account_create_fail.jsp").forward(request, response);
            return;
          }
      }catch(IllegalArgumentException e){
        request.setAttribute("msgError", e.getMessage());
        request.getRequestDispatcher("/WEB-INF/account_create.jsp").forward(request, response);
        return;
        
      }catch(SQLException e){
          // SQLエラー関連はログに詳細を記したい
          e.printStackTrace();
          // ブラウザ側は500エラーと表示
          response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
          return;
      }
      
    }else{
        // F12開発ツールから値を書き換えられた場合の対処
        // 普通のケースだと起きないが、一応対策として書いておく
        request.setAttribute("msgError", "講師か研修生を選択してください");
        request.getRequestDispatcher("/WEB-INF/account_create.jsp").forward(request, response);
    }

  }

}