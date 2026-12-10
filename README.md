<div align="center">

# The Wall

**A small social network with a desktop client and a central server. Make a profile, browse other users, send and accept friend requests, and see everyone's changes through the server. Built by a team of five for CS 180 at Purdue in fall 2020, in Java with Swing and sockets.**

[Run it](#run-it) · [How it works](#how-it-works) · [2026 remaster](#2026-remaster) · [Team](#team)

![Java](https://img.shields.io/badge/Java-ED8B00?logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/Swing-desktop_UI-555)
![Sockets](https://img.shields.io/badge/TCP_sockets-client%2Fserver-555)

<img src="docs/readme/hero.png" alt="My profile: avatar, name, username and age, an About section with interest tags, contact details and a list of three friends, under a top bar with My profile, People and Friends" width="100%">

</div>

<sub>Screenshots use made-up people, created through the real server.</sub>

> **2026 remaster.** I came back to this project to fix its bugs and redo the UI. The version we turned in is kept unchanged on the [`college`](https://github.com/aakashjariwala/The-Wall/tree/college) branch. [What changed](#2026-remaster).

## What it does

- **Accounts.** Sign up with a username, password, name, age, email, website, interests and an About Me. Log in from any client.
- **Profiles.** See your own profile, edit any field except the username and age, or delete the account.
- **People.** Browse everyone on the server, see who's already a friend or has a request waiting, and open their profile.
- **Friends.** Send a friend request from someone's profile. The Friends page shows your friends, requests waiting on you, and requests you've sent, with buttons on each to accept, decline or cancel.
- **Shared state.** Every client talks to one server, which keeps the profiles and saves them to disk.

<p align="center">
  <img src="docs/readme/friends.png" alt="Friends page: three friends, a request from Priya with Accept and Decline, and a sent request to Lena with Cancel request" width="49%">
  <img src="docs/readme/other-profile.png" alt="Priya's profile with an Accept friend request button, since she asked first" width="49%">
</p>
<p align="center">
  <img src="docs/readme/users.png" alt="People: everyone else on the server with their interests, tagged Friend, Request sent or Wants to be friends" width="49%">
  <img src="docs/readme/edit.png" alt="Edit profile: a form with name, email, website, interests, about me and a new password, and a separate Delete account section" width="49%">
</p>

## Run it

Needs Java (tested on 17). From the repo root:

```bash
(cd "CS Project/src" && javac -d ../../build $(find SocialMedia -name '*.java' ! -name 'Test*.java'))
java -cp build SocialMedia.ServerAndClient.CentralServer     # the server, on port 4242
java -cp build SocialMedia.UserInput                         # a client, in a second terminal
```

Run the client as many times as you like to log in as different people. If the server isn't running, the client says so instead of crashing. Run both from the repo root, since the server keeps each profile as a file in `UsernameFiles/`. The client connects to `localhost`; add `-Dthewall.host=<address>` before `-cp` to reach a server on another machine.

`Tester.java` holds the JUnit tests the course required. They need JUnit 4 on the classpath.

## How it works

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/readme/architecture-dark.svg">
  <img src="docs/readme/architecture-light.svg" alt="How the parts connect: each Swing client sends commands and Profile objects over a socket to the CentralServer, which starts one ServerClientThread per client. The threads save to ServerObjectStorage in UsernameFiles/.">
</picture>

The client sends a short command (`create profile`, `see users`, `add friend`, ...) followed by a serialized `Profile`, and the server answers with the updated list of profiles.

| Path (in `CS Project/src/SocialMedia/`) | What it is |
|---|---|
| `UserInput.java` | The client's entry point: the welcome, log-in and sign-up windows. |
| `GUIs/` | The other screens: your profile, someone else's profile, edit profile, people and friends. They all share one window. |
| `GUIs/Ui.java` | The theme (added in 2026): colors, fonts, and the buttons, fields, cards and avatars every screen uses. Plain Swing, no libraries. |
| `Profile.java`, `FriendsList.java` | The data: a profile, and its friends plus incoming and outgoing requests. |
| `ServerAndClient/CentralServer.java`, `ServerClientThread.java` | The server: accepts clients and handles each one's commands on its own thread. |
| `ServerAndClient/ServerObjectStorage.java` | Saves every profile to `UsernameFiles/` and loads them on start. |
| `ServerAndClient/UserClient.java` | The client's side of the connection. |
| `ServerAndClient/SettingsAndConstants.java` | Server host and port. |

## 2026 remaster

In 2026 I came back to this project to make it something I'd show. The version we turned in is unchanged on the [`college`](https://github.com/aakashjariwala/The-Wall/tree/college) branch (tag `college-final`).

**Bugs fixed**
- The client's background refresh thread and the windows used the same socket with no lock, so their requests and replies could cross. Every request now goes through one lock.
- On the server, asking someone who had already asked you made you friends but also recorded a new request. Saving a profile replaced the server's copy with the client's, which could bring back stale friend lists. Deleting an account left that person's pending requests behind.
- Editing your name wrote a file on the client instead of telling the server, so it never stuck. Changing your password never saved it. Cancelling any edit pop-up saved an empty value or crashed, and editing interests twice duplicated them.
- With no other users, the Users window crashed. With no requests, the Friends window's Cancel button crashed, and the buttons read the person's name out of their own label.
- Signing up with an age that wasn't a number did nothing. The client crashed on start if the server wasn't running or if it wasn't started from the server's folder. It also printed passwords to the console and wrote stray files.
- The server crashed on its first save if `UsernameFiles/` didn't exist.
- Closing the Users or Friends window quit the app, while closing any other window left it running invisibly. Delete Account had no confirmation.

**UI.** One window instead of a new 1000×1000 window per screen. There's a top bar with My profile, People and Friends, and a dark theme in the app's lavender. Initials avatars and interest tags replace the plain text lines. Sign-up and Edit profile are now forms that show errors inline, instead of a pop-up for every field. All of it is plain Swing, so it still builds with `javac` alone.

**Tested** with a scripted click-through against a real server: sign-up errors, empty lists, sending, accepting, declining and cancelling requests, editing the name and password, and deleting an account. It also sends 80 requests while the background refresh runs. All 29 checks pass.

**Still rough**
- Sign-in is checked on the client. The server sends every profile to every client, passwords included, in plain text.
- Pending friend requests aren't saved to disk, so a server restart forgets them.
- Each client re-downloads the whole user list every second.
- I didn't run the course's JUnit tests (`Tester.java`), since they need JUnit 4 on the classpath. The fields and methods they check are kept.

## Team

Built by Jaden Baker, Cole Busa, Paul Gherghetta, Max Fuligni and Aakash Jariwala.

I built the Friends window (the three lists and the accept, deny and cancel buttons) and the `FriendsList` tests. In 2026 I did the remaster above on my own.
