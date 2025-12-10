package com.metallurg.gui;

import com.metallurg.database.DatabaseConnection;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class AddSteelBatchDialog extends JDialog {

    private boolean success = false;

    // Поля ввода
    private JTextField batchNumberField;
    private JTextField dateField;
    private JTextField weightField;
    private JTextField steelGradeField;
    private JTextField tempField;
    private JTextField carbonField;
    private JTextField manganeseField;
    private JTextField oxygenField;
    private JTextArea notesArea;

    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public AddSteelBatchDialog(Frame parent) {
        super(parent, "Добавить стальную плавку", true);
        setupUI();
    }

    private void setupUI() {
        setSize(500, 550);
        setLocationRelativeTo(getParent());
        setResizable(false);

        // Основная панель
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Панель формы
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        // Поля ввода
        batchNumberField = new JTextField(20);
        dateField = new JTextField(LocalDate.now().format(dateFormatter), 20);
        weightField = new JTextField("150.0", 20);
        steelGradeField = new JTextField("Ст3сп", 20);
        tempField = new JTextField("1550", 20);
        carbonField = new JTextField("0.18", 20);
        manganeseField = new JTextField("0.65", 20);
        oxygenField = new JTextField("0.045", 20);
        notesArea = new JTextArea(3, 20);

        // Добавление полей
        addField(formPanel, gbc, row++, "Номер плавки*:", batchNumberField);
        addField(formPanel, gbc, row++, "Дата (ГГГГ-ММ-ДД)*:", dateField);
        addField(formPanel, gbc, row++, "Масса (т)*:", weightField);
        addField(formPanel, gbc, row++, "Марка стали*:", steelGradeField);
        addField(formPanel, gbc, row++, "Температура (°C):", tempField);
        addField(formPanel, gbc, row++, "Углерод (%):", carbonField);
        addField(formPanel, gbc, row++, "Марганец (%):", manganeseField);
        addField(formPanel, gbc, row++, "Кислород (%):", oxygenField);

        // Примечания
        gbc.gridx = 0; gbc.gridy = row++;
        gbc.gridwidth = 1;
        formPanel.add(new JLabel("Примечания:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.BOTH;
        formPanel.add(new JScrollPane(notesArea), gbc);

        // Панель кнопок
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setBackground(Color.WHITE);

        JButton saveBtn = createButton("Сохранить", new Color(0, 100, 0));
        saveBtn.addActionListener(e -> saveBatch());

        JButton cancelBtn = createButton("Отмена", new Color(150, 150, 150));
        cancelBtn.addActionListener(e -> dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);

        // Компоновка
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, gbc);
    }

    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBackground(color);
        button.setForeground(Color.BLACK); // ЧЁРНЫЙ ТЕКСТ
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.darker(), 1),
                BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.brighter());
                button.setForeground(Color.BLACK); // ЧЁРНЫЙ ТЕКСТ при наведении
                button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
                button.setForeground(Color.BLACK); // ЧЁРНЫЙ ТЕКСТ
                button.setCursor(Cursor.getDefaultCursor());
            }
        });

        return button;
    }

    private void saveBatch() {
        try {
            // Валидация обязательных полей
            if (batchNumberField.getText().trim().isEmpty()) {
                throw new IllegalArgumentException("Введите номер плавки");
            }

            if (dateField.getText().trim().isEmpty()) {
                throw new IllegalArgumentException("Введите дату");
            }

            // Проверка формата даты
            try {
                LocalDate.parse(dateField.getText().trim(), dateFormatter);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Дата должна быть в формате ГГГГ-ММ-ДД");
            }

            // Парсинг числовых значений
            double weightValue = Double.parseDouble(weightField.getText().trim());
            if (weightValue <= 0) {
                throw new IllegalArgumentException("Масса должна быть положительной");
            }

            // Получение значений
            String batchNumber = batchNumberField.getText().trim();
            String date = dateField.getText().trim();
            double weight = weightValue;
            String steelGrade = steelGradeField.getText().trim();

            Double temperature = parseDoubleOrNull(tempField.getText());
            Double carbonContent = parseDoubleOrNull(carbonField.getText());
            Double manganeseContent = parseDoubleOrNull(manganeseField.getText());
            Double oxygenContent = parseDoubleOrNull(oxygenField.getText());

            String notes = notesArea.getText().trim();

            // Сохранение в БД
            int id = DatabaseConnection.insertSteelBatch(
                    batchNumber, date, weight, steelGrade,
                    temperature, carbonContent, manganeseContent,
                    oxygenContent, notes
            );

            if (id > 0) {
                success = true;
                JOptionPane.showMessageDialog(this,
                        "Плавка успешно добавлена!\nID: " + id,
                        "Успех",
                        JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                showError("Не удалось сохранить плавку в базу данных");
            }

        } catch (NumberFormatException e) {
            showError("Некорректное числовое значение. Проверьте поля с числами");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            showError("Ошибка при сохранении: " + e.getMessage());
        }
    }

    private Double parseDoubleOrNull(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Ошибка",
                JOptionPane.ERROR_MESSAGE);
    }

    public boolean isSuccess() {
        return success;
    }
}