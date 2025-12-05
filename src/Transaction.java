import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class Transaction {
    private static int counter = 0;
    public static final double LATE_FEE_PER_DAY = 2000.0;
    private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private String transactionId;
    private Member member;
    private Book book;
    private String borrowDate; // dd-MM-yyyy
    private String dueDate;    // dd-MM-yyyy
    private String returnDate; // null if not returned
    private int daysLate;
    private double lateFee;

    public Transaction(Member member, Book book, String borrowDateStr, int durationDays) {
        counter++;
        this.transactionId = String.format("TRX%03d", counter);
        this.member = member;
        this.book = book;
        LocalDate b = LocalDate.parse(borrowDateStr, F);
        this.borrowDate = b.format(F);
        LocalDate d = b.plusDays(durationDays);
        this.dueDate = d.format(F);
        this.returnDate = null;
        this.daysLate = 0;
        this.lateFee = 0.0;
    }

    public String getTransactionId() { return transactionId; }
    public Member getMember() { return member; }
    public Book getBook() { return book; }
    public String getBorrowDate() { return borrowDate; }
    public String getDueDate() { return dueDate; }
    public String getReturnDate() { return returnDate; }
    public int getDaysLate() { return daysLate; }
    public double getLateFee() { return lateFee; }

    // attempt borrow: will be called from Main after constructing Transaction
    public boolean tryBorrowBook() {
        return book.borrowBook();
    }

    public void processReturn(String returnDateStr) {
        if (this.returnDate != null) return; // already returned
        LocalDate r = LocalDate.parse(returnDateStr, F);
        LocalDate d = LocalDate.parse(this.dueDate, F);
        if (r.isBefore(LocalDate.parse(this.borrowDate, F))) return; // invalid
        this.returnDate = r.format(F);
        if (r.isAfter(d)) {
            this.daysLate = (int) ChronoUnit.DAYS.between(d, r);
            double raw = daysLate * LATE_FEE_PER_DAY;
            double discount = member.getMembershipDiscount();
            this.lateFee = raw * (1.0 - discount);
        } else {
            this.daysLate = 0;
            this.lateFee = 0.0;
        }
        book.returnBook();
    }

    public boolean isOverdue(String currentDateStr) {
        if (this.returnDate != null) return false;
        LocalDate cur = LocalDate.parse(currentDateStr, F);
        LocalDate d = LocalDate.parse(this.dueDate, F);
        return cur.isAfter(d);
    }

    public String getTransactionStatus() {
        if (returnDate != null) {
            if (daysLate > 0) return "SELESAI - TERLAMBAT ⚠️";
            return "SELESAI - TEPAT WAKTU ✓";
        }
        LocalDate today = LocalDate.now();
        LocalDate d = LocalDate.parse(this.dueDate, F);
        if (today.isAfter(d)) return "TERLAMBAT";
        return "AKTIF";
    }

    public void displayFull() {
        String status = getTransactionStatus();
        System.out.println("[" + transactionId + "] " + status.replace("TERLAMBAT","AKTIF").toUpperCase());
        System.out.println("Peminjam      : " + member.getName() + " (" + member.getMemberId() + ") - " + member.getMembershipType());
        System.out.println("Buku          : " + book.getTitle() + " (" + book.getBookId() + ")");
        System.out.println("Tgl Pinjam    : " + borrowDate);
        System.out.println("Tgl Tempo     : " + dueDate);
        if (returnDate != null) {
            System.out.println("Tgl Kembali   : " + returnDate);
            System.out.println("Terlambat     : " + daysLate + " hari");
            // Print denda with formatted Rp and show raw minus discount in parentheses if daysLate>0
            if (daysLate > 0) {
                double raw = daysLate * LATE_FEE_PER_DAY;
                int after = (int) Math.round(lateFee);
                System.out.println("Denda         : Rp " + String.format("%,d", after).replace(',', '.') +
                        " (Rp " + String.format("%,d", (int)raw).replace(',', '.') +
                        " - diskon " + (int)(member.getMembershipDiscount()*100) + "%)");
            } else {
                System.out.println("Denda         : Rp 0");
            }
        }
        System.out.println("--------------------------------------------");
    }
}
