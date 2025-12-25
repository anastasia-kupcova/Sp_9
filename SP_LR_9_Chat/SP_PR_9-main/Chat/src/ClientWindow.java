import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;

public class ClientWindow extends JFrame implements ActionListener, TCPConnectionListener {
    private static final String IP_ADDR = "localhost";
    private static final int PORT = 8189;
    private static final int WIDTH = 700;
    private static final int HEIGHT = 450;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new ClientWindow();
            }
        });
    }

    private final JTextArea log = new JTextArea();
    private final JTextField fieldNickname = new JTextField("Гость" + (int)(Math.random() * 1000));
    private final JTextField fieldInput = new JTextField();
    private TCPConnection connection;

    private ClientWindow() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(WIDTH, HEIGHT);
        setLocationRelativeTo(null);
        setTitle("💬 Чат");

        // Основная панель
        JPanel mainPanel = new JPanel(new BorderLayout(0, 5));
        mainPanel.setBackground(new Color(30, 40, 55));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        setContentPane(mainPanel);

        // Панель ввода имени
        JPanel nicknamePanel = new JPanel(new BorderLayout(5, 0));
        nicknamePanel.setOpaque(false);

        JLabel nicknameLabel = new JLabel("Ваше имя:");
        nicknameLabel.setFont(new Font("Arial", Font.BOLD, 13));
        nicknameLabel.setForeground(Color.WHITE);
        nicknameLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));

        fieldNickname.setFont(new Font("Arial", Font.PLAIN, 14));
        fieldNickname.setForeground(Color.WHITE);
        fieldNickname.setBackground(new Color(60, 70, 85));
        fieldNickname.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(100, 110, 130), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        fieldNickname.setCaretColor(Color.WHITE);

        JPanel nicknameContainer = new JPanel(new BorderLayout());
        nicknameContainer.setOpaque(false);
        nicknameContainer.add(nicknameLabel, BorderLayout.NORTH);
        nicknameContainer.add(fieldNickname, BorderLayout.CENTER);
        nicknamePanel.add(nicknameContainer, BorderLayout.CENTER);

        // Окно истории сообщений
        JLabel chatLabel = new JLabel("История сообщений:");
        chatLabel.setFont(new Font("Arial", Font.BOLD, 13));
        chatLabel.setForeground(Color.WHITE);
        chatLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));

        log.setFont(new Font("Arial", Font.PLAIN, 13));
        log.setForeground(Color.WHITE);
        log.setBackground(new Color(40, 50, 65));
        log.setCaretColor(Color.WHITE);
        log.setEditable(false);
        log.setLineWrap(true);
        log.setWrapStyleWord(true);
        log.setMargin(new Insets(8, 10, 8, 10));

        JScrollPane scrollPane = new JScrollPane(log);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(80, 90, 105), 1));
        scrollPane.setBackground(new Color(40, 50, 65));

        // Стилизуем скроллбар
        JScrollBar verticalScrollBar = scrollPane.getVerticalScrollBar();
        verticalScrollBar.setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(100, 110, 130);
                this.trackColor = new Color(60, 70, 85);
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createInvisibleButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createInvisibleButton();
            }

            private JButton createInvisibleButton() {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                button.setMinimumSize(new Dimension(0, 0));
                button.setMaximumSize(new Dimension(0, 0));
                return button;
            }
        });

        // Панель ввода сообщения
        JPanel inputPanel = new JPanel(new BorderLayout(10, 0));
        inputPanel.setOpaque(false);
        inputPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));

        JLabel inputLabel = new JLabel("Введите сообщение:");
        inputLabel.setFont(new Font("Arial", Font.BOLD, 13));
        inputLabel.setForeground(Color.WHITE);
        inputLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));

        fieldInput.setFont(new Font("Arial", Font.PLAIN, 13));
        fieldInput.setForeground(Color.WHITE);
        fieldInput.setBackground(new Color(60, 70, 85));
        fieldInput.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(100, 110, 130), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        fieldInput.setCaretColor(Color.WHITE);
        fieldInput.addActionListener(this);

        JButton sendButton = new JButton("Отправить");
        sendButton.setFont(new Font("Arial", Font.BOLD, 13));
        sendButton.setForeground(Color.WHITE);
        sendButton.setBackground(new Color(70, 130, 200));
        sendButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(90, 150, 220), 1),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));
        sendButton.setFocusPainted(false);
        sendButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Эффект при наведении
        sendButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                sendButton.setBackground(new Color(80, 140, 210));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                sendButton.setBackground(new Color(70, 130, 200));
            }
        });

        sendButton.addActionListener(e -> {
            String msg = fieldInput.getText().trim();
            if (!msg.isEmpty()) {
                actionPerformed(new ActionEvent(fieldInput, ActionEvent.ACTION_PERFORMED, msg));
            }
        });

        JPanel inputFieldPanel = new JPanel(new BorderLayout(10, 0));
        inputFieldPanel.setOpaque(false);
        inputFieldPanel.add(fieldInput, BorderLayout.CENTER);
        inputFieldPanel.add(sendButton, BorderLayout.EAST);

        JPanel inputContainer = new JPanel(new BorderLayout(0, 5));
        inputContainer.setOpaque(false);
        inputContainer.add(inputLabel, BorderLayout.NORTH);
        inputContainer.add(inputFieldPanel, BorderLayout.CENTER);
        inputPanel.add(inputContainer, BorderLayout.CENTER);

        // Сборка всех компонентов
        mainPanel.add(nicknamePanel, BorderLayout.NORTH);
        mainPanel.add(chatLabel, BorderLayout.WEST); // Метка слева от чата
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(inputLabel, BorderLayout.WEST); // Метка слева от поля ввода
        mainPanel.add(inputPanel, BorderLayout.SOUTH);

        // Исправляем структуру
        mainPanel.removeAll();

        // Верхняя панель: имя
        mainPanel.add(nicknamePanel, BorderLayout.NORTH);

        // Центральная панель: чат
        JPanel chatContainer = new JPanel(new BorderLayout(0, 5));
        chatContainer.setOpaque(false);
        chatContainer.add(chatLabel, BorderLayout.NORTH);
        chatContainer.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(chatContainer, BorderLayout.CENTER);

        // Нижняя панель: ввод сообщения
        mainPanel.add(inputContainer, BorderLayout.SOUTH);

        // Перерисовываем
        revalidate();
        repaint();

        setVisible(true);

        // Фокус на поле ввода
        SwingUtilities.invokeLater(() -> fieldInput.requestFocus());

        // Подключение к серверу
        try {
            connection = new TCPConnection(this, IP_ADDR, PORT);
        } catch (IOException e) {
            printMessage("❌ Ошибка подключения: " + e.getMessage());
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String msg = fieldInput.getText().trim();
        if (msg.isEmpty()) return;

        String nickname = fieldNickname.getText().trim();
        if (nickname.isEmpty()) nickname = "Гость";

        fieldInput.setText("");
        if (connection != null) {
            connection.sendString("[" + nickname + "]: " + msg);
        } else {
            printMessage("⚠️ Не подключено к серверу!");
        }

        fieldInput.requestFocus();
    }

    @Override
    public void onConnectionReady(TCPConnection tcpConnection) {
        printMessage("✅ Подключение установлено!");
    }

    @Override
    public void onReceiveString(TCPConnection tcpConnection, String value) {
        printMessage(value);
    }

    @Override
    public void onDisconnect(TCPConnection tcpConnection) {
        printMessage("❌ Соединение разорвано");
    }

    @Override
    public void onException(TCPConnection tcpConnection, IOException e) {
        printMessage("⚠️ Ошибка соединения: " + e.getMessage());
    }

    private synchronized void printMessage(String message) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                log.append(message + "\n");
                log.setCaretPosition(log.getDocument().getLength());
            }
        });
    }
}