import java.util.*;
import java.util.stream.*;

public class Bank {

    private final Map<Integer, BankAccount> accounts;

    public Bank() {
        accounts=new HashMap<>();
    }

    public Map<Integer, BankAccount> getAccountsMap() {
        return new HashMap<>(accounts);
    }

    public void addAccount(BankAccount account){
        if(account==null){
            throw new IllegalArgumentException("Account cannot be null");
        }
        if(accounts.containsKey(account.getAccountNumber())){
            throw new IllegalArgumentException("Account already exists");
        }
        accounts.put(account.getAccountNumber(),account);
    }

    public boolean removeAccount(int accountNumber){
        if(accountNumber <= 0){
            throw new IllegalArgumentException("Account Number must be greater than 0");
        }
        return accounts.remove(accountNumber)!=null;
    }

    public BankAccount findAccount(int accountNumber){
        if(accountNumber<=0){
            throw new IllegalArgumentException("Account Number must be positive");
        }
        return accounts.get(accountNumber);
    }

    public List<BankAccount> getAccounts(){
        return accounts.values()
                .stream()
                .toList();
    }

    public List<BankAccount> getSavingsAccounts(){
        return accounts.values()
                .stream()
                .filter(
                        bankAccount ->
                                bankAccount instanceof SavingsAccount
                )
                .toList();
    }
    public List<BankAccount> getCurrentAccounts(){
        return accounts.values()
                .stream()
                .filter(
                        bankAccount ->
                                bankAccount instanceof CurrentAccount
                )
                .toList();
    }

    public List<BankAccount> sortAccountsByBalance(){
        return accounts.values()
                .stream()
                .sorted(
                        Comparator.comparing(
                                BankAccount::getBalance
                        )
                                .reversed()
                )
                .toList();
    }

    public List<BankAccount> sortAccountsByOwner(){
        return accounts.values()
                .stream()
                .sorted(
                        Comparator.comparing(
                                BankAccount::getOwnerName
                        )
                )
                .toList();
    }

    public Map<BankStatus,Long> countStatus(){
        return accounts.values()
                .stream()
                .collect(
                        Collectors.groupingBy(
                                BankAccount::getStatus,
                                Collectors.counting()
                        )
                );
    }

    public double totalBalance(){
        return accounts.values()
                .stream()
                .mapToDouble(
                        BankAccount::getBalance
                )
                .sum();
    }

    public Optional<BankAccount> richestAccount(){
        return accounts.values()
                .stream()
                .max(
                        Comparator.comparing(
                                BankAccount::getBalance
                        )
                );
    }

    public List<BankAccount> getActiveAccounts(){
        return accounts.values()
                .stream()
                .filter(
                        bankAccount ->
                                bankAccount.getStatus()==BankStatus.ACTIVE
                )
                .toList();
    }

    public List<BankAccount> getFrozenAccounts(){
        return accounts.values()
                .stream()
                .filter(
                        bankAccount ->
                                bankAccount.getStatus()==BankStatus.FROZEN
                )
                .toList();
    }

    public List<BankAccount> getClosedAccounts(){
        return accounts.values()
                .stream()
                .filter(
                        bankAccount ->
                                bankAccount.getStatus()==BankStatus.CLOSED
                )
                .toList();
    }

    public List<BankAccount> getAccountsAboveBalance(double amount){
        if(amount <= 0){
            throw new IllegalArgumentException("Amount must be positive");
        }
        return accounts.values()
                .stream()
                .filter(
                        bankAccount ->
                                bankAccount.getBalance()>amount
                )
                .toList();
    }

    public List<BankAccount> getAccountsBelowBalance(double amount){
        if(amount <= 0){
            throw new IllegalArgumentException("Amount must be positive");
        }
        return accounts.values()
                .stream()
                .filter(
                        bankAccount ->
                                bankAccount.getBalance()<amount
                )
                .toList();
    }

    public List<BankAccount> getAccountsBetween(double min,double max){
        if(min<=0||max<=0){
            throw new IllegalArgumentException("Minimum and Maximum must be positive");
        }
        if(min>=max){
            throw new IllegalArgumentException("Minimum balance must be less than maximum balance");
        }
        return accounts.values()
                .stream()
                .filter(
                        bankAccount ->
                                bankAccount.getBalance()>=min
                        &&
                                        bankAccount.getBalance()<=max
                )
                .toList();
    }

