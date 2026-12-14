package Model;

public class Claim {
    private int claimId;
    private String claimDate;
    private String claimStatus;
    private User user;
    private FoundReport foundReport;
    private String buktiKepemilikan;

    public Claim(int claimId, String claimDate, User user, FoundReport foundReport) {
        this(claimId, claimDate, user, foundReport, "");
    }

    public Claim(int claimId, String claimDate, User user, FoundReport foundReport, String buktiKepemilikan) {
        this.claimId = claimId;
        this.claimDate = claimDate;
        this.user = user;
        this.foundReport = foundReport;
        this.buktiKepemilikan = buktiKepemilikan;
        this.claimStatus = "Menunggu";
    }

    public int getClaimId() {
        return claimId;
    }

    public String getClaimDate() {
        return claimDate;
    }

    public String getClaimStatus() {
        return claimStatus;
    }

    public User getUser() {
        return user;
    }

    public FoundReport getFoundReport() {
        return foundReport;
    }

    public String getBuktiKepemilikan() {
        return buktiKepemilikan;
    }

    public void submitClaim() {
        this.claimStatus = "Menunggu";
    }

    public void updateClaimStatus(String status) {
        this.claimStatus = status;
    }
}