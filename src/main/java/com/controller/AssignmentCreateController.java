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

import com.model.AccountLogin.LoginUser;
import com.model.Assignment.AssignmentLogic;
import com.model.Assignment.Assignment;
import com.model.Question.Question;
import com.model.Question.QuestionLogic;
import com.model.Category.Category;
import com.model.Category.CategoryLogic;
import com.model.Genre.Genre;
import com.model.Genre.GenreLogic;
import com.google.gson.Gson;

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
        /*
          1.カテゴリーとジャンルをリストで取得する ☑
          2.リストをJSONにしてJSP(javascript)側に渡す ☑
          3.JavaScript側でカテゴリーを選ぶと、その中から対象のジャンルを絞りこむ ☑
          補足
          　ジャンルを絞り込んで選択したあとはどうする？
            　-方針決定
          　　　→画面遷移や再読み込みせずにJavaScriptを仲介にAjaxを活用して非同期で同一画面で問題データを表示させるようにする
          4.JavaScript側でジャンルIDをもとにサーバにリクエスト
          5.サーバ側でジャンルIDから絞り込みをしたSQL文を抽出させてJavaScriptに渡す
          6.問題データがあったら、画面に表示させる
        */
        List<Category> listCategories = new CategoryLogic().findCategory();
        List<Genre>    listGenres     = new GenreLogic().findGenre();  

        // google api のGSONを使ってJSONに変換する
        Gson gson   = new Gson();
        String jsonCategories = gson.toJson(listCategories);
        String jsonGenres     = gson.toJson(listGenres);

        request.setAttribute("jsonCategories", jsonCategories);
        request.setAttribute("jsonGenres", jsonGenres);

        // カテゴリーとジャンルの絞り込み機能を実装までコメント化
        // 問題データリストを取ってくる→別の新Servletで表示するから削除予定
        // loadListQuestion(request);
        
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
        List<Category> listCategories = new CategoryLogic().findCategory();
        List<Genre>    listGenres     = new GenreLogic().findGenre();  

        // google api のGSONを使ってJSONに変換する
        Gson gson   = new Gson();
        String jsonCategories = gson.toJson(listCategories);
        String jsonGenres     = gson.toJson(listGenres);

        request.setAttribute("jsonCategories", jsonCategories);
        request.setAttribute("jsonGenres", jsonGenres);
        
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
          List<Category> listCategories = new CategoryLogic().findCategory();
          List<Genre>    listGenres     = new GenreLogic().findGenre();  

          // google api のGSONを使ってJSONに変換する
          Gson gson   = new Gson();
          String jsonCategories = gson.toJson(listCategories);
          String jsonGenres     = gson.toJson(listGenres);

          request.setAttribute("jsonCategories", jsonCategories);
          request.setAttribute("jsonGenres", jsonGenres);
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
          Assignment assignment = new AssignmentLogic().saveAssignment(assignmentTitle, loginUser.getLoginId(), checkQuestionNumberId);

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

  // doGet,doPostともにクラス内部で使うため
  private void loadListQuestion(HttpServletRequest request) throws SQLException {
      // 問題データリストを取ってくる
      List<Question> listQuestions = new QuestionLogic().findAll();
      request.setAttribute("listQuestions", listQuestions);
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
}