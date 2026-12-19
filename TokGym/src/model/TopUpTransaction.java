package model;

public class TopUpTransaction extends TokenTransaction {
    public TopUpTransaction() {
        super();
    }

    public TopUpTransaction(int txId, int memberId, int amount, String date) {
        super(txId, memberId, amount, date);
    }

    public TopUpTransaction(int txId, int memberId, String memberName, int amount, String date) {
        super(txId, memberId, memberName, amount, date);
    }

    @Override
    public String getTransactionType() {
        return "TOPUP";
    }

    @Override
    public String getDescription() {
        return "Top-Up Token";
    }

    @Override
    public String getSignedAmount() {
        return "+" + getAmount();
    }
}