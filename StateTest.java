public class StateTest {

    public static void main(String[] args) {
        Account acc = new Account(1000, "Unverified");

        // Unverified → Verified
        acc.setStatus("Verified");
        assert acc.getStatus().equals("Verified");

        // Verified → Suspended (Violation)
        acc.setStatus("Suspended");
        assert acc.getStatus().equals("Suspended");

        // Suspended → Verified (Appeal)
        acc.setStatus("Verified");
        assert acc.getStatus().equals("Verified");

        // Verified → Closed (Admin Action)
        acc.setStatus("Closed");
        assert acc.getStatus().equals("Closed");

        // Closed state blocks actions
        assert !acc.deposit(100);
        assert !acc.withdraw(50);

        System.out.println("State-based tests passed.");
    }
}
