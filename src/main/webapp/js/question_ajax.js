// ジャンルIDを使ってサーバに非同期で通信を行う
const genreOption = document.getElementById("genreOption");
genreOption.addEventListener("change", function(){
    // ジャンルIDを変数に入れる
    const genreId = genreOption.value;
    // あまりあり得ないがIDが空の場合のバリデーションロジック導入
    if(genreId == ""){
        return;
    }

    // サーバ側からジャンルIDから絞り込みを行ってもらった結果を表示させる
    const xhr = new XMLHttpRequest();
    // ブラウザ側で選択されたジャンルIDをjavaにpostする
    // xhr.open('POST,'');
    // xhr.setRequestHeader('content-type', 'application/x-www-form-urlencoded;charset=UTF-8');
    // xhr.send('')

})
