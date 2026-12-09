package SocialMedia.GUIs;

import SocialMedia.FriendsList;
import SocialMedia.Profile;
import SocialMedia.ServerAndClient.UserClient;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;


/**
 * People: everyone else on the server. Click someone to open their profile.
 *
 * @author Max Fuligni
 * @version 12/5/2020, remastered 2026 (click a person, shows where you stand with each one)
 */
public class UsersListGUI extends JFrame implements ActionListener {

    public static JLabel titleLabel;

    public static List<Profile> profilesList;

    public static void createUsersListGUI() {
        // everyone except the user who's looking
        List<Profile> profilesToShow = new ArrayList<>();
        for (Profile p : UserClient.profilesList) {
            if (!p.getUsername().equalsIgnoreCase(UserClient.profile.getUsername())) {
                profilesToShow.add(p);
            }
        }
        profilesToShow.sort(Comparator.comparing(p -> p.getName() == null ? p.getUsername() : p.getName(),
                String.CASE_INSENSITIVE_ORDER));
        profilesList = profilesToShow;

        JPanel body = Ui.stack(16);
        JPanel head = Ui.stack(4);
        titleLabel = Ui.heading("People");
        head.add(titleLabel);
        head.add(Ui.muted(profilesList.size() == 1 ? "1 other person is on the server."
                : profilesList.size() + " other people are on the server."));
        body.add(head);

        JPanel card = Ui.card(new BorderLayout());
        card.setBorder(new EmptyBorder(8, 8, 8, 8));
        JPanel rows = Ui.stack(0);
        if (profilesList.isEmpty()) {
            JLabel empty = Ui.muted("No one else has joined yet. Create a second account to try it out.");
            empty.setBorder(new EmptyBorder(16, 14, 16, 14));
            rows.add(empty);
        }
        FriendsList mine = UserClient.profile.getFriendsList();
        for (Profile p : profilesList) {
            rows.add(personRow(p, mine));
        }
        card.add(rows, BorderLayout.NORTH);
        body.add(card);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(body, BorderLayout.NORTH);
        Ui.show("People", Ui.screen("people", top));
    }

    private static JComponent personRow(Profile p, FriendsList mine) {
        String interests = p.getInterests() == null ? "" : String.join(", ", p.getInterests());
        JPanel row = new JPanel(new BorderLayout(12, 0)) {
            boolean hover;
            {
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                    @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                    @Override public void mouseClicked(MouseEvent e) { SocialProfileGUI.createProfileGUIFor(p.getUsername()); }
                });
            }
            @Override protected void paintComponent(Graphics g) {
                if (hover) {
                    Graphics2D g2 = Ui.smooth(g);
                    g2.setColor(Ui.SURFACE_2);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                    g2.dispose();
                }
            }
        };
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(10, 12, 10, 14));
        row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        row.add(Ui.personRow(p, interests), BorderLayout.CENTER);

        JLabel badge = null;
        if (mine.isFriendsWith(p)) badge = Ui.badge("Friend", Ui.SUCCESS);
        else if (mine.hasIncomingFriendRequest(p)) badge = Ui.badge("Wants to be friends", Ui.ACCENT);
        else if (mine.hasOutgoingFriendRequest(p)) badge = Ui.badge("Request sent", Ui.MUTED);
        if (badge != null) {
            JPanel holder = new JPanel(new GridBagLayout());
            holder.setOpaque(false);
            holder.add(badge);
            row.add(holder, BorderLayout.EAST);
        }
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }

    @Override
    public void actionPerformed(ActionEvent e) {

    }
}
