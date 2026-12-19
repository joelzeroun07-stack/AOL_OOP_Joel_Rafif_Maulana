package service;

import db.DatabaseManager;
import java.util.List;
import model.GymClass;
import model.Member;
import model.TokenTransaction;

public class GymService {
    private final DatabaseManager db;

    public GymService() {
        this.db = new DatabaseManager();
    }

    public GymService(DatabaseManager db) {
        this.db = db;
    }

    public Member registerMember(String name, String whatsapp) {
        String cleanName = name == null ? "" : name.trim();
        String cleanWa = whatsapp == null ? "" : whatsapp.trim();

        if (cleanName.isEmpty()) {
            throw new IllegalArgumentException("Nama member tidak boleh kosong.");
        }
        if (cleanWa.isEmpty()) {
            throw new IllegalArgumentException("Nomor WhatsApp tidak boleh kosong.");
        }
        if (!cleanWa.matches("\\+?[0-9]{8,15}")) {
            throw new IllegalArgumentException("Nomor WhatsApp hanya boleh berisi angka (8-15 digit, opsional '+').");
        }
        if (db.isWhatsappExists(cleanWa)) {
            throw new IllegalArgumentException("Nomor WhatsApp sudah terdaftar!");
        }

        return db.addMember(cleanName, cleanWa);
    }

    public List<Member> getAllMembers() {
        return db.getAllMembers();
    }

    public GymClass addClass(String className, int tokenCost) {
        String cleanName = className == null ? "" : className.trim();
        if (cleanName.isEmpty()) {
            throw new IllegalArgumentException("Nama kelas tidak boleh kosong.");
        }
        if (tokenCost <= 0) {
            throw new IllegalArgumentException("Biaya token harus lebih dari 0.");
        }
        return db.addClass(cleanName, tokenCost);
    }

    public List<GymClass> getAllClasses() {
        return db.getAllClasses();
    }

    public Member topUpToken(int memberId, int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Jumlah top-up token harus lebih dari 0.");
        }
        Member member = db.getMemberById(memberId);
        if (member == null) {
            throw new IllegalArgumentException("Member tidak ditemukan.");
        }
        // Apply OOP model validation/state update before persisting
        member.addToken(amount);
        db.topUpToken(memberId, amount);
        return member;
    }

    public Member redeemToken(Member selectedMember, GymClass selectedClass) {
        if (selectedMember == null) {
            throw new IllegalArgumentException("Silakan pilih member terlebih dahulu.");
        }
        if (selectedClass == null) {
            throw new IllegalArgumentException("Silakan pilih kelas terlebih dahulu.");
        }

        Member freshMember = db.getMemberById(selectedMember.getId());
        if (freshMember == null) {
            throw new IllegalArgumentException("Member tidak ditemukan.");
        }

        int cost = selectedClass.getTokenCost();
        if (!freshMember.redeemToken(cost)) {
            throw new IllegalStateException(
                    "Token tidak cukup!\nSaldo " + freshMember.getName() + ": "
                            + freshMember.getTokenBalance() + " token\nBiaya kelas "
                            + selectedClass.getClassName() + ": " + cost + " token"
            );
        }

        boolean success = db.redeemToken(freshMember.getId(), selectedClass.getId(), cost);
        if (!success) {
            throw new IllegalStateException("Token tidak cukup!");
        }
        return freshMember;
    }

    public List<TokenTransaction> getTransactions() {
        return db.getTransactions();
    }
}