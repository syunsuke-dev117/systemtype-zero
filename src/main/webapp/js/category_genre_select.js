// javaから送られてきたカテゴリーJSONデータをデシリアライズする
const categoryList = JSON.parse(document.getElementById("categoryList").textContent);
const genreList    = JSON.parse(document.getElementById("genreList").textContent);

// カテゴリーオプションに追加する
const categoryOption = document.getElementById("categoryOption");
for(const category of categoryList){
    // optionタグを生成する
    const option       = document.createElement("option");
    // optionの識別値valueにカテゴリーIDを入れていく(型はStringなので注意)
    option.value       = category.categoryId;
    // optionの中身文字textContentにカテゴリー名を入れていく
    option.textContent = category.categoryName;
    // カテゴリーオプションに追加していく
    categoryOption.appendChild(option);
}

// カテゴリーオプションにて、カテゴリーの選択が変わったさいに実行する
const genreOption = document.getElementById("genreOption");
categoryOption.addEventListener("change", function(){
    // カテゴリーオプションに入っている識別子 valueを数値にする
    const categoryId = Number(categoryOption.value)
    // カテゴリーが選択されるごとに候補が積み重なってはいけないので、ジャンルオプションを空にする
    // 置換関数だけども、引数無しの場合は値を空にする
    genreOption.replaceChildren();

    // 最初にジャンルが表示されると困るので、初期表示されるものを決定する
    // なぜ困るか？
    //  →最初に初期表示されるものがないと、最初からDBから取ってきた先頭のジャンルが表示されてしまう
    //  →このときJavaScript側では「ジャンルを選択したとき」にしかイベントリスナーが動かない仕様になっている
    //  →カテゴリー選択後、初期の先頭ジャンルが表示されても問題が出ないという不整合性を解消するための処理である
    const firstOption = document.createElement("option");
    firstOption.value = "";
    firstOption.textContent = "ジャンル選択";
    genreOption.appendChild(firstOption);

    // カテゴリーごとにジャンルを絞り込む
    for(const genre of genreList){
        // ジャンル表のカテゴリーIDとカテゴリー選択したIDが一致
        if(genre.categoryId == categoryId){
            // optionタグを生成する
            const option       = document.createElement("option");
            // optionの識別値valueにジャンルIDを入れていく
            option.value       = genre.genreId;
            // optionの中身文字textContentにジャンル名を入れていく
            option.textContent = genre.genreName;
            // ジャンルオプションに追加していく
            genreOption.appendChild(option);
        }
    }

    // ジャンルを選べるようにする
    genreOption.disabled = false;
    return;
})