    public List<BankAccount> getAccountsByOwner(String owner){
        if(owner==null||owner.isBlank()){
            throw new IllegalArgumentException("Owner Name cannot be null or blank");
        }
        String ownerAfterTrim=owner.trim();
        if(ownerAfterTrim.length()<3){
            throw new IllegalArgumentException("Owner name must be at least 3 characters");
        }
        return accounts.values()
                .stream()
                .filter(
                        bankAccount ->
                                bankAccount.getOwnerName().equalsIgnoreCase(ownerAfterTrim)
                )
                .toList();
    }

    public boolean hasFrozenAccounts(){
        return accounts.values()
                .stream()
                .anyMatch(
                        bankAccount ->
                                bankAccount.getStatus()==BankStatus.FROZEN
                );
    }

    public boolean allAccountsActive(){
        return accounts.values()
                .stream()
                .allMatch(
                        bankAccount ->
                                bankAccount.getStatus()==BankStatus.ACTIVE
                );
    }

    public boolean anyAccountAbove(double amount){
        if(amount <= 0){
            throw new IllegalArgumentException("Amount must be positive");
        }
        return accounts.values()
                .stream()
                .anyMatch(
                        bankAccount ->
                                bankAccount.getBalance()>amount
                );
    }

    public boolean noneClosedAccounts(){
        return accounts.values()
                .stream()
                .noneMatch(
                        bankAccount ->
                                bankAccount.getStatus()==BankStatus.CLOSED
                );
    }

    public Optional<BankAccount> poorestAccount(){
        return accounts.values()
                .stream()
                .min(
                        Comparator.comparing(
                                BankAccount::getBalance
                        )
                );
    }

    public Optional<BankAccount> firstFrozenAccount(){
        return accounts.values()
                .stream()
                .filter(
                        bankAccount ->
                                bankAccount.getStatus()==BankStatus.FROZEN
                )
                .findFirst();
    }

    public Optional<BankAccount> firstAccountByOwner(String owner){
        return getAccountsByOwner(owner)
                .stream()
                .findFirst();
    }

    public double averageBalance(){
        return accounts.values()
                .stream()
                .mapToDouble(
                        BankAccount::getBalance
                )
                .average()
                .orElse(0.0);
    }

    public DoubleSummaryStatistics balanceStatistics(){
        return accounts.values()
                .stream()
                .collect(
                        Collectors.summarizingDouble(
                                BankAccount::getBalance
                        )
                );
    }

    public int numberOfAccounts(){
        return accounts.size();
    }

    public long countActiveAccounts(){
        return accounts.values()
                .stream()
                .filter(
                        bankAccount ->
                                bankAccount.getStatus()==BankStatus.ACTIVE
                )
                .count();
    }

    public long countSavingsAccounts(){
        return accounts.values()
                .stream()
                .filter(
                        bankAccount ->
                                bankAccount instanceof SavingsAccount
                )
                .count();
    }

    public long countCurrentAccounts(){
        return accounts.values()
                .stream()
                .filter(
                        bankAccount ->
                                bankAccount instanceof CurrentAccount
                )
                .count();
    }

    public List<BankAccount> topRichestAccounts(int n){
        if(n<=0){
            throw new IllegalArgumentException("N must be greater than 0");
        }
        if(n>accounts.size()){
            throw new IllegalArgumentException("N cannot be greater than number of accounts");
        }
        return accounts.values()
                .stream()
                .sorted(
                        Comparator.comparing(
                                BankAccount::getBalance
                        )
                                .reversed()
                )
                .limit(n)
                .toList();
    }

    public List<BankAccount> lowestBalances(int n){
        if(n<=0){
            throw new IllegalArgumentException("N must be greater than 0");
        }
        if(n>accounts.size()){
            throw new IllegalArgumentException("N cannot be greater than number of accounts");
        }
        return accounts.values()
                .stream()
                .sorted(
                        Comparator.comparing(
                                        BankAccount::getBalance
                                )
                )
                .limit(n)
                .toList();
    }

    public List<BankAccount> sortByStatusThenBalance(){
        return accounts.values()
                .stream()
                .sorted(
                        Comparator.comparing(
                                BankAccount::getStatus
                        )
                                .thenComparing(
                                        BankAccount::getBalance,
                                        Comparator.reverseOrder()
                                )
                )
                .toList();
    }

    public List<BankAccount> sortByOwnerThenBalance(){
        return accounts.values()
                .stream()
                .sorted(
                        Comparator.comparing(
                                        BankAccount::getOwnerName
                                )
                                .thenComparing(
                                        BankAccount::getBalance,
                                        Comparator.reverseOrder()
                                )
                )
                .toList();
    }

