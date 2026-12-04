<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ja">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>AssignmentCreate</title>
</head>
<body>
  <h1>課題作成</h1>
  <h2>ログイン中の講師:<c:out value="${sessionScope.loginUser.loginName}" /></h2>
  <h3><c:out value="${msgError}" /></h3>

<div>
<select id="categoryOption">
  <option value="">カテゴリー選択</option>
</select>
</div>

<!-- カテゴリーが選択されるまで選択できないようにする -->
<div>
<select id="genreOption" disabled>
  <option value="">ジャンル選択</option>
</select>
</div>

<form action="<c:url value='/AssignmentCreate' />" method="post">

  <div>
    <label for="assignment_name"><b>課題名:</b></label>
    <input type="text" id="assignment_name" name="assignment_name" maxlength="100">
  </div>


<!-- 問題を表示させる場所 --> 
<div id="questionFieldArea"></div>

<!-- 問題の雛形(何も表示されていないがJS側で詳細を設定する) -->
<template id="questionTemplate">
  <div class="question">
    <label>
      <input type="checkbox" name="check_question_id">
      <b class="question-number"></b>
      <span class="question-body"></span>
    </label>

    <pre class="question-code"></pre>
    <ul>
      <li class="choice-a"></li>
      <li class="choice-b"></li>
      <li class="choice-c"></li>
      <li class="choice-d"></li>
    </ul>
  </div>
</template>

  <!-- 一旦課題作成ボタンは押せなくしておく。理想はジャンル選択後にAjaxで問題を取って表示されたときに押せるようにする感じ --> 
  <button type="submit" disabled>課題作成</button>
</form>

<!-- java→javascriptへデータを受け渡す -->
<script type="application/json" id="categoryList">${jsonCategories}</script>
<script type="application/json" id="genreList">${jsonGenres}</script>
<!-- jsとリンク -->
<script src="${pageContext.request.contextPath}/js/category_genre_select.js"></script>
<script src="${pageContext.request.contextPath}/js/question_ajax.js"></script>

</body>
</html>
