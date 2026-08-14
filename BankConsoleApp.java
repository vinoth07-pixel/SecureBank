import java.util.*;

class AccountNotFoundException extends Exception {
    AccountNotFoundException(String msg) {
        super(msg);
    }
}

class InsufficientFundsException extends Exception {
    InsufficientFundsException(String msg) {
        super(msg);
    }
}

class Transaction {
    String type;
    double amount;
    int otherAccount;

    Transaction(String type, double amount, int otherAccount) {
        this.type = type;
        this.amount = amount;
        this.otherAccount = otherAccount;
    }
}

class Account {
    int id;
    String name;
    double balance;
    List<Transaction> transactions = new ArrayList<>();

    Account(int id, String name) {
        this.id = id;
        this.name = name;
    }
}

public class BankConsoleApp {

    static HashMap<Integer, Account> accounts = new HashMap<>();
    static HashMap<String, List<Integer>> customerIndex = new HashMap<>();
    static int nextId = 101;

    static Account getAccount(int id) throws AccountNotFoundException {
        if (!accounts.containsKey(id))
            throw new AccountNotFoundException("Account not found");
        return accounts.get(id);
    }

    static void createAccount(String name) {
        Account a = new Account(nextId, name);
        accounts.put(nextId, a);

        customerIndex
            .computeIfAbsent(name, k -> new ArrayList<>())
            .add(nextId);

        System.out.println("Account Created: " + nextId);
        nextId++;
    }

    static void deposit(int id, double amount)
            throws AccountNotFoundException {

        Account a = getAccount(id);

        if (amount <= 0) {
            System.out.println("Invalid amount");
            return;
        }

        a.balance += amount;
        a.transactions.add(new Transaction("DEPOSIT", amount, id));

        System.out.println("Deposit Successful");
        System.out.println("Balance: " + a.balance);
    }

    static void withdraw(int id, double amount)
            throws AccountNotFoundException, InsufficientFundsException {

        Account a = getAccount(id);

        if (amount <= 0) {
            System.out.println("Invalid amount");
            return;
        }

        if (amount > a.balance)
            throw new InsufficientFundsException("Insufficient balance");

        a.balance -= amount;
        a.transactions.add(new Transaction("WITHDRAW", amount, id));

        System.out.println("Withdraw Successful");
        System.out.println("Balance: " + a.balance);
    }

    static void transfer(int fromId, int toId, double amount)
            throws AccountNotFoundException, InsufficientFundsException {

        Account from = getAccount(fromId);
        Account to = getAccount(toId);

        if (fromId == toId) {
            System.out.println("Same account not allowed");
            return;
        }

        if (amount <= 0) {
            System.out.println("Invalid amount");
            return;
        }

        if (amount > from.balance)
            throw new InsufficientFundsException("Insufficient balance");

        double oldFrom = from.balance;
        double oldTo = to.balance;

        try {
            from.balance -= amount;
            to.balance += amount;

            from.transactions.add(
                new Transaction("TRANSFER_OUT", amount, toId)
            );

            to.transactions.add(
                new Transaction("TRANSFER_IN", amount, fromId)
            );

            System.out.println("Transfer Successful");

        } catch (Exception e) {
            from.balance = oldFrom;
            to.balance = oldTo;

            System.out.println("Transfer Failed");
            System.out.println("Rollback Completed");
        }
    }

    static void reverseLastTransaction(int id)
            throws AccountNotFoundException {

        Account a = getAccount(id);

        if (a.transactions.size() == 0) {
            System.out.println("No transaction");
            return;
        }

        Transaction t = a.transactions.remove(a.transactions.size() - 1);

        if (t.type.equals("DEPOSIT")) {
            a.balance -= t.amount;
        }

        else if (t.type.equals("WITHDRAW")) {
            a.balance += t.amount;
        }

        else if (t.type.equals("TRANSFER_OUT")) {
            Account receiver = getAccount(t.otherAccount);

            a.balance += t.amount;
            receiver.balance -= t.amount;

            if (receiver.transactions.size() > 0)
                receiver.transactions.remove(
                    receiver.transactions.size() - 1
                );
        }

        else if (t.type.equals("TRANSFER_IN")) {
            Account sender = getAccount(t.otherAccount);

            a.balance -= t.amount;
            sender.balance += t.amount;

            if (sender.transactions.size() > 0)
                sender.transactions.remove(
                    sender.transactions.size() - 1
                );
        }

        System.out.println("Last Transaction Reversed");
        System.out.println("Balance: " + a.balance);
    }

    static void findCustomer(String name) {

        List<Integer> ids = customerIndex.get(name);

        if (ids == null) {
            System.out.println("No accounts found");
            return;
        }

        System.out.println("Accounts of " + name + ":");

        for (int id : ids) {
            Account a = accounts.get(id);
            System.out.println(
                "ID: " + a.id +
                " Name: " + a.name +
                " Balance: " + a.balance
            );
        }
    }

    static void showTransactions(int id)
            throws AccountNotFoundException {

        Account a = getAccount(id);

        for (Transaction t : a.transactions) {
            System.out.println(
                t.type +
                " Amount: " + t.amount +
                " Account: " + t.otherAccount
            );
        }
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        while (true) {

            System.out.println("\n===== SECURE BANK =====");
            System.out.println("1. Create Account");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Transfer");
            System.out.println("5. Reverse Last Transaction");
            System.out.println("6. Find Customer Accounts");
            System.out.println("7. Show Transactions");
            System.out.println("8. Show All Accounts");
            System.out.println("9. Exit");

            System.out.print("Enter Choice: ");
            int ch = sc.nextInt();

            try {

                if (ch == 1) {
                    sc.nextLine();
                    System.out.print("Customer Name: ");
                    String name = sc.nextLine();
                    createAccount(name);
                }

                else if (ch == 2) {
                    System.out.print("Account ID: ");
                    int id = sc.nextInt();

                    System.out.print("Amount: ");
                    double amount = sc.nextDouble();

                    deposit(id, amount);
                }

                else if (ch == 3) {
                    System.out.print("Account ID: ");
                    int id = sc.nextInt();

                    System.out.print("Amount: ");
                    double amount = sc.nextDouble();

                    withdraw(id, amount);
                }

                else if (ch == 4) {
                    System.out.print("From Account: ");
                    int from = sc.nextInt();

                    System.out.print("To Account: ");
                    int to = sc.nextInt();

                    System.out.print("Amount: ");
                    double amount = sc.nextDouble();

                    transfer(from, to, amount);
                }

                else if (ch == 5) {
                    System.out.print("Account ID: ");
                    int id = sc.nextInt();

                    reverseLastTransaction(id);
                }

                else if (ch == 6) {
                    sc.nextLine();
                    System.out.print("Customer Name: ");
                    String name = sc.nextLine();

                    findCustomer(name);
                }

                else if (ch == 7) {
                    System.out.print("Account ID: ");
                    int id = sc.nextInt();

                    showTransactions(id);
                }

                else if (ch == 8) {
                    for (Account a : accounts.values()) {
                        System.out.println(
                            a.id + " | " +
                            a.name + " | ₹" +
                            a.balance
                        );
                    }
                }

                else if (ch == 9) {
                    System.out.println("Thank You");
                    break;
                }

                else {
                    System.out.println("Invalid Choice");
                }

            } catch (AccountNotFoundException e) {
                System.out.println(e.getMessage());

            } catch (InsufficientFundsException e) {
                System.out.println(e.getMessage());
            }
        }

        sc.close();
    }
}