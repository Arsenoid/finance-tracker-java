package app;

import io.CommandLoop;
import io.ReportFormatter;
import service.AuthService;
import service.FinanceService;
import service.StatisticsService;
import service.TransferService;
import storage.DataStore;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) throws IOException {
        DataStore store = new DataStore(Path.of("data"));
        AuthService auth = new AuthService(store);
        CommandLoop loop = new CommandLoop(
                auth,
                new FinanceService(auth),
                new StatisticsService(auth),
                new TransferService(auth, store),
                store,
                new ReportFormatter()
        );
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
            loop.run(reader, System.out);
        }
    }
}
