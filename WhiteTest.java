public class WhiteTest {

    public static void main(String[] args) {
        Account acc = new Account(500, "Verified");

        // Branch: valid deposit
        assert acc.deposit(100);

        // Branch: zero deposit
        assert !acc.deposit(0);

        // Branch: suspended withdraw
        acc.setStatus("Suspended");
        assert !acc.withdraw(50);

        // Branch: closed withdraw
        acc.setStatus("Closed");
        assert !acc.withdraw(10);

        // Branch: overdraft
        acc = new Account(100, "Verified");
        assert !acc.withdraw(200);

        System.out.println("WhiteBox tests passed.");
    }
}