    public Map<BankStatus,List<BankAccount>> groupAccountsByStatus(){
        return accounts.values()
                .stream()
                .collect(
                        Collectors.groupingBy(
                                BankAccount::getStatus
                        )
                );
    }

    public Map<String,List<BankAccount>> groupAccountsByOwner(){
        return accounts.values()
                .stream()
                .collect(
                        Collectors.groupingBy(
                                BankAccount::getOwnerName
                        )
                );
    }

    public Map<Class<?>,List<BankAccount>> groupByAccountType(){
        return accounts.values()
                .stream()
                .collect(
                        Collectors.groupingBy(
                                BankAccount::getClass
                        )
                );
    }

    public Map<String,Long> countAccountsPerOwner(){
        return accounts.values()
                .stream()
                .collect(
                        Collectors.groupingBy(
                                BankAccount::getOwnerName,
                                Collectors.counting()
                        )
                );
    }

    public Map<BankStatus,Double> totalBalancePerStatus(){
        return accounts.values()
                .stream()
                .collect(
                        Collectors.groupingBy(
                                BankAccount::getStatus,
                                Collectors.summingDouble(
                                        BankAccount::getBalance
                                )
                        )
                );
    }

    public Set<String> getOwnerNames(){
        return accounts.values()
                .stream()
                .map(
                        BankAccount::getOwnerName
                )
                .collect(
                        Collectors.toSet()
                );
    }

    public List<Integer> getAccountNumbers(){
        return accounts.values()
                .stream()
                .map(
                        BankAccount::getAccountNumber
                )
                .toList();
    }

    public Set<BankStatus> getStatuses(){
        return accounts.values()
                .stream()
                .map(
                        BankAccount::getStatus
                )
                .collect(
                        Collectors.toSet()
                );
    }

    public List<Double> getBalances(){
        return accounts.values()
                .stream()
                .map(
                        BankAccount::getBalance
                )
                .toList();
    }

    public Map<BankStatus,Optional<BankAccount>> richestPerStatus(){
        return accounts.values()
                .stream()
                .collect(
                        Collectors.groupingBy(
                                BankAccount::getStatus,
                                Collectors.maxBy(
                                        Comparator.comparing(
                                                BankAccount::getBalance
                                        )
                                )
                        )
                );
    }

    public Map<BankStatus,Double> averageBalancePerStatus(){
        return accounts.values()
                .stream()
                .collect(
                        Collectors.groupingBy(
                                BankAccount::getStatus,
                                Collectors.averagingDouble(
                                        BankAccount::getBalance
                                )
                        )
                );
    }

    public Map<String,Double> totalBalancePerOwner(){
        return accounts.values()
                .stream()
                .collect(
                        Collectors.groupingBy(
                                BankAccount::getOwnerName,
                                Collectors.summingDouble(
                                        BankAccount::getBalance
                                )
                        )
                );
    }

    public Map<Boolean,List<BankAccount>> partitionByActive(){
        return accounts.values()
                .stream()
                .collect(
                        Collectors.partitioningBy(
                                bankAccount ->
                                        bankAccount.getStatus()==BankStatus.ACTIVE
                        )
                );
    }

    public Map<Boolean,Long> partitionCountByActive(){
        return accounts.values()
                .stream()
                .collect(
                        Collectors.partitioningBy(
                                bankAccount ->
                                        bankAccount.getStatus()==BankStatus.ACTIVE,
                                Collectors.counting()
                        )
                );
    }

    public Optional<String> richestOwner(){
        return totalBalancePerOwner()
                .entrySet()
                .stream()
                .max(
                        Map.Entry.comparingByValue()
                )
                .map(
                        Map.Entry::getKey
                );
    }

    public Map<String,DoubleSummaryStatistics> ownerBalanceStatistics(){
        return accounts.values()
                .stream()
                .collect(
                        Collectors.groupingBy(
                                BankAccount::getOwnerName,
                                Collectors.summarizingDouble(
                                        BankAccount::getBalance
                                )
                        )
                );
    }

    public List<String> ownersSortedByTotalBalance(){
        return totalBalancePerOwner()
                .entrySet()
                .stream()
                .sorted(
                        Map.Entry.<String,Double>comparingByValue().reversed()
                )
                .map(
                        Map.Entry::getKey
                )
                .toList();
    }
}
