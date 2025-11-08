import java.util.Random;

public class Main {
    public static void main(String[] args) {
        Account acc = new Account();
        int amount = 777;
        System.out.println("Начальный баланс: " + acc.getBalance() + " руб.");
        System.out.println("Сумма для снятия: " + amount + " руб.");

        DepositThread depositThread = new DepositThread(acc, 10);
        depositThread.start();

        try {
            acc.waitForAmount(amount);
            acc.withdraw(amount);
            depositThread.join();

        } catch (InterruptedException e) {
            System.out.println("Главный поток прерван");
            Thread.currentThread().interrupt();
        }

        System.out.println("Итого: " + acc.getBalance() + " руб.");
    }
}

class Account {
    private int balance;
    private final Object meth = new Object();

    public Account() {
        this.balance = 0;
    }

    public void deposit(int amount) {
        synchronized(meth) {
            balance += amount;
            System.out.println("Пополнение: +" + amount + " руб. Баланс: " + balance + " руб.");
            meth.notifyAll();
        }
    }

    public void withdraw(int amount) {
        synchronized(meth) {
            if (balance >= amount) {
                balance -= amount;
                System.out.println("Снятие: -" + amount + " руб. Баланс: " + balance + " руб.");
            } else {
                System.out.println("Недостаточно денег для снятия " + amount + " руб.");
            }
        }
    }

    public void waitForAmount(int amount) throws InterruptedException {
        synchronized(meth) {
            while (balance < amount) {
                System.out.println("Ожидание пополнения денег. Текущий баланс: " + balance +
                        " руб., требуется: " + amount + " руб.");
                meth.wait();
            }
            System.out.println("Целевая сумма достигнута! Баланс: " + balance + " руб.");
        }
    }

    public int getBalance() {
        synchronized(meth) {
            return balance;
        }
    }
}

class DepositThread extends Thread {
    private final Account acc;
    private final Random ran;
    private final int depcount; 

    public DepositThread(Account account, int depositCount) {
        this.acc = account;
        this.ran = new Random();
        this.depcount = depositCount;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < depcount; i++) {
                int amount = ran.nextInt(401) + 200;
                acc.deposit(amount);
                Thread.sleep(ran.nextInt(401) + 300);
            }
        } catch (InterruptedException e) {
            System.out.println("Поток пополнения прерван");
            Thread.currentThread().interrupt();
        }
    }
}
