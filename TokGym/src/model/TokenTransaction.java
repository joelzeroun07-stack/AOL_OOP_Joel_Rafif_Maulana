package model;

public abstract class TokenTransaction {
    private int txId;
    private int memberId;
    private String memberName;
    private int amount;
    private String date;

    public TokenTransaction() {
        this.memberName = "";
    }

    public TokenTransaction(int txId, int memberId, int amount, String date) {
        this(txId, memberId, "", amount, date);
    }

    public TokenTransaction(int txId, int memberId, String memberName, int amount, String date) {
        this.txId = txId;
        this.memberId = memberId;
        this.memberName = memberName == null ? "" : memberName;
        this.amount = amount;
        this.date = date;
    }

    public int getTxId() {
        return txId;
    }

    public void setTxId(int txId) {
        this.txId = txId;
    }

    public int getMemberId() {
        return memberId;
    }

    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName == null ? "" : memberName;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public abstract String getTransactionType();

    public abstract String getDescription();

    public String getSignedAmount() {
        return String.valueOf(amount);
    }
}