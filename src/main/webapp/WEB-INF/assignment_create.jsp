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

<select id="categoryOption">
  <option value="">カテゴリー選択</option>
</select>

<script type="application/json" id="categoryList">${jsonCategories}</script>
<script>
  // javaから送られてきたカテゴリーJSONデータをデシリアライズする
  const categoryList = JSON.parse(document.getElementById("categoryList").textContent);

  // カテゴリーオプションに追加する
  const categoryOption = document.getElementById("categoryOption");
  for(const category of categoryList){
    // optionタグを生成する
    const option       = document.createElement("option");
    // optionの識別値valueにカテゴリーIDを入れていく
    option.value       = category.categoryId;
    // optionの中身文字textContentにカテゴリー名を入れていく
    option.textContent = category.categoryName;
    // カテゴリーオプションに追加していく
    categoryOption.appendChild(option);
  }
</script>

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

  <button type="submit">課題作成</button>
</form>

</body>
</html>
