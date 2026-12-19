package model;

public class GymClass {
    private int id;
    private String className;
    private int tokenCost;

    public GymClass() {
    }

    public GymClass(int id, String className, int tokenCost) {
        this.id = id;
        this.className = className;
        this.tokenCost = tokenCost;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public int getTokenCost() {
        return tokenCost;
    }

    public void setTokenCost(int tokenCost) {
        if (tokenCost <= 0) {
            throw new IllegalArgumentException("Biaya token kelas harus lebih dari 0.");
        }
        this.tokenCost = tokenCost;
    }

    @Override
    public String toString() {
        return id + " - " + className + " (" + tokenCost + " token)";
    }
}