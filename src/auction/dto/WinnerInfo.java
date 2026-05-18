package auction.dto;

public class WinnerInfo {
    private String winnerFullName;
    private String winnerDob;
    private double winningAmount;

    public WinnerInfo(String winnerFullName, String winnerDob, double winningAmount) {
        this.winnerFullName = winnerFullName;
        this.winnerDob = winnerDob;
        this.winningAmount = winningAmount;
    }

    public String getWinnerFullName() {
        return winnerFullName;
    }

    public String getWinnerDob() {
        return winnerDob;
    }

    public double getWinningAmount() {
        return winningAmount;
    }
}
