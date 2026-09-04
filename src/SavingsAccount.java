public class SavingsAccount extends BankAccount{

    private double interestRate;

    private double minimumBalance;

    public SavingsAccount(
             int accountNumber
            ,String ownerName
            ,double balance
            ,BankStatus status
            ,double interestRate,
             double minimumBalance
    )
    {
        super(
                accountNumber,
                ownerName,
                balance,
                status
        );
        setInterestRate(interestRate);
        setMinimumBalance(minimumBalance);
    }

    public double getInterestRate() {
        return interestRate;
    }

    public double getMinimumBalance() {
        return minimumBalance;
    }

    private void setInterestRate(double interestRate) {
        if(interestRate<0){
            throw new IllegalArgumentException("Interest Rate cannot be less than 0");
        }
        this.interestRate = interestRate;
    }

    private void setMinimumBalance(double minimumBalance) {
        if(minimumBalance<0||minimumBalance>getBalance()){
            throw new IllegalArgumentException("Minimum balance must be between 0 and current balance");
        }
        this.minimumBalance = minimumBalance;
    }

    public void addInterest() {
        if(interestRate==0){
            return;
        }
        double interest = getBalance() * (interestRate / 100);
        deposit(interest);
    }

    @Override
    public void withdraw(double amount) {
        if(getBalance() - amount < minimumBalance){
            throw new IllegalStateException("Balance cannot be less than minimum balance");
        }
        super.withdraw(amount);
    }

    @Override
    public String toString() {
        return new StringBuilder(super.toString())
                .append("Interest Rate : ").append(interestRate)
                .append("\nMinimum Balance : ").append(minimumBalance)
                .append("\n")
                .toString();
    }
}
