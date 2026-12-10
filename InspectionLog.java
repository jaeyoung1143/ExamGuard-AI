import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class InspectionLog {
    private String timestamp;
    private String examId;
    private String inspectorName;
    private String actionNote;

    public InspectionLog(String examId, String inspectorName, String actionNote) {
        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        this.examId = examId;
        this.inspectorName = inspectorName;
        this.actionNote = actionNote;
    }

    public InspectionLog(String timestamp, String examId, String inspectorName, String actionNote) {
        this.timestamp = timestamp;
        this.examId = examId;
        this.inspectorName = inspectorName;
        this.actionNote = actionNote;
    }

    public String toCsvRow() {
        return String.join(",", timestamp, examId, inspectorName, actionNote.replace(",", " "));
    }

    @Override
    public String toString() {
        return String.format("[%s] 응시번호 %s | 감독관: %s | 조치내용: %s",
                timestamp, examId, inspectorName, actionNote);
    }
}