// CardPayment.java
public class CardPayment extends Payment {
    private String cardNumber;
    private String holderName;
    private String bankName;
    private String approvalCode; // set after payment

    public CardPayment(double amount, String cardNumber, String holderName, String bankName) {
        super(amount);
        this.cardNumber = cardNumber;
        this.holderName = holderName;
        this.bankName = bankName;
    }

    public String getCardNumber() { return cardNumber; }
    public String getHolderName() { return holderName; }
    public String getBankName() { return bankName; }
    public String getApprovalCode() { return approvalCode; }

    @Override
    public boolean pay() {
        // Simulate card processing: always true for demo and generate a fake approval code.
        this.approvalCode = "APPROVED-" + System.currentTimeMillis()%100000;
        return true;
    }

    @Override
    public String toString() {
        return String.format("CardPayment amount=%.2f bank=%s holder=%s approval=%s", amount, bankName, holderName, approvalCode);
    }
}
