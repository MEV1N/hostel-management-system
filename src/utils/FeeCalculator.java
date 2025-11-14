package utils;

public class FeeCalculator {
    private static final double BASE_MESS_FEE = 4100.0;
    private static final double DAILY_CUT = 136.0;
    private static final int MESS_CUT_THRESHOLD = 7;
    
    public static double calculateFinalFee(int daysOut) {
        if (daysOut >= MESS_CUT_THRESHOLD) {
            double feeCut = daysOut * DAILY_CUT;
            double finalFee = BASE_MESS_FEE - feeCut;
            return Math.max(finalFee, 0);
        }
        return BASE_MESS_FEE;
    }
    
    public static double getBaseFee() {
        return BASE_MESS_FEE;
    }
    
    public static double getDailyCutAmount() {
        return DAILY_CUT;
    }
    
    public static int getMessCutThreshold() {
        return MESS_CUT_THRESHOLD;
    }
}
