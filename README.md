# TCP Factorial Application

## Overview

This project is a Java Swing client-server application that demonstrates TCP network programming.

The client sends an integer value to the server through a TCP socket connection. The server validates the input, calculates the factorial, and sends the result back to the client.

The application demonstrates Java networking, socket communication, GUI development, multithreading, and event-driven programming.

---

## Features

### Server Side

- Creates a TCP server using ServerSocket
- Listens for client connections on port 5000
- Receives integer requests from clients
- Calculates factorial values
- Returns results or error messages
- Displays server activity logs

### Client Side

- Connects to the TCP server
- Sends user input
- Receives factorial results
- Displays returned values
- Handles invalid input

---

## Technologies Used

- Java
- Java Swing
- TCP Socket Programming
- NetBeans IDE
- JDK

---

## Project Structure

```
TCP-Factorial-Application
│
├── src
│   └── factorialapplication
│       ├── Main.java
│       ├── FactorialServer.java
│       ├── FactorialClient.java
│       ├── FactorialService.java
│       └── GUI Classes
│
├── nbproject
├── manifest.mf
├── .gitignore
└── README.md
```

---

## How It Works

1. The server starts and listens on port 5000.

2. The client connects to the server.

3. The client sends an integer between 1 and 9.

4. The server validates the number.

5. The server calculates:

```
n! = n × (n-1) × ... × 1
```

6. The result is returned to the client.

Example:

```
Input:
9

Output:
362880
```

---

## TCP Communication Process

```
Client
  |
  |  Send Integer
  ↓
TCP Socket Connection
  |
  ↓
Server
  |
  | Calculate Factorial
  |
  ↓
Return Result
  |
  ↓
Client Display
```

---

## Input Validation

The application accepts only integers from 1 to 9.

Examples:

| Input | Result |
|------|--------|
| 1 | 1 |
| 5 | 120 |
| 9 | 362880 |
| 0 | Error |
| 10 | Error |
| abc | Invalid input |

---

## Important Java Classes

### ServerSocket

Used to create the TCP server and wait for client connections.

### Socket

Used for communication between client and server.

### BufferedReader

Reads incoming data.

### PrintWriter

Sends responses back to the client.

### SwingWorker

Allows network communication without freezing the GUI.

---

## Testing

The program was tested with multiple inputs.

| Test Case | Expected Result | Status |
|---|---|---|
| Send 1 | Return 1 | Passed |
| Send 5 | Return 120 | Passed |
| Send 9 | Return 362880 | Passed |
| Send 0 | Reject input | Passed |
| Send 10 | Reject input | Passed |
| Send abc | Show error | Passed |

---

## Screenshots


Main launcher window of the TCP Factorial Application.

<img width="508" height="236" alt="Main launcher window of the TCP Factorial Application." src="https://github.com/user-attachments/assets/b8ea10cc-72bc-436b-aa9f-5a172c242369" />

TCP Factorial Server window with port field, start/stop buttons, and server log area.

<img width="508" height="697" alt="TCP Factorial Server window with port field, start/stop buttons, and server log area." src="https://github.com/user-attachments/assets/99baac14-1beb-464d-8893-c34f78f74eb2" />

TCP Factorial Client window after sending 9 and receiving 9! = 362880.

<img width="508" height="697" alt="TCP Factorial Client window after sending 9 and receiving 9! = 362880." src="https://github.com/user-attachments/assets/cf8fe119-d56a-462f-a231-86cd853f9ffb" />


---

## Problems and Solutions

During testing, the error:

```
Address already in use: bind
```

appeared because another server instance was already using port 5000.

The solution was to stop the previous server instance before starting a new one, or change the port number if another service was using the same port.
Another challenge was preventing the GUI from freezing during network communication. This was solved by using background threads for server operations and SwingWorker for client-side socket communication.
---

## Author

Fatima Zahrae Aamak
