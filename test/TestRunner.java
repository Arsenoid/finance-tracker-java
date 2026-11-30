package test;

public final class TestRunner {
    private TestRunner() {
    }

    public static void main(String[] args) throws Exception {
        new ReportTest().run();
        System.out.println("ok");
    }
}
