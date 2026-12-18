package eus.sua.login.controller;

import eus.sua.login.model.Db;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Accordion;
import javafx.scene.control.TitledPane;

import java.util.List;
import java.util.concurrent.Callable;

public class StatsController {
    @FXML private Accordion accordion;

    @FXML
    private void initialize() {
        add("Erreserbak eguneko", "Erreserbak", Db::reservationsPerDay);
        add("Pertsonak komandako", "Komandak", Db::peoplePerOrder);
        add("Gehien eskatutako platerak", "Unitateak", Db::topDishes);
        accordion.setExpandedPane(accordion.getPanes().get(0));
    }

    private void add(String title, String unit, Callable<List<Db.Stat>> query) {
        NumberAxis y = new NumberAxis();
        y.setLabel(unit);
        BarChart<String, Number> chart = new BarChart<>(new CategoryAxis(), y);
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        accordion.getPanes().add(new TitledPane(title, chart));
        Async.run(query, list -> {
            XYChart.Series<String, Number> s = new XYChart.Series<>();
            list.forEach(d -> s.getData().add(new XYChart.Data<>(d.label(), d.value())));
            chart.getData().add(s);
        });
    }
}
