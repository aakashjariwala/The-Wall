package SocialMedia.GUIs;

import SocialMedia.FriendsList;
import SocialMedia.Profile;
import SocialMedia.ServerAndClient.UserClient;
import SocialMedia.UserInput;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

/**
 * A profile: your own (after you sign in) or someone else's (from People or Friends).
 *
 * @author Paul Gherghetta
 * @version 12/6/2020, remastered 2026 (one layout for both, a friend button that knows where you stand)
 */

public class SocialProfileGUI extends JFrame implements ActionListener {

    public static JFrame listOfUsersFrame;
    public static Profile GUIProfile;
    //Components
    public static JLabel titleLabel;
    public static JButton usersButton;
    public static JButton editProfileButton;
    public static JButton friendsListButton;
    public static JButton refreshButton;
    public static JButton logoutButton;
    public static JLabel nameLabel;
    public static JLabel usernameLabel;
    public static JLabel ageLabel;
    public static JLabel emailLabel;
    public static JLabel websiteLabel;
    public static JLabel likesInterestsLabel;
    public static JLabel friendsLabel;
    public static JLabel aboutMeLabel;
    public static JLabel aboutMeText;

    /** Your own profile. */
    public static void createProfileGUI() {
        GUIProfile = UserClient.profile;
        editProfileButton = Ui.button("Edit profile", Ui.Kind.SECONDARY);
        editProfileButton.addActionListener(e -> EditProfileGUI.createEditProfileGUI());
        Ui.show("My profile", Ui.screen("profile", profileView(GUIProfile, editProfileButton, null)));
    }

    /**
     * Someone else's profile, with a button to add them or accept their request,
     * or a note that you're already friends or already asked.
     */
    public static void createProfileGUIFor(String username) {
        Profile profile = UserClient.getProfileWith(username);
        if (profile == null) {
            UsersListGUI.createUsersListGUI();
            return;
        }
        GUIProfile = profile;
        FriendsList mine = UserClient.profile.getFriendsList();

        JPanel actions = Ui.row(8);
        if (mine.isFriendsWith(profile)) {
            actions.add(Ui.badge("Friends", Ui.SUCCESS));
        } else if (mine.hasIncomingFriendRequest(profile)) {
            JButton accept = Ui.button("Accept friend request", Ui.Kind.PRIMARY);
            accept.addActionListener(e -> act(username, () -> UserInput.userClient.acceptFriend(profile)));
            actions.add(accept);
        } else if (mine.hasOutgoingFriendRequest(profile)) {
            JButton sent = Ui.button("Request sent", Ui.Kind.SECONDARY);
            sent.setEnabled(false);
            actions.add(sent);
        } else {
            JButton add = Ui.button("Add friend", Ui.Kind.PRIMARY);
            add.addActionListener(e -> act(username, () -> UserInput.userClient.addFriend(profile)));
            actions.add(add);
        }

        JButton back = Ui.button("← All people", Ui.Kind.GHOST);
        back.addActionListener(e -> UsersListGUI.createUsersListGUI());
        String name = profile.getName() == null ? username : profile.getName();
        Ui.show(name, Ui.screen("people", profileView(profile, actions, back)));
    }

    private interface Request {
        void send() throws IOException;
    }

    /** Sends a friend request or accept, then redraws the profile from the server's answer. */
    private static void act(String username, Request request) {
        try {
            request.send();
            UserInput.userClient.refreshPage();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(Ui.window(), "Couldn't reach the server.", "The Wall", JOptionPane.ERROR_MESSAGE);
        }
        createProfileGUIFor(username);
    }

