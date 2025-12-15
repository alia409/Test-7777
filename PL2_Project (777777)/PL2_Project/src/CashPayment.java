// CashPayment.java
public class CashPayment extends Payment {
    private double receivedAmount;
    private double change;

    public CashPayment(double amount, double receivedAmount) {
        super(amount);
        this.receivedAmount = receivedAmount;
        this.change = Math.max(0, receivedAmount - amount);
    }

    public double getReceivedAmount() { return receivedAmount; }
    public double getChange() { return change; }

    @Override
    public boolean pay() {
        return receivedAmount >= amount;
    }

    @Override
    public String toString() {
        return String.format("CashPayment amount=%.2f received=%.2f change=%.2f", amount, receivedAmount, change);
    }
}
