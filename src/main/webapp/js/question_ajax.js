// ジャンルIDを使ってサーバに非同期で通信を行う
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
    // Ajax からの通信だとサーバ側(Filter)に伝える目印
    xhr.setRequestHeader('X-Requested-With', 'XMLHttpRequest');
    
    // 読み方てきにsendが先と思いがちだけど、公式リファレンスを読むと
    // onloadやonerrorといったコールバック関数を先に定義しておくらしい。

    // サーバからの返事が来たときに処理をする
    xhr.onload = function(){
        // 通信状態がOKなら
        if(xhr.status === 200){
            // 実際に画面に表示させる変数
            const questionFieldArea = document.getElementById("questionFieldArea");
            // 問題の雛形変数
            const questionTemplate  = document.getElementById("questionTemplate");
            // 前回の問題を削除する
            questionFieldArea.replaceChildren();

            // デシリアライズして問題リストを取得する
            const questionList = JSON.parse(xhr.responseText);
            // 問題リストが0件の際→画面に問題がないと表示させる
            if(questionList.length == 0){
                questionFieldArea.textContent = "該当する問題がありません。管理者に問い合わせてください。";
                return;
            }

            // 問題数ごとに雛形をコピーしてひとつずつ雛形に入れていく、そして表示する(questionFieldAreaに追加していく)
            for(let i = 0; i < questionList.length; i++){
                const question = questionList[i];

                // 雛形は1つしかないので問題数ごとに雛形を量産する
                // .contentは「中身」を指す
                // 今回はquestionTemplateの中身なので<div class="question">を指す
                const clone = questionTemplate.content.cloneNode(true);

                // 問題ID
                clone.querySelector("input").value = question.questionId;
                // 問題番号
                clone.querySelector(".question-number").textContent = "第"+ (i + 1) + "問";
                // 問題文
                clone.querySelector(".question-body").textContent   = question.questionBody;

                // 問題文のコードがある場合は表示する、ない場合はpre要素ごと削除する
                const code = clone.querySelector(".question-code")
                if(question.questionCode){
                    code.textContent = question.questionCode;
                }else{
                    code.remove();
                }

                // 問題の選択肢
                clone.querySelector(".choice-a").textContent = question.choiceA;
                clone.querySelector(".choice-b").textContent = question.choiceB;
                clone.querySelector(".choice-c").textContent = question.choiceC;
                clone.querySelector(".choice-d").textContent = question.choiceD;

                // 画面に追加する
                questionFieldArea.appendChild(clone);
            }

        }else if(xhr.status === 401){
            // ログインが切れている場合はログイン画面へ戻す
            alert("ログインの有効期限が切れました。ログインし直してください。");
            location.href = "Login";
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
