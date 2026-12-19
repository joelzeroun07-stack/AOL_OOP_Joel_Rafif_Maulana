package model;

public class RedeemTransaction extends TokenTransaction {
    private int classId;
    private String className;

    public RedeemTransaction() {
        super();
        this.className = "";
    }

    public RedeemTransaction(int txId, int memberId, int classId, int amount, String date) {
        this(txId, memberId, "", classId, "", amount, date);
    }

    public RedeemTransaction(int txId, int memberId, String memberName,
                             int classId, String className, int amount, String date) {
        super(txId, memberId, memberName, amount, date);
        this.classId = classId;
        this.className = className == null ? "" : className;
    }

    public int getClassId() {
        return classId;
    }

    public void setClassId(int classId) {
        this.classId = classId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className == null ? "" : className;
    }

    @Override
    public String getTransactionType() {
        return "REDEEM";
    }

    @Override
    public String getDescription() {
        return className.isEmpty() ? "Kelas #" + classId : "Kelas: " + className;
    }

    @Override
    public String getSignedAmount() {
        return "-" + getAmount();
    }
}