import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        FileManager fileManager = new FileManager("data/examinees.csv", "data/inspection_logs.csv");
        ExamManager manager = new ExamManager(fileManager);

        System.out.println("==========================================================");
        System.out.println("  [ExamGuard-AI] 시험장 AI 스마트 안경 부정행위 탐지 시스템");
        System.out.println("==========================================================");

        while (true) {
            printMenu();
            int choice = readIntInput("메뉴 선택 >> ");

            switch (choice) {
                case 1:
                    handleRegister(manager);
                    break;
                case 2:
                    handleList(manager, false);
                    break;
                case 3:
                    handleList(manager, true);
                    break;
                case 4:
                    handleSearch(manager);
                    break;
                case 5:
                    handleUpdate(manager);
                    break;
                case 6:
                    handleDelete(manager);
                    break;
                case 7:
                    manager.printStatisticsReport();
                    break;
                case 8:
                    handleViewLogs(manager);
                    break;
                case 0:
                    manager.saveAll();
                    System.out.println("모든 데이터가 CSV 파일에 저장되었습니다. 프로그램을 종료합니다.");
                    scanner.close();
                    return;
                default:
                    System.out.println("[경고] 0~8 사이의 올바른 메뉴 번호를 입력하세요.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n---------------------- [메인 메뉴] ----------------------");
        System.out.println("1. 응시자 입실 등록 및 AI 안경 전파/렌즈 점검");
        System.out.println("2. 전체 응시자 목록 조회 (등록순)");
        System.out.println("3. 전체 응시자 목록 조회 (위험도 높은순 정렬)");
        System.out.println("4. 응시자 검색 (응시번호 / 이름 / 고사실 / 판정상태)");
        System.out.println("5. 정밀 재측정 및 판정 상태 수정 (소명 처리 포함)");
        System.out.println("6. 응시자 정보 삭제");
        System.out.println("7. 시험장 부정행위 탐지 통계 리포트");
        System.out.println("8. 감독관 점검 이력 로그 확인");
        System.out.println("0. 저장 후 종료");
        System.out.println("---------------------------------------------------------");
    }

    private static void handleRegister(ExamManager manager) {
        System.out.println("\n[1. 신규 응시자 등록 및 AI 웨어러블 점검]");
        String examId = readNonEmptyString("응시번호 (예: 2026-1005): ");
        if (manager.findByExamId(examId) != null) {
            System.out.println("[오류] 이미 등록된 응시번호입니다: " + examId);
            return;
        }

        String name = readNonEmptyString("응시자 성명: ");
        String phone = readNonEmptyString("연락처: ");
        String room = readNonEmptyString("고사실 (예: 102호): ");
        boolean glasses = readYesNo("안경 착용 여부 (Y/N): ");
        String deviceInfo = glasses ? readNonEmptyString("안경 외형/모델 설명 (예: 얇은 금속테, AI글래스 의심): ") : "미착용";
        double rfDbm = readDoubleRange("전파탐지기 측정 세기 (dBm, -100 ~ -10 입력, 예: -42.5): ", -100.0, -10.0);
        boolean lensFound = readYesNo("초소형 카메라 렌즈/적외선 반사 탐지 여부 (Y/N): ");
        String inspector = readNonEmptyString("담당 감독관 성명: ");

        Examinee examinee = new Examinee(examId, name, phone, room, glasses, deviceInfo, rfDbm, lensFound);
        if (manager.registerExaminee(examinee, inspector)) {
            System.out.println("[완료] 등록되었습니다 -> " + examinee);
        }
    }

    private static void handleList(ExamManager manager, boolean sortByRisk) {
        System.out.println(sortByRisk ? "\n[전체 응시자 목록 - 위험도 높은순]" : "\n[전체 응시자 목록 - 등록순]");
        List<Examinee> list = manager.getAllExaminees(sortByRisk);
        if (list.isEmpty()) {
            System.out.println("등록된 응시자가 없습니다.");
            return;
        }
        for (Examinee e : list) {
            System.out.println(e);
        }
    }

    private static void handleSearch(ExamManager manager) {
        String keyword = readNonEmptyString("\n검색어 입력 (응시번호, 이름, 고사실, 또는 '부정행위적발'/'정밀검사대상'): ");
        List<Examinee> results = manager.searchByKeyword(keyword);
        if (results.isEmpty()) {
            System.out.println("검색 결과가 없습니다.");
            return;
        }
        System.out.println("[검색 결과: " + results.size() + "건]");
        for (Examinee e : results) {
            System.out.println(e);
        }
    }

    private static void handleUpdate(ExamManager manager) {
        String examId = readNonEmptyString("\n재측정/수정할 응시번호 입력: ");
        Examinee target = manager.findByExamId(examId);
        if (target == null) {
            System.out.println("[오류] 해당 응시번호를 찾을 수 없습니다.");
            return;
        }
        System.out.println("현재 정보: " + target);

        double newRf = readDoubleRange("재측정 전파 세기 (dBm, -100 ~ -10): ", -100.0, -10.0);
        boolean newLens = readYesNo("렌즈 재탐지 여부 (Y/N): ");
        System.out.println("판정 상태 강제 지정 (1: 자동계산, 2: 소명완료, 3: 부정행위적발)");
        int statusOpt = readIntInput("선택 >> ");
        String manualStatus = "";
        if (statusOpt == 2) manualStatus = "소명완료";
        else if (statusOpt == 3) manualStatus = "부정행위적발";

        String inspector = readNonEmptyString("담당 감독관 성명: ");
        if (manager.updateInspection(examId, newRf, newLens, manualStatus, inspector)) {
            System.out.println("[완료] 수정되었습니다 -> " + manager.findByExamId(examId));
        }
    }

    private static void handleDelete(ExamManager manager) {
        String examId = readNonEmptyString("\n삭제할 응시번호 입력: ");
        Examinee target = manager.findByExamId(examId);
        if (target == null) {
            System.out.println("[오류] 존재하지 않는 응시번호입니다.");
            return;
        }
        boolean confirm = readYesNo("정말 [" + target.getName() + "] 응시자 데이터를 삭제하시겠습니까? (Y/N): ");
        if (!confirm) {
            System.out.println("삭제가 취소되었습니다.");
            return;
        }
        String inspector = readNonEmptyString("담당 감독관 성명: ");
        if (manager.removeExaminee(examId, inspector)) {
            System.out.println("[완료] 응시자 데이터가 삭제되었습니다.");
        }
    }

    private static void handleViewLogs(ExamManager manager) {
        System.out.println("\n[감독관 점검 이력 로그]");
        List<InspectionLog> logs = manager.getInspectionLogs();
        if (logs.isEmpty()) {
            System.out.println("기록된 점검 로그가 없습니다.");
            return;
        }
        for (InspectionLog log : logs) {
            System.out.println(log);
        }
    }

    // --- 입력 예외 처리 유틸리티 메소드 ---
    private static int readIntInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("[입력 오류] 숫자를 입력해 주세요.");
            }
        }
    }

    private static double readDoubleRange(String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                double val = Double.parseDouble(line);
                if (val < min || val > max) {
                    System.out.printf("[입력 오류] %.1f ~ %.1f 사이의 값을 입력하세요.\n", min, max);
                    continue;
                }
                return val;
            } catch (NumberFormatException e) {
                System.out.println("[입력 오류] 실수(숫자) 형태로 입력해 주세요.");
            }
        }
    }

    private static String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("[입력 오류] 빈 값은 입력할 수 없습니다.");
        }
    }

    private static boolean readYesNo(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim().toUpperCase();
            if (line.equals("Y") || line.equals("YES")) return true;
            if (line.equals("N") || line.equals("NO")) return false;
            System.out.println("[입력 오류] Y 또는 N으로 입력해 주세요.");
        }
    }
}