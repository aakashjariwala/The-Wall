package SocialMedia.ServerAndClient;

import SocialMedia.Profile;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

/**
 * A class to store the users
 *
 * @author Jaden Baker
 * @version 12/7/20
 */
public class ServerObjectStorage {
    // One file per profile. Relative, so the server has to be started from the repo root.
    public static File directory = new File("UsernameFiles");

    public volatile ArrayList<Profile> users = new ArrayList<>();

    // Usernames can hold characters a file name can't, like a slash, so those are encoded.
    static File fileFor(String username) {
        return new File(directory, URLEncoder.encode(username, StandardCharsets.UTF_8) + ".txt");
    }

    static String usernameOf(File file) {
        String name = file.getName();
        return URLDecoder.decode(name.substring(0, name.length() - ".txt".length()), StandardCharsets.UTF_8);
    }

    public synchronized void saveUsersToDatabase() {
        directory.mkdirs(); // a fresh checkout or another working directory may not have it yet
        File[] directoryListing = directory.listFiles((dir, name) -> name.endsWith(".txt"));
        if (directoryListing != null) {
            for (File file : directoryListing)
                file.delete();

            for (Profile p : users) {
                PrintWriter pw;
                try {
                    pw = new PrintWriter(fileFor(p.getUsername()), StandardCharsets.UTF_8);
                } catch (IOException e) {
                    System.out.println("Couldn't save " + p.getUsername() + ": " + e.getMessage());
                    continue; // the other profiles still have to be saved
                }

                if (p.getName() != null)
                    pw.println(p.getName());
                if (p.getEmail() != null)
                    pw.println(p.getEmail());

                pw.println(p.getFriendsList().toString());

                if (p.getWebsite() != null)
                    pw.println(p.getWebsite());
                else
                    pw.println("No Website");

                if (p.getInterests() != null)
                    pw.println(p.getInterests().toString());
                else
                    pw.println("[]");

                if (p.getAboutMe() != null)
                    pw.println(p.getAboutMe());
                else
                    pw.println("I haven't provided any information about myself");

                pw.println(p.getAge());

                if (p.getRawPassword() != null)
                    pw.println(p.getRawPassword());

                pw.close();
            }
        }
        System.out.println("Finished with save");
    }
}
