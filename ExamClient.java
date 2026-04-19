import java.io.*;
import java.net.*;

public class ExamClient {

    private final String serverIP;
    private final int port;
    private final String studentName;

    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private boolean connected = false;

    private String currentQuestion;
    private String currentCorrectOption;

    private ClientListener listener;

    public interface ClientListener {
        void onQuestionReceived(String question,
                                String optA, String optB,
                                String optC, String optD,
                                String correctOption);
        void onConnected(String welcomeMessage);
        void onDisconnected(String reason);
        void onLog(String message);
    }

    public ExamClient(String serverIP, int port, String studentName) {
        this.serverIP    = serverIP;
        this.port        = port;
        this.studentName = studentName;
    }

    public void setListener(ClientListener l) { this.listener = l; }

    public void connect() {
        new Thread(() -> {
            try {
                log("Connecting to " + serverIP + ":" + port + "...");
                socket = new Socket(serverIP, port);
                out    = new PrintWriter(socket.getOutputStream(), true);
                in     = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                connected = true;

                out.println("HELLO|" + studentName);  // introduce ourselves

                String line;
                while ((line = in.readLine()) != null) {
                    handleMessage(line);
                }
            } catch (Exception e) {
                connected = false;
                log("Connection lost: " + e.getMessage());
                if (listener != null) listener.onDisconnected(e.getMessage());
            }
        }).start();
    }

    public void disconnect() {
        connected = false;
        try { if (socket != null) socket.close(); } catch (Exception ignored) {}
    }

    public void submitAnswer(String selectedOption) {
        if (!connected || out == null) { log("Not connected!"); return; }
        boolean correct = selectedOption.equalsIgnoreCase(currentCorrectOption);
        out.println("ANSWER|" + currentQuestion + "|" + selectedOption + "|" + correct);
        log("Answer sent: " + selectedOption + (correct ? " (CORRECT)" : " (WRONG)"));
    }

    public boolean isConnected() { return connected; }

    // Handle messages from server
    private void handleMessage(String line) {

        if (line.startsWith("WELCOME|")) {
            String name = line.substring(8);
            log("Connected! Welcome, " + name);
            if (listener != null) listener.onConnected("Welcome, " + name + "!");
        }

        else if (line.startsWith("QUESTION|")) {
            // QUESTION|text|A|B|C|D|correct
            String[] p = line.split("\\|", 7);
            if (p.length == 7) {
                currentQuestion      = p[1];
                currentCorrectOption = p[6];
                log("New question: " + currentQuestion);
                if (listener != null)
                    listener.onQuestionReceived(currentQuestion, p[2], p[3], p[4], p[5], p[6]);
            }
        }
    }

    private void log(String msg) {
        System.out.println("[CLIENT] " + msg);
        if (listener != null) listener.onLog(msg);
    }
}
