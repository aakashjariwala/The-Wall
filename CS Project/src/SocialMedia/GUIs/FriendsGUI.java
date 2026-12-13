package SocialMedia.GUIs;

import SocialMedia.Profile;
import SocialMedia.ServerAndClient.UserClient;
import SocialMedia.UserInput;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.util.List;

/**
 * The Friends GUI.
 * Your friends, the requests waiting on you (accept or decline), and the requests you've sent (cancel).
 *
 * @author Aakash Jariwala
 * @version 12/5/2020, remastered 2026 (a button on each request instead of one per list,
 *          so the buttons can't act on the wrong person or on an empty list)
 */
public class FriendsGUI extends JFrame implements ActionListener {
    public static List<Profile> friendsList;
    public static List<Profile> incomingList;
    public static List<Profile> outgoingList;
    public static JLabel titleLabel;
    public static JLabel incomingLabel;
    public static JLabel outgoingLabel;

    private interface Request {
        void send(Profile p) throws IOException;
    }

    public static void createFriendsGUI() {
        friendsList = UserClient.profile.getFriendsList().getFriends();
        incomingList = UserClient.profile.getFriendsList().getIncomingFriendRequests();
        outgoingList = UserClient.profile.getFriendsList().getOutgoingFriendRequests();

        JPanel body = Ui.stack(16);
        JPanel head = Ui.stack(4);
        head.add(Ui.heading("Friends"));
        head.add(Ui.muted("Accept or decline requests, and cancel the ones you've sent."));
        body.add(head);

        JPanel columns = new JPanel(new GridLayout(1, 3, 16, 0));
        columns.setOpaque(false);

        titleLabel = Ui.section("Friends · " + friendsList.size());
        JPanel friends = column(titleLabel, friendsList.isEmpty() ? "No friends yet. Find people under People." : null);
        for (Profile p : friendsList) {
            JComponent row = Ui.personRow(p, null);
            clickable(row, p);
            friends.add(row);
        }
        columns.add(wrap(friends));

        incomingLabel = Ui.section("Requests · " + incomingList.size());
        JPanel incoming = column(incomingLabel, incomingList.isEmpty() ? "No requests waiting on you." : null);
        for (Profile p : incomingList) {
            JPanel item = Ui.stack(8);
            JComponent row = Ui.personRow(p, null);
            clickable(row, p);
            item.add(row);
            JPanel buttons = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 4)); // one above the other when it's narrow
            buttons.setOpaque(false);
            buttons.setBorder(new EmptyBorder(-4, 42, 0, 0));
            JButton accept = Ui.button("Accept", Ui.Kind.PRIMARY);
            accept.addActionListener(e -> act(p, UserInput.userClient::acceptFriend));
            JButton decline = Ui.button("Decline", Ui.Kind.SECONDARY);
            decline.addActionListener(e -> act(p, UserInput.userClient::cancelFriendRequest));
            buttons.add(accept);
            buttons.add(decline);
            item.add(buttons);
            incoming.add(item);
        }
        columns.add(wrap(incoming));

        outgoingLabel = Ui.section("Sent · " + outgoingList.size());
        JPanel outgoing = column(outgoingLabel, outgoingList.isEmpty() ? "You haven't sent any requests." : null);
        for (Profile p : outgoingList) {
            JPanel item = Ui.stack(8);
            JComponent row = Ui.personRow(p, null);
            clickable(row, p);
            item.add(row);
            JPanel buttons = Ui.row(8);
            buttons.setBorder(new EmptyBorder(0, 44, 0, 0));
            JButton cancel = Ui.button("Cancel request", Ui.Kind.SECONDARY);
            cancel.addActionListener(e -> act(p, UserInput.userClient::cancelFriendRequest));
            buttons.add(cancel);
            item.add(buttons);
            outgoing.add(item);
        }
        columns.add(wrap(outgoing));

        body.add(columns);
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(body, BorderLayout.NORTH);
        Ui.show("Friends", Ui.screen("friends", top));
    }

    private static JPanel column(JLabel title, String empty) {
        JPanel stack = Ui.stack(14);
        stack.add(title);
        if (empty != null) {
            JTextArea note = Ui.paragraph(empty);
            note.setForeground(Ui.MUTED);
            note.setFont(Ui.font(Font.PLAIN, 13));
            stack.add(note);
        }
        return stack;
    }

    private static JComponent wrap(JPanel stack) {
        JPanel card = Ui.card(new BorderLayout());
        card.add(stack, BorderLayout.NORTH);
        return card;
    }

    private static void clickable(JComponent row, Profile p) {
        row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        row.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                SocialProfileGUI.createProfileGUIFor(p.getUsername());
            }
        });
    }

    /** Sends the request for one person, then redraws from the server's answer. */
    private static void act(Profile p, Request request) {
        try {
            request.send(p);
            UserInput.userClient.refreshPage();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(Ui.window(), "Couldn't reach the server.", "The Wall", JOptionPane.ERROR_MESSAGE);
        }
        createFriendsGUI();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
    }
}
