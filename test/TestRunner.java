package test;

public final class TestRunner {
    private TestRunner() {
    }

    public static void main(String[] args) throws Exception {
        new ReportTest().run();
        new TransferTest().run();
        new CommandLoopTest().run();
        new AssignmentTest().run();
        new ExtrasTest().run();
        System.out.println("ok");
    }
}
