public class TestDrivenDevelopment {

    public static void main(String[] args) {
        Account acc = new Account(500, "Verified");

        int creditScore = 620;

        assert isCreditApproved(creditScore) : "Credit should be approved";
        creditScore = 450;
        assert !isCreditApproved(creditScore) : "Credit should be denied";

        System.out.println("TDD tests passed.");
    }

    // Initially written as a stub in TDD
    public static boolean isCreditApproved(int score) {
        return score >= 600;
    }
}
