package model;

public class Member {
    private int id;
    private String name;
    private String whatsapp;
    private int tokenBalance;

    public Member() {
    }

    public Member(int id, String name, String whatsapp, int tokenBalance) {
        this.id = id;
        this.name = name;
        this.whatsapp = whatsapp;
        this.tokenBalance = tokenBalance;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getWhatsapp() {
        return whatsapp;
    }

    public void setWhatsapp(String whatsapp) {
        this.whatsapp = whatsapp;
    }

    public int getTokenBalance() {
        return tokenBalance;
    }

    public void setTokenBalance(int tokenBalance) {
        if (tokenBalance < 0) {
            throw new IllegalArgumentException("Saldo token tidak boleh negatif.");
        }
        this.tokenBalance = tokenBalance;
    }

    public void addToken(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Jumlah top-up token harus lebih dari 0.");
        }
        this.tokenBalance += amount;
    }

    public boolean redeemToken(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Biaya token harus lebih dari 0.");
        }
        if (this.tokenBalance < amount) {
            return false;
        }
        this.tokenBalance -= amount;
        return true;
    }

    @Override
    public String toString() {
        return id + " - " + name + " (" + tokenBalance + " token)";
    }
}