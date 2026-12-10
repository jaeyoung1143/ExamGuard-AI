public class Examinee extends Person implements RiskEvaluatable {
    private String examId;          // 응시번호 (예: 2026-1001)
    private String roomNumber;      // 고사실 (예: 301호)
    private boolean wearingGlasses; // 안경 착용 여부
    private String deviceInfo;      // 기기/안경 설명 (예: 일반뿔테, Meta Ray-Ban 의심 등)
    private double rfSignalDbm;     // 전파탐지기 측정치 (dBm, -90 ~ -20 범위, 높을수록 강한 근거리 송신)
    private boolean cameraLensFound;// 초소형 카메라 렌즈/LED 반사 탐지 여부
    private String status;          // 판정 상태: 정상, 정밀검사대상, 부정행위적발, 소명완료

    public Examinee(String examId, String name, String phone, String roomNumber,
                    boolean wearingGlasses, String deviceInfo, double rfSignalDbm,
                    boolean cameraLensFound) {
        super(name, phone);
        this.examId = examId;
        this.roomNumber = roomNumber;
        this.wearingGlasses = wearingGlasses;
        this.deviceInfo = deviceInfo;
        this.rfSignalDbm = rfSignalDbm;
        this.cameraLensFound = cameraLensFound;
        updateStatusByRisk();
    }

    // CSV 로드용 생성자 (기존 상태 유지)
    public Examinee(String examId, String name, String phone, String roomNumber,
                    boolean wearingGlasses, String deviceInfo, double rfSignalDbm,
                    boolean cameraLensFound, String status) {
        super(name, phone);
        this.examId = examId;
        this.roomNumber = roomNumber;
        this.wearingGlasses = wearingGlasses;
        this.deviceInfo = deviceInfo;
        this.rfSignalDbm = rfSignalDbm;
        this.cameraLensFound = cameraLensFound;
        this.status = status;
    }

    @Override
    public int calculateRiskScore() {
        int score = 0;
        if (wearingGlasses) score += 15;
        if (rfSignalDbm >= -45.0) {
            score += 50; // 근거리 블루투스/Wi-Fi 통신 신호 강력
        } else if (rfSignalDbm >= -60.0) {
            score += 25; // 약한 무선 신호 감지
        }
        if (cameraLensFound) {
            score += 45; // 광학 렌즈 반사 탐지
        }
        return Math.min(score, 100);
    }

    @Override
    public void updateStatusByRisk() {
        int risk = calculateRiskScore();
        if (risk >= 70) {
            this.status = "부정행위적발";
        } else if (risk >= 40) {
            this.status = "정밀검사대상";
        } else {
            this.status = "정상";
        }
    }

    @Override
    public String getRoleDescription() {
        return "국가시험 응시자 (" + examId + ")";
    }

    // Getters & Setters
    public String getExamId() { return examId; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public boolean isWearingGlasses() { return wearingGlasses; }
    public String getDeviceInfo() { return deviceInfo; }
    public void setDeviceInfo(String deviceInfo) { this.deviceInfo = deviceInfo; }
    public double getRfSignalDbm() { return rfSignalDbm; }
    public void setRfSignalDbm(double rfSignalDbm) { this.rfSignalDbm = rfSignalDbm; }
    public boolean isCameraLensFound() { return cameraLensFound; }
    public void setCameraLensFound(boolean cameraLensFound) { this.cameraLensFound = cameraLensFound; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String toCsvRow() {
        return String.join(",",
                examId,
                getName(),
                getPhone(),
                roomNumber,
                String.valueOf(wearingGlasses),
                deviceInfo.replace(",", " "),
                String.valueOf(rfSignalDbm),
                String.valueOf(cameraLensFound),
                status
        );
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | 고사실: %s | 안경: %s (%s) | 전파: %.1fdBm | 렌즈탐지: %s | 위험도: %d점 | 상태: [%s]",
                examId, getName(), roomNumber,
                wearingGlasses ? "착용" : "미착용",
                deviceInfo, rfSignalDbm,
                cameraLensFound ? "발견" : "없음",
                calculateRiskScore(), status);
    }
}