    private static JComponent profileView(Profile p, JComponent actions, JComponent back) {
        JPanel body = Ui.stack(16);
        if (back != null) {
            JPanel backRow = Ui.row(0);
            backRow.add(back);
            body.add(backRow);
        }

        // header card: avatar, name, @username and age, with the actions on the right
        JPanel header = Ui.card(new BorderLayout(18, 0));
        header.add(Ui.avatar(p, 76), BorderLayout.WEST);
        JPanel who = Ui.stack(4);
        nameLabel = Ui.label(p.getName(), Font.BOLD, 24, Ui.TEXT);
        usernameLabel = Ui.muted("@" + p.getUsername());
        ageLabel = Ui.muted(p.getAge() + " years old");
        titleLabel = nameLabel;
        who.add(nameLabel);
        who.add(usernameLabel);
        who.add(ageLabel);
        header.add(centeredLeft(who), BorderLayout.CENTER);
        JPanel actionsHolder = new JPanel(new GridBagLayout());
        actionsHolder.setOpaque(false);
        actionsHolder.add(actions);
        header.add(actionsHolder, BorderLayout.EAST);
        body.add(header);

        JPanel columns = new JPanel(new GridLayout(1, 2, 16, 0));
        columns.setOpaque(false);

        // left: about and interests
        JPanel about = Ui.card(new BorderLayout());
        JPanel aboutStack = Ui.stack(10);
        aboutMeLabel = Ui.section("About");
        aboutStack.add(aboutMeLabel);
        aboutStack.add(Ui.paragraph(p.getAboutMe()));
        aboutStack.add(Box.createVerticalStrut(6));
        likesInterestsLabel = Ui.section("Interests");
        aboutStack.add(likesInterestsLabel);
        JPanel chips = new JPanel(new WrapLayout(FlowLayout.LEFT, 6, 6));
        chips.setOpaque(false);
        if (p.getInterests() == null || p.getInterests().isEmpty()) {
            chips.add(Ui.muted("None listed"));
        } else {
            for (String interest : p.getInterests()) {
                if (!interest.isBlank()) chips.add(Ui.chip(interest.trim()));
            }
        }
        aboutStack.add(chips);
        about.add(aboutStack, BorderLayout.NORTH);
        columns.add(about);

        // right: contact and friends
        JPanel details = Ui.card(new BorderLayout());
        JPanel detailStack = Ui.stack(10);
        detailStack.add(Ui.section("Contact"));
        emailLabel = Ui.label(p.getEmail(), Font.PLAIN, 14, Ui.TEXT);
        websiteLabel = Ui.label(p.getWebsite(), Font.PLAIN, 14, Ui.ACCENT);
        detailStack.add(detailRow("Email", emailLabel));
        detailStack.add(detailRow("Website", websiteLabel));
        detailStack.add(Box.createVerticalStrut(6));
        int count = p.getFriendsList().getFriends().size();
        friendsLabel = Ui.section("Friends · " + count);
        detailStack.add(friendsLabel);
        if (count == 0) {
            detailStack.add(Ui.muted("No friends yet."));
        } else {
            for (Profile f : p.getFriendsList().getFriends()) {
                detailStack.add(friendLink(f));
            }
        }
        details.add(detailStack, BorderLayout.NORTH);
        columns.add(details);

        body.add(columns);
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(body, BorderLayout.NORTH);
        return top;
    }

    /** Vertically centered, left-aligned. */
    static JComponent centeredLeft(JComponent c) {
        JPanel holder = new JPanel(new GridBagLayout());
        holder.setOpaque(false);
        holder.add(c);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(holder, BorderLayout.WEST);
        return wrap;
    }

    private static JComponent detailRow(String name, JLabel value) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        JLabel n = Ui.muted(name);
        n.setPreferredSize(new Dimension(64, n.getPreferredSize().height));
        row.add(n, BorderLayout.WEST);
        row.add(value, BorderLayout.CENTER);
        return row;
    }

    /** A friend in the list; click to open their profile (or your own). */
    private static JComponent friendLink(Profile f) {
        JPanel row = Ui.personRow(f, null);
        row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        row.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (UserClient.profile != null && f.getUsername().equals(UserClient.profile.getUsername())) {
                    createProfileGUI();
                } else {
                    createProfileGUIFor(f.getUsername());
                }
            }
        });
        return row;
    }

    //A getter for GUIProfile
    public static Profile getGUIProfile() {
        return GUIProfile;
    }


    @Override
    public void actionPerformed(ActionEvent e) {

    }
}
