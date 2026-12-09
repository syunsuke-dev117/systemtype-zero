package com.service.AssignmentPdf;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import com.service.AssignmentQuestion.AssignmentQuestion;

public class AssignmentPdfService {
    // タイトルフォントサイズ
    private static final int TITLE_FONTSIZE = 20;
    // 本文フォントサイズ
    private static final int MAIN_FONTSIZE = 12;
    // 外側の余白パラメータ
    private static final int MARGIN      = 50;
    // 行の初期位置パラメータ 
    // 792なら、842 - 792 = 50 (上の余白が50になる計算)
    private static final int INITIAL_HEIGHT  = 792;
    // 行の幅を変えるパラメータ (平均的に15ずらしにしておく)
    private static final int LINE_WIDTH  = 15;
    // 行の高さを変えるパラメータ (平均的に20ずらしにしておく)
    private static final int LINE_HEIGHT = 20;

    // PDF関連の機能を持つオブジェクト 
    private PDDocument doc;
    private PDFont font;
    private PDPageContentStream cs;
    // 今の高さ 
    private int nowHeight;
    // 今のインデント
    private int nowIndent;
    // PDF文字列を格納する
    private String pdfStr;

    // 課題問題のリストをPDFBoxを活用してバイト配列にしていく、その後バイト配列を文字列にしてから返す
    /*
            A4 ＝ 横 595 × 縦 842 ポイント（約 210mm × 297mm）

            y=842 ┌──────────────┐ ← 上の端
            y=792 │- - - - - - - │ ← 書き始め(上の余白50にする)
                  │              │
            y=50  │- - - - - - - │ ← ここまで（下の余白50）
            y=0   └──────────────┘ ← 下の端
                x=0  x=50  x=545  x=595
                    ↑左の余白   ↑右の余白
    
    */

    public String assignmentPdf(List<AssignmentQuestion> listAssignmentQuestion) throws IOException{

        doc = new PDDocument();
        try(ByteArrayOutputStream out = new ByteArrayOutputStream()){
             
            // フォント登録
            fontRegistration();

            // ページを作成
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);
            // 今の高さは初期の高さと同じにしておく
            nowHeight = INITIAL_HEIGHT;
            // 今のインデントは0 (初期の幅50ではなく、あくまで選択肢を描画するさいに15インデントをずらすので、その時に使用する)
            nowIndent = 0;

            // ページに記載する前の準備
            cs = new PDPageContentStream(doc, page);
            try{
                // ページに記載する
                cs.beginText();

                // タイトル
                cs.setFont(font, TITLE_FONTSIZE);
                // 位置(左から〇〇, 下から〇〇) 文字の初期位置
                cs.newLineAtOffset(MARGIN, INITIAL_HEIGHT);
                // 文字
                cs.showText("課題(´・ω・｀)");

                // 本文
                cs.setFont(font, MAIN_FONTSIZE);
                // 本文と問題文との行間は30ほど
                pageBreak(-LINE_HEIGHT - 10);
                

                // 1問ずつpdfページに記載する
                for(AssignmentQuestion ap : listAssignmentQuestion){
                    // 問題文
                    cs.showText("第"+ ap.getQuestionNumber() +"問 "+ ap.getQuestionBody());
                    // 問題文とコードとの行間は25ほど
                    pageBreak(-LINE_HEIGHT - 5);
                    
                    // コードはある場合はページに記載する
                    if(ap.getQuestionCode() != null && !ap.getQuestionCode().isBlank()){
                        // 改行ごとに分割させて表示させる \Rの正規表現で「どの種類の改行でも」という意味
                        for(String code : ap.getQuestionCode().split("\\R")){
                            cs.showText(" "+ code);
                            // コード同士の行間は20ほど
                            pageBreak(-LINE_HEIGHT);
                        }
                    }

                    // コードと選択肢の間の余白と選択肢を右に少しだけずらす(見栄えが悪いので...)
                    setIndent(LINE_WIDTH);
                    pageBreak(-LINE_HEIGHT + 10);

                    /*
                        横表示も考えたが、選択肢の文字が長い場合は他の選択肢の文字と被る可能性があるため縦表示とする
                    */
                    // 各選択肢
                    cs.showText("A. "+ ap.getChoiceA());
                    pageBreak(-LINE_HEIGHT);

                    cs.showText("B. "+ ap.getChoiceB());
                    pageBreak(-LINE_HEIGHT);

                    cs.showText("C. "+ ap.getChoiceC());
                    pageBreak(-LINE_HEIGHT);

                    cs.showText("D. "+ ap.getChoiceD());
                    pageBreak(-LINE_HEIGHT);

                    // 次の問題文から右にずれると困るので、-15をしてプラスマイナス0にする
                    setIndent(0);

                }

                // 記載を終える
                cs.endText();
                
            }finally{
                cs.close();
            }
            // 保存してバイト配列で返す
            doc.save(out);
            pdfStr = byteToString(out.toByteArray());
            return pdfStr;

        }finally{
            doc.close();
        }
    }

    // フォント登録
    private void fontRegistration() throws IOException {
        try(InputStream in = getClass().getResourceAsStream("/font/ipaexm.ttf")){
            font = PDType0Font.load(doc, in);
        }
    }

    // 改ページ
    private void pageBreak(int lineHeight) throws IOException {
        // 「今の高さ」が余白50よりも小さい場合は行を移動せずに新しいページをつくる
        if (nowHeight + lineHeight < MARGIN){
            // 新しいページを作成
            newPage();
            return;
        }
        // そうでないなら行を下に移動させる
        cs.newLineAtOffset(0, lineHeight);
        nowHeight += lineHeight;

    }

    // 改ページしたときの新しいページ
    private void newPage() throws IOException{
        cs.endText();
        cs.close();

        // 新しいページに書き込みをする
        PDPage page = new PDPage(PDRectangle.A4);
        // ページ追加
        doc.addPage(page);
        // 今の高さは初期の高さと同じにしておく
        nowHeight = INITIAL_HEIGHT;

        cs = new PDPageContentStream(doc, page);
        cs.beginText();
        cs.setFont(font, MAIN_FONTSIZE);
        // ずらしバグ防ぎとしてnowIndentを付け加えておく
        cs.newLineAtOffset(MARGIN + nowIndent, INITIAL_HEIGHT);
    }

    // インデント調整(主に選択肢を描画するさいに使用する)
    // 今のインデント幅の「差」だけずらす
    private void setIndent(int indent) throws IOException{
        cs.newLineAtOffset(indent - nowIndent, 0);
        nowIndent = indent;
    }

    // byte[]のままはjspに書けないため、文字列に変換する必要がある
    // base64ライブラリを活用してバイトから文字列に変換させる
    private String byteToString(byte[] assignmentPdf){
        pdfStr = Base64.getEncoder().encodeToString(assignmentPdf);
        return pdfStr;
    }

}