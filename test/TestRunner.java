package test;

public final class TestRunner {
    private TestRunner() {
    }

    public static void main(String[] args) throws Exception {
        new ReportTest().run();
        new TransferTest().run();
        System.out.println("ok");
    }
}
