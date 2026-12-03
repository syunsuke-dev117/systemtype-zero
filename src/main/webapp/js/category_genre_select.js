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