package com.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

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
      }

      
    }catch(NumberFormatException e){
      // 数値以外なら400エラー
      response.sendError(HttpServletResponse.SC_BAD_REQUEST);
    }
   
  }
}
