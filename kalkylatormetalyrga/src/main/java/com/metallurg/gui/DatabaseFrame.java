package com.metallurg.gui;

import com.metallurg.database.DatabaseConnection;
import com.opencsv.CSVWriter;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.FileWriter;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class DatabaseFrame extends JFrame {

    private JTabbedPane tabbedPane;
    private JTable steelTable, deoxTable, ccmTable;
    private DefaultTableModel steelModel, deoxModel, ccmModel;
    private JLabel statusLabel;

    private final SimpleDateFormat displayFormat = new SimpleDateFormat("dd.MM.yyyy HH:mm");

    public DatabaseFrame() {
        setupUI();
        loadData();
    }

    private void setupUI() {
        setTitle("База данных - Металлургический калькулятор");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Основная панель
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(240, 248, 255));

        // Заголовок
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(70, 130, 180));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));

        JLabel title = new JLabel("БАЗА ДАННЫХ");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        headerPanel.add(title);

        // Панель вкладок
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 12));

        // Создание таблиц
        steelTable = createTable();
        deoxTable = createTable();
        ccmTable = createTable();

        // Создание моделей
        steelModel = createSteelModel();
        deoxModel = createDeoxModel();
        ccmModel = createCCMModel();

        steelTable.setModel(steelModel);
        deoxTable.setModel(deoxModel);
        ccmTable.setModel(ccmModel);

        // Добавление вкладок
        tabbedPane.addTab("Стальные плавки", createScrollPane(steelTable));
        tabbedPane.addTab("Раскисление", createScrollPane(deoxTable));
        tabbedPane.addTab("МНЛЗ", createScrollPane(ccmTable));

        // Панель кнопок
        JPanel buttonPanel = createButtonPanel();

        // Статус бар
        statusLabel = new JLabel("Готово");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        // Компоновка
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        mainPanel.add(statusLabel, BorderLayout.PAGE_END);

        setContentPane(mainPanel);
    }

    private JTable createTable() {
        JTable table = new JTable() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table.setRowHeight(25);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setGridColor(new Color(220, 220, 220));
        table.setShowGrid(true);
        table.setSelectionBackground(new Color(200, 220, 255));
        table.setSelectionForeground(Color.BLACK);
        table.setAutoCreateRowSorter(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Arial", Font.BOLD, 12));
        header.setBackground(new Color(230, 240, 255));
        header.setForeground(Color.BLACK);

        // Двойной клик для просмотра деталей
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showRecordDetails(table);
                }
            }
        });

        return table;
    }

    private DefaultTableModel createSteelModel() {
        String[] columns = {
                "ID", "Номер плавки", "Дата", "Масса (т)", "Марка стали",
                "Температура (°C)", "C (%)", "Mn (%)", "O (%)", "Примечания", "Создано"
        };
        return new DefaultTableModel(columns, 0);
    }

    private DefaultTableModel createDeoxModel() {
        String[] columns = {
                "ID", "Дата расчета", "Масса стали (т)", "O нач. (%)", "O целевой (%)",
                "Раскислитель", "Эффективность (%)", "Количество (кг)", "Стоимость", "Примечания"
        };
        return new DefaultTableModel(columns, 0);
    }

    private DefaultTableModel createCCMModel() {
        String[] columns = {
                "ID", "Дата расчета", "Тип МНЛЗ", "Ширина (мм)", "Толщина (мм)",
                "Скорость (м/мин)", "Производительность (т/ч)", "Вода (м³/ч)", "Примечания"
        };
        return new DefaultTableModel(columns, 0);
    }

    private JScrollPane createScrollPane(JTable table) {
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return scrollPane;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panel.setBackground(new Color(220, 230, 240));

        // Кнопка обновления
        JButton refreshBtn = createStyledButton("⟳ Обновить", new Color(65, 105, 225));
        refreshBtn.addActionListener(e -> loadData());

        // Кнопка экспорта
        JButton exportBtn = createStyledButton("📊 Экспорт CSV", new Color(60, 179, 113));
        exportBtn.addActionListener(e -> exportToCSV());

        // Кнопка закрытия
        JButton closeBtn = createStyledButton("✕ Закрыть", new Color(220, 20, 60));
        closeBtn.addActionListener(e -> dispose());

        panel.add(refreshBtn);
        panel.add(exportBtn);
        panel.add(closeBtn);

        return panel;
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBackground(color);
        button.setForeground(Color.BLACK); // ЧЁРНЫЙ ТЕКСТ
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.darker(), 1),
                BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(color.brighter());
                button.setForeground(Color.BLACK); // ЧЁРНЫЙ ТЕКСТ при наведении
                button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
                button.setForeground(Color.BLACK); // ЧЁРНЫЙ ТЕКСТ
                button.setCursor(Cursor.getDefaultCursor());
            }
        });

        return button;
    }

    private void loadData() {
        updateStatus("Загрузка данных...");

        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                loadSteelBatches();
                loadDeoxidationData();
                loadCCMData();
                return null;
            }

            @Override
            protected void done() {
                updateStatus("Данные загружены");
            }
        };

        worker.execute();
    }

    private void loadSteelBatches() {
        try {
            steelModel.setRowCount(0);
            List<Object[]> batches = DatabaseConnection.getSteelBatchesData();

            for (Object[] rowData : batches) {
                Object[] row = new Object[11];

                // Заполнение строки данными
                for (int i = 0; i < Math.min(rowData.length, 11); i++) {
                    if (rowData[i] instanceof Timestamp) {
                        row[i] = displayFormat.format((Timestamp) rowData[i]);
                    } else {
                        row[i] = rowData[i] != null ? rowData[i].toString() : "";
                    }
                }

                steelModel.addRow(row);
            }

            System.out.println("Загружено " + batches.size() + " стальных плавок");

        } catch (Exception e) {
            showError("Ошибка загрузки стальных плавок: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadDeoxidationData() {
        try {
            deoxModel.setRowCount(0);
            List<Object[]> calculations = DatabaseConnection.getDeoxidationCalculationsData();

            for (Object[] rowData : calculations) {
                Object[] row = new Object[10];

                // Преобразование данных для отображения
                row[0] = rowData[0]; // ID

                // Дата расчета
                if (rowData[1] instanceof Timestamp) {
                    row[1] = displayFormat.format((Timestamp) rowData[1]);
                } else {
                    row[1] = rowData[1] != null ? rowData[1].toString() : "";
                }

                // Остальные данные
                for (int i = 2; i < Math.min(rowData.length, 10); i++) {
                    if (rowData[i] instanceof Double) {
                        row[i] = String.format("%.2f", rowData[i]);
                    } else {
                        row[i] = rowData[i] != null ? rowData[i].toString() : "";
                    }
                }

                deoxModel.addRow(row);
            }

            System.out.println("Загружено " + calculations.size() + " расчетов раскисления");

        } catch (Exception e) {
            showError("Ошибка загрузки расчетов раскисления: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadCCMData() {
        try {
            ccmModel.setRowCount(0);
            List<Object[]> calculations = DatabaseConnection.getCCMCalculationsData();

            for (Object[] rowData : calculations) {
                Object[] row = new Object[9];

                // Преобразование данных для отображения
                row[0] = rowData[0]; // ID

                // Дата расчета
                if (rowData[1] instanceof Timestamp) {
                    row[1] = displayFormat.format((Timestamp) rowData[1]);
                } else {
                    row[1] = rowData[1] != null ? rowData[1].toString() : "";
                }

                // Остальные данные
                for (int i = 2; i < Math.min(rowData.length, 9); i++) {
                    if (rowData[i] instanceof Double) {
                        row[i] = String.format("%.2f", rowData[i]);
                    } else {
                        row[i] = rowData[i] != null ? rowData[i].toString() : "";
                    }
                }

                ccmModel.addRow(row);
            }

            System.out.println("Загружено " + calculations.size() + " расчетов МНЛЗ");

        } catch (Exception e) {
            showError("Ошибка загрузки расчетов МНЛЗ: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void exportToCSV() {
        JTable currentTable = getCurrentTable();
        if (currentTable == null || currentTable.getRowCount() == 0) {
            showInfo("Нет данных для экспорта");
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Экспорт в CSV");
        fileChooser.setSelectedFile(new File("export_" +
                new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".csv"));

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            File fileToSave;

            if (!selectedFile.getName().toLowerCase().endsWith(".csv")) {
                fileToSave = new File(selectedFile.getAbsolutePath() + ".csv");
            } else {
                fileToSave = selectedFile;
            }

            // Проверка существования файла
            if (fileToSave.exists()) {
                int overwrite = JOptionPane.showConfirmDialog(this,
                        "Файл уже существует. Перезаписать?",
                        "Подтверждение",
                        JOptionPane.YES_NO_OPTION);
                if (overwrite != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            final File finalFile = fileToSave;
            final JTable finalTable = currentTable;

            SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() {
                    updateStatus("Экспорт в CSV...");

                    try (CSVWriter writer = new CSVWriter(new FileWriter(finalFile), ';',
                            CSVWriter.DEFAULT_QUOTE_CHARACTER,
                            CSVWriter.DEFAULT_ESCAPE_CHARACTER,
                            CSVWriter.DEFAULT_LINE_END)) {

                        DefaultTableModel model = (DefaultTableModel) finalTable.getModel();

                        // Заголовки
                        String[] headers = new String[model.getColumnCount()];
                        for (int i = 0; i < model.getColumnCount(); i++) {
                            headers[i] = model.getColumnName(i);
                        }
                        writer.writeNext(headers);

                        // Данные
                        for (int row = 0; row < model.getRowCount(); row++) {
                            String[] rowData = new String[model.getColumnCount()];
                            for (int col = 0; col < model.getColumnCount(); col++) {
                                Object value = model.getValueAt(row, col);
                                rowData[col] = value != null ? value.toString() : "";
                            }
                            writer.writeNext(rowData);
                        }

                    } catch (Exception e) {
                        throw new RuntimeException("Ошибка при экспорте: " + e.getMessage(), e);
                    }
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        get(); // Проверяем, нет ли исключений
                        showInfo("Данные экспортированы: " + finalFile.getAbsolutePath());
                        updateStatus("Экспорт завершен");
                    } catch (Exception e) {
                        showError(e.getMessage());
                        updateStatus("Ошибка экспорта");
                    }
                }
            };

            worker.execute();
        }
    }

    private void showRecordDetails(JTable table) {
        int row = table.getSelectedRow();
        if (row == -1) return;

        int modelRow = table.convertRowIndexToModel(row);
        DefaultTableModel model = (DefaultTableModel) table.getModel();

        StringBuilder details = new StringBuilder("<html><b>Детали записи:</b><br><br>");

        for (int i = 0; i < model.getColumnCount(); i++) {
            Object value = model.getValueAt(modelRow, i);
            if (value != null && !value.toString().isEmpty()) {
                details.append("<b>").append(model.getColumnName(i)).append(":</b> ")
                        .append(value.toString()).append("<br>");
            }
        }
        details.append("</html>");

        JOptionPane.showMessageDialog(this, details.toString(),
                "Детали записи", JOptionPane.INFORMATION_MESSAGE);
    }

    private JTable getCurrentTable() {
        switch (tabbedPane.getSelectedIndex()) {
            case 0: return steelTable;
            case 1: return deoxTable;
            case 2: return ccmTable;
            default: return null;
        }
    }

    private void updateStatus(String message) {
        SwingUtilities.invokeLater(() -> statusLabel.setText(message));
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Информация",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Ошибка",
                JOptionPane.ERROR_MESSAGE);
    }
}