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
        //task,meeting,resultが0なら文言を省略
        String taskText = request.getTask() > 0 ? "タスク" + request.getTask() + "件" : "";
        String meetingText = request.getMeeting() > 0 ? "会議" + request.getMeeting() + "件" : "";
        String resultText = request.getResult() > 0 ? "成果" + request.getResult() + "件" : "";

        //空でないものだけをリストに追加
        List<String> parts = new ArrayList<>();
        if (!taskText.isEmpty()) parts.add(taskText);
        if (!meetingText.isEmpty()) parts.add(meetingText);
        if (!resultText.isEmpty()) parts.add(resultText);

        String mainText = String.join("、", parts);
        String memoText = request.getMemo() != null && !request.getMemo().isBlank() ? "。" + request.getMemo() : "";

        if(mainText.isEmpty()) {
            mainText="タスクを順調に進行でき、全体の目標達成に貢献できました";
        }

        String fixedText = "タスクを順調に進行でき、全体の目標達成に貢献できました。";

        String report;
        if(mainText.isEmpty()) {
            report = fixedText + memoText;
        } else {
            report = "本日は" + mainText + "を対応しました" + memoText + "。" + fixedText;
        }

        model.addAttribute("reportRequest",request);

        //表示用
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
}
//
//        //「、」で結合
//        String mainText = String.join("、",parts);
//
//        //memoがあれば追加
//        String memoText = request.getMemo() != null && !request.getMemo().isBlank() ?"。"+ request.getMemo() :"";
//
//        //最終文章
//        String report = "本日は" + mainText + "を対応しました" + memoText + "。";
//
//        model.addAttribute("report",report);
//        return "result";
//    }
