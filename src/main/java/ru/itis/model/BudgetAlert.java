package ru.itis.model;

public class BudgetAlert {
    private String categoryName;
    private double spent;
    private double limit;
    private double percentage;

    public BudgetAlert(String categoryName, double spent, double limit, double percentage) {
        this.categoryName = categoryName;
        this.spent = spent;
        this.limit = limit;
        this.percentage = percentage;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public double getSpent() {
        return spent;
    }

    public void setSpent(double spent) {
        this.spent = spent;
    }

    public double getLimit() {
        return limit;
    }

    public void setLimit(double limit) {
        this.limit = limit;
    }

    public double getPercentage() {
        return percentage;
    }

    public void setPercentage(double percentage) {
        this.percentage = percentage;
    }
}
