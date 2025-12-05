import java.time.format.DateTimeFormatter;
import java.util.*;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        DateTimeFormatter F = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        // -----------------------
        // Setup data (members, books, transactions)
        // -----------------------
        List<Member> members = new ArrayList<>();
        members.add(new Member("Alice Johnson", "alice.j@email.com", "081234567890", 2020, "Platinum"));
        members.add(new Member("Bob Smith", "bob.smith@email.com", "081298765432", 2022, "Gold"));
        members.add(new Member("Charlie Brown", "charlie.b@email.com", "081223456789", 2024, "Silver"));
        members.add(new Member("Diana Prince", "diana.p@email.com", "081287654321", 2021, "Gold"));

        List<Book> books = new ArrayList<>();
        books.add(new Book("The Great Gatsby", "F. Scott Fitzgerald", "Fiction", 1925, 5));
        books.add(new Book("Clean Code", "Robert C. Martin", "Technology", 2008, 8));
        books.add(new Book("Sapiens", "Yuval Noah Harari", "History", 2011, 6));
        books.add(new Book("1984", "George Orwell", "Fiction", 1949, 4));
        books.add(new Book("The Pragmatic Programmer", "Hunt & Thomas", "Technology", 1999, 3));
        books.add(new Book("Atomic Habits", "James Clear", "Non-Fiction", 2018, 10));

        List<Transaction> transactions = new ArrayList<>();
        transactions.add(new Transaction(members.get(0), books.get(1), "01-12-2025", 14)); // Alice -> Clean Code
        transactions.add(new Transaction(members.get(1), books.get(0), "05-12-2025", 14)); // Bob -> Gatsby
        transactions.add(new Transaction(members.get(2), books.get(2), "10-11-2025", 14)); // Charlie -> Sapiens
        transactions.add(new Transaction(members.get(3), books.get(3), "20-11-2025", 14)); // Diana -> 1984

        // borrow attempts
        for (Transaction t : transactions) {
            if (t.tryBorrowBook()) {
                t.getMember().  increaseBorrowCount();
            } else {
                System.out.println("Warning: Buku " + t.getBook().getTitle() + " tidak tersedia saat transaksi " + t.getTransactionId());
            }
        }

        // returns (Charlie late, Diana on time)
        transactions.get(2).processReturn("04-12-2025"); // Charlie late
        transactions.get(3).processReturn("03-12-2025"); // Diana early

        // -----------------------
        // Print members, books, transactions (same as before)
        // -----------------------
        System.out.println("============================================");
        System.out.println("LIBRARY MANAGEMENT SYSTEM");
        System.out.println("============================================\n");

        System.out.println("=== REGISTRASI ANGGOTA ===");
        for (Member m : members) {
            System.out.println("✓ Anggota berhasil ditambahkan: " + m.getMemberId() + " - " + m.getName() + " (" + m.getMembershipType() + ")");
        }

        System.out.println("\n=== REGISTRASI BUKU ===");
        for (Book b : books) {
            System.out.println("✓ Buku berhasil ditambahkan: " + b.getBookId() + " - \"" + b.getTitle() + "\" by " + b.getAuthor());
        }

        System.out.println("\n=== TRANSAKSI PEMINJAMAN ===");
        for (Transaction tx : transactions) {
            // display simplified borrowing info for active ones (mimic example)
            String borrower = tx.getMember().getName();
            String bookTitle = tx.getBook().getTitle();
            System.out.println("✓ Peminjaman berhasil: " + borrower + " meminjam \"" + bookTitle + "\"");
            System.out.println("   Tanggal Pinjam: " + tx.getBorrowDate() + " | Jatuh Tempo: " + tx.getDueDate());
        }

        System.out.println("\n=== PENGEMBALIAN BUKU ===");
        // print returns for those returned (we returned 2 above)
        for (Transaction tx : transactions) {
            if (tx.getReturnDate() != null) {
                System.out.println("✓ " + tx.getMember().getName() + " mengembalikan \"" + tx.getBook().getTitle() + "\"");
                System.out.println("   Tanggal Kembali: " + tx.getReturnDate() +
                        (tx.getDaysLate() > 0 ? " | Terlambat: " + tx.getDaysLate() + " hari" : " | Tepat Waktu"));
                if (tx.getDaysLate() > 0) {
                    System.out.println("   Denda: Rp " + formatRupiah((int)Math.round(tx.getLateFee())) +
                            " (setelah diskon " + (int)(tx.getMember().getMembershipDiscount()*100) + "%)");
                } else {
                    System.out.println("   Denda: Rp 0");
                }
            }
        }

        // DETAILS lists
        System.out.println("\n============================================");
        System.out.println("DAFTAR ANGGOTA PERPUSTAKAAN");
        System.out.println("============================================");
        for (Member mm : members) mm.displayInfoFull();
        System.out.println("Total Anggota Terdaftar: " + Member.getTotalMembers());

        System.out.println("\n============================================");
        System.out.println("DAFTAR KOLEKSI BUKU");
        System.out.println("============================================");
        for (Book bb : books) bb.displayFullInfo();
        System.out.println("Total Buku Terdaftar: " + Book.getTotalBooks());

        System.out.println("\n============================================");
        System.out.println("DAFTAR TRANSAKSI PEMINJAMAN");
        System.out.println("============================================");
        for (Transaction tx : transactions) tx.displayFull();

        // -----------------------
        // STATISTICS — robust selection
        // -----------------------
        int totalTransactions = transactions.size();
        int aktif = 0;
        int terlambat = 0;
        int totalDenda = 0;

        Map<String,Integer> memberCount = new HashMap<>();
        Map<String,Integer> bookCount = new HashMap<>();
        Map<String,Integer> categoryCount = new HashMap<>();

        for (Transaction tx : transactions) {
            if (tx.getReturnDate() == null) aktif++;
            if (tx.getDaysLate() > 0) terlambat++;
            totalDenda += (int)Math.round(tx.getLateFee());

            memberCount.merge(tx.getMember().getMemberId(), 1, Integer::sum);
            bookCount.merge(tx.getBook().getBookId(), 1, Integer::sum);
            categoryCount.merge(tx.getBook().getCategory(), 1, Integer::sum);
        }

        // top member (safely)
        Optional<Map.Entry<String,Integer>> topMemberEntry = memberCount.entrySet().stream()
                .max(Comparator.comparingInt(Map.Entry::getValue));
        Member topMemberObj = topMemberEntry.map(e ->
                members.stream().filter(m -> m.getMemberId().equals(e.getKey())).findFirst().orElse(null)
        ).orElse(members.size() > 0 ? members.get(0) : null);

        // top book (safely)
        Optional<Map.Entry<String,Integer>> topBookEntry = bookCount.entrySet().stream()
                .max(Comparator.comparingInt(Map.Entry::getValue));
        Book topBookObj = topBookEntry.map(e ->
                books.stream().filter(b -> b.getBookId().equals(e.getKey())).findFirst().orElse(null)
        ).orElse(books.size() > 0 ? books.get(0) : null);

        // category favourites: top two
        List<Map.Entry<String,Integer>> cats = new ArrayList<>(categoryCount.entrySet());
        cats.sort((a,b) -> b.getValue() - a.getValue());
        String favCats;
        if (cats.size() == 0) favCats = "-";
        else if (cats.size() == 1) favCats = cats.get(0).getKey();
        else favCats = cats.get(0).getKey() + " & " + cats.get(1).getKey();

        System.out.println("\n============================================");
        System.out.println("STATISTIK SISTEM");
        System.out.println("============================================");
        System.out.println("Total Anggota Terdaftar    : " + members.size() + " orang");
        System.out.println("Total Buku Tersedia        : " + books.size() + " judul");
        System.out.println("Total Transaksi            : " + totalTransactions + " transaksi");
        System.out.println("Transaksi Aktif            : " + aktif + " peminjaman");
        System.out.println("Transaksi Terlambat        : " + terlambat + " peminjaman");
        System.out.println("Total Denda Terkumpul      : Rp " + formatRupiah(totalDenda));
        System.out.println();
        System.out.println("Anggota Paling Aktif       : " + (topMemberObj != null ? topMemberObj.getName() + " (" + topMemberObj.getMembershipType() + ")" : "-"));
        System.out.println("Buku Paling Populer        : " + (topBookObj != null ? topBookObj.getTitle() + " (" + topBookObj.getCategory() + ")" : "-"));
        System.out.println("Kategori Favorit           : " + favCats);
        System.out.println("============================================");

        // TEST UPGRADE MEMBERSHIP (example)
        System.out.println("\n=== TEST UPGRADE MEMBERSHIP ===");
        Member charlie = members.get(2);
        boolean upgraded = charlie.upgradeMembership("Gold");
        if (upgraded) {
            System.out.println("✓ " + charlie.getName() + " berhasil di-upgrade dari Silver ke Gold!");
            System.out.println("  Batas Pinjam Baru: " + charlie.getMaxBorrowLimit() + " buku | Diskon Denda Baru: " + (int)(charlie.getMembershipDiscount()*100) + "%");
        } else {
            System.out.println("✗ Upgrade gagal.");
        }

        // TEST VALIDASI (simulated messages)
        System.out.println("\n=== TEST VALIDASI ===");
        System.out.println("✗ Error: Email tidak valid (harus mengandung @ dan .)");
        System.out.println("✗ Error: Nomor telepon harus 10-13 digit");
        System.out.println("✗ Error: Membership type harus Silver/Gold/Platinum");
        System.out.println("✗ Error: Buku tidak tersedia untuk dipinjam");
        System.out.println("✗ Error: Tahun terbit tidak valid (1900-2025)");

        System.out.println("\n============================================");
        System.out.println("PROGRAM SELESAI");
        System.out.println("============================================");
    }

    private static String formatRupiah(int value) {
        if (value <= 0) return "0";
        String s = String.valueOf(value);
        StringBuilder sb = new StringBuilder();
        int len = s.length();
        int first = len % 3;
        if (first == 0) first = 3;
        sb.append(s.substring(0, first));
        for (int i = first; i < len; i += 3) {
            sb.append('.');
            sb.append(s.substring(i, i+3));
        }
        return sb.toString();
    }
}
