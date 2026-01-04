/**
 * Integration Testing - Simulates user flow from GUI -> Controller -> Account methods
 * Tests the integration between different components of the banking system
 */
public class IntegrationTest {

    public static void main(String[] args) {
        System.out.println("=== Integration Testing ===\n");

        // Test 1: Complete deposit flow
        testDepositFlow();

        // Test 2: Complete withdrawal flow with validation
        testWithdrawalFlow();

        // Test 3: Transfer flow
        testTransferFlow();

        // Test 4: Status change flow
        testStatusChangeFlow();

        // Test 5: End-to-end user scenario
        testEndToEndScenario();

        System.out.println("\n=== All Integration Tests Passed ===");
    }

    /**
     * IT01: Test complete deposit flow
     * GUI Input -> Controller Validation -> Account.deposit() -> Response
     */
    private static void testDepositFlow() {
        System.out.println("IT01: Testing deposit flow...");
        Account account = new Account(1000, "Verified");

        // Simulate GUI input
        double depositAmount = 500;

        // Controller validation
        if (depositAmount <= 0) {
            System.out.println("  ✗ Invalid amount");
            return;
        }

        // Call Account method
        boolean success = account.deposit(depositAmount);

        // Verify response
        assert success : "Deposit should succeed";
        assert account.getBalance() == 1500 : "Balance should be 1500";

        System.out.println("  ✓ Deposit flow completed successfully");
    }

    /**
     * IT02: Test withdrawal flow with multiple validations
     */
    private static void testWithdrawalFlow() {
        System.out.println("IT02: Testing withdrawal flow...");
        Account account = new Account(1000, "Verified");

        // Test case 1: Valid withdrawal
        boolean result1 = simulateWithdrawal(account, 300);
        assert result1 : "Valid withdrawal should succeed";
        assert account.getBalance() == 700 : "Balance should be 700";

        // Test case 2: Withdrawal exceeding balance
        boolean result2 = simulateWithdrawal(account, 1000);
        assert !result2 : "Overdraft should fail";
        assert account.getBalance() == 700 : "Balance should remain 700";

        // Test case 3: Withdrawal from suspended account
        account.setStatus("Suspended");
        boolean result3 = simulateWithdrawal(account, 100);
        assert !result3 : "Withdrawal from suspended account should fail";

        System.out.println("  ✓ Withdrawal flow tested successfully");
    }

    /**
     * IT03: Test transfer flow
     */
    private static void testTransferFlow() {
        System.out.println("IT03: Testing transfer flow...");
        Account sourceAccount = new Account(1000, "Verified");
        String recipientAccount = "ACC-999999";

        // Simulate transfer
        double transferAmount = 250;

        // Validate recipient exists (mock)
        boolean recipientExists = validateRecipient(recipientAccount);
        assert recipientExists : "Recipient should exist";

        // Process transfer (implemented as withdrawal)
        boolean success = sourceAccount.withdraw(transferAmount);
        assert success : "Transfer should succeed";
        assert sourceAccount.getBalance() == 750 : "Balance should be 750";

        System.out.println("  ✓ Transfer flow completed successfully");
    }

    /**
     * IT04: Test status change flow
     */
    private static void testStatusChangeFlow() {
        System.out.println("IT04: Testing status change flow...");
        Account account = new Account(1000, "Verified");

        // Test status changes affect operations
        account.setStatus("Suspended");
        assert !account.withdraw(100) : "Withdrawal should fail when suspended";
        assert account.deposit(100) : "Deposit should succeed when suspended";

        account.setStatus("Closed");
        assert !account.withdraw(100) : "Withdrawal should fail when closed";
        assert !account.deposit(100) : "Deposit should fail when closed";

        System.out.println("  ✓ Status change flow tested successfully");
    }

    /**
     * IT05: End-to-end user scenario
     * Simulates a complete user session with multiple operations
     */
    private static void testEndToEndScenario() {
        System.out.println("IT05: Testing end-to-end scenario...");

        // User opens account
        Account account = new Account(500, "Verified");
        double initialBalance = account.getBalance();

        // User makes deposit
        assert account.deposit(1000) : "Initial deposit should succeed";
        assert account.getBalance() == 1500 : "Balance should be 1500";

        // User makes withdrawal
        assert account.withdraw(200) : "Withdrawal should succeed";
        assert account.getBalance() == 1300 : "Balance should be 1300";

        // User transfers money
        assert account.withdraw(300) : "Transfer should succeed";
        assert account.getBalance() == 1000 : "Balance should be 1000";

        // Account gets suspended (violation detected)
        account.setStatus("Suspended");
        assert !account.withdraw(100) : "Withdrawal should fail when suspended";

        // User submits appeal and gets verified
        account.setStatus("Verified");
        assert account.withdraw(100) : "Withdrawal should succeed after verification";
        assert account.getBalance() == 900 : "Final balance should be 900";

        System.out.println("  ✓ End-to-end scenario completed successfully");
    }

    // Helper methods

    private static boolean simulateWithdrawal(Account account, double amount) {
        // GUI validation
        if (amount <= 0) {
            return false;
        }

        // Controller calls Account method
        return account.withdraw(amount);
    }

    private static boolean validateRecipient(String accountNumber) {
        // Mock validation - in real system would check database
        return accountNumber != null && accountNumber.startsWith("ACC-");
    }
}

