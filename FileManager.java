import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class FileManager {
    private final String examineeFilePath;
    private final String logFilePath;

    public FileManager(String examineeFilePath, String logFilePath) {
        this.examineeFilePath = examineeFilePath;
        this.logFilePath = logFilePath;
        ensureDirectoryExists();
    }

    private void ensureDirectoryExists() {
        File file = new File(examineeFilePath);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
    }

    public Map<String, Examinee> loadExaminees() {
        Map<String, Examinee> map = new LinkedHashMap<>();
        File file = new File(examineeFilePath);
        if (!file.exists()) {
            return map;
        }

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            boolean isHeader = true;
            while ((line = br.readLine()) != null) {
                if (isHeader) {
                    isHeader = false;
                    continue;
                }
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length < 9) continue;

                Examinee e = new Examinee(
                        parts[0].trim(),
                        parts[1].trim(),
                        parts[2].trim(),
                        parts[3].trim(),
                        Boolean.parseBoolean(parts[4].trim()),
                        parts[5].trim(),
                        Double.parseDouble(parts[6].trim()),
                        Boolean.parseBoolean(parts[7].trim()),
                        parts[8].trim()
                );
                map.put(e.getExamId(), e);
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("[오류] 응시자 파일 로드 중 예외 발생: " + e.getMessage());
        }
        return map;
    }

    public void saveExaminees(Collection<Examinee> examinees) {
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(examineeFilePath), StandardCharsets.UTF_8))) {
            bw.write("examId,name,phone,roomNumber,wearingGlasses,deviceInfo,rfSignalDbm,cameraLensFound,status");
            bw.newLine();
            for (Examinee e : examinees) {
                bw.write(e.toCsvRow());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("[오류] 응시자 파일 저장 실패: " + e.getMessage());
        }
    }

    public List<InspectionLog> loadLogs() {
        List<InspectionLog> logs = new ArrayList<>();
        File file = new File(logFilePath);
        if (!file.exists()) {
            return logs;
        }

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            boolean isHeader = true;
            while ((line = br.readLine()) != null) {
                if (isHeader) {
                    isHeader = false;
                    continue;
                }
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length < 4) continue;

                logs.add(new InspectionLog(
                        parts[0].trim(),
                        parts[1].trim(),
                        parts[2].trim(),
                        parts[3].trim()
                ));
            }
        } catch (IOException e) {
            System.out.println("[오류] 점검 로그 파일 로드 중 예외 발생: " + e.getMessage());
        }
        return logs;
    }

    public void saveLogs(List<InspectionLog> logs) {
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(logFilePath), StandardCharsets.UTF_8))) {
            bw.write("timestamp,examId,inspectorName,actionNote");
            bw.newLine();
            for (InspectionLog log : logs) {
                bw.write(log.toCsvRow());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("[오류] 점검 로그 저장 실패: " + e.getMessage());
        }
    }
}