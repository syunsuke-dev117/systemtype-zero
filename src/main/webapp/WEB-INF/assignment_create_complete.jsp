<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ja">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>AssignmentCreateComplete</title>
</head>
<body>
  <h1>課題プレビュー</h1>
  <h2>ログイン中の講師:<c:out value="${sessionScope.loginUser.loginName}" /></h2>
  <h3><c:out value="${msgError}" /></h3>

<!-- PDF作成時はAssignmentPdfのURLに遷移する -->
<form action="<c:url value='/AssignmentPdf' />" method="get">
  <input type="hidden" name="assignment_id" value="<c:out value='${assignmentId}' />"> 
  <button type="submit">PDFをダウンロード</button>
</form>

  <div>
    <h2><b><c:out value="${assignmentTitle}" /></b></h2>
  </div>

  <%-- 問題を表示 --%>
  <c:forEach var="q" items="${listAssignmentPreview}" varStatus="st">
    <div>
      <b>第<c:out value="${q.questionNumber}"/>問</b> <c:out value="${q.questionBody}"/>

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

</body>
</html>
