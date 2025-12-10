package com.metallurg.utils;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class PDFReportGenerator {

    /**
     * Создает графики и сохраняет их как изображения для отчета МНЛЗ
     */
    public static String createCCMReportImages(String machineType, double width, double thickness,
                                               double speed, double waterIntensity, double productivity,
                                               double metallurgicalLength, double totalWater,
                                               double moldWater, double secondaryWater) {

        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String folderName = "Отчет_МНЛЗ_" + timestamp;
        File folder = new File(folderName);
        folder.mkdir();

        try {
            // 1. Создаем график распределения воды
            createWaterDistributionChart(folderName, moldWater, secondaryWater);

            // 2. Создаем график производительности
            createProductivityChart(folderName, speed, productivity);

            // 3. Создаем HTML отчет
            createHTMLReport(folderName, machineType, width, thickness, speed,
                    waterIntensity, productivity, metallurgicalLength,
                    totalWater, moldWater, secondaryWater);

            return folderName;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Создает графики и сохраняет их как изображения для отчета раскисления
     */
    public static String createDeoxidationReportImages(String deoxidizerType, double steelWeight,
                                                       double initialOxygen, double targetOxygen,
                                                       double efficiency, double deoxidizerAmount,
                                                       double temperatureChange, double cost) {

        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String folderName = "Отчет_Раскисление_" + timestamp;
        File folder = new File(folderName);
        folder.mkdir();

        try {
            // 1. Создаем график распределения элементов
            createDeoxidizerChart(folderName, deoxidizerType, deoxidizerAmount);

            // 2. Создаем график изменения температуры
            createTemperatureChart(folderName, temperatureChange);

            // 3. Создаем HTML отчет
            createDeoxidationHTMLReport(folderName, deoxidizerType, steelWeight,
                    initialOxygen, targetOxygen, efficiency, deoxidizerAmount,
                    temperatureChange, cost);

            return folderName;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static void createWaterDistributionChart(String folderName, double moldWater, double secondaryWater)
            throws IOException {

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        dataset.addValue(moldWater, "Расход воды", "Кристаллизатор");
        dataset.addValue(secondaryWater, "Расход воды", "Вторичное охл.");

        JFreeChart chart = ChartFactory.createBarChart(
                "Распределение расхода воды в МНЛЗ",
                "Зона охлаждения",
                "Расход, м³/ч",
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        chart.setBackgroundPaint(new Color(240, 248, 255));
        chart.getTitle().setPaint(new Color(70, 130, 180));

        // Сохраняем график как изображение
        File outputFile = new File(folderName + "/water_distribution.png");
        ChartUtils.saveChartAsPNG(outputFile, chart, 800, 600);
    }

    private static void createProductivityChart(String folderName, double speed, double productivity)
            throws IOException {

        XYSeries series = new XYSeries("Производительность");

        // Генерируем данные для графика
        for (double s = 0.5; s <= 2.5; s += 0.1) {
            double prod = productivity * (s / speed);
            series.add(s, prod);
        }

        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(series);

        JFreeChart chart = ChartFactory.createXYLineChart(
                "Зависимость производительности от скорости литья",
                "Скорость, м/мин",
                "Производительность, т/ч",
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        chart.setBackgroundPaint(new Color(240, 248, 255));
        chart.getTitle().setPaint(new Color(70, 130, 180));

        File outputFile = new File(folderName + "/productivity_chart.png");
        ChartUtils.saveChartAsPNG(outputFile, chart, 800, 600);
    }

    private static void createDeoxidizerChart(String folderName, String deoxidizerType, double deoxidizerAmount)
            throws IOException {

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        // Добавляем данные для разных типов раскислителей (для сравнения)
        String[] deoxidizers = {"Al", "Si", "Mn", "Ca"};
        double[] typicalAmounts = {0.5, 1.2, 1.5, 0.3}; // типичные количества в кг/т

        for (int i = 0; i < deoxidizers.length; i++) {
            if (deoxidizers[i].equals(deoxidizerType)) {
                dataset.addValue(deoxidizerAmount, "Расчетное", deoxidizers[i]);
                dataset.addValue(typicalAmounts[i] * 150, "Типичное", deoxidizers[i]); // для 150 т стали
            }
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "Сравнение количества раскислителя",
                "Тип раскислителя",
                "Количество, кг",
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        chart.setBackgroundPaint(new Color(255, 245, 240));
        chart.getTitle().setPaint(new Color(178, 34, 34));

        File outputFile = new File(folderName + "/deoxidizer_chart.png");
        ChartUtils.saveChartAsPNG(outputFile, chart, 800, 600);
    }

    private static void createTemperatureChart(String folderName, double temperatureChange)
            throws IOException {

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        dataset.addValue(temperatureChange, "Изменение", "Температура");

        JFreeChart chart = ChartFactory.createBarChart(
                "Изменение температуры при раскислении",
                "Параметр",
                "ΔT, °C",
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        chart.setBackgroundPaint(new Color(240, 255, 240));
        chart.getTitle().setPaint(new Color(0, 100, 0));

        File outputFile = new File(folderName + "/temperature_chart.png");
        ChartUtils.saveChartAsPNG(outputFile, chart, 800, 600);
    }

    private static void createHTMLReport(String folderName, String machineType, double width, double thickness,
                                         double speed, double waterIntensity, double productivity,
                                         double metallurgicalLength, double totalWater,
                                         double moldWater, double secondaryWater) throws IOException {

        String html = "<!DOCTYPE html>\n" +
                "<html>\n" +
                "<head>\n" +
                " <meta charset=\"UTF-8\">\n" +
                " <title>Отчет по расчету МНЛЗ</title>\n" +
                " <style>\n" +
                " body { font-family: Arial, sans-serif; margin: 40px; background-color: #f8f9fa; }\n" +
                " .header { background-color: #4682b4; color: white; padding: 20px; text-align: center; border-radius: 10px; }\n" +
                " .content { background-color: white; padding: 30px; border-radius: 10px; margin-top: 20px; box-shadow: 0 0 10px rgba(0,0,0,0.1); }\n" +
                " table { width: 100%; border-collapse: collapse; margin: 20px 0; }\n" +
                " th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }\n" +
                " th { background-color: #f2f2f2; }\n" +
                " .highlight { background-color: #e6f7ff; }\n" +
                " .chart { text-align: center; margin: 30px 0; }\n" +
                " img { max-width: 100%; height: auto; border: 1px solid #ddd; border-radius: 5px; }\n" +
                " .footer { text-align: center; margin-top: 40px; color: #666; font-size: 12px; }\n" +
                " </style>\n" +
                "</head>\n" +
                "<body>\n" +
                " <div class=\"header\">\n" +
                " <h1>ОТЧЕТ ПО РАСЧЕТУ МНЛЗ</h1>\n" +
                " <p>Дата создания: " + new SimpleDateFormat("dd.MM.yyyy HH:mm:ss").format(new Date()) + "</p>\n" +
                " </div>\n" +
                " \n" +
                " <div class=\"content\">\n" +
                " <h2>Входные параметры</h2>\n" +
                " <table>\n" +
                " <tr><th>Параметр</th><th>Значение</th></tr>\n" +
                " <tr><td>Тип МНЛЗ</td><td>" + machineType + "</td></tr>\n" +
                " <tr class=\"highlight\"><td>Ширина заготовки</td><td>" + String.format("%.0f мм", width) + "</td></tr>\n" +
                " <tr><td>Толщина заготовки</td><td>" + String.format("%.0f мм", thickness) + "</td></tr>\n" +
                " <tr class=\"highlight\"><td>Скорость разливки</td><td>" + String.format("%.2f м/мин", speed) + "</td></tr>\n" +
                " <tr><td>Удельный расход воды</td><td>" + String.format("%.1f л/т", waterIntensity) + "</td></tr>\n" +
                " </table>\n" +
                " \n" +
                " <h2>Результаты расчета</h2>\n" +
                " <table>\n" +
                " <tr><th>Параметр</th><th>Значение</th></tr>\n" +
                " <tr class=\"highlight\"><td>Производительность</td><td>" + String.format("%.1f т/ч", productivity) + "</td></tr>\n" +
                " <tr><td>Металлургическая длина</td><td>" + String.format("%.1f м", metallurgicalLength) + "</td></tr>\n" +
                " <tr class=\"highlight\"><td>Общий расход воды</td><td>" + String.format("%.1f м³/ч", totalWater) + "</td></tr>\n" +
                " <tr><td>Вода кристаллизатора</td><td>" + String.format("%.1f м³/ч (%.0f%%)", moldWater, (moldWater/totalWater)*100) + "</td></tr>\n" +
                " <tr class=\"highlight\"><td>Вторичная вода</td><td>" + String.format("%.1f м³/ч (%.0f%%)", secondaryWater, (secondaryWater/totalWater)*100) + "</td></tr>\n" +
                " </table>\n" +
                " \n" +
                " <div class=\"chart\">\n" +
                " <h2>Графики</h2>\n" +
                " <img src=\"water_distribution.png\" alt=\"Распределение воды\">\n" +
                " <p>Рис. 1. Распределение расхода воды в МНЛЗ</p>\n" +
                " <img src=\"productivity_chart.png\" alt=\"Производительность\">\n" +
                " <p>Рис. 2. Зависимость производительности от скорости литья</p>\n" +
                " </div>\n" +
                " \n" +
                " <h2>Технологические рекомендации</h2>\n" +
                " <ul>\n";

        // Добавляем рекомендации в зависимости от типа МНЛЗ
        switch (machineType) {
            case "Радиальная":
                html += " <li>Оптимальный диапазон скорости: 0.8-1.5 м/мин</li>\n" +
                        " <li>Давление воды в системе: 8-12 бар</li>\n" +
                        " <li>Температура воды на входе: 25-30°C</li>\n";
                break;
            case "Горизонтальная":
                html += " <li>Оптимальный диапазон скорости: 1.0-2.0 м/мин</li>\n" +
                        " <li>Давление воды в системе: 6-10 бар</li>\n" +
                        " <li>Температура воды на входе: 20-25°C</li>\n";
                break;
            case "Вертикальная":
                html += " <li>Оптимальный диапазон скорости: 0.5-1.2 м/мин</li>\n" +
                        " <li>Давление воды в системе: 10-15 бар</li>\n" +
                        " <li>Температура воды на входе: 15-20°C</li>\n";
                break;
            case "Криволинейная":
                html += " <li>Оптимальный диапазон скорости: 0.8-1.8 м/мин</li>\n" +
                        " <li>Давление воды в системе: 8-12 бар</li>\n" +
                        " <li>Температура воды на входе: 20-28°C</li>\n";
                break;
        }

        html += " <li>Регулярный контроль температуры поверхности заготовки</li>\n" +
                " <li>Проверка качества поверхности после кристаллизатора</li>\n" +
                " <li>Мониторинг температуры воды в зонах охлаждения</li>\n" +
                " <li>Очистка форсунок системы охлаждения 1 раз в смену</li>\n" +
                " </ul>\n" +
                " </div>\n" +
                " \n" +
                " <div class=\"footer\">\n" +
                " <hr>\n" +
                " <p>© 2024 Металлургический калькулятор</p>\n" +
                " <p>Отчет создан автоматически</p>\n" +
                " </div>\n" +
                "</body>\n" +
                "</html>";

        // Сохраняем HTML файл
        File htmlFile = new File(folderName + "/report.html");
        try (FileOutputStream fos = new FileOutputStream(htmlFile)) {
            fos.write(html.getBytes("UTF-8"));
        }
    }

    private static void createDeoxidationHTMLReport(String folderName, String deoxidizerType, double steelWeight,
                                                    double initialOxygen, double targetOxygen,
                                                    double efficiency, double deoxidizerAmount,
                                                    double temperatureChange, double cost) throws IOException {

        String html = "<!DOCTYPE html>\n" +
                "<html>\n" +
                "<head>\n" +
                " <meta charset=\"UTF-8\">\n" +
                " <title>Отчет по расчету раскисления стали</title>\n" +
                " <style>\n" +
                " body { font-family: Arial, sans-serif; margin: 40px; background-color: #f8f9fa; }\n" +
                " .header { background-color: #2e8b57; color: white; padding: 20px; text-align: center; border-radius: 10px; }\n" +
                " .content { background-color: white; padding: 30px; border-radius: 10px; margin-top: 20px; box-shadow: 0 0 10px rgba(0,0,0,0.1); }\n" +
                " table { width: 100%; border-collapse: collapse; margin: 20px 0; }\n" +
                " th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }\n" +
                " th { background-color: #f2f2f2; }\n" +
                " .highlight { background-color: #f0fff0; }\n" +
                " .chart { text-align: center; margin: 30px 0; }\n" +
                " img { max-width: 100%; height: auto; border: 1px solid #ddd; border-radius: 5px; }\n" +
                " .footer { text-align: center; margin-top: 40px; color: #666; font-size: 12px; }\n" +
                " </style>\n" +
                "</head>\n" +
                "<body>\n" +
                " <div class=\"header\">\n" +
                " <h1>ОТЧЕТ ПО РАСЧЕТУ РАСКИСЛЕНИЯ СТАЛИ</h1>\n" +
                " <p>Дата создания: " + new SimpleDateFormat("dd.MM.yyyy HH:mm:ss").format(new Date()) + "</p>\n" +
                " </div>\n" +
                " \n" +
                " <div class=\"content\">\n" +
                " <h2>Исходные данные</h2>\n" +
                " <table>\n" +
                " <tr><th>Параметр</th><th>Значение</th></tr>\n" +
                " <tr><td>Масса стали</td><td>" + String.format("%.1f т", steelWeight) + "</td></tr>\n" +
                " <tr class=\"highlight\"><td>Кислород начальный</td><td>" + String.format("%.3f %%", initialOxygen) + "</td></tr>\n" +
                " <tr><td>Кислород целевой</td><td>" + String.format("%.3f %%", targetOxygen) + "</td></tr>\n" +
                " <tr class=\"highlight\"><td>Тип раскислителя</td><td>" + deoxidizerType + "</td></tr>\n" +
                " <tr><td>Эффективность</td><td>" + String.format("%.0f %%", efficiency) + "</td></tr>\n" +
                " </table>\n" +
                " \n" +
                " <h2>Результаты расчета</h2>\n" +
                " <table>\n" +
                " <tr><th>Параметр</th><th>Значение</th></tr>\n" +
                " <tr class=\"highlight\"><td>Количество раскислителя</td><td>" + String.format("%.1f кг", deoxidizerAmount) + "</td></tr>\n" +
                " <tr><td>Изменение температуры</td><td>" + String.format("%.1f °C", temperatureChange) + "</td></tr>\n" +
                " <tr class=\"highlight\"><td>Ориентировочная стоимость</td><td>" + String.format("%.0f руб", cost) + "</td></tr>\n" +
                " </table>\n" +
                " \n" +
                " <div class=\"chart\">\n" +
                " <h2>Графики</h2>\n" +
                " <img src=\"deoxidizer_chart.png\" alt=\"Сравнение раскислителей\">\n" +
                " <p>Рис. 1. Сравнение количества раскислителя</p>\n" +
                " <img src=\"temperature_chart.png\" alt=\"Изменение температуры\">\n" +
                " <p>Рис. 2. Изменение температуры при раскислении</p>\n" +
                " </div>\n" +
                " \n" +
                " <h2>Технологические рекомендации</h2>\n" +
                " <ul>\n";

        // Добавляем рекомендации в зависимости от типа раскислителя
        switch (deoxidizerType) {
            case "Al":
                html += " <li>Алюминий вносить в конце плавки при температуре 1580-1600°C</li>\n" +
                        " <li>Рекомендуемая доза: " + String.format("%.2f", deoxidizerAmount/steelWeight/1000) + " кг/т</li>\n" +
                        " <li>Время выдержки после внесения: 8-10 минут</li>\n";
                break;
            case "Si":
                html += " <li>Ферросилиций вносить при температуре 1560-1580°C</li>\n" +
                        " <li>Рекомендуемая доза: " + String.format("%.2f", deoxidizerAmount/steelWeight/1000) + " кг/т</li>\n" +
                        " <li>Время выдержки: 5-7 минут</li>\n";
                break;
            case "Mn":
                html += " <li>Ферромарганец вносить при температуре 1540-1560°C</li>\n" +
                        " <li>Рекомендуемая доза: " + String.format("%.2f", deoxidizerAmount/steelWeight/1000) + " кг/т</li>\n" +
                        " <li>Время выдержки: 4-6 минут</li>\n";
                break;
            case "Ca":
                html += " <li>Кальций вносить в проволоке при температуре 1600-1620°C</li>\n" +
                        " <li>Рекомендуемая доза: " + String.format("%.2f", deoxidizerAmount/steelWeight/1000) + " кг/т</li>\n" +
                        " <li>Скорость подачи проволоки: 1-2 м/с</li>\n";
                break;
        }

        html += " <li>Контролировать температуру после каждой добавки</li>\n" +
                " <li>Перемешивать ванну для равномерного распределения раскислителя</li>\n" +
                " <li>Проверять конечный кислород после раскисления (проба через 10 минут)</li>\n" +
                " <li>Рекомендуемый остаточный кислород: 0.001-0.003%</li>\n" +
                " </ul>\n" +
                " </div>\n" +
                " \n" +
                " <div class=\"footer\">\n" +
                " <hr>\n" +
                " <p>© 2024 Металлургический калькулятор</p>\n" +
                " <p>Отчет создан автоматически</p>\n" +
                " </div>\n" +
                "</body>\n" +
                "</html>";

        // Сохраняем HTML файл
        File htmlFile = new File(folderName + "/report.html");
        try (FileOutputStream fos = new FileOutputStream(htmlFile)) {
            fos.write(html.getBytes("UTF-8"));
        }
    }

    /**
     * Показывает диалог успешного создания отчета
     */
    public static void showReportSuccessDialog(Component parent, String folderName) {
        String message = "<html><div style='text-align: center;'>" +
                "<h2 style='color: green;'>✅ Отчет успешно создан!</h2>" +
                "<hr>" +
                "<p><b>Папка с отчетом:</b> " + folderName + "</p>" +
                "<p>В папке содержатся:</p>" +
                "<ul style='text-align: left;'>" +
                "<li>HTML отчет (report.html)</li>" +
                "<li>Графики в формате PNG</li>" +
                "</ul>" +
                "<p>Откройте файл <b>report.html</b> в браузере для просмотра.</p>" +
                "</div></html>";

        JOptionPane.showMessageDialog(parent, message,
                "Отчет создан", JOptionPane.INFORMATION_MESSAGE);
    }
}