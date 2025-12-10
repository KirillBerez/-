package com.metallurg.gui;

import com.metallurg.database.DatabaseConnection;
import javax.swing.*;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class COMFrame extends JFrame {

    // Поля ввода
    private JTextField widthField;
    private JTextField thicknessField;
    private JTextField speedField;
    private JTextField waterFlowField;
    private JComboBox<String> machineCombo;

    // Поля результатов
    private JTextField productivityField;
    private JTextField waterPerTonField;
    private JTextField metallurgicalLengthField;
    private JTextField moldWaterField;
    private JTextField secondaryWaterField;
    private JTextArea resultArea;

    // Константы
    private final double STEEL_DENSITY = 7.85; // т/м³
    private final DecimalFormat df;
    private final DecimalFormatSymbols symbols;

    public COMFrame() {
        // Настройка формата чисел
        symbols = new DecimalFormatSymbols(Locale.US);
        symbols.setDecimalSeparator('.');
        symbols.setGroupingSeparator(' ');
        df = new DecimalFormat("#,##0.0", symbols);

        setupUI();
        setupNumberFormatting();
    }

    private void setupUI() {
        setTitle("Расчет параметров МНЛЗ");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(240, 248, 255));

        // Панель заголовка
        JPanel headerPanel = createHeaderPanel();

        // Основная панель с двумя колонками
        JPanel mainPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        mainPanel.setBackground(new Color(240, 248, 255));

        // Левая панель - ввод данных
        JPanel inputPanel = createInputPanel();

        // Правая панель - результаты
        JPanel resultPanel = createResultPanel();

        mainPanel.add(inputPanel);
        mainPanel.add(resultPanel);

        // Панель кнопок
        JPanel buttonPanel = createButtonPanel();

        // Компоновка
        add(headerPanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(70, 130, 180));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));

        JLabel title = new JLabel("РАСЧЕТ ПАРАМЕТРОВ МАШИНЫ НЕПРЕРЫВНОГО ЛИТЬЯ ЗАГОТОВОК (МНЛЗ)");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        panel.add(title);

        return panel;
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(70, 130, 180), 2),
                "Входные параметры"
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        // Тип МНЛЗ
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(createInputLabel("Тип МНЛЗ:"), gbc);
        gbc.gridx = 1;
        machineCombo = new JComboBox<>(new String[]{"Радиальная", "Горизонтальная", "Вертикальная", "Криволинейная"});
        machineCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        machineCombo.setBackground(Color.WHITE);
        machineCombo.setForeground(Color.BLACK);
        panel.add(machineCombo, gbc);
        row++;

        // Ширина заготовки
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(createInputLabel("Ширина заготовки (мм):"), gbc);
        gbc.gridx = 1;
        widthField = createNumberField("1500");
        panel.add(widthField, gbc);
        gbc.gridx = 2;
        panel.add(createHintLabel("900-2000 мм"), gbc);
        row++;

        // Толщина заготовки
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(createInputLabel("Толщина заготовки (мм):"), gbc);
        gbc.gridx = 1;
        thicknessField = createNumberField("200");
        panel.add(thicknessField, gbc);
        gbc.gridx = 2;
        panel.add(createHintLabel("150-300 мм"), gbc);
        row++;

        // Скорость разливки
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(createInputLabel("Скорость разливки (м/мин):"), gbc);
        gbc.gridx = 1;
        speedField = createNumberField("1.2");
        panel.add(speedField, gbc);
        gbc.gridx = 2;
        panel.add(createHintLabel("0.8-2.0 м/мин"), gbc);
        row++;

        // Удельный расход воды
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(createInputLabel("Удельный расход воды (л/т):"), gbc);
        gbc.gridx = 1;
        waterFlowField = createNumberField("120");
        panel.add(waterFlowField, gbc);
        gbc.gridx = 2;
        panel.add(createHintLabel("50-200 л/т"), gbc);
        row++;

        // Пустое пространство для выравнивания
        gbc.gridx = 0; gbc.gridy = row;
        gbc.gridwidth = 3;
        gbc.weighty = 1.0;
        panel.add(Box.createVerticalGlue(), gbc);

        return panel;
    }

    private JPanel createResultPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(0, 100, 0), 2),
                "Результаты расчета"
        ));

        // Панель основных результатов
        JPanel topPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Производительность
        topPanel.add(createResultLabel("Производительность:"));
        productivityField = createResultField();
        topPanel.add(productivityField);

        // Удельный расход воды
        topPanel.add(createResultLabel("Удельный расход воды:"));
        waterPerTonField = createResultField();
        topPanel.add(waterPerTonField);

        // Металлургическая длина
        topPanel.add(createResultLabel("Металлургическая длина:"));
        metallurgicalLengthField = createResultField();
        topPanel.add(metallurgicalLengthField);

        // Вода кристаллизатора
        topPanel.add(createResultLabel("Вода кристаллизатора:"));
        moldWaterField = createResultField();
        topPanel.add(moldWaterField);

        // Вторичная вода
        topPanel.add(createResultLabel("Вторичная вода:"));
        secondaryWaterField = createResultField();
        topPanel.add(secondaryWaterField);

        // Пустая строка для разделения
        topPanel.add(new JLabel());
        topPanel.add(new JLabel());

        // Область детальных результатов
        resultArea = new JTextArea();
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        resultArea.setEditable(false);
        resultArea.setBackground(new Color(255, 255, 240));
        resultArea.setForeground(Color.BLACK);
        JScrollPane scrollPane = new JScrollPane(resultArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Детальный отчет"));

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        panel.setBackground(new Color(220, 230, 240));
        panel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

        // Кнопка расчета
        JButton calculateBtn = createStyledButton("Рассчитать", new Color(60, 179, 113));
        calculateBtn.addActionListener(e -> calculate());

        // Кнопка сохранения
        JButton saveBtn = createStyledButton("Сохранить в БД", new Color(30, 144, 255));
        saveBtn.addActionListener(e -> saveToDatabase());

        // Кнопка экспорта в PDF
        JButton exportBtn = createStyledButton("📄 Экспорт в PDF", new Color(138, 43, 226));
        exportBtn.addActionListener(e -> exportToPDF());

        // Кнопка очистки
        JButton clearBtn = createStyledButton("Очистить", new Color(255, 140, 0));
        clearBtn.addActionListener(e -> clearAll());

        // Кнопка закрытия
        JButton closeBtn = createStyledButton("Закрыть", new Color(220, 20, 60));
        closeBtn.addActionListener(e -> dispose());

        panel.add(calculateBtn);
        panel.add(saveBtn);
        panel.add(exportBtn);
        panel.add(clearBtn);
        panel.add(closeBtn);

        return panel;
    }

    private JLabel createInputLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setForeground(new Color(50, 50, 50));
        return label;
    }

    private JLabel createHintLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.ITALIC, 12));
        label.setForeground(new Color(100, 100, 100));
        return label;
    }

    private JLabel createResultLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 13));
        label.setForeground(new Color(0, 50, 0));
        return label;
    }

    private JTextField createNumberField(String defaultValue) {
        JTextField field = new JTextField(15);
        field.setText(defaultValue);
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setForeground(Color.BLACK);
        field.setBackground(new Color(255, 255, 255));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        return field;
    }

    private JTextField createResultField() {
        JTextField field = new JTextField();
        field.setEditable(false);
        field.setFont(new Font("Arial", Font.BOLD, 13));
        field.setForeground(new Color(0, 100, 0));
        field.setBackground(new Color(240, 255, 240));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 220, 200), 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        return field;
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 16)); // Увеличиваем шрифт
        button.setBackground(color);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.darker(), 2),
                BorderFactory.createEmptyBorder(15, 35, 15, 35) // Увеличиваем отступы
        ));

        // Увеличиваем предпочтительный размер
        button.setPreferredSize(new Dimension(220, 60));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.brighter());
                button.setForeground(Color.BLACK);
                button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
                button.setForeground(Color.BLACK);
                button.setCursor(Cursor.getDefaultCursor());
            }
        });

        return button;
    }

    private void setupNumberFormatting() {
        // Настраиваем DocumentFilter для автоматической замены запятых на точки
        DocumentFilter filter = new DocumentFilter() {
            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                    throws BadLocationException {
                if (text != null) {
                    // Заменяем запятые на точки
                    text = text.replace(',', '.');
                    // Удаляем все символы кроме цифр, точки и минуса
                    text = text.replaceAll("[^\\d.-]", "");
                }
                super.replace(fb, offset, length, text, attrs);
            }
        };

        // Применяем фильтр ко всем полям ввода
        applyDocumentFilter(widthField, filter);
        applyDocumentFilter(thicknessField, filter);
        applyDocumentFilter(speedField, filter);
        applyDocumentFilter(waterFlowField, filter);
    }

    private void applyDocumentFilter(JTextField field, DocumentFilter filter) {
        ((AbstractDocument) field.getDocument()).setDocumentFilter(filter);
    }

    private double parseDoubleSafe(String text) throws NumberFormatException {
        if (text == null || text.trim().isEmpty()) {
            throw new NumberFormatException("Пустое поле ввода");
        }

        // Чистим строку
        String cleaned = text.trim()
                .replace(',', '.')
                .replace(" ", "")
                .replace("\u00A0", "");

        try {
            return Double.parseDouble(cleaned);
        } catch (NumberFormatException e) {
            throw new NumberFormatException("Некорректное число: '" + text +
                    "'. Используйте формат: 169.6 или 169,6");
        }
    }

    private void calculate() {
        try {
            // Получение и парсинг значений
            double width = parseDoubleSafe(widthField.getText()); // мм
            double thickness = parseDoubleSafe(thicknessField.getText()); // мм
            double speed = parseDoubleSafe(speedField.getText()); // м/мин
            double waterIntensity = parseDoubleSafe(waterFlowField.getText()); // л/т
            String machineType = (String) machineCombo.getSelectedItem();

            // Валидация
            if (width <= 0 || thickness <= 0 || speed <= 0 || waterIntensity <= 0) {
                throw new IllegalArgumentException("Все значения должны быть положительными");
            }

            // Расчеты
            double widthM = width / 1000.0; // мм -> м
            double thicknessM = thickness / 1000.0; // мм -> м

            // 1. Площадь сечения (м²)
            double crossSectionM2 = widthM * thicknessM;

            // 2. Производительность (т/ч)
            double productivity = crossSectionM2 * speed * 60 * STEEL_DENSITY;

            // 3. Металлургическая длина (м) - формула Чворонова
            double k = getSolidificationCoefficient(thickness);
            double solidificationTime = Math.pow(thickness / k, 2);
            double metallurgicalLength = speed * solidificationTime;

            // 4. Общий расход воды (м³/ч)
            double totalWater = productivity * waterIntensity / 1000.0;

            // 5. Распределение воды
            double[] waterDistribution = getWaterDistribution(totalWater, machineType);
            double moldWater = waterDistribution[0];
            double secondaryWater = waterDistribution[1];

            // 6. Удельный расход воды (л/т)
            double waterPerTon = waterIntensity;

            // Отображение результатов
            productivityField.setText(df.format(productivity) + " т/ч");
            waterPerTonField.setText(df.format(waterPerTon) + " л/т");
            metallurgicalLengthField.setText(df.format(metallurgicalLength) + " м");
            moldWaterField.setText(df.format(moldWater) + " м³/ч");
            secondaryWaterField.setText(df.format(secondaryWater) + " м³/ч");

            // Показать детальные результаты
            showDetailedResults(width, thickness, speed, waterIntensity, machineType,
                    productivity, metallurgicalLength, totalWater,
                    moldWater, secondaryWater, waterPerTon);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка ввода чисел!\n\n" +
                            "Проверьте правильность введенных значений.\n" +
                            "Используйте точку (.) как разделитель дробей.\n\n" +
                            "Примеры правильного формата:\n" +
                            "• 1500 (целое число)\n" +
                            "• 169.6 (дробное число)\n" +
                            "• 1.2 (дробное число)",
                    "Ошибка ввода",
                    JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,
                    e.getMessage(),
                    "Ошибка валидации",
                    JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Неожиданная ошибка при расчете:\n" + e.getMessage(),
                    "Ошибка расчета",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private double getSolidificationCoefficient(double thickness) {
        if (thickness <= 150) return 28.0;
        else if (thickness <= 250) return 26.0;
        else return 24.0;
    }

    private double[] getWaterDistribution(double totalWater, String machineType) {
        double moldRatio, secondaryRatio;

        switch (machineType) {
            case "Радиальная":
                moldRatio = 0.30;
                secondaryRatio = 0.70;
                break;
            case "Горизонтальная":
                moldRatio = 0.35;
                secondaryRatio = 0.65;
                break;
            case "Вертикальная":
                moldRatio = 0.40;
                secondaryRatio = 0.60;
                break;
            case "Криволинейная":
                moldRatio = 0.32;
                secondaryRatio = 0.68;
                break;
            default:
                moldRatio = 0.30;
                secondaryRatio = 0.70;
        }

        return new double[]{totalWater * moldRatio, totalWater * secondaryRatio};
    }

    private void saveToDatabase() {
        try {
            // Проверяем, были ли выполнены расчеты
            if (productivityField.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Сначала выполните расчет параметров",
                        "Предупреждение",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Парсим значения с проверкой
            double width = parseDoubleSafe(widthField.getText());
            double thickness = parseDoubleSafe(thicknessField.getText());
            double speed = parseDoubleSafe(speedField.getText());
            double waterIntensity = parseDoubleSafe(waterFlowField.getText());

            // Получаем производительность из поля (убираем единицы измерения)
            String prodText = productivityField.getText().replace(" т/ч", "").trim();
            double productivity = parseDoubleSafe(prodText);

            String machineType = (String) machineCombo.getSelectedItem();

            // Рассчитываем общий расход воды для сохранения
            double totalWater = productivity * waterIntensity / 1000.0;

            // Сохраняем расчет в БД
            int calculationId = DatabaseConnection.insertCCMCalculation(
                    new Date(),
                    machineType,
                    width,
                    thickness,
                    speed,
                    productivity,
                    totalWater,
                    -1, // batchId
                    "Расчет МНЛЗ выполнен в программе"
            );

            if (calculationId > 0) {
                String message = "<html><div style='text-align: center;'>"
                        + "<h3 style='color: green;'>✅ Расчет успешно сохранен!</h3>"
                        + "<hr>"
                        + "<p><b>ID расчета:</b> " + calculationId + "</p>"
                        + "<p><b>Тип МНЛЗ:</b> " + machineType + "</p>"
                        + "<p><b>Производительность:</b> " + df.format(productivity) + " т/ч</p>"
                        + "<p><b>Дата:</b> " + new SimpleDateFormat("dd.MM.yyyy HH:mm").format(new Date()) + "</p>"
                        + "</div></html>";

                JOptionPane.showMessageDialog(this,
                        message,
                        "Сохранение успешно",
                        JOptionPane.INFORMATION_MESSAGE);

                // Добавляем информацию о сохранении в результаты
                addSaveInfoToResults(calculationId);
            } else {
                throw new Exception("Не удалось сохранить расчет в базу данных");
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка преобразования чисел!\n\n" +
                            "Проверьте поля ввода.\n" +
                            "Используйте точку (.) как разделитель дробей.",
                    "Ошибка ввода",
                    JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка при сохранении в базу данных:\n\n" + e.getMessage(),
                    "Ошибка сохранения",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportToPDF() {
        try {
            // Проверяем, были ли выполнены расчеты
            if (productivityField.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Сначала выполните расчет параметров",
                        "Предупреждение",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Получаем все необходимые данные
            double width = parseDoubleSafe(widthField.getText());
            double thickness = parseDoubleSafe(thicknessField.getText());
            double speed = parseDoubleSafe(speedField.getText());
            double waterIntensity = parseDoubleSafe(waterFlowField.getText());

            String prodText = productivityField.getText().replace(" т/ч", "").trim();
            String waterPerTonText = waterPerTonField.getText().replace(" л/т", "").trim();
            String metallurgicalLengthText = metallurgicalLengthField.getText().replace(" м", "").trim();
            String moldWaterText = moldWaterField.getText().replace(" м³/ч", "").split("\\(")[0].trim();
            String secondaryWaterText = secondaryWaterField.getText().replace(" м³/ч", "").split("\\(")[0].trim();

            double productivity = parseDoubleSafe(prodText);
            double waterPerTon = parseDoubleSafe(waterPerTonText);
            double metallurgicalLength = parseDoubleSafe(metallurgicalLengthText);
            double moldWater = parseDoubleSafe(moldWaterText);
            double secondaryWater = parseDoubleSafe(secondaryWaterText);
            double totalWater = moldWater + secondaryWater;

            String machineType = (String) machineCombo.getSelectedItem();

            // Открываем окно отчетов с данными
            com.metallurg.gui.ReportFrame reportFrame = new com.metallurg.gui.ReportFrame();
            Object[] reportData = {
                    machineType, width, thickness, speed, waterIntensity,
                    productivity, metallurgicalLength, totalWater,
                    moldWater, secondaryWater
            };

            // Используем рефлексию для вызова метода
            java.lang.reflect.Method method = reportFrame.getClass().getMethod("setCCMData", Object[].class);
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
        // Сбрасываем поля ввода к значениям по умолчанию
        widthField.setText("1500");
        thicknessField.setText("200");
        speedField.setText("1.2");
        waterFlowField.setText("120");
        machineCombo.setSelectedIndex(0);

        // Очищаем поля результатов
        productivityField.setText("");
        waterPerTonField.setText("");
        metallurgicalLengthField.setText("");
        moldWaterField.setText("");
        secondaryWaterField.setText("");
        resultArea.setText("");

        // Фокус на первое поле
        widthField.requestFocus();

        JOptionPane.showMessageDialog(this,
                "<html><div style='text-align: center;'>"
                        + "<h3 style='color: blue;'>✅ Все поля очищены</h3>"
                        + "<p>Установлены значения по умолчанию.</p>"
                        + "</div></html>",
                "Очистка",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void showDetailedResults(double width, double thickness, double speed,
                                     double waterIntensity, String machineType,
                                     double productivity, double metallurgicalLength,
                                     double totalWater, double moldWater, double secondaryWater,
                                     double waterPerTon) {

        StringBuilder sb = new StringBuilder();
        sb.append("╔══════════════════════════════════════════════════════════════════════╗\n");
        sb.append("║                    РЕЗУЛЬТАТЫ РАСЧЕТА МНЛЗ                          ║\n");
        sb.append("╚══════════════════════════════════════════════════════════════════════╝\n\n");

        sb.append("ВХОДНЫЕ ПАРАМЕТРЫ:\n");
        sb.append("────────────────────────────────────────────────────────────────────────\n");
        sb.append(String.format(" Тип МНЛЗ:                 %-30s\n", machineType));
        sb.append(String.format(" Ширина заготовки:         %10.0f мм\n", width));
        sb.append(String.format(" Толщина заготовки:        %10.0f мм\n", thickness));
        sb.append(String.format(" Скорость разливки:        %10.2f м/мин\n", speed));
        sb.append(String.format(" Удельный расход воды:     %10.1f л/т\n\n", waterIntensity));

        sb.append("РАСЧЕТНЫЕ ПАРАМЕТРЫ:\n");
        sb.append("────────────────────────────────────────────────────────────────────────\n");
        sb.append(String.format(" Производительность:       %10.1f т/ч\n", productivity));
        sb.append(String.format(" Металлургическая длина:   %10.1f м\n", metallurgicalLength));
        sb.append(String.format(" Общий расход воды:        %10.1f м³/ч\n", totalWater));
        sb.append(String.format(" - Вода кристаллизатора:   %10.1f м³/ч (%2.0f%%)\n",
                moldWater, (moldWater/totalWater)*100));
        sb.append(String.format(" - Вторичная вода:         %10.1f м³/ч (%2.0f%%)\n",
                secondaryWater, (secondaryWater/totalWater)*100));
        sb.append(String.format(" Удельный расход воды:     %10.1f л/т\n\n", waterPerTon));

        sb.append("ТЕХНОЛОГИЧЕСКИЕ РЕКОМЕНДАЦИИ:\n");
        sb.append("────────────────────────────────────────────────────────────────────────\n");

        switch (machineType) {
            case "Радиальная":
                sb.append(" • Оптимальная скорость литья: 0.8-1.5 м/мин\n");
                sb.append(" • Давление воды в системе: 8-12 бар\n");
                sb.append(" • Температура воды на входе: 25-30°C\n");
                sb.append(" • Контроль кривизны кристаллизатора\n");
                break;
            case "Горизонтальная":
                sb.append(" • Оптимальная скорость литья: 1.0-2.0 м/мин\n");
                sb.append(" • Давление воды в системе: 6-10 бар\n");
                sb.append(" • Температура воды на входе: 20-25°C\n");
                sb.append(" • Контроль горизонтальности машины\n");
                break;
            case "Вертикальная":
                sb.append(" • Оптимальная скорость литья: 0.5-1.2 м/мин\n");
                sb.append(" • Давление воды в системе: 10-15 бар\n");
                sb.append(" • Температура воды на входе: 15-20°C\n");
                sb.append(" • Контроль вертикального положения\n");
                break;
            case "Криволинейная":
                sb.append(" • Оптимальная скорость литья: 0.8-1.8 м/мин\n");
                sb.append(" • Давление воды в системе: 8-12 бар\n");
                sb.append(" • Температура воды на входе: 20-28°C\n");
                sb.append(" • Контроль равномерности охлаждения по кривой\n");
                break;
        }

        sb.append(" • Контроль температуры поверхности заготовки\n");
        sb.append(" • Проверка качества поверхности после кристаллизатора\n");
        sb.append(" • Мониторинг температуры воды в зонах охлаждения\n");
        sb.append(" • Регулярная очистка форсунок системы охлаждения\n");

        resultArea.setText(sb.toString());
        resultArea.setCaretPosition(0); // Прокрутка в начало
    }

    private void addSaveInfoToResults(int calculationId) {
        String saveInfo = "\n\n══════════════════════════════════════════════════════════════════════\n";
        saveInfo += "💾 РАСЧЕТ СОХРАНЕН В БАЗЕ ДАННЫХ\n";
        saveInfo += "══════════════════════════════════════════════════════════════════════\n";
        saveInfo += "📅 Дата сохранения: " + new SimpleDateFormat("dd.MM.yyyy HH:mm:ss").format(new Date()) + "\n";
        saveInfo += "🆔 ID расчета в БД: " + calculationId + "\n";
        saveInfo += "══════════════════════════════════════════════════════════════════════\n";

        resultArea.append(saveInfo);
    }
}