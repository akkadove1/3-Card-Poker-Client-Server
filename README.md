3-Card Poker – Client/Server Networked Game
Author: Omar Akkad
Course: CS Project 3
Overview

This project implements a complete 3-Card Poker game using a client/server architecture. The server is responsible for handling the game logic, dealing cards, evaluating hands, and communicating results to clients. The client provides a JavaFX interface that allows players to place bets, view their cards, and play the game.

The goal of the project is to combine networking, GUI development, and object-oriented programming into one working application.

Features
Server

JavaFX interface for starting and stopping the server

Displays the number of connected clients, games played, and dealer actions

Implements the full 3-Card Poker rules

Handles all communication with clients using Java sockets

Client

JavaFX interface for connecting to the server

Allows the user to place Ante and Pair Plus bets

Shows player cards, dealer cards, and results

Sends user decisions (Play or Fold) to the server

Game Logic

Evaluation of all standard 3-Card Poker hands:
High Card, Pair, Flush, Straight, Three of a Kind, Straight Flush

Dealer qualification (Queen high or better)

Pair Plus payout calculations

Comparison of dealer and player hands

Testing

JUnit tests verifying:

Hand evaluation logic

Pair Plus payout logic

Hand comparison logic

Technologies Used

Java

JavaFX

Java Sockets (Networking)

Maven

JUnit

Project Structure
3-Card-Poker-Client-Server/
   client/
      src/
      pom.xml
   server/
      src/
      pom.xml
   README.md

How to Run
Running the Server

Open the project in IntelliJ.

Navigate to the server module’s main class.

Run the server application.

Enter a port number and start the server.

Running the Client

Navigate to the client module’s main class.

Run the client application.

Enter the server IP address and port number.

Place bets and play the game.

Demo Video

A short demonstration video of the program can be viewed here:

(Insert your Google Drive or YouTube link here)

The video is also submitted on Blackboard as required.

Notes

The client and server must be run separately.

Only source code and configuration files are included in the repository.

Build and IDE files (such as .idea, .iml, and target/) are intentionally excluded.
