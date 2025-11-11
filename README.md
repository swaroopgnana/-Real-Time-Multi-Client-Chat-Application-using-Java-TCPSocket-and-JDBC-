Java Desktop Chat Application 💬✨
A real-time one-to-one chat app built with Java Swing and MySQL, featuring file sharing, user authentication, and a clean, modern UI with customizable thick rounded borders — perfect for desktop messaging! 🚀

Project Overview 🏗️
Architecture: Classic client-server model using Java TCP sockets (no WebSockets)

Frontend: Java Swing GUI for login, registration, and chat window

Backend: MySQL database via JDBC for user and message persistence

Communication: Java sockets with serialized Message objects for real-time messaging

File Sharing: Send and receive file attachments with save dialog support

Features ⭐
🔐 User Authentication: Register and login with username/password

💬 Real-time Chat: One-to-one messaging relayed through a central server

🗃️ Persistent Storage: All messages and user info saved in MySQL database

📎 File Transfer: Send files seamlessly with UI dialogs to accept/save files

🌿 Custom UI:

Rounded panel borders with thick dark green outline for a modern look

Top navigation bar with user info and icons

Clear message alignment by sender and receiver

📝 Cross-Platform: Pure Java SE, runs on any OS with Java and MySQL

Tech Stack 🛠️
Java SE (Java 8+)

Java Swing for UI

Java Sockets (TCP) for networking

MySQL Database

JDBC for database connectivity

NetBeans IDE (recommended)

Setup & Usage ⚙️
Install MySQL and create the required DB schema for users and messages.

Update the DB connection URL, username, and password in DBConnection.java.

Open the project in NetBeans.

Compile and run the Server program.

Run multiple Client instances by logging in with different users.

Chat in real-time, and send files through the GUI!

GitHub Repository 🔗
Repository link:
https://github.com/swaroopgnana/-Real-Time-Multi-Client-Chat-Application-using-Java-TCPSocket-and-JDBC-

Possible Improvements 🚀
Add group chat support

Integrate WebSocket-based communication for web clients

Move GUI to JavaFX to use CSS for styling

Encrypt messages for privacy and security

Thanks for exploring this project! Feel free to open issues or pull requests on GitHub. Happy chatting! 🎉💻
