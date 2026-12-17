# Microkernel Part 1 — Interprocess Communication

## Overview
A Java-based microkernel developed as part of ICSI-412: Operating Systems at the University at Albany, SUNY.

This project focuses on the foundational components of an operating system, including process management, interprocess communication (IPC), and message passing.

## Features
- Interprocess communication through message passing
- Process Control Blocks (PCBs)
- Unique process identifiers (PIDs)
- Message queues using circular buffers
- Process registration and lookup
- Message routing between processes
- Multithreading and semaphore-based synchronization

## Project Components

| Class | Purpose |
|---|---|
| Kernel | Manages and registers processes |
| Process | Provides the foundation for individual processes |
| PCB | Stores process information |
| Message | Represents messages exchanged between processes |
| MessageQueue | Manages incoming and outgoing messages |
| MessageExchange | Routes messages between processes |
| Console | Handles console output |
| HelloWorld | Demonstrates process communication |
| GoodbyeWorld | Demonstrates process communication |
| Main | Initializes and starts the microkernel |

## Technologies
- Java
- IntelliJ IDEA
- Multithreading
- Semaphores
- Object-Oriented Programming
- Git and GitHub

## How to Run
1. Clone the repository.
2. Open the project in IntelliJ IDEA.
3. Configure a Java Development Kit (JDK).
4. Mark the src folder as the Sources Root if necessary.
5. Run Main.java.

## Academic Context
Course: ICSI-412 — Operating Systems  
University: University at Albany, SUNY  
Semester: Fall 2026
