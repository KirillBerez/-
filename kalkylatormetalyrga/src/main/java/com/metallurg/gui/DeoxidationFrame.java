package com.metallurg.gui;

import com.metallurg.calculator.DeoxidationCalculator;
import com.metallurg.database.DatabaseConnection;
import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class DeoxidationFrame extends JFrame {

    private DeoxidationCalculator calculator;
    private Map<String, Object> lastCalculation;

    // Поля ввода
    private JTextField weightField;
    private JTextField initialOxygenField;
    private JTextField targetOxygenField;
    private JComboBox<String> deoxidizerCombo;
    private JTextField efficiencyField;

    // Поля легирования
    private JTextField carbonField;
    private JTextField manganeseField;
    private JTextField siliconField;
    private JTextField chromiumField;

    // Области результатов
    private JTextArea resultArea;
    private JTextArea alloyResultArea;

    public DeoxidationFrame() {
        calculator = new DeoxidationCalculator();
        lastCalculation = new HashMap<>();
        setupUI();
    }

    private void setupUI() {
        setTitle("Расчет раскисления и легирования стали");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Создание вкладок
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 12));

        tabbedPane.addTab("Раскисление", createDeoxidationPanel());
        tabbedPane.addTab("Легирование", createAlloyingPanel());
        tabbedPane.addTab("Результаты", createResultsPanel());

        // Панель кнопок
        JPanel buttonPanel = createButtonPanel();

        // Компоновка
        setLayout(new BorderLayout());
        add(tabbedPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createDeoxidationPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        // Заголовок
        gbc.gridx = 0; gbc.gridy = row++; gbc.gridwidth = 2;
        JLabel title = new JLabel("Параметры раскисления");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setForeground(new Color(0, 100, 0));
        panel.add(title, gbc);
        gbc.gridwidth = 1;

        // Разделитель
        gbc.gridx = 0; gbc.gridy = row++; gbc.gridwidth = 2;
        panel.add(new JSeparator(), gbc);
        gbc.gridwidth = 1;

        // Масса стали
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(createLabel("Масса стали (т):"), gbc);
        gbc.gridx = 1;
        weightField = createTextField("150.0");
        panel.add(weightField, gbc);
        row++;

        // Начальный кислород
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(createLabel("Начальный кислород (%):"), gbc);
        gbc.gridx = 1;
        initialOxygenField = createTextField("0.045");
        panel.add(initialOxygenField, gbc);
        row++;

        // Целевой кислород
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(createLabel("Целевой кислород (%):"), gbc);
        gbc.gridx = 1;
        targetOxygenField = createTextField("0.003");
        panel.add(targetOxygenField, gbc);
        row++;

        // Тип раскислителя
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(createLabel("Тип раскислителя:"), gbc);
        gbc.gridx = 1;
        deoxidizerCombo = new JComboBox<>(new String[]{"Al", "Si", "Mn", "Ca"});
        deoxidizerCombo.setFont(new Font("Arial", Font.PLAIN, 12));
        panel.add(deoxidizerCombo, gbc);
        row++;

        // Эффективность
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(createLabel("Эффективность (%):"), gbc);
        gbc.gridx = 1;
        efficiencyField = createTextField("85");
        panel.add(efficiencyField, gbc);
        row++;

        // Пустое пространство
        gbc.gridx = 0; gbc.gridy = row; gbc.gridheight = 2;
        gbc.weighty = 1.0;
        panel.add(Box.createVerticalGlue(), gbc);

        return panel;
    }

    private JPanel createAlloyingPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        // Заголовок
        gbc.gridx = 0; gbc.gridy = row++; gbc.gridwidth = 2;
        JLabel title = new JLabel("Легирование стали (целевой состав в %)");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setForeground(new Color(0, 0, 150));
        panel.add(title, gbc);
        gbc.gridwidth = 1;

        // Разделитель
        gbc.gridx = 0; gbc.gridy = row++; gbc.gridwidth = 2;
        panel.add(new JSeparator(), gbc);
        gbc.gridwidth = 1;

        // Углерод
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(createLabel("Углерод (C):"), gbc);
        gbc.gridx = 1;
        carbonField = createTextField("0.18");
        panel.add(carbonField, gbc);
        row++;

        // Марганец
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(createLabel("Марганец (Mn):"), gbc);
        gbc.gridx = 1;
        manganeseField = createTextField("0.65");
        panel.add(manganeseField, gbc);
        row++;

        // Кремний
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(createLabel("Кремний (Si):"), gbc);
        gbc.gridx = 1;
        siliconField = createTextField("0.35");
        panel.add(siliconField, gbc);
        row++;

        // Хром
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(createLabel("Хром (Cr):"), gbc);
        gbc.gridx = 1;
        chromiumField = createTextField("0.30");
        panel.add(chromiumField, gbc);
        row++;

        // Область для результатов легирования
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;

        alloyResultArea = new JTextArea();
        alloyResultArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        alloyResultArea.setEditable(false);
        alloyResultArea.setBackground(new Color(255, 255, 240));
        JScrollPane scrollPane = new JScrollPane(alloyResultArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Результаты легирования"));

        panel.add(scrollPane, gbc);

        return panel;
    }

    private JPanel createResultsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        resultArea = new JTextArea();
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        resultArea.setEditable(false);
        resultArea.setBackground(new Color(255, 255, 240));

        JScrollPane scrollPane = new JScrollPane(resultArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Результаты расчета раскисления"));

        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        panel.setBackground(new Color(240, 240, 240));

        // Кнопка расчета раскисления
        JButton calculateBtn = createButton("Рассчитать раскисление",
                new Color(60, 179, 113));
        calculateBtn.addActionListener(e -> calculateDeoxidation());

        // Кнопка расчета легирования
        JButton alloyBtn = createButton("Рассчитать легирование",
                new Color(30, 144, 255));
        alloyBtn.addActionListener(e -> calculateAlloying());

        // Кнопка сохранения
        JButton saveBtn = createButton("Сохранить в БД",
                new Color(138, 43, 226));
        saveBtn.addActionListener(e -> saveToDatabase());

        // Кнопка экспорта в PDF
        JButton exportBtn = createButton("📄 Экспорт в PDF",
                new Color(255, 140, 0));
        exportBtn.addActionListener(e -> exportToPDF());

        // Кнопка очистки
        JButton clearBtn = createButton("Очистить",
                new Color(128, 128, 128));
        clearBtn.addActionListener(e -> clearAll());

        panel.add(calculateBtn);
        panel.add(alloyBtn);
        panel.add(saveBtn);
        panel.add(exportBtn);
        panel.add(clearBtn);

        return panel;
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 12));
        label.setForeground(Color.BLACK);
        return label;
    }

    private JTextField createTextField(String defaultValue) {
        JTextField field = new JTextField(15);
        field.setText(defaultValue);
        field.setFont(new Font("Arial", Font.PLAIN, 12));
        return field;
    }

    // В классе DeoxidationFrame
    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14)); // Увеличиваем шрифт
        button.setBackground(color);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30)); // Увеличиваем отступы
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Увеличиваем предпочтительный размер
        button.setPreferredSize(new Dimension(200, 50));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.brighter());
                button.setForeground(Color.BLACK);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
                button.setForeground(Color.BLACK);
            }
        });

        return button;
    }

    private void calculateDeoxidation() {
        try {
            // Получение значений
            double weight = Double.parseDouble(weightField.getText());
            double initOxygen = Double.parseDouble(initialOxygenField.getText());
            double targetOxygen = Double.parseDouble(targetOxygenField.getText());
            String deoxidizer = (String) deoxidizerCombo.getSelectedItem();
            double efficiency = Double.parseDouble(efficiencyField.getText());

            // Валидация
            if (weight <= 0) throw new Exception("Масса стали должна быть больше 0");
            if (initOxygen <= targetOxygen)
                throw new Exception("Целевой кислород должен быть меньше начального");
            if (efficiency <= 0 || efficiency > 100)
                throw new Exception("Эффективность должна быть от 0 до 100%");

            // Выполнение расчета
            DeoxidationCalculator.CalculationResult result =
                    calculator.calculate(weight, initOxygen, targetOxygen, deoxidizer, efficiency);

            // Сохранение результатов
            lastCalculation.clear();
            lastCalculation.put("weight", weight);
            lastCalculation.put("initOxygen", initOxygen);
            lastCalculation.put("targetOxygen", targetOxygen);
            lastCalculation.put("deoxidizer", deoxidizer);
            lastCalculation.put("efficiency", efficiency);
            lastCalculation.put("result", result);

            // Отображение результатов
            displayResults(result, weight, initOxygen, targetOxygen, deoxidizer, efficiency);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка ввода чисел!\nПроверьте правильность введенных значений.",
                    "Ошибка ввода",
                    JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    e.getMessage(),
                    "Ошибка расчета",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void calculateAlloying() {
        try {
            double weight = Double.parseDouble(weightField.getText());
            double steelWeightKg = weight * 1000;

            // Целевой состав
            double targetC = Double.parseDouble(carbonField.getText());
            double targetMn = Double.parseDouble(manganeseField.getText());
            double targetSi = Double.parseDouble(siliconField.getText());
            double targetCr = Double.parseDouble(chromiumField.getText());

            // Текущий состав (предполагаем 0)
            double currentC = 0.0;
            double currentMn = 0.0;
            double currentSi = 0.0;
            double currentCr = 0.0;

            // Выход элементов (%)
            double recoveryC = 95.0;
            double recoveryMn = 85.0;
            double recoverySi = 75.0;
            double recoveryCr = 90.0;

            // Расчет добавок
            StringBuilder result = new StringBuilder();
            result.append("РАСЧЕТ ЛЕГИРУЮЩИХ ДОБАВОК\n");
            result.append("══════════════════════════════════════════════════════\n\n");
            result.append(String.format("Масса стали: %.1f т\n\n", weight));

            double totalCost = 0;

            // Углерод
            if (targetC > currentC) {
                double addition = steelWeightKg * (targetC - currentC) / 100;
                addition = addition / (recoveryC / 100);
                double cost = addition * 50; // 50 руб/кг
                totalCost += cost;
                result.append(String.format("Углерод (C): %.1f кг (ферроуглерод 75%% C)\n", addition));
                result.append(String.format("Стоимость: %.0f руб\n\n", cost));
            }

            // Марганец
            if (targetMn > currentMn) {
                double addition = steelWeightKg * (targetMn - currentMn) / 100;
                addition = addition / (recoveryMn / 100);
                double cost = addition * 80; // 80 руб/кг
                totalCost += cost;
                result.append(String.format("Марганец (Mn): %.1f кг (ферромарганец 78%% Mn)\n", addition));
                result.append(String.format("Стоимость: %.0f руб\n\n", cost));
            }

            // Кремний
            if (targetSi > currentSi) {
                double addition = steelWeightKg * (targetSi - currentSi) / 100;
                addition = addition / (recoverySi / 100);
                double cost = addition * 70; // 70 руб/кг
                totalCost += cost;
                result.append(String.format("Кремний (Si): %.1f кг (ферросилиций 75%% Si)\n", addition));
                result.append(String.format("Стоимость: %.0f руб\n\n", cost));
            }

            // Хром
            if (targetCr > currentCr) {
                double addition = steelWeightKg * (targetCr - currentCr) / 100;
                addition = addition / (recoveryCr / 100);
                double cost = addition * 120; // 120 руб/кг
                totalCost += cost;
                result.append(String.format("Хром (Cr): %.1f кг (феррохром 60%% Cr)\n", addition));
                result.append(String.format("Стоимость: %.0f руб\n\n", cost));
            }

            result.append("══════════════════════════════════════════════════════\n");
            result.append(String.format("Общая стоимость легирования: %.0f руб\n", totalCost));

            alloyResultArea.setText(result.toString());

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка ввода чисел в полях легирования!",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveToDatabase() {
        if (lastCalculation.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Сначала выполните расчет раскисления",
                    "Ошибка",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            double weight = (Double) lastCalculation.get("weight");
            double initOxygen = (Double) lastCalculation.get("initOxygen");
            double targetOxygen = (Double) lastCalculation.get("targetOxygen");
            String deoxidizer = (String) lastCalculation.get("deoxidizer");
            double efficiency = (Double) lastCalculation.get("efficiency");

            DeoxidationCalculator.CalculationResult result =
                    (DeoxidationCalculator.CalculationResult) lastCalculation.get("result");

            // Создание уникального номера плавки
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd_HHmmss");
            String batchNumber = "DEOX_" + dateFormat.format(new Date());

            // Сохранение расчета
            int calculationId = DatabaseConnection.insertDeoxidationCalculation(
                    new Date(),
                    weight,
                    initOxygen,
                    targetOxygen,
                    deoxidizer,
                    efficiency,
                    result.getDeoxidizerAmount(),
                    result.getCost(),
                    -1, // batchId
                    "Расчет выполнен в программе"
            );

            if (calculationId > 0) {
                String message = "✅ Расчет успешно сохранен!\n\n" +
                        "ID расчета: " + calculationId + "\n" +
                        "Масса стали: " + weight + " т\n" +
                        "Раскислитель: " + deoxidizer + "\n" +
                        "Количество: " + String.format("%.1f", result.getDeoxidizerAmount()) + " кг";

                JOptionPane.showMessageDialog(this, message,
                        "Сохранение успешно", JOptionPane.INFORMATION_MESSAGE);

                // Добавление информации о сохранении в результаты
                resultArea.append("\n\n══════════════════════════════════════════════════════\n");
                resultArea.append("Расчет сохранен в БД (ID: " + calculationId + ")\n");
                resultArea.append("══════════════════════════════════════════════════════\n");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка при сохранении: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportToPDF() {
        if (lastCalculation.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Сначала выполните расчет раскисления",
                    "Ошибка",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            double weight = (Double) lastCalculation.get("weight");
            double initOxygen = (Double) lastCalculation.get("initOxygen");
            double targetOxygen = (Double) lastCalculation.get("targetOxygen");
            String deoxidizer = (String) lastCalculation.get("deoxidizer");
            double efficiency = (Double) lastCalculation.get("efficiency");

            DeoxidationCalculator.CalculationResult result =
                    (DeoxidationCalculator.CalculationResult) lastCalculation.get("result");

            // Открываем окно отчетов с данными
            com.metallurg.gui.ReportFrame reportFrame = new com.metallurg.gui.ReportFrame();
            Object[] reportData = {
                    deoxidizer, weight, initOxygen, targetOxygen,
                    efficiency, result.getDeoxidizerAmount(),
                    result.getTemperatureChange(), result.getCost()
            };

            // Используем рефлексию для вызова метода
            java.lang.reflect.Method method = reportFrame.getClass().getMethod("setDeoxData", Object[].class);
            method.invoke(reportFrame, new Object[]{reportData});

            reportFrame.setVisible(true);
            reportFrame.setLocationRelativeTo(this);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка при подготовке данных для экспорта:\n" + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearAll() {
        weightField.setText("150.0");
        initialOxygenField.setText("0.045");
        targetOxygenField.setText("0.003");
        efficiencyField.setText("85");
        deoxidizerCombo.setSelectedIndex(0);
        carbonField.setText("0.18");
        manganeseField.setText("0.65");
        siliconField.setText("0.35");
        chromiumField.setText("0.30");
        resultArea.setText("");
        alloyResultArea.setText("");
        lastCalculation.clear();

        JOptionPane.showMessageDialog(this,
                "Все поля очищены. Установлены значения по умолчанию.",
                "Очистка",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void displayResults(DeoxidationCalculator.CalculationResult result,
                                double weight, double initOxygen, double targetOxygen,
                                String deoxidizer, double efficiency) {
        StringBuilder sb = new StringBuilder();
        sb.append("╔══════════════════════════════════════════════════════════╗\n");
        sb.append("║             РЕЗУЛЬТАТЫ РАСЧЕТА РАСКИСЛЕНИЯ              ║\n");
        sb.append("╚══════════════════════════════════════════════════════════╝\n\n");

        sb.append("ИСХОДНЫЕ ДАННЫЕ:\n");
        sb.append("────────────────────────────────────────────────────────────\n");
        sb.append(String.format(" Масса стали: %8.1f т\n", weight));
        sb.append(String.format(" Кислород начальный: %8.3f %%\n", initOxygen));
        sb.append(String.format(" Кислород целевой: %8.3f %%\n", targetOxygen));
        sb.append(String.format(" Раскислитель: %8s\n", deoxidizer));
        sb.append(String.format(" Эффективность: %8.0f %%\n\n", efficiency));

        sb.append("РАСЧЕТНЫЕ РЕЗУЛЬТАТЫ:\n");
        sb.append("────────────────────────────────────────────────────────────\n");
        sb.append(String.format(" Кислород для удаления: %8.1f кг\n", result.getOxygenToRemove()));
        sb.append(String.format(" Количество раскислителя: %8.1f кг\n", result.getDeoxidizerAmount()));
        sb.append(String.format(" Изменение температуры: %8.1f °C\n", result.getTemperatureChange()));
        sb.append(String.format(" Ориентировочная стоимость:%8.0f руб\n\n", result.getCost()));

        sb.append("РЕКОМЕНДАЦИИ:\n");
        sb.append("────────────────────────────────────────────────────────────\n");

        switch (deoxidizer) {
            case "Al":
                sb.append(" • Алюминий вносить в конце плавки при 1580-1600°C\n");
                sb.append(" • Рекомендуемая доза: " + String.format("%.2f", result.getDeoxidizerAmount()/1000) + " кг/т\n");
                sb.append(" • Время выдержки после внесения: 8-10 минут\n");
                break;
            case "Si":
                sb.append(" • Ферросилиций вносить при 1560-1580°C\n");
                sb.append(" • Рекомендуемая доза: " + String.format("%.2f", result.getDeoxidizerAmount()/1000) + " кг/т\n");
                sb.append(" • Время выдержки: 5-7 минут\n");
                break;
            case "Mn":
                sb.append(" • Ферромарганец вносить при 1540-1560°C\n");
                sb.append(" • Рекомендуемая доза: " + String.format("%.2f", result.getDeoxidizerAmount()/1000) + " кг/т\n");
                sb.append(" • Время выдержки: 4-6 минут\n");
                break;
            case "Ca":
                sb.append(" • Кальций вносить в проволоке при 1600-1620°C\n");
                sb.append(" • Рекомендуемая доза: " + String.format("%.2f", result.getDeoxidizerAmount()/1000) + " кг/т\n");
                sb.append(" • Скорость подачи проволоки: 1-2 м/с\n");
                break;
        }

        sb.append(" • Контролировать температуру после каждой добавки\n");
        sb.append(" • Перемешивать ванну для равномерного распределения\n");
        sb.append(" • Проверять конечный кислород после раскисления\n");

        resultArea.setText(sb.toString());
    }
}