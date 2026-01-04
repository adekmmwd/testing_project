public class UITest {

    public static void main(String[] args) {
        Account acc = new Account(1000, "Verified");

        boolean depositEnabled = acc.getStatus().equals("Verified");
        boolean withdrawEnabled = acc.getStatus().equals("Verified");

        assert depositEnabled;
        assert withdrawEnabled;

        acc.setStatus("Suspended");

        withdrawEnabled = acc.getStatus().equals("Verified");
        assert !withdrawEnabled;

        acc.setStatus("Closed");

        depositEnabled = acc.getStatus().equals("Verified");
        assert !depositEnabled;

        System.out.println("UI logic tests passed.");
    }
}
