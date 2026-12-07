<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ja">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>PDF-Download</title>
</head>
<body>
<!-- pdfデータを表示 -->
<iframe width="100%" height="800" src="data:application/pdf;base64,${pdf_str}"></iframe>

</body>
</html>