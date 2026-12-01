package avt;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;

/** Connects a standard Java console program to the Swing console page. */
class ConsolePanel extends JPanel {
    private final JTextArea output = new JTextArea();
    private final JTextField input = new JTextField();
    private final JButton send = button("Send", true);
    private final JButton restart = button("Restart", false);
    private final JLabel status = new JLabel("Ready");
    private volatile SwingWorker<Integer, String> session;
    private final Object processLock = new Object();
    private Process process;
    private BufferedWriter inputWriter;

    ConsolePanel(Runnable onBack) {
        super(new BorderLayout(12, 12));
        Color background = new Color(18, 24, 38);
        Color text = new Color(238, 243, 250);
        setBackground(background);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JButton back = button("Back", false);
        back.addActionListener(event -> onBack.run());
        restart.addActionListener(event -> startSession());
        JPanel navigation = new JPanel(new BorderLayout(12, 0));
        navigation.setOpaque(false);
        status.setForeground(text);
        status.setHorizontalAlignment(SwingConstants.CENTER);
        navigation.add(back, BorderLayout.WEST);
        navigation.add(status, BorderLayout.CENTER);
        navigation.add(restart, BorderLayout.EAST);

        output.setEditable(false);
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 16));
        output.setBackground(background);
        output.setForeground(text);
        output.setMargin(new Insets(12, 12, 12, 12));
        output.getAccessibleContext().setAccessibleName("Console output");

        input.setFont(output.getFont());
        AppTheme.styleInput(input);
        input.getAccessibleContext().setAccessibleName("Console input");
        input.addActionListener(event -> submitInput());
        send.addActionListener(event -> submitInput());
        JPanel commandLine = new JPanel(new BorderLayout(10, 0));
        commandLine.setOpaque(false);
        commandLine.add(input, BorderLayout.CENTER);
        commandLine.add(send, BorderLayout.EAST);
        setInputEnabled(false);

        add(navigation, BorderLayout.NORTH);
        JScrollPane outputScroll = new JScrollPane(output);
        AppTheme.styleScrollPane(outputScroll);
        outputScroll.setBorder(null);
        add(outputScroll, BorderLayout.CENTER);
        add(commandLine, BorderLayout.SOUTH);
    }

    void startIfNeeded() {
        if (session == null) {
            startSession();
        }
        input.requestFocusInWindow();
    }

    private void startSession() {
        stopSession();
        output.setText("");
        input.setText("");
        status.setText("Console Playground - Running");
        setInputEnabled(false);

        // A separate JVM preserves System.in/out for the user's console code,
        // including output from BubbleSort, without blocking Swing's UI thread.
        session = new SwingWorker<Integer, String>() {
            @Override
            protected Integer doInBackground() throws Exception {
                File bin = new File(System.getProperty("java.home"), "bin");
                File java = new File(bin, "javaw.exe");
                if (!java.isFile()) {
                    java = new File(bin, "java");
                }
                Process child = new ProcessBuilder(java.getAbsolutePath(),
                        "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8",
                        "-Dstderr.encoding=UTF-8", "-cp",
                        System.getProperty("java.class.path"), "avt.ConsolePlayground")
                        .redirectErrorStream(true).start();
                synchronized (processLock) {
                    if (isCancelled() || session != this) {
                        child.destroyForcibly();
                        return -1;
                    }
                    process = child;
                }
                SwingUtilities.invokeLater(() -> {
                    if (!isCancelled() && session == this) {
                        inputWriter = new BufferedWriter(new OutputStreamWriter(
                                child.getOutputStream(), StandardCharsets.UTF_8));
                        setInputEnabled(true);
                        input.requestFocusInWindow();
                    }
                });
                try (Reader reader = new InputStreamReader(
                        child.getInputStream(), StandardCharsets.UTF_8)) {
                    char[] buffer = new char[1024];
                    int count;
                    while ((count = reader.read(buffer)) != -1) {
                        publish(new String(buffer, 0, count));
                    }
                } finally {
                    if (child.isAlive()) {
                        child.destroy();
                    }
                }
                return child.waitFor();
            }

            @Override
            protected void process(List<String> chunks) {
                if (session == this && !isCancelled()) {
                    append(String.join("", chunks));
                }
            }

            @Override
            protected void done() {
                if (session != this) {
                    return;
                }
                inputWriter = null;
                setInputEnabled(false);
                synchronized (processLock) {
                    process = null;
                }
                try {
                    int exitCode = get();
                    status.setText(exitCode == 0 ? "Finished - Restart to run again"
                            : "Console exited with code " + exitCode);
                } catch (CancellationException exception) {
                    status.setText("Console stopped");
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException exception) {
                    status.setText("Unable to run console");
                    append("\n" + exception.getCause() + "\n");
                }
            }
        };
        session.execute();
    }

    private void submitInput() {
        if (inputWriter == null) {
            return;
        }
        String line = input.getText();
        try {
            inputWriter.write(line);
            inputWriter.newLine();
            inputWriter.flush();
            append(line + "\n");
            input.setText("");
            input.requestFocusInWindow();
        } catch (IOException exception) {
            append("\nConsole input is closed.\n");
            setInputEnabled(false);
        }
    }

    private void append(String text) {
        output.append(text);
        output.setCaretPosition(output.getDocument().getLength());
    }

    private void setInputEnabled(boolean enabled) {
        input.setEnabled(enabled);
        send.setEnabled(enabled);
    }

    private static JButton button(String text, boolean primary) {
        JButton button = new JButton(text);
        button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        button.setForeground(AppTheme.TEXT);
        button.setBackground(primary ? AppTheme.BLUE : AppTheme.PANEL);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER),
                BorderFactory.createEmptyBorder(10, 18, 10, 18)));
        return button;
    }

    void stopSession() {
        SwingWorker<Integer, String> previous;
        Process child;
        synchronized (processLock) {
            previous = session;
            session = null;
            child = process;
            process = null;
        }
        inputWriter = null;
        if (previous != null) {
            previous.cancel(true);
        }
        if (child != null && child.isAlive()) {
            child.destroyForcibly();
        }
    }
}
