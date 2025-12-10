package com.metallurg;

import com.metallurg.database.DatabaseConnection;
import com.metallurg.gui.MainFrame;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Инициализация базы данных
        initializeDatabase();

        // Установка системного оформления
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Ошибка установки внешнего вида: " + e.getMessage());
        }

        // Запуск графического интерфейса
        SwingUtilities.invokeLater(() -> {
            try {
                MainFrame frame = new MainFrame();
                frame.setVisible(true);
                System.out.println("Приложение успешно запущено");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                        "Не удалось запустить приложение:\n" + e.getMessage(),
                        "Критическая ошибка",
                        JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
                System.exit(1);
            }
        });
    }

    private static void initializeDatabase() {
        try {
            System.out.println("=== ИНИЦИАЛИЗАЦИЯ БАЗЫ ДАННЫХ ===");

            // Проверка соединения
            if (DatabaseConnection.testConnection()) {
                System.out.println("✓ Соединение с БД установлено");

                // Создание таблиц если они не существуют
                DatabaseConnection.createTablesIfNotExist();
                System.out.println("✓ Таблицы базы данных проверены/созданы");

                // Вывод списка таблиц для отладки
                DatabaseConnection.listAllTables();
            } else {
                throw new Exception("Не удалось подключиться к БД");
            }

            System.out.println("База данных успешно инициализирована");
            System.out.println("===================================\n");

        } catch (Exception e) {
            System.err.println("Ошибка инициализации БД: " + e.getMessage());
            e.printStackTrace();

            JOptionPane.showMessageDialog(null,
                    "Внимание: проблемы с базой данных.\n" +
                            "Сохранение расчетов может быть недоступно.\n\n" +
                            "Ошибка: " + e.getMessage(),
                    "Предупреждение",
                    JOptionPane.WARNING_MESSAGE);
        }
    }
}