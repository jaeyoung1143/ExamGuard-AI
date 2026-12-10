import java.util.*;

public class ExamManager {
    private Map<String, Examinee> examineeMap;
    private List<InspectionLog> inspectionLogs;
    private FileManager fileManager;

    public ExamManager(FileManager fileManager) {
        this.fileManager = fileManager;
        this.examineeMap = fileManager.loadExaminees();
        this.inspectionLogs = fileManager.loadLogs();

        // 최초 실행 시 파일이 비어 있으면 테스트용 샘플 데이터 4건 자동 생성
        if (examineeMap.isEmpty()) {
            initSampleData();
            saveAll();
        }
    }

    private void initSampleData() {
        registerExaminee(new Examinee("2026-1001", "김민준", "010-1111-2222", "101호",
                false, "미착용", -85.0, false), "시스템초기화");
        registerExaminee(new Examinee("2026-1002", "이서연", "010-2222-3333", "101호",
                true, "일반 시력교정 안경", -82.0, false), "시스템초기화");
        registerExaminee(new Examinee("2026-1003", "박도윤", "010-3333-4444", "102호",
                true, "두꺼운 뿔테(스마트안경 의심)", -52.5, false), "AI인스펙터-최감독");
        registerExaminee(new Examinee("2026-1004", "최지우", "010-4444-5555", "103호",
                true, "Meta AI 글래스 추정", -38.0, true), "AI인스펙터-정감독");
    }

    // 1. 응시자 등록 (Create)
    public boolean registerExaminee(Examinee examinee, String inspectorName) {
        if (examineeMap.containsKey(examinee.getExamId())) {
            return false;
        }
        examineeMap.put(examinee.getExamId(), examinee);
        inspectionLogs.add(new InspectionLog(
                examinee.getExamId(),
                inspectorName,
                "최초 입실 점검 등록 -> 판정: " + examinee.getStatus() + " (위험도 " + examinee.calculateRiskScore() + "점)"
        ));
        saveAll();
        return true;
    }

    // 2. 전체 조회 (위험도 내림차순 정렬 옵션 지원) (Read)
    public List<Examinee> getAllExaminees(boolean sortByRiskDesc) {
        List<Examinee> list = new ArrayList<>(examineeMap.values());
        if (sortByRiskDesc) {
            list.sort((a, b) -> Integer.compare(b.calculateRiskScore(), a.calculateRiskScore()));
        }
        return list;
    }

    // 3. 조건 검색: 응시번호 또는 고사실 또는 상태 (Read)
    public Examinee findByExamId(String examId) {
        return examineeMap.get(examId);
    }

    public List<Examinee> searchByKeyword(String keyword) {
        List<Examinee> result = new ArrayList<>();
        for (Examinee e : examineeMap.values()) {
            if (e.getExamId().contains(keyword) ||
                e.getName().contains(keyword) ||
                e.getRoomNumber().contains(keyword) ||
                e.getStatus().contains(keyword)) {
                result.add(e);
            }
        }
        return result;
    }

    // 4. 재측정 및 상태 수정 (Update)
    public boolean updateInspection(String examId, double newRfDbm, boolean lensFound,
                                    String manualStatus, String inspectorName) {
        Examinee e = examineeMap.get(examId);
        if (e == null) return false;

        e.setRfSignalDbm(newRfDbm);
        e.setCameraLensFound(lensFound);

        if (manualStatus != null && !manualStatus.isEmpty()) {
            e.setStatus(manualStatus);
        } else {
            e.updateStatusByRisk();
        }

        inspectionLogs.add(new InspectionLog(
                examId,
                inspectorName,
                String.format("재측정(%.1fdBm, 렌즈:%s) -> 변경상태: %s",
                        newRfDbm, lensFound ? "발견" : "없음", e.getStatus())
        ));
        saveAll();
        return true;
    }

    // 5. 응시자 삭제 (Delete)
    public boolean removeExaminee(String examId, String inspectorName) {
        Examinee removed = examineeMap.remove(examId);
        if (removed == null) return false;

        inspectionLogs.add(new InspectionLog(examId, inspectorName, "응시자 데이터 삭제 (" + removed.getName() + ")"));
        saveAll();
        return true;
    }

    // 6. 통계 분석 리포트 (Analysis)
    public void printStatisticsReport() {
        int total = examineeMap.size();
        if (total == 0) {
            System.out.println("등록된 응시자 데이터가 없습니다.");
            return;
        }

        int glassesCount = 0;
        int normalCount = 0;
        int inspectCount = 0;
        int cheatingCount = 0;
        int clearedCount = 0;
        double sumRf = 0;

        for (Examinee e : examineeMap.values()) {
            if (e.isWearingGlasses()) glassesCount++;
            sumRf += e.getRfSignalDbm();

            switch (e.getStatus()) {
                case "정상": normalCount++; break;
                case "정밀검사대상": inspectCount++; break;
                case "부정행위적발": cheatingCount++; break;
                case "소명완료": clearedCount++; break;
            }
        }

        System.out.println("\n========== [시험장 AI 웨어러블 탐지 통계 리포트] ==========");
        System.out.printf("• 총 응시자 수: %d명 (안경 착용자: %d명 / %.1f%%)\n",
                total, glassesCount, (glassesCount * 100.0 / total));
        System.out.printf("• 평균 전파 탐지 세기: %.2f dBm\n", sumRf / total);
        System.out.println("----------------------------------------------------------");
        System.out.printf("  - 정상 응시자      : %d명\n", normalCount);
        System.out.printf("  - 정밀검사 대상    : %d명\n", inspectCount);
        System.out.printf("  - 부정행위 적발    : %d명 (적발률 %.1f%%)\n",
                cheatingCount, (cheatingCount * 100.0 / total));
        System.out.printf("  - 소명 완료(일반안경): %d명\n", clearedCount);
        System.out.println("==========================================================\n");
    }

    public List<InspectionLog> getInspectionLogs() {
        return inspectionLogs;
    }

    public void saveAll() {
        fileManager.saveExaminees(examineeMap.values());
        fileManager.saveLogs(inspectionLogs);
    }
}