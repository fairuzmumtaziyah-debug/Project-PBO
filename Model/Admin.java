package Model;

public class Admin implements Verifiable {
    private int adminId;
    private String name;

    public Admin(int adminId, String name) {
        this.adminId = adminId;
        this.name = name;
    }

    public int getAdminId() {
        return adminId;
    }
    
    public String getName() {
        return name;
    }

    @Override
    public void verifyClaim(Claim claim, boolean approved) {
        if (approved) {
            claim.updateClaimStatus("Disetujui");
            claim.getFoundReport().updateStatus("Sudah Diklaim");
        } else {
            claim.updateClaimStatus("Ditolak");
        }
    }

    public void updateStatus(ItemReport report, String status) {
        report.updateStatus(status);
    }
}