public class BlackBox {

    public static void main(String[] args) {
        Account acc = new Account(1000, "Verified");

        // BB01: Negative deposit
        assert !acc.deposit(-100) : "Negative deposit should fail";

        // BB02: Valid withdrawal
        assert acc.withdraw(200) : "Valid withdrawal should succeed";

        // BB03: Overdraft prevention
        assert !acc.withdraw(2000) : "Overdraft should fail";

        // BB04: Deposit when closed
        acc.setStatus("Closed");
        assert !acc.deposit(100) : "Deposit in closed account should fail";

        System.out.println("BlackBox tests passed.");
    }
}
