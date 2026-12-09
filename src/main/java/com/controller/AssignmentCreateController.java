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

import com.google.gson.Gson;
import com.service.AccountLogin.LoginUser;
import com.service.Assignment.Assignment;
import com.service.Assignment.AssignmentService;
import com.service.Category.Category;
import com.service.Category.CategoryService;
import com.service.Genre.Genre;
import com.service.Genre.GenreService;

@WebServlet("/AssignmentCreate")
public class AssignmentCreateController extends HttpServlet {
  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException , IOException {

    response.setContentType("text/html; charset=UTF-8");
    // セッションを取り出す
    HttpSession session = request.getSession(false);
    // セッションがない またloginUserがnullの場合
    if (session == null || session.getAttribute("loginUser") == null){
      response.sendRedirect(request.getContextPath() + "/Login");
      return;
    }
    LoginUser loginUser = (LoginUser)session.getAttribute("loginUser");

    // ロールチェック
    // 講師だけ課題作成ページにアクセスできるようにする
    if ("instructor".equals(loginUser.getRole())){

      try {
          // カテゴリー/ジャンルリスト取得してJSON渡し
          setJsonCategoryGenreData(request);
        
      }catch(SQLException e){
          // SQLエラー関連はログに詳細を記したい
          e.printStackTrace();
          // ブラウザ側は500エラーと表示
          response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
          return;
      }
      
       // assignment_create.jspへ転送
      request.getRequestDispatcher("/WEB-INF/assignment_create.jsp").forward(request, response);
      return;
    
    }
    // それ以外はアクセスする権限がないので、403エラー表示
    response.sendError(HttpServletResponse.SC_FORBIDDEN);
  }

  @Override 
  protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException , IOException {
    response.setContentType("text/html; charset=UTF-8");

    // 課題名とチェックしたIDを取得する
    String assignmentTitle      = request.getParameter("assignment_name");
    // チェックしたIDは複数なので受け取り型は文字列配列→Logicにわたす際はintなので数値にする→行：○○付近の処理
    String[] checkQuestionList = request.getParameterValues("check_question_id");

    // 課題名がnullなら即sendError
    if(assignmentTitle == null){
      // 400:不正リクエストエラー
      response.sendError(HttpServletResponse.SC_BAD_REQUEST);
      return;
    }

    // 値が空ならassignment_create.jspにフォワード
    if(assignmentTitle.isBlank()){
      // エラーメッセージをリクエストスコープに保存させてフォワード
      request.setAttribute("msgError", "課題名が入力されていません。");

      try {
          // カテゴリー/ジャンルリスト取得してJSON渡し
          setJsonCategoryGenreData(request);
        
      }catch(SQLException e){
          // SQLエラー関連はログに詳細を記したい
          e.printStackTrace();
          // ブラウザ側は500エラーと表示
          response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
          return;
      }

      request.getRequestDispatcher("/WEB-INF/assignment_create.jsp").forward(request, response);
      return;
    }

    // checkQuestionListにチェックが入らずにボタンを押される場合も想定内エラーなのでsendErrorではなくforwardで課題作成フォームに戻す
    if(checkQuestionList == null){
      // エラーメッセージをリクエストスコープに保存させてフォワード
      request.setAttribute("msgError", "課題に含める問題が1つもチェックされていません。");

      try {
          // カテゴリー/ジャンルリスト取得してJSON渡し
          setJsonCategoryGenreData(request);
      }catch(SQLException e){
          // SQLエラー関連はログに詳細を記したい
          e.printStackTrace();
          // ブラウザ側は500エラーと表示
          response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
          return;
      }

      request.getRequestDispatcher("/WEB-INF/assignment_create.jsp").forward(request, response);
      return;
    }

    // 問題IDをString[]からint[]に変換する処理
    // 通常の操作ではありえないが、F12開発ツールとかでcheck_question_idが数値以外のもので送られてしまうときがあるので
    // NumberFormatをcatchするようにしておく
    int[] checkQuestionNumberId;
    try{
      checkQuestionNumberId = checkQuestionIdParseInt(checkQuestionList);
    }catch(NumberFormatException e){
      e.printStackTrace();
      // 不正なリクエスト400
      response.sendError(HttpServletResponse.SC_BAD_REQUEST);
      return;
    }

    // セッションを取り出す
    HttpSession sessionLoginInfo = request.getSession(false);
    // セッションがない またloginUserがnullの場合
    if (sessionLoginInfo == null || sessionLoginInfo.getAttribute("loginUser") == null){
      response.sendRedirect(request.getContextPath() + "/Login");
      return;
    }
    LoginUser loginUser = (LoginUser)sessionLoginInfo.getAttribute("loginUser");
    
    // ロールチェック
    // 講師以外は課題を保存する権限がないので、ここで弾く
    if("instructor".equals(loginUser.getRole())){
        // Ex. Logicクラスでnullチェックなどを設ける

        try{
          // 課題を保存する
          Assignment assignment = new AssignmentService().saveAssignment(assignmentTitle, loginUser.getLoginId(), checkQuestionNumberId);

          // 新しくもうひとつ課題ID用のセッション:sessionAssignmentInfoと
          // 使いまわしのログイン情報のセッション:sessionLoginInfoを活用する
          sessionLoginInfo.setAttribute("loginUser", loginUser);

          HttpSession sessionAssignmentInfo = request.getSession(false);
          sessionAssignmentInfo.setAttribute("assignment", assignment);
          response.sendRedirect(request.getContextPath() + "/AssignmentPreview");
          return;
        }catch(SQLException e){
          // SQLエラー関連はログに詳細を記したい
          e.printStackTrace();
          // ブラウザ側は500エラーと表示
          response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
          return;
        }
        
    }
    // それ以外は権限ないので403エラー
    response.sendError(HttpServletResponse.SC_FORBIDDEN);
  }
  
  // Logicクラスにはint型として問題IDを入れるため
  private int[] checkQuestionIdParseInt(String[] checkQuestionList) throws NumberFormatException{ 
    // check_question_idのリスト群をString[]からint[]にする
    int[] checkQuestionIdNumberList = new int[checkQuestionList.length];

    for(int i = 0; i < checkQuestionList.length; i++){
      checkQuestionIdNumberList[i] = Integer.parseInt(checkQuestionList[i]);
    }
    return checkQuestionIdNumberList;   
  }

  // カテゴリー/ジャンルリストを取得して、JSON渡しする共通の箇所がおおいので専用のprivateなメソッドを作成
  private void setJsonCategoryGenreData(HttpServletRequest request) throws SQLException{
    // カテゴリーとジャンルのオブジェクトデータを取得する
    List<Category> listCategories = new CategoryService().findCategory();
    List<Genre>    listGenres     = new GenreService().findGenre();  

    // google api のGSONを使ってJSONに変換する
    Gson gson   = new Gson();
    String jsonCategories = gson.toJson(listCategories);
    String jsonGenres     = gson.toJson(listGenres);

    request.setAttribute("jsonCategories", jsonCategories);
    request.setAttribute("jsonGenres", jsonGenres);
  }
}