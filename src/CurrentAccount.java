public class CurrentAccount extends BankAccount{

    private double transactionFee;

    public CurrentAccount(
             int accountNumber
            ,String ownerName
            ,double balance
            ,BankStatus status
            ,double transactionFee
    )
    {
        super(
                accountNumber,
                ownerName,
                balance,
                status
        );
        setTransactionFee(transactionFee);
    }

    public double getTransactionFee() {
        return transactionFee;
    }

    private void setTransactionFee(double transactionFee) {
        if(transactionFee<0){
            throw new IllegalArgumentException("Transaction Fee cannot be less than 0");
        }
        this.transactionFee = transactionFee;
    }

    @Override
    public void withdraw(double amount) {
        double totalAmount=amount+transactionFee;
        if(totalAmount>getBalance()){
            throw new IllegalArgumentException(
                    "Insufficient funds: Amount (" + amount
                            + ") + Fee (" + transactionFee
                            + ") exceeds current balance (" + getBalance() + ")"
            );
        }
        super.withdraw(totalAmount);
    }

    @Override
    public String toString() {
        return new StringBuilder(super.toString())
                .append("Transaction Fee : ").append(transactionFee)
                .append("\n")
                .toString();
    }
}