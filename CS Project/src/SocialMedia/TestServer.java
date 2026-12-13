package SocialMedia;

import SocialMedia.ServerAndClient.CentralServer;
import SocialMedia.ServerAndClient.ServerObjectStorage;
import SocialMedia.ServerAndClient.UserClient;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.Assert.*;

/**
 * Tests what the server does rather than which fields it has: saving and loading profiles, and friend
 * requests sent by real clients over a socket.
 *
 * @author Aakash Jariwala
 */
public class TestServer {
    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    @Before
    public void emptyServer() {
        ServerObjectStorage.directory = new File(folder.getRoot(), "UsernameFiles");
        CentralServer.serverObjectStorage = new ServerObjectStorage();
    }

    private static Profile person(String username, String aboutMe) {
        return new Profile("Alex Rivera", 20, "alex@example.com", "alex.example.com",
                new ArrayList<>(Arrays.asList("Chess", "Film")), new FriendsList(), aboutMe, username, "demo123");
    }

    /** Saves the profiles, then loads them the way a restarted server does. */
    private static ArrayList<Profile> restartWith(Profile... profiles) {
        CentralServer.serverObjectStorage.users.addAll(Arrays.asList(profiles));
        CentralServer.serverObjectStorage.saveUsersToDatabase();
        return restart();
    }

    private static ArrayList<Profile> restart() {
        CentralServer.serverObjectStorage = new ServerObjectStorage();
        CentralServer.getUsersFromDatabase();
        return CentralServer.serverObjectStorage.users;
    }

    private static Profile find(ArrayList<Profile> users, String username) {
        for (Profile p : users) if (p.getUsername().equals(username)) return p;
        throw new AssertionError("No profile called " + username);
    }

    @Test
    public void profileSurvivesARestart() {
        Profile saved = restartWith(person("alexr", "Says café.")).get(0);
        assertEquals("alexr", saved.getUsername());
        assertEquals("Alex Rivera", saved.getName());
        assertEquals("alex@example.com", saved.getEmail());
        assertEquals("alex.example.com", saved.getWebsite());
        assertEquals(Arrays.asList("Chess", "Film"), saved.getInterests());
        assertEquals("Says café.", saved.getAboutMe());
        assertEquals(20, saved.getAge());
        assertEquals("demo123", saved.getRawPassword());
    }

    @Test
    public void aboutMeCanHaveSeveralLines() {
        ArrayList<Profile> users = restartWith(person("alexr", "One.\n\nThree."), person("mayac", "One line."));
        assertEquals(2, users.size());
        assertEquals("One.\n\nThree.", find(users, "alexr").getAboutMe());
        assertEquals("demo123", find(users, "alexr").getRawPassword());
    }

    @Test
    public void usernamesKeepDotsSlashesAndSpaces() {
        ArrayList<Profile> users = restartWith(person("alex.r", "x"), person("alex/r", "x"), person("alex r", "x"));
        assertEquals(3, users.size());
        for (String username : new String[]{"alex.r", "alex/r", "alex r"}) find(users, username);
    }

    @Test
    public void friendsSurviveARestart() {
        Profile alex = person("alex.r", "x"), maya = person("mayac", "x"), sam = person("samo", "x");
        alex.getFriendsList().addFriend(maya);
        maya.getFriendsList().addFriend(alex);
        ArrayList<Profile> users = restartWith(alex, maya, sam);
        assertTrue(find(users, "alex.r").getFriendsList().isFriendsWith(find(users, "mayac")));
        assertTrue(find(users, "mayac").getFriendsList().isFriendsWith(find(users, "alex.r")));
        assertTrue(find(users, "samo").getFriendsList().getFriends().isEmpty());
    }

    @Test
    public void brokenFileIsSetAsideNotDeleted() throws IOException {
        restartWith(person("alexr", "x"));
        File broken = new File(ServerObjectStorage.directory, "broken.txt");
        Files.write(broken.toPath(), "Only a name\n".getBytes());
        assertEquals(1, restart().size());
        CentralServer.serverObjectStorage.saveUsersToDatabase();
        assertTrue(new File(ServerObjectStorage.directory, "broken.txt.broken").exists());
    }

    @Test
    public void friendRequestGoesThroughTheServer() throws Exception {
        Thread server = new Thread(() -> CentralServer.main(new String[0]));
        server.setDaemon(true);
        server.start();
        UserClient alex = connect(), priya = connect();
        for (Profile p : new Profile[]{person("alexr", "x"), person("priyap", "x")}) {
            alex.createAccount(p.getName(), p.getAge(), p.getEmail(), p.getWebsite(), p.getInterests(),
                    p.getFriendsList(), p.getAboutMe(), p.getUsername(), p.getRawPassword());
        }

        // UserClient keeps the signed-in profile in a static field, so the two take turns here.
        assertFalse(alex.login("alexr", "wrong"));
        assertTrue(alex.login("alexr", "demo123"));
        alex.addFriend(UserClient.getProfileWith("priyap"));
        alex.refreshPage();
        assertTrue(UserClient.profile.getFriendsList().hasOutgoingFriendRequest(UserClient.getProfileWith("priyap")));

        assertTrue(priya.login("priyap", "demo123"));
        assertTrue(UserClient.profile.getFriendsList().hasIncomingFriendRequest(UserClient.getProfileWith("alexr")));
        priya.acceptFriend(UserClient.getProfileWith("alexr"));
        priya.refreshPage();
        assertTrue(UserClient.profile.getFriendsList().isFriendsWith(UserClient.getProfileWith("alexr")));
        assertFalse(UserClient.profile.getFriendsList().hasIncomingFriendRequest(UserClient.getProfileWith("alexr")));

        assertTrue(alex.login("alexr", "demo123"));
        assertTrue(UserClient.profile.getFriendsList().isFriendsWith(UserClient.getProfileWith("priyap")));
    }

    private static UserClient connect() throws InterruptedException {
        for (int tries = 0; tries < 50; tries++) {
            UserClient client = new UserClient();
            if (client.isConnected()) return client;
            Thread.sleep(100);
        }
        throw new AssertionError("The server didn't start");
    }
}
