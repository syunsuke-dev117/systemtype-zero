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

  <%-- 問題データが空の場合 --%>
  <c:if test="${empty listQuestions}">
    <p>問題がまだ空です。管理者に問い合わせてください。</p>
  </c:if>

  <%-- 問題を表示 --%>
  <c:forEach var="q" items="${listQuestions}" varStatus="st">
    <div>
        <input type="checkbox" id="${q.questionId}" name="check_question_id" value=<c:out value="${q.questionId}"/>>
        <label for="${q.questionId}"><b>第<c:out value="${st.count}"/>問</b> <c:out value="${q.questionBody}"/></label>

      <%-- コードがある問題はさらに表示 --%>
      <c:if test="${not empty q.questionCode}">
        <pre><c:out value="${q.questionCode}" /></pre>
      </c:if>

      <%-- 4択問題 --%>
      <ul>
        <li>A. <c:out value="${q.choiceA}" /></li>
        <li>B. <c:out value="${q.choiceB}" /></li>
        <li>C. <c:out value="${q.choiceC}" /></li>
        <li>D. <c:out value="${q.choiceD}" /></li>
      </ul>

    </div>
  </c:forEach>

  <!-- 一旦課題作成ボタンは押せなくしておく。理想はジャンル選択後にAjaxで問題を取って表示されたときに押せるようにする感じ --> 
  <button type="submit" disabled>課題作成</button>
</form>

<!-- java→javascriptへデータを受け渡す -->
<script type="application/json" id="categoryList">${jsonCategories}</script>
<script type="application/json" id="genreList">${jsonGenres}</script>
<!-- jsとリンク -->
<script src="${pageContext.request.contextPath}/js/category_genre_select.js"></script>

</body>
</html>
