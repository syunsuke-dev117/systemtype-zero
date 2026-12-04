// ジャンルIDを使ってサーバに非同期で通信を行う
const genreOption = document.getElementById("genreOption");
genreOption.addEventListener("change", function(){
    // ジャンルIDを変数に入れる
    const genreId = genreOption.value;
    // あまりあり得ないがIDが空の場合のバリデーションロジック導入
    if(genreId == ""){
        return;
    }

    // ブラウザ側で選択されたジャンルIDをjavaにpostする
    const xhr = new XMLHttpRequest();
    xhr.open("POST","QuestionSearch");
    xhr.setRequestHeader('content-type', 'application/x-www-form-urlencoded;charset=UTF-8');
    
    // 読み方てきにsendが先と思いがちだけど、公式リファレンスを読むと
    // onloadやonerrorといったコールバック関数を先に定義しておくらしい。

    // サーバからの返事が来たときに処理をする
    xhr.onload = function(){
        // 通信状態がOKなら
        if(xhr.status === 200){
            // デシリアライズして問題リストを取得する
            const questionList = JSON.parse(xhr.responseText);
        }else{
            // 通信状態に不具合がおきたばあい
            console.log("エラーステータス:"+ xhr.status);
        }
    };

    // 通信そのものが来ない場合
    xhr.onerror = function(){
        console.log("通信失敗(Tomcatなどが動いているのか確認してください");
    }

    // ジャンルIDをサーバに投げる
    // フォーム送信用に安全な文字列にするためエンコード処理をしている
    xhr.send("genre_id="+ encodeURIComponent(genreId));

});
