package org.example;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

@Controller
public class ReportController {

    //一時保存用リスト（アプリ起動中のみ保持）
    private final List<ReportRequest> reports= new ArrayList<>();

    //トップページ（index.html）
    @GetMapping("/")
    public String index(Model model){
        if(reports.isEmpty()) {
            reports.add(new ReportRequest("2025-10-08", 2, 1, 1, "資料作成完了"));
            reports.add(new ReportRequest("2025-10-07", 3, 0, 2, "タスク処理済み"));
        }

        model.addAttribute("reportList",reports);
        return "index";
    }

    //入力ページ（input.html）
    @GetMapping("/input")
    public String inputPage(Model model) {
        model.addAttribute("reportRequest", new ReportRequest());
        return"input";
    }




    //生成ページ（result.html）
    @PostMapping("/generate")
    public String generateReport(@ModelAttribute ReportRequest request, Model model) {
        //AI風自然文章生成メソッドを呼び出す
        String report = generateAiLikeText(request);

        model.addAttribute("reportRequest", request);
        model.addAttribute("generatedReport", report);
        return "result";
    }


    //保存ボタンで保存する
    @PostMapping("/save")
    public String saveReport(@ModelAttribute ReportRequest request) {
        reports.add(request);
        return"redirect:/database";
    }

    //履歴ページ（database.html）
    @GetMapping("/database")
    public String databasePage(Model model) {
        model.addAttribute("reportList", reports);
        return "database";
    }

    //編集ページ（edit.html）
    @GetMapping("/edit/{index}")
    public String editPage(@PathVariable int index, Model model) {
        if(index >= 0 && index < reports.size()) {
            model.addAttribute("report",reports.get(index));
            model.addAttribute("index",index);
            return "edit";
        }
        return"redirect:/database";
    }

    //編集ページ（削除ボタンで削除）
    @PostMapping("/delete/{index}")
    public String deleteReport(@PathVariable int index) {
        if(index >= 0 && index < reports.size()) {
            reports.remove(index);
        }
        return "redirect:/database"; //削除後は履歴ページに戻る
    }

    @PostMapping("/update/{index}")
    public String updateReport(@PathVariable int index,@ModelAttribute ReportRequest updatedReport) {
        if(index >= 0 && index < reports.size()) {
            reports.set(index,updatedReport);
        }
        return"redirect:/database";
    }

    //AI風自然文章生成メソッド
    private String generateAiLikeText(ReportRequest request) {
        int task = request.getTask();
        int meeting = request.getMeeting();
        int result = request.getResult();
        String memo = request.getMemo();

        //導入文パターン
        String[] intros = {
          "本日の業務内容をまとめます。",
          "今日一日の取り組みについて報告いたします。",
          "本日は以下の業務を実施しました。"
        };

        //メイン文パターン（自然につなげる）
        StringBuilder details = new StringBuilder();
        boolean hasTask = task > 0;
        boolean hasMeeting = meeting > 0;
        boolean hasResult = result > 0;

        if(hasTask || hasMeeting || hasResult) {
            if(hasTask) details.append("タスク").append(task).append("件の対応");
            if(hasMeeting) {
                if(details.length() > 0) details.append("に加え、");
                details.append("会議").append(meeting).append("件を実施");
            }
            if (hasResult) {
                if(details.length() > 0) details.append("、");
                details.append("成果").append(result).append("件を得ることができました。");
            } else {
                details.append("。");
            }
        } else {
            details.append("特筆すべきタスクはありませんが、日々の業務整理を進めました。");
        }

        //メモを自然に差し込む
        String memoSentence = "";
        if(memo != null && !memo.isBlank()) {
            String[] memoIntros = {"また、","加えて、"};
            String connector = memoIntros[(int)(Math.random() * memoIntros.length)];
            String memoText = memo.endsWith("。") ? memo : memo + "。";
            memoSentence = " " + connector + memoText;
        }

        //締め文パターン(前の文とつなげる)
        String[] endings = {
        "引き続き、業務の精度とスピード向上に努めてまいります。",
        "この経験を活かし、今後も改善を意識してチームに貢献していきます。",
        "今後の業務に反映させ、より良い成果を目指して取り組んでいきます。"
        };

        //ランダム生成
        String intro = intros[(int)(Math.random() * intros.length)];
        String ending = endings[(int)(Math.random() * endings.length)];

        //最終文構築
        return intro + " " + details.toString() + memoSentence + " " + ending;
    }
}