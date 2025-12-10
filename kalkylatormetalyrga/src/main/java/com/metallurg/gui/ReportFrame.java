package com.metallurg.gui;

import com.metallurg.utils.PDFReportGenerator;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ReportFrame extends JFrame {

    private JPanel mainPanel;
    private JLabel statusLabel;
    private JButton ccmReportBtn;
    private JButton deoxReportBtn;
    private JButton combinedReportBtn;
    private JButton openFolderBtn;

    // Данные для отчетов
    private Object[] ccmData = null;
    private Object[] deoxData = null;

    public ReportFrame() {
        setupUI();
    }

    public void setCCMData(Object[] ccmData) {
        this.ccmData = ccmData;
        updateButtonStates();
    }

    public void setDeoxData(Object[] deoxData) {
        this.deoxData = deoxData;
        updateButtonStates();
    }

    private void setupUI() {
        setTitle("Генерация отчетов");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(240, 248, 255));

        // Заголовок
        JPanel headerPanel = createHeaderPanel();

        // Основная панель
        mainPanel = createMainPanel();

        // Панель статуса
        statusLabel = new JLabel("Готов к созданию отчетов");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        // Компоновка
        add(headerPanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        updateButtonStates();
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(70, 130, 180));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        JLabel title = new JLabel("ГЕНЕРАЦИЯ ОТЧЕТОВ С ГРАФИКАМИ");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        panel.add(title);

        return panel;
    }

    private JPanel createMainPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Информационная панель
        JPanel infoPanel = createInfoPanel();

        // Панель выбора отчетов
        JPanel reportPanel = createReportPanel();

        // Панель кнопок управления
        JPanel controlPanel = createControlPanel();

        panel.add(infoPanel, BorderLayout.NORTH);
        panel.add(reportPanel, BorderLayout.CENTER);
        panel.add(controlPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createInfoPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(240, 248, 255));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 220, 240), 2),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel infoLabel = new JLabel("<html><div style='text-align: center;'>"
                + "<h3 style='color: #4682b4;'>Создание профессиональных отчетов</h3>"
                + "<p>Выберите тип отчета для генерации. Отчеты сохраняются в отдельной папке.</p>"
                + "<p>Каждый отчет включает:</p>"
                + "<ul style='text-align: left;'>"
                + "<li>Детальные результаты расчетов</li>"
                + "<li>Графики и диаграммы</li>"
                + "<li>Технологические рекомендации</li>"
                + "<li>HTML отчет для просмотра в браузере</li>"
                + "</ul>"
                + "</div></html>");

        infoLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        panel.add(infoLabel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createReportPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 1, 15, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(100, 149, 237), 2),
                "Выберите тип отчета"
        ));

        // Кнопка отчета МНЛЗ
        ccmReportBtn = createReportButton("📊 Отчет по расчету МНЛЗ",
                "Создать отчет с результатами расчета МНЛЗ", new Color(30, 144, 255));
        ccmReportBtn.addActionListener(e -> generateCCMReport());

        // Кнопка отчета раскисления
        deoxReportBtn = createReportButton("⚗️ Отчет по расчету раскисления",
                "Создать отчет с результатами расчета раскисления стали", new Color(60, 179, 113));
        deoxReportBtn.addActionListener(e -> generateDeoxidationReport());

        // Кнопка сводного отчета
        combinedReportBtn = createReportButton("📈 Сводный отчет",
                "Создать объединенный отчет по всем расчетам", new Color(138, 43, 226));
        combinedReportBtn.addActionListener(e -> generateCombinedReport());

        panel.add(ccmReportBtn);
        panel.add(deoxReportBtn);
        panel.add(combinedReportBtn);

        return panel;
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        // Кнопка открытия папки с отчетами
        openFolderBtn = createControlButton("📁 Открыть папку с отчетами",
                new Color(255, 140, 0));
        openFolderBtn.addActionListener(e -> openReportsFolder());

        // Кнопка закрытия
        JButton closeBtn = createControlButton("✕ Закрыть",
                new Color(220, 20, 60));
        closeBtn.addActionListener(e -> dispose());

        panel.add(openFolderBtn);
        panel.add(closeBtn);

        return panel;
    }

    private JButton createReportButton(String text, String tooltip, Color color) {
        JButton button = new JButton("<html><center><h3>" + text + "</h3></center></html>");
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(color);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setToolTipText(tooltip);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.darker(), 2),
                BorderFactory.createEmptyBorder(20, 40, 20, 40)
        ));
        button.setPreferredSize(new Dimension(350, 80));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.brighter());
                button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
                button.setCursor(Cursor.getDefaultCursor());
            }
        });

        return button;
    }

    private JButton createControlButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setBackground(color);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.darker(), 1),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.brighter());
                button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
                button.setCursor(Cursor.getDefaultCursor());
            }
        });

        return button;
    }

    private void updateButtonStates() {
        boolean hasCCMData = ccmData != null;
        boolean hasDeoxData = deoxData != null;

        // Обновляем текст кнопок с информацией о доступности данных
        if (hasCCMData) {
            ccmReportBtn.setText("<html><center><h3>📊 Отчет по расчету МНЛЗ</h3><small>(данные доступны)</small></center></html>");
            ccmReportBtn.setEnabled(true);
        } else {
            ccmReportBtn.setText("<html><center><h3>📊 Отчет по расчету МНЛЗ</h3><small style='color:red'>(нет данных)</small></center></html>");
            ccmReportBtn.setEnabled(false);
        }

        if (hasDeoxData) {
            deoxReportBtn.setText("<html><center><h3>⚗️ Отчет по расчету раскисления</h3><small>(данные доступны)</small></center></html>");
            deoxReportBtn.setEnabled(true);
        } else {
            deoxReportBtn.setText("<html><center><h3>⚗️ Отчет по расчету раскисления</h3><small style='color:red'>(нет данных)</small></center></html>");
            deoxReportBtn.setEnabled(false);
        }

        if (hasCCMData || hasDeoxData) {
            combinedReportBtn.setText("<html><center><h3>📈 Сводный отчет</h3><small>(" +
                    (hasCCMData && hasDeoxData ? "оба типа" : "один тип") + " данных)</small></center></html>");
            combinedReportBtn.setEnabled(true);
        } else {
            combinedReportBtn.setText("<html><center><h3>📈 Сводный отчет</h3><small style='color:red'>(нет данных)</small></center></html>");
            combinedReportBtn.setEnabled(false);
        }

        // Обновляем статус
        updateStatus("Готов к созданию отчетов. " +
                (hasCCMData ? "МНЛЗ: ✓ " : "МНЛЗ: ✗ ") +
                (hasDeoxData ? "Раскисление: ✓" : "Раскисление: ✗"));
    }

    private void updateStatus(String message) {
        statusLabel.setText(message);
    }

    private void generateCCMReport() {
        if (ccmData == null) {
            showWarning("Нет данных для отчета МНЛЗ",
                    "Сначала выполните расчет МНЛЗ в соответствующем модуле.");
            return;
        }

        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                updateStatus("Создание отчета МНЛЗ...");

                // Извлекаем данные из массива
                String machineType = (String) ccmData[0];
                double width = ((Number) ccmData[1]).doubleValue();
                double thickness = ((Number) ccmData[2]).doubleValue();
                double speed = ((Number) ccmData[3]).doubleValue();
                double waterIntensity = ((Number) ccmData[4]).doubleValue();
                double productivity = ((Number) ccmData[5]).doubleValue();
                double metallurgicalLength = ((Number) ccmData[6]).doubleValue();
                double totalWater = ((Number) ccmData[7]).doubleValue();
                double moldWater = ((Number) ccmData[8]).doubleValue();
                double secondaryWater = ((Number) ccmData[9]).doubleValue();

                // Создаем отчет
                return PDFReportGenerator.createCCMReportImages(
                        machineType, width, thickness, speed, waterIntensity,
                        productivity, metallurgicalLength, totalWater,
                        moldWater, secondaryWater
                );
            }

            @Override
            protected void done() {
                try {
                    String folderName = get();
                    if (folderName != null) {
                        PDFReportGenerator.showReportSuccessDialog(ReportFrame.this, folderName);
                        updateStatus("Отчет МНЛЗ успешно создан в папке: " + folderName);
                    } else {
                        throw new Exception("Не удалось создать отчет");
                    }
                } catch (Exception e) {
                    showError("Ошибка при создании отчета", e.getMessage());
                    updateStatus("Ошибка создания отчета");
                }
            }
        };

        worker.execute();
    }

    private void generateDeoxidationReport() {
        if (deoxData == null) {
            showWarning("Нет данных для отчета раскисления",
                    "Сначала выполните расчет раскисления в соответствующем модуле.");
            return;
        }

        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                updateStatus("Создание отчета раскисления...");

                // Извлекаем данные из массива
                String deoxidizerType = (String) deoxData[0];
                double steelWeight = ((Number) deoxData[1]).doubleValue();
                double initialOxygen = ((Number) deoxData[2]).doubleValue();
                double targetOxygen = ((Number) deoxData[3]).doubleValue();
                double efficiency = ((Number) deoxData[4]).doubleValue();
                double deoxidizerAmount = ((Number) deoxData[5]).doubleValue();
                double temperatureChange = ((Number) deoxData[6]).doubleValue();
                double cost = ((Number) deoxData[7]).doubleValue();

                // Создаем отчет
                return PDFReportGenerator.createDeoxidationReportImages(
                        deoxidizerType, steelWeight, initialOxygen, targetOxygen,
                        efficiency, deoxidizerAmount, temperatureChange, cost
                );
            }

            @Override
            protected void done() {
                try {
                    String folderName = get();
                    if (folderName != null) {
                        PDFReportGenerator.showReportSuccessDialog(ReportFrame.this, folderName);
                        updateStatus("Отчет раскисления успешно создан в папке: " + folderName);
                    } else {
                        throw new Exception("Не удалось создать отчет");
                    }
                } catch (Exception e) {
                    showError("Ошибка при создании отчета", e.getMessage());
                    updateStatus("Ошибка создания отчета");
                }
            }
        };

        worker.execute();
    }

    private void generateCombinedReport() {
        if (ccmData == null && deoxData == null) {
            showWarning("Нет данных для отчетов",
                    "Сначала выполните расчеты в модулях МНЛЗ и/или раскисления.");
            return;
        }

        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                updateStatus("Создание сводного отчета...");

                String result = "Сводный отчет создан:\n\n";

                if (ccmData != null) {
                    String machineType = (String) ccmData[0];
                    double width = ((Number) ccmData[1]).doubleValue();
                    double thickness = ((Number) ccmData[2]).doubleValue();
                    double speed = ((Number) ccmData[3]).doubleValue();
                    double waterIntensity = ((Number) ccmData[4]).doubleValue();
                    double productivity = ((Number) ccmData[5]).doubleValue();
                    double metallurgicalLength = ((Number) ccmData[6]).doubleValue();
                    double totalWater = ((Number) ccmData[7]).doubleValue();
                    double moldWater = ((Number) ccmData[8]).doubleValue();
                    double secondaryWater = ((Number) ccmData[9]).doubleValue();

                    String folderName = PDFReportGenerator.createCCMReportImages(
                            machineType, width, thickness, speed, waterIntensity,
                            productivity, metallurgicalLength, totalWater,
                            moldWater, secondaryWater
                    );

                    result += "• Отчет МНЛЗ: " + folderName + "\n";
                }

                if (deoxData != null) {
                    result += "• Отчет раскисления: (в разработке)\n";
                }

                return result;
            }

            @Override
            protected void done() {
                try {
                    String result = get();
                    showInfo("Сводный отчет", result);
                    updateStatus("Сводный отчет создан");
                } catch (Exception e) {
                    showError("Ошибка при создании отчета", e.getMessage());
                    updateStatus("Ошибка создания отчета");
                }
            }
        };

        worker.execute();
    }

    private void openReportsFolder() {
        try {
            File currentDir = new File(".");
            Desktop.getDesktop().open(currentDir);
            updateStatus("Папка с отчетами открыта");
        } catch (IOException e) {
            showError("Ошибка открытия папки", e.getMessage());
            updateStatus("Ошибка открытия папки");
        }
    }

    private void showWarning(String title, String message) {
        JOptionPane.showMessageDialog(this,
                "<html><div style='text-align: center;'>"
                        + "<h3 style='color: orange;'>⚠ " + title + "</h3>"
                        + "<p>" + message + "</p>"
                        + "</div></html>",
                "Предупреждение",
                JOptionPane.WARNING_MESSAGE);
    }

    private void showError(String title, String message) {
        JOptionPane.showMessageDialog(this,
                "<html><div style='text-align: center;'>"
                        + "<h3 style='color: red;'>❌ " + title + "</h3>"
                        + "<p>" + message + "</p>"
                        + "</div></html>",
                "Ошибка",
                JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String title, String message) {
        JOptionPane.showMessageDialog(this,
                "<html><div style='text-align: center;'>"
                        + "<h3 style='color: green;'>ℹ " + title + "</h3>"
                        + "<p>" + message + "</p>"
                        + "</div></html>",
                "Информация",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            ReportFrame frame = new ReportFrame();

            // Тестовые данные для демонстрации
            Object[] testCCMData = {
                    "Радиальная",      // machineType
                    1500.0,            // width
                    200.0,             // thickness
                    1.2,               // speed
                    120.0,             // waterIntensity
                    169.6,             // productivity
                    36.0,              // metallurgicalLength
                    20.35,             // totalWater
                    6.11,              // moldWater
                    14.24              // secondaryWater
            };

            frame.setCCMData(testCCMData);
            frame.setVisible(true);
        });
    }
}