# 3-Card Poker – Client/Server Project

This is a 3-Card Poker game built with a client/server setup. The server handles all the game logic, dealing cards, and sending results back to clients. The client has a simple JavaFX interface where you can place bets, see your cards, and choose Play or Fold.

## Server
- Lets you start or stop the server
- Shows connected clients and basic stats
- Runs all the poker logic (hand evaluation, dealer qualification, payouts)
- Communicates with all clients over sockets

## Client
- Connects to the server with an IP and port
- Lets the user place Ante and Pair Plus bets
- Shows the player’s cards, dealer cards, and round results
- Sends the user’s decision (Play/Fold) back to the server

## Game Logic
The game includes the usual 3-Card Poker hands:
- High Card
- Pair
- Flush
- Straight
- Three of a Kind
- Straight Flush

Dealer must have at least Queen-high to qualify.  
Pair Plus payouts are handled separately from the main game.

## Technologies Used
- Java
- JavaFX
- Maven
- Java Sockets (TCP networking)
- JUnit (for a few tests)

## Project Structure
3-Card-Poker-Client-Server/
    client/
        src/
        pom.xml
    server/
        src/
        pom.xml

## How to Run

### Server
1. Open the server module.
2. Run the main class.
3. Enter a port number.
4. Start the server.

### Client
1. Open the client module.
2. Run the main class.
3. Enter the server’s IP + port.
4. Place bets and play a round.

## Demo Video
Video demonstration link:  
https://uic.zoom.us/rec/share/PghTfEvMVdfwVqaWKqPz01kh8ELs6t0AWxVs_GgdzEgaJa-QJV-fe4Amu1OCJCI.gADKYK4gh_2WLG4w?startTime=1764478344000

## Notes
- The client and server must be run separately.
- Only source files are included in the repo. Build folders (like `target`) and IDE files (`.idea`, `.iml`) are ignored.
- Works locally with IP `127.0.0.1` unless you’re testing over a network.
