import java.time.LocalDate;

public class Member {
    private static int counter = 0;

    private String memberId;
    private String name;
    private String email;
    private String phoneNumber;
    private int registrationYear;
    private String membershipType;

    public Member(String name, String email, String phoneNumber, int registrationYear, String membershipType) {
        // basic validation (will use messages in Main for tests)
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.registrationYear = registrationYear;
        this.membershipType = membershipType;

        counter++;
        this.memberId = String.format("MBR%03d", counter);
    }

    // Getters & small helpers
    public String getMemberId() { return memberId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhoneNumber() { return phoneNumber; }
    public int getRegistrationYear() { return registrationYear; }
    public String getMembershipType() { return membershipType; }
    public void setMembershipType(String newType) { this.membershipType = newType; }

    public int getMembershipDuration() {
        return LocalDate.now().getYear() - registrationYear;
    }

    public int getMaxBorrowLimit() {
        return switch (membershipType) {
            case "Platinum" -> 10;
            case "Gold" -> 7;
            default -> 5;
        };
    }

    public double getMembershipDiscount() {
        return switch (membershipType) {
            case "Platinum" -> 0.50;
            case "Gold" -> 0.30;
            default -> 0.10;
        };
    }

    // upgrade Silver -> Gold -> Platinum (validasi inside)
    public boolean upgradeMembership(String newType) {
        if (newType == null) return false;
        if (newType.equals(this.membershipType)) return false;
        if (this.membershipType.equals("Silver") && newType.equals("Gold")) { this.membershipType = "Gold"; return true; }
        if ((this.membershipType.equals("Silver") || this.membershipType.equals("Gold")) && newType.equals("Platinum")) { this.membershipType = "Platinum"; return true; }
        // refuse other invalid flows
        return false;
    }

    public static int getTotalMembers() { return counter; }

    public void displayInfoFull() {
        System.out.println("[" + memberId + "] " + name);
        System.out.println("Email         : " + email);
        System.out.println("Phone         : " + phoneNumber);
        System.out.println("Membership    : " + membershipType +
                (membershipType.equals("Platinum") ? " ⭐⭐⭐" : membershipType.equals("Gold") ? " ⭐⭐" : " ⭐"));
        System.out.println("Tahun Daftar  : " + registrationYear);
        System.out.println("Durasi Member : " + getMembershipDuration() + " tahun");
        System.out.println("Batas Pinjam  : " + getMaxBorrowLimit() + " buku");
        System.out.println("Diskon Denda  : " + (int)(getMembershipDiscount() * 100) + "%");
        System.out.println("--------------------------------------------");
    }

    public void increaseBorrowCount() {
    }
}
