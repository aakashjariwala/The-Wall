<div align="center">

# The Wall

**A small social network you run yourself: a Java desktop app and the server behind it. Make a profile, see who else is on the server, and become friends from two windows at once. Built by five Purdue students for CS 180 in fall 2020.**

[Demo](#demo) · [Run it](#run-it) · [How it works](#how-it-works) · [2026 remaster](#2026-remaster) · [Team](#team)

[![CI](https://github.com/aakashjariwala/The-Wall/actions/workflows/ci.yml/badge.svg)](https://github.com/aakashjariwala/The-Wall/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java_17-ED8B00?logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/Swing-desktop_UI-555)
![Sockets](https://img.shields.io/badge/TCP_sockets-client%2Fserver-555)

<img src="docs/readme/hero.png" alt="My profile: avatar, name, username and age, an About section with interest tags, contact details and a list of three friends, under a top bar with My profile, People and Friends" width="100%">

</div>

> **Remastered in 2026.** I came back to this class project to fix its bugs and redo the UI. The version we turned in is on the [`college`](../../tree/college) branch, unchanged. See [2026 remaster](#2026-remaster) for what changed.

<sub>Images use made-up people, created through the real server. They're in <code>sample-people/</code> if you want to sign in as one.</sub>

## Demo

<picture>
  <source type="image/avif" srcset="docs/readme/demo.avif">
  <img src="docs/readme/demo.webp" alt="Alex and Priya are connected to one server. Alex presses Add friend on Priya's profile, the request shows up on Priya's Friends page, Priya accepts, and each one is in the other's friends list" width="100%">
</picture>

## What it does

**People.** Browse everyone on the server with their interests, and see where you stand with each one before you open their profile.

<img src="docs/readme/feature-people.png" alt="The list of people tagged Friend or Request sent, with Priya's Wants to be friends tag labeled See who's waiting on you" width="100%">

**Profiles.** Someone's page has their bio, interests, contact details and friends. Its one button follows what's happened between you: add, request sent, accept or friends.

<img src="docs/readme/feature-person.png" alt="Priya's profile with an Accept friend request button, labeled They asked first, so it's Accept" width="100%">

**Friend requests.** Requests you've received and sent sit side by side, with a button on each person. If two people ask each other, they're friends right away.

<img src="docs/readme/feature-requests.png" alt="A request from Priya labeled Accept or decline here, and a request sent to Lena labeled Take back a request" width="100%">

**Your account.** Sign up, edit everything except your username and age, or delete the account, which takes you off everyone's friends list.

<p align="center">
  <img src="docs/readme/friends.png" alt="The Friends page: three friends, one request waiting and one sent" width="49%">
  <img src="docs/readme/edit.png" alt="Edit profile: a form with name, email, website, interests, about me and a new password" width="49%">
</p>

## Run it

Needs Java 11 or newer (tested on 17) and nothing else. These commands are for macOS, Linux or Git Bash:

```bash
git clone https://github.com/aakashjariwala/The-Wall.git
cd The-Wall
(cd "CS Project/src" && javac -encoding UTF-8 -d ../../build $(find SocialMedia -name '*.java' ! -name 'Test*.java'))
mkdir -p UsernameFiles && cp sample-people/*.txt UsernameFiles/     # optional: six people to sign in as
java -cp build SocialMedia.ServerAndClient.CentralServer            # the server, on port 4242
```

Then open a client in a second terminal, and another in a third:

```bash
java -cp build SocialMedia.UserInput
```

Sign in as `alexr` in one and `priyap` in the other. The password is `demo123` for all six. Send Priya a request from People, then open Friends in Priya's window to accept it.

Run everything from the repo root, since the server keeps its profiles in `UsernameFiles/` there. To reach a server on another machine, start the client with `java -Dthewall.host=<address> -cp build SocialMedia.UserInput`.

`./test.sh` runs the 53 tests. The first run downloads JUnit 4.

## How it works

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/readme/architecture-dark.svg">
  <img src="docs/readme/architecture-light.svg" alt="How the parts connect: each person's Swing window trades commands and profiles with the CentralServer over a socket. The server runs one thread per client and passes every change to ServerObjectStorage, which writes one text file per person in UsernameFiles.">
</picture>

### Why it's built this way

- **The server has the only real copy.** A client sends a short command (`add friend`, `update profile`) and the profiles it's about. The server looks up its own copies by username and changes those, so an out-of-date window can't bring back an old friends list.
- **Java objects over the socket.** Java's built-in serialization sends a whole profile, friends included, in one call, so there's no message format to design. The cost is that only Java can talk to the server, and the client always gets the full list.
- **One lock on each side.** Every client has its own thread on the server, and they take turns changing the shared list. In the client, a background refresh and the buttons share one socket, so each request holds a lock until its reply is in.
- **A text file per person.** There's no database to install, and you can read a save in any editor. The server rewrites all of them after each change, which is fine for a class and wouldn't be for thousands of people.

### Where things are

| Path (in `CS Project/src/SocialMedia/`) | What it is |
|---|---|
| `UserInput.java` | The client's entry point: signing in and signing up. |
| `GUIs/` | The other screens: your profile, someone else's, edit profile, people and friends. They share one window. |
| `GUIs/Ui.java` | The theme: colors, fonts, and the buttons, fields, cards and avatars every screen uses. Plain Swing, no libraries. |
| `Profile.java`, `FriendsList.java` | A person, and their friends plus the requests they've received and sent. |
| `ServerAndClient/` | The server (`CentralServer`, `ServerClientThread`), saving (`ServerObjectStorage`) and the client's side of the connection (`UserClient`). |
| `Tester.java`, `TestServer.java` | The course's tests, which check that each class has the right fields and methods, and the 2026 ones, which check saving, restarting and friend requests over a real socket. |

## 2026 remaster

What changed since the [`college`](../../tree/college) branch (tagged `college-final`):

**Bugs fixed**
- The background refresh and the windows used one socket with no lock, so their replies could get crossed.
- Asking someone who had already asked you made you friends and also left a new request. Saving a profile could bring back an old friends list. Deleting an account left its requests behind.
- Editing your name wrote a file on your own computer instead of telling the server, so it never stuck. A new password was never saved. Cancelling an edit saved an empty value or crashed.
- With no one else on the server, the Users window crashed. With no requests, the Cancel button did.
- Signing up with an age that wasn't a number did nothing. The client crashed when the server wasn't running, and it printed passwords to the console.
- A line break in About me stopped the server from starting again. A dot in a username cut the name short after a restart, and a slash stopped the save partway.
- Closing the Users or Friends window quit the app, and closing any other left it running out of sight.

**UI**
- One window with a top bar and a dark theme, in place of a new 1000×1000 window for every screen.
- Sign-up and Edit profile are forms that show what's wrong next to the fields, instead of a pop-up for each one.
- Initials avatars, interest tags, and a button on each friend request instead of one per list.
- Deleting your account asks first.

**Tests.** Six new tests cover saving and the server, next to the 47 we turned in. CI runs all of them on every pull request.

## Known limits

- **Don't use a real password.** Passwords are saved and sent as plain text, the server sends every profile to every client, and the client is what checks your sign-in.
- The server believes whoever is connected, so a modified client could edit someone else's profile.
- Friend requests that haven't been answered are lost when the server restarts. Friends are saved.
- A page shows what was true when you opened it. Switch pages to see what's new.
- There's no way to remove a friend.

## Team

Built for CS 180 at Purdue by five students.

| Who | What they built |
|---|---|
| [Jaden Baker](https://github.com/EclipsedStudios) | The server, the connection between it and the clients, and saving profiles |
| [Max Fuligni](https://github.com/maximus-f) | The People window, sending friend requests, and much of the profile page and the profile and friends classes |
| [Cole Busa](https://github.com/colebusa) | The tests, and part of the friends class |
| [Paul Gherghetta](https://github.com/pgher) | Signing in, signing up and editing a profile, and the first profile page |
| [Aakash Jariwala](https://github.com/aakashjariwala) | The Friends window with its three lists, and the 2026 remaster |
