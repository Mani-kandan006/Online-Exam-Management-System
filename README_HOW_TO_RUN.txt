╔══════════════════════════════════════════════════════════════════╗
║      ONLINE EXAMINATION SYSTEM — CLIENT/SERVER SETUP GUIDE       ║
╚══════════════════════════════════════════════════════════════════╝

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 WHAT CHANGED IN YOUR PROJECT
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

  5 files MODIFIED:
    LoginPage.java        → Added Server IP field for students
    AdminDashboard.java   → Now starts the server + live broadcast panel
    StudentDashboard.java → Now connects to teacher + shows question popups

  2 files NEW (no changes needed to use them):
    ExamServer.java       → Teacher's server engine (port 5000)
    ExamClient.java       → Student's client engine

  All other files are UNCHANGED:
    DBConnection.java, ExamScreen.java, ManageExams.java,
    ManageQuestions.java, RegisterPage.java, ViewResults.java, etc.


━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 REQUIREMENTS (Both Computers)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

  ✔ Java JDK 11 or higher
  ✔ IntelliJ IDEA (or any Java IDE)
  ✔ MySQL running with the database: online_proctoring
  ✔ lib/mysql-connector-8.0.18.jar in the project
  ✔ Both computers on the SAME WiFi / LAN network


━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 STEP 1 — SETUP PROJECT IN INTELLIJ (Both Computers)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

  1. Open IntelliJ IDEA
  2. File → Open → Select the "UpdatedExamSystem" folder
  3. File → Project Structure → Libraries → Add JAR:
       lib/mysql-connector-8.0.18.jar
  4. Mark "src" folder as Sources Root:
       Right-click src → Mark Directory As → Sources Root
  5. Update DBConnection.java with your MySQL password:
       String pass = "YOUR_MYSQL_PASSWORD_HERE";
  6. Done! Both teacher and student use this same project.


━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 STEP 2 — TEACHER'S COMPUTER (Server Side)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

  A. Find your IP address:
     - Open CMD (Windows key + R → type cmd → Enter)
     - Type: ipconfig
     - Look for "IPv4 Address" under your WiFi adapter
     - Example: 192.168.1.5
     - Write this down — you will share it with students

  B. Open project in IntelliJ → Run LoginPage.java

  C. Login with admin/teacher credentials (role = 'admin' in DB)

  D. AdminDashboard opens → Server starts automatically on port 5000
     - You will see your IP displayed at the top: "📡 Your IP: 192.168.1.5"
     - Click "Copy IP" button and share with students

  E. Wait for students to connect — they appear in "👨‍🎓 Online" panel


━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 STEP 3 — STUDENT'S COMPUTER (Client Side)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

  A. Open the same project in IntelliJ on student's computer

  B. Run LoginPage.java

  C. In the "Server IP" field at the top of login:
     - Type the teacher's IP address (e.g. 192.168.1.5)

  D. Enter student email and password (role = 'student' in DB)

  E. Click Login

  F. StudentDashboard opens:
     - Shows "🟢 Connected to Teacher" when connection succeeds
     - Screen shows existing exams (from DB) as before
     - Waits silently for teacher to broadcast a question


━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 STEP 4 — TEACHER SENDS A QUESTION
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

  In AdminDashboard, on the RIGHT SIDE:

  A. Fill in the "Broadcast Question" form:
       Question: What is the capital of India?
       A: Mumbai
       B: Delhi
       C: Chennai
       D: Kolkata
       Correct Answer: B

  B. Click "📡 Broadcast to All Students"

  ✅ RESULT: Question popup instantly appears on ALL students' screens!


━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 STEP 5 — STUDENT ANSWERS
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

  A. Question popup automatically opens on student's screen
  B. Student clicks a radio button (A, B, C, or D)
  C. Student clicks "✅ Submit Answer"
  D. Result shows: Correct ✅ or Wrong ❌

  ✅ RESULT: Teacher's "📊 Live Student Answers" table updates INSTANTLY
     showing: Student Name | Question | Answer | ✅ CORRECT or ❌ WRONG | Time


━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 COMMON PROBLEMS AND FIXES
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

  PROBLEM: Student gets "Connection refused"
  FIX:     Teacher's firewall is blocking port 5000.
           Run this in CMD as Administrator on teacher's PC:
           netsh advfirewall firewall add rule name="ExamServer" ^
             dir=in action=allow protocol=TCP localport=5000

  PROBLEM: Student connects but question doesn't appear
  FIX:     Make sure teacher clicked Broadcast AFTER student connected.
           Students must be connected first, then teacher broadcasts.

  PROBLEM: "DB Connected Failed"
  FIX:     Update DBConnection.java → change password to your MySQL password.
           Also make sure MySQL service is running.

  PROBLEM: Images not loading (background broken)
  FIX:     The image paths in original code use absolute Windows paths like
           "D:/OnlineExaminationSystem/src/Images/..."
           Updated code uses relative paths "src/Images/..."
           Make sure you run IntelliJ with the project root as working directory.
           (Run → Edit Configurations → Working Directory = project root)

  PROBLEM: Both computers must have the database?
  FIX:     Only TEACHER's computer needs MySQL running.
           Students can connect to teacher's DB remotely IF you update
           DBConnection.java on student side to point to teacher's IP:
             String url = "jdbc:mysql://192.168.1.5:3306/online_proctoring...";
           Or keep MySQL on both (each student has local DB for login only).


━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 HOW THE SYSTEM WORKS (FLOW DIAGRAM)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

  TEACHER PC                              STUDENT PC
  ──────────────────────                  ──────────────────────
  Run LoginPage.java
  Login as admin
  AdminDashboard opens
  ExamServer.startServer()
  → Listening on port 5000
                                          Run LoginPage.java
                                          Enter teacher's IP
                                          Login as student
                                          StudentDashboard opens
                                          ExamClient.connect()
                                          → Connects to 192.168.1.5:5000
                                          → Sends: HELLO|StudentName

  onStudentConnected() fires
  Student name appears in
  "Online Students" list

  Teacher types question
  Clicks "Broadcast"
  ExamServer.broadcastQuestion()
  → Sends QUESTION to all students

                                          onQuestionReceived() fires
                                          Question popup appears!
                                          Student selects answer
                                          Clicks Submit
                                          ExamClient.submitAnswer("B")
                                          → Sends ANSWER|Q|B|true

  onAnswerReceived() fires
  Live Answers table updates:
  "Ravi | Q | B | ✅ CORRECT"


━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 PORT USED
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

  Port: 5000 (TCP)
  To change: Edit ExamServer.java line → public static final int PORT = 5000;
  Change to any free port (e.g. 6000, 7000)

══════════════════════════════════════════════════════════════════
