package com.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import com.google.gson.Gson;
import com.service.Question.Question;
import com.service.Question.QuestionService;

@WebServlet("/QuestionSearch")
public class QuestionSearchController extends HttpServlet{
  @Override 
  protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException , IOException {
    response.setContentType("text/html; charset=UTF-8");

    try{
       // ブラウザ側からのジャンルIDを取得する
      int genreId = Integer.parseInt(request.getParameter("genre_id"));

      if(genreId < 0){
        response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        return;
      }

      // 対象ジャンルに対しての問題集を取得する
      List<Question> listQuestoins = new QuestionService().findQuestionGenre(genreId);
      // JSONにしてjavascriptに返す
      String json = new Gson().toJson(listQuestoins);
      // UTF-8
      response.setContentType("application/json; charset=UTF-8");
      response.getWriter().write(json);
      
    }catch(NumberFormatException e){
      // 数値以外なら400エラー
      response.sendError(HttpServletResponse.SC_BAD_REQUEST);
      return;
    }catch(SQLException e){
      e.printStackTrace();
      response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
      return;
    }
   
  }
}
