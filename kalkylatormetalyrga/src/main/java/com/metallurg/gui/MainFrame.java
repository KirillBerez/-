    package com.metallurg.gui;

    import javax.swing.*;
    import java.awt.*;
    import java.awt.event.ActionEvent;
    import java.awt.event.ActionListener;

    public class MainFrame extends JFrame {

        public MainFrame() {
            setTitle("Калькулятор металлурга");
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setSize(800, 600);
            setLocationRelativeTo(null);
            setupUI();
        }

        private void setupUI() {
            // Основная панель
            JPanel mainPanel = new JPanel(new BorderLayout());
            mainPanel.setBackground(new Color(240, 248, 255));

            // Заголовок
            JPanel titlePanel = new JPanel();
            titlePanel.setBackground(new Color(70, 130, 180));
            titlePanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

            JLabel title = new JLabel("МЕТАЛЛУРГИЧЕСКИЙ КАЛЬКУЛЯТОР");
            title.setFont(new Font("Arial", Font.BOLD, 28));
            title.setForeground(Color.WHITE);
            titlePanel.add(title);

            // Панель с кнопками
            JPanel buttonPanel = new JPanel(new GridLayout(4, 1, 20, 20));
            buttonPanel.setBorder(BorderFactory.createEmptyBorder(50, 150, 50, 150));
            buttonPanel.setBackground(new Color(240, 248, 255));

            // Создание кнопок
            JButton deoxidationBtn = createMenuButton("Расчет раскисления стали",
                    new Color(60, 179, 113), "Расчет количества раскислителей");
            deoxidationBtn.addActionListener(e -> openDeoxidationFrame());

            JButton ccmBtn = createMenuButton("Расчет параметров МНЛЗ",
                    new Color(30, 144, 255), "Машина непрерывного литья заготовок");
            ccmBtn.addActionListener(e -> openCOMFrame());

            JButton databaseBtn = createMenuButton("База данных",
                    new Color(138, 43, 226), "Просмотр и управление данными");
            databaseBtn.addActionListener(e -> openDatabaseFrame());

            JButton exitBtn = createMenuButton("Выход",
                    new Color(220, 20, 60), "Завершить работу программы");
            exitBtn.addActionListener(e -> System.exit(0));

            // Добавление кнопок
            buttonPanel.add(deoxidationBtn);
            buttonPanel.add(ccmBtn);
            buttonPanel.add(databaseBtn);
            buttonPanel.add(exitBtn);

            // Панель информации
            JPanel infoPanel = new JPanel();
            infoPanel.setBackground(new Color(220, 230, 240));
            infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JLabel infoLabel = new JLabel("Версия 1.0 | © 2024 Металлургический калькулятор");
            infoLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            infoPanel.add(infoLabel);

            // Создание меню
            createMenuBar();

            // Компоновка
            mainPanel.add(titlePanel, BorderLayout.NORTH);
            mainPanel.add(buttonPanel, BorderLayout.CENTER);
            mainPanel.add(infoPanel, BorderLayout.SOUTH);

            setContentPane(mainPanel);
        }

        private JButton createMenuButton(String text, Color color, String tooltip) {
            JButton button = new JButton("<html><center><b>" + text + "</b></center></html>");
            button.setFont(new Font("Arial", Font.BOLD, 18));
            button.setBackground(color);
            button.setForeground(Color.BLACK); // ЧЁРНЫЙ ТЕКСТ
            button.setFocusPainted(false);
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(color.darker(), 2),
                    BorderFactory.createEmptyBorder(15, 30, 15, 30)
            ));
            button.setToolTipText(tooltip);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));

            button.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    button.setBackground(color.brighter());
                    button.setForeground(Color.BLACK); // Сохраняем чёрный текст при наведении
                }
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    button.setBackground(color);
                    button.setForeground(Color.BLACK); // Сохраняем чёрный текст
                }
            });

            return button;
        }

        private void createMenuBar() {
            JMenuBar menuBar = new JMenuBar();

            // Меню "Файл"
            JMenu fileMenu = new JMenu("Файл");
            fileMenu.setFont(new Font("Arial", Font.PLAIN, 14));

            JMenuItem reportItem = new JMenuItem("Создать отчет");
            reportItem.addActionListener(e -> openReportFrame());
            fileMenu.add(reportItem);

            fileMenu.addSeparator();

            JMenuItem exitItem = new JMenuItem("Выход");
            exitItem.addActionListener(e -> System.exit(0));
            fileMenu.add(exitItem);

            // Меню "Справка"
            JMenu helpMenu = new JMenu("Справка");
            helpMenu.setFont(new Font("Arial", Font.PLAIN, 14));

            JMenuItem aboutItem = new JMenuItem("О программе");
            aboutItem.addActionListener(e -> showAboutDialog());
            helpMenu.add(aboutItem);

            menuBar.add(fileMenu);
            menuBar.add(helpMenu);

            setJMenuBar(menuBar);
        }

        private void openReportFrame() {
            SwingUtilities.invokeLater(() -> {
                ReportFrame frame = new ReportFrame();
                frame.setVisible(true);
                frame.setLocationRelativeTo(this);
            });
        }

        private void openDeoxidationFrame() {
            SwingUtilities.invokeLater(() -> {
                DeoxidationFrame frame = new DeoxidationFrame();
                frame.setVisible(true);
                frame.setLocationRelativeTo(this);
            });
        }

        private void openCOMFrame() {
            SwingUtilities.invokeLater(() -> {
                COMFrame frame = new COMFrame();
                frame.setVisible(true);
                frame.setLocationRelativeTo(this);
            });
        }

        private void openDatabaseFrame() {
            SwingUtilities.invokeLater(() -> {
                DatabaseFrame frame = new DatabaseFrame();
                frame.setVisible(true);
                frame.setLocationRelativeTo(this);
            });
        }

        private void showAboutDialog() {
            String aboutText = "<html><center>"
                    + "<h2>Металлургический калькулятор</h2>"
                    + "<p><b>Версия 1.0</b></p>"
                    + "<hr>"
                    + "<p>Программа для расчета металлургических процессов</p>"
                    + "<p><b>Функционал:</b></p>"
                    + "<ul style='text-align: left;'>"
                    + "<li>Расчет раскисления стали</li>"
                    + "<li>Расчет параметров МНЛЗ</li>"
                    + "<li>Управление базой данных</li>"
                    + "<li>Экспорт результатов</li>"
                    + "</ul>"
                    + "<p>© 2024 Металлургический калькулятор</p>"
                    + "</center></html>";

            JLabel label = new JLabel(aboutText);
            label.setFont(new Font("Arial", Font.PLAIN, 14));

            JOptionPane.showMessageDialog(this, label, "О программе",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }