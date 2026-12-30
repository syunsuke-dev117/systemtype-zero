# systemtype-zero(学習管理システム)
個人で学習のために作っている学習管理システム。講師は課題を作成してPDFにできる。研修生側はログイン後の挨拶画面まで。

# 技術構成
- Java 21 / Jakarta Servlet 6.1 / JSP + JSTL / JDBC / MySQL
- Maven(war)。WSL(Ubuntu)内の Tomcat(`/home/syun/dev/tomcat`)に配置して動かす
- ライブラリ: BCrypt(パスワード)、Gson(JSON)、Apache PDFBox 3.0.8(PDF)
- フレームワーク(Spring、JPA、CDI)は使わない

# ディレクトリ構成
- `src/main/java/com/`
  - `controller/` … サーブレット(薄く保つ。業務ロジックは書かない)
  - `filter/` … ログイン確認とロール確認(`RoleCheckFilter` を継承した `InstructorFilter`・`TraineeFilter`)
  - `service/` … 機能ごとのフォルダに Service・DAO・データクラスを置く
    - `○○Service` … 業務ロジック。DB接続の開始と終了を担当
    - `○○DAO` … SQL を実行する。`Connection` はコンストラクタで受け取る
  - `service/ConnectionManager.java` … DB接続(Git管理外)
- `src/main/webapp/WEB-INF/` … JSP
- `src/main/webapp/js/` … JavaScript(問題の取得は XMLHttpRequest)
- `src/main/resources/font/` … PDF用の IPAex明朝フォントとライセンス文

# コーディング規約
- 画面への受け渡しは `request.setAttribute` を使い、JSP は `WEB-INF` に forward する
- SQL は必ず `PreparedStatement` を使う(文字列の連結で値を入れない)
- `Connection` などは try-with-resources で閉じる
- ログイン確認とロール確認は `filter/` の Filter が担当する。コントローラには書かない
  - ログインが必要な画面を追加したら、`InstructorFilter`(講師専用)か `TraineeFilter`(研修生専用)の `@WebFilter` の URL に追加する。追加し忘れると確認なしで公開される
  - ログイン不要の画面(`/Login`、`/AccountCreate`、`/AccountSuccess`)はどの Filter にも入れない
- エラーは `response.sendError` で返し、直後に `return` する(400 / 401 / 403 / 500)
  - 401 は Ajax(`X-Requested-With: XMLHttpRequest`)で未ログインのときだけ使う。通常の画面は `/Login` へリダイレクトする
- 命名: クラスは PascalCase、メソッドと変数は camelCase、定数は UPPER_SNAKE_CASE、DBのテーブルとカラムは snake_case

# DB
- ローカルの MySQL を使う
- テーブル: instructors, trainees, categories, genres, questions, assignments, assignment_questions, answers
- スキーマ管理ツール(Flyway など)は使っていない。テーブルを変えるときは事前に確認し、テーブル定義書も更新する

# 作業ルール
- コードは Claude が書き、ユーザーが確認する。解説は日本語で、難しい用語は噛み砕く
- 変更後は `mvn clean package` が通ることを確認する(テストはまだ無い)
- 依存ライブラリを追加するときは事前に確認を取る
- このリポジトリは公開されている。パスワードや接続情報をコミットしない。ファイルを移動したら `.gitignore` のパスも直す
- ブランチは `main` から切る(`feature/…`、`fix/…`、`refactor/…`)
- コミットメッセージは `feat:` / `fix:` / `refactor:` + 日本語

# コマンド
```bash
mvn clean package                                  # target/WebSystem1.0.war ができる
cp target/WebSystem1.0.war /home/syun/dev/tomcat/webapps/   # 自動で再配置される
```
- 画面: http://localhost:8080/WebSystem1.0/Login
- ログ: `/home/syun/dev/tomcat/logs/catalina.<日付>.log`