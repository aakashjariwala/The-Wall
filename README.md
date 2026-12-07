<div align="center">

# The Wall

**A small social network with a desktop client and a central server. Make a profile, browse other users, send and accept friend requests, and see everyone's changes through the server. Built by a team of five for CS 180 at Purdue in fall 2020, in Java with Swing and sockets.**

[Run it](#run-it) · [How it works](#how-it-works) · [Team](#team)

![Java](https://img.shields.io/badge/Java-ED8B00?logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/Swing-desktop_UI-555)
![Sockets](https://img.shields.io/badge/TCP_sockets-client%2Fserver-555)

<img src="docs/readme/hero.png" alt="My Profile window: name, username, age, email, website, interests, friends and an About Me, with Users, Edit Profile, Friends List and Log Out buttons" width="100%">

</div>

<sub>Screenshots use made-up people, created through the real server.</sub>

## What it does

- **Accounts.** Sign up with a username, password, name, age, email, website, interests and an About Me. Log in from any client.
- **Profiles.** See your own profile, edit any field except the username, or delete the account.
- **Users.** Browse everyone on the server and open their profile.
- **Friends.** Send a friend request from someone's profile. The Friends window shows your friends, requests waiting on you, and requests you've sent, with buttons to accept, deny or cancel.
- **Shared state.** Every client talks to one server, which keeps the profiles and saves them to disk.

<p align="center">
  <img src="docs/readme/friends.png" alt="Friends window: three friends, an incoming request to accept or deny, and an outgoing request to cancel" width="49%">
  <img src="docs/readme/other-profile.png" alt="Another user's profile, with a Send Friend request button" width="49%">
</p>

## Run it

Needs Java (tested on 17). From the repo root:

```bash
(cd "CS Project/src" && javac -d ../../build $(find SocialMedia -name '*.java' ! -name 'Test*.java'))
java -cp build SocialMedia.ServerAndClient.CentralServer     # the server, on port 4242
java -cp build SocialMedia.UserInput                         # a client, in a second terminal
```

Run the client as many times as you like to log in as different people. Run both from the repo root, since the server keeps each profile as a file in `UsernameFiles/`. The client connects to `localhost`; add `-Dthewall.host=<address>` before `-cp` to reach a server on another machine.

`Tester.java` holds the JUnit tests the course required. They need JUnit 4 on the classpath.

## How it works

```mermaid
flowchart LR
  c1["Swing client<br/>(UserInput + GUIs)"] -->|"commands + Profile objects<br/>over a socket"| server["CentralServer"]
  c2["another client"] --> server
  server -->|one thread per client| thread["ServerClientThread"]
  thread --> store[("ServerObjectStorage<br/>UsernameFiles/")]
```

The client sends a short command (`create profile`, `see users`, `add friend`, ...) followed by a serialized `Profile`, and the server answers with the updated list of profiles.

| Path (in `CS Project/src/SocialMedia/`) | What it is |
|---|---|
| `UserInput.java` | The client's entry point: the welcome, log-in and sign-up windows. |
| `GUIs/` | The other windows: your profile, someone else's profile, edit profile, users list and friends. |
| `Profile.java`, `FriendsList.java` | The data: a profile, and its friends plus incoming and outgoing requests. |
| `ServerAndClient/CentralServer.java`, `ServerClientThread.java` | The server: accepts clients and handles each one's commands on its own thread. |
| `ServerAndClient/ServerObjectStorage.java` | Saves every profile to `UsernameFiles/` and loads them on start. |
| `ServerAndClient/UserClient.java` | The client's side of the connection. |
| `ServerAndClient/SettingsAndConstants.java` | Server host and port. |

## Team

Built by Jaden Baker, Cole Busa, Paul Gherghetta, Max Fuligni and Aakash Jariwala.

I built the Friends window (the three lists and the accept, deny and cancel buttons) and the `FriendsList` tests.
