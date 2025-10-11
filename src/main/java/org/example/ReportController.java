package org.example;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
public class ReportController {

    @PostMapping("/generate")
    public String generateReport(@RequestBody ReportRequest request) {
        //task,meeting,resultが0なら文言を省略
        String taskText = request.getTask() > 0? "タスク"+ request.getTask() + "件":"";
        String meetingText = request.getMeeting() >0? "会議"+ request.getMeeting() + "件":"";
        String resultText = request.getResult() >0? "成果"+ request.getResult() + "件":"";

        //空でないものだけをリストに追加
        List<String> parts = new ArrayList<>();
        if(!taskText.isEmpty()) parts.add(taskText);
        if(!meetingText.isEmpty()) parts.add(meetingText);
        if(!resultText.isEmpty()) parts.add(resultText);

        //「、」で結合
        String mainText = String.join("、",parts);

        //memoがあれば追加
        String memoText = (request.getMemo() != null && !request.getMemo().isBlank())
                ?"。" + request.getMemo()
                : "";

        //最終文章
        String report = "本日は" + mainText + "を対応しました" + memoText + "。";

        return report;
    }
}
