package Model;

public class Claim {
    private int claimId;
    private String claimDate;
    private String claimStatus;
    private USer user;
    private FoundReport foundReport;

    public Claim(int claimId, String claimDate, User user, FoundReport foundReport) {
        this.claimId = claimId;
        this.claimDate = claimDate;
        this.user = user;
        this.foundReport = foundReport;
        this.claimStatus = "Menunggu";
    }
}