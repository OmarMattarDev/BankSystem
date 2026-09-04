public class BankAccount {

    private int accountNumber;

    private String ownerName;

    private double balance;

    private BankStatus status;

    public BankAccount(
             int accountNumber
            ,String ownerName
            ,double balance
            ,BankStatus status
    )
    {
        setAccountNumber(accountNumber);
        setOwnerName(ownerName);
        setBalance(balance);
        setStatus(status);
    }

    public int getAccountNumber() {
        return accountNumber;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public double getBalance() {
        return balance;
    }

    public BankStatus getStatus() {
        return status;
    }

    private void setAccountNumber(int accountNumber) {
        if(accountNumber<=0){
            throw new IllegalArgumentException("Account Number must be greater than 0");
        }
        this.accountNumber = accountNumber;
    }

    private void setOwnerName(String ownerName) {
        if(ownerName==null||ownerName.isBlank()){
            throw new IllegalArgumentException("Owner Name cannot be null or blank");
        }
        ownerName=ownerName.trim();
        if(ownerName.length()<3){
            throw new IllegalArgumentException("Owner name must be at least 3 characters");
        }
        this.ownerName = ownerName;
    }

    private void setBalance(double balance) {
        if(balance<0){
            throw new IllegalArgumentException("Balance cannot be less than 0");
        }
        this.balance = balance;
    }

    private void setStatus(BankStatus status) {
        if(status==null){
            throw new IllegalArgumentException("Status cannot be null");
        }
        this.status = status;
    }

    private void ensureAccountActive(){
        if(status==BankStatus.FROZEN){
            throw new IllegalStateException("Bank status cannot be FROZEN");
        }
        if(status==BankStatus.CLOSED){
            throw new IllegalStateException("Bank status cannot be CLOSED");
        }
    }

    private void validatePositiveAmount(double amount){
        if(amount<=0){
            throw new IllegalArgumentException("Amount must be greater than 0");
        }
    }

    public void changeStatus(BankStatus status){
        if(this.status==status){
            throw new IllegalArgumentException("Bank status is already "+status);
        }
        setStatus(status);
    }

    public void deposit(double amount){
        ensureAccountActive();
        validatePositiveAmount(amount);
        setBalance(balance+amount);
    }

    public void withdraw(double amount){
        ensureAccountActive();
        validatePositiveAmount(amount);
        if(amount > balance){
            throw new IllegalArgumentException("Amount cannot be greater than current balance");
        }
        setBalance(balance-amount);
    }

    @Override
    public String toString() {
        return new StringBuilder()
                .append("\nAccount Number : ").append(accountNumber)
                .append("\nOwner Name : ").append(ownerName)
                .append("\nBalance : ").append(balance)
                .append("\nBank Status : ").append(status)
                .append("\n")
                .toString();
    }
}
