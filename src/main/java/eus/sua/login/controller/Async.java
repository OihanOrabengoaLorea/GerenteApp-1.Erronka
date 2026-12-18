package eus.sua.login.controller;

import javafx.concurrent.Task;
import javafx.scene.control.Alert;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

/** Ejecuta consultas en segundo plano para no congelar la ventana. */
final class Async {
    static <T> void run(Callable<T> job, Consumer<T> ok) {
        Task<T> t = new Task<>() {
            @Override protected T call() throws Exception { return job.call(); }
        };
        t.setOnSucceeded(e -> ok.accept(t.getValue()));
        t.setOnFailed(e -> new Alert(Alert.AlertType.ERROR,
                "Error al acceder a los datos:\n" + t.getException().getMessage()).show());
        Thread th = new Thread(t, "db-thread");
        th.setDaemon(true);
        th.start();
    }
}
