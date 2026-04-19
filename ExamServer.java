import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class ExamServer {

    public static final int PORT = 5000;

    private static final List<ClientHandler> clients = new CopyOnWriteArrayList<>();
    private static ServerListener listener;
    private static ServerSocket serverSocket;
    private static boolean running = false;

    // ── Listener so TeacherDashboard gets live callbacks ──
    public interface ServerListener {
        void onStudentConnected(String studentName);
        void onAnswerReceived(String studentName, String question, String answer, boolean correct);
        void onStudentDisconnected(String studentName);
        void onLog(String message);
    }

    public static void setListener(ServerListener l) { listener = l; }

    public static void startServer() {
        running = true;
        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(PORT);
                log("Server started on port " + PORT + ". Waiting for students...");
                while (running) {
                    Socket socket = serverSocket.accept();
                    ClientHandler handler = new ClientHandler(socket);
                    clients.add(handler);
                    new Thread(handler).start();
                }
            } catch (Exception e) {
                if (running) log("Server error: " + e.getMessage());
            }
        }).start();
    }

    public static void stopServer() {
        running = false;
        try { if (serverSocket != null) serverSocket.close(); } catch (Exception ignored) {}
        for (ClientHandler c : clients) c.disconnect();
        clients.clear();
        log("Server stopped.");
    }

    public static void broadcastQuestion(String questionText,
                                          String optA, String optB,
                                          String optC, String optD,
                                          String correctOption) {
        String msg = "QUESTION|" + questionText + "|" + optA + "|" + optB
                   + "|" + optC + "|" + optD + "|" + correctOption;
        for (ClientHandler c : clients) c.sendMessage(msg);
        log("Question broadcast to " + clients.size() + " student(s).");
    }

    public static List<String> getConnectedStudents() {
        List<String> names = new ArrayList<>();
        for (ClientHandler c : clients) names.add(c.studentName);
        return names;
    }

    public static int getConnectedCount() { return clients.size(); }

    private static void log(String msg) {
        System.out.println("[SERVER] " + msg);
        if (listener != null) listener.onLog(msg);
    }

    // ── One handler per connected student ──
    static class ClientHandler implements Runnable {
        Socket socket;
        PrintWriter out;
        BufferedReader in;
        String studentName = "Unknown";

        ClientHandler(Socket socket) { this.socket = socket; }

        @Override
        public void run() {
            try {
                in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                // First message: HELLO|StudentName
                String hello = in.readLine();
                if (hello != null && hello.startsWith("HELLO|")) {
                    studentName = hello.substring(6);
                    log("Student connected: " + studentName + " from " + socket.getInetAddress().getHostAddress());
                    if (listener != null) listener.onStudentConnected(studentName);
                    out.println("WELCOME|" + studentName);
                }

                String line;
                while ((line = in.readLine()) != null) {
                    handleMessage(line);
                }
            } catch (Exception e) {
                log("Student " + studentName + " disconnected.");
            } finally {
                clients.remove(this);
                if (listener != null) listener.onStudentDisconnected(studentName);
                disconnect();
            }
        }

        // ANSWER|questionText|selectedOption|isCorrect
        private void handleMessage(String line) {
            if (line.startsWith("ANSWER|")) {
                String[] parts = line.split("\\|", 4);
                if (parts.length == 4) {
                    String question = parts[1];
                    String answer   = parts[2];
                    boolean correct = Boolean.parseBoolean(parts[3]);
                    log(studentName + " answered: " + answer + (correct ? " CORRECT" : " WRONG"));
                    if (listener != null) listener.onAnswerReceived(studentName, question, answer, correct);
                }
            }
        }

        void sendMessage(String msg) { if (out != null) out.println(msg); }
        void disconnect() { try { if (socket != null) socket.close(); } catch (Exception ignored) {} }
    }
}
