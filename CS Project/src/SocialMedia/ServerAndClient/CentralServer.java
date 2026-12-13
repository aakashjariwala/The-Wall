package SocialMedia.ServerAndClient;

import SocialMedia.FriendsList;
import SocialMedia.Profile;

import java.io.File;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents the server
 *
 * @author Jaden Baker
 * @version 12/7/20
 */

public class CentralServer {

    public static ServerObjectStorage serverObjectStorage;
    public static int numberOfConnections = 0;

    public static ArrayList<ServerClientThread> serverClientThreads = new ArrayList<>();


    /**
     * Reads every saved profile, then links up the friends. A file it can't read is set aside as
     * "name.txt.broken", so one bad profile doesn't stop the server from starting or get deleted by the next save.
     */
    public static void getUsersFromDatabase() {
        File[] files = ServerObjectStorage.directory.listFiles((dir, name) -> name.endsWith(".txt"));
        if (files == null) return;
        Map<Profile, String> savedFriends = new HashMap<>();
        for (File file : files) {
            try {
                List<String> lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
                int last = lines.size() - 1; // the password, with the age just above it
                String interests = lines.get(4);
                Profile profile = new Profile(lines.get(0),
                        Integer.parseInt(lines.get(last - 1)),
                        lines.get(1),
                        lines.get(3),
                        new ArrayList<>(Arrays.asList(interests
                                .substring(1, interests.length() - 1)
                                .split(", "))),
                        new FriendsList(),
                        String.join("\n", lines.subList(5, last - 1)), // "About me" can have several lines
                        ServerObjectStorage.usernameOf(file),
                        lines.get(last));
                serverObjectStorage.users.add(profile);
                savedFriends.put(profile, lines.get(2));
            } catch (IOException | RuntimeException e) {
                System.out.println("File must be broken, skipping user: " + file.getName());
                file.renameTo(new File(file.getPath() + ".broken"));
            }
        }
        for (Profile profile : serverObjectStorage.users) {
            List<String> friends = Arrays.asList(savedFriends.getOrDefault(profile, "").split(", "));
            for (Profile other : serverObjectStorage.users) {
                if (friends.contains(other.getUsername())) {
                    profile.friendsList.addFriend(other);
                    other.friendsList.addFriend(profile);
                }
            }
        }
        System.out.println("Loaded " + serverObjectStorage.users.size() + " profiles");
    }

    public static void main(String[] args) {
        serverObjectStorage = new ServerObjectStorage();
        getUsersFromDatabase();
        serverObjectStorage.saveUsersToDatabase();
        Socket socket;
        ServerSocket serverSocket = null;
        System.out.println(SettingsAndConstants.WELCOME_MESSAGE_SERVER);
        System.out.println("Server is online and looking for clients");
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Server shutting down...");
            serverObjectStorage.saveUsersToDatabase();
        }, "Shutdown-thread"));


        try {
            serverSocket = new ServerSocket(SettingsAndConstants.SERVER_PORT);
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Server error");
        }

        while (true) {
            try {
                assert serverSocket != null;
                socket = serverSocket.accept();
                numberOfConnections++;
                System.out.println("----------------------------------------");
                System.out.println("Connection established to: " + socket.getInetAddress() +
                        "\nClient Port: " + socket.getPort());
                System.out.println("Number of connections: " + numberOfConnections);
                System.out.println("----------------------------------------");
                ServerClientThread serverClientThread = new ServerClientThread(socket, serverObjectStorage);
                serverClientThreads.add(serverClientThread);
                serverClientThread.start();
                serverObjectStorage.saveUsersToDatabase();
                for (ServerClientThread s : serverClientThreads) {
                    s.serverObjectStorage = serverObjectStorage;
                }
            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("Connection Error");
            }

        }
    }
}