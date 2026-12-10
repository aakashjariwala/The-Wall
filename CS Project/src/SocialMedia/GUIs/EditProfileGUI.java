package SocialMedia.GUIs;

import SocialMedia.Profile;
import SocialMedia.ServerAndClient.UserClient;
import SocialMedia.UserInput;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.stream.Collectors;
import java.io.*;

/**
 * Edit Profile: one form with every field you can change, plus deleting the account.
 * Opened from Edit profile on your own profile.
 *
 * @author Paul Gherghetta
 * @version 12/6/2020, remastered 2026 (a form instead of a pop-up per field; every change now reaches the server)
 */
public class EditProfileGUI extends JFrame implements ActionListener {
    public static JLabel editProfileInstructions;
    public static JButton nameButton;
    public static JButton emailButton;
    public static JButton websiteButton;
    public static JButton likesInterestsButton;
    public static JButton passwordButton;
    public static JButton aboutMeButton;
    public static JButton doneButton;

    public static void createEditProfileGUI() {
        Profile me = UserClient.profile;

        JTextField name = Ui.field(new JTextField(me.getName()));
        JTextField email = Ui.field(new JTextField(me.getEmail()));
        JTextField website = Ui.field(new JTextField(me.getWebsite()));
        JTextField interests = Ui.field(new JTextField(me.getInterests() == null ? "" : String.join(", ", me.getInterests())));
        JTextArea aboutMe = Ui.textArea(new JTextArea(me.getAboutMe()), 4);
        JPasswordField password = Ui.field(new JPasswordField());
        JPasswordField confirm = Ui.field(new JPasswordField());
        JLabel status = Ui.status();

        JPanel body = Ui.stack(18);
        JPanel head = Ui.stack(4);
        head.add(Ui.heading("Edit profile"));
        editProfileInstructions = Ui.muted("Your username (@" + me.getUsername() + ") and age can't be changed.");
        head.add(editProfileInstructions);
        body.add(head);

        JPanel card = Ui.card(new BorderLayout());
        JPanel form = Ui.stack(14);
        form.add(pair(Ui.labeled("Full name", name), Ui.labeled("Email", email)));
        form.add(pair(Ui.labeled("Website", website), Ui.labeled("Interests (separated by commas)", interests)));
        form.add(Ui.labeled("About me", aboutMe));
        form.add(pair(Ui.labeled("New password", password), Ui.labeled("Confirm new password", confirm)));
        form.add(Ui.muted("Leave the password fields empty to keep your current password."));
        form.add(status);

        JPanel actions = Ui.row(10);
        doneButton = Ui.button("Save changes", Ui.Kind.PRIMARY);
        JButton cancel = Ui.button("Cancel", Ui.Kind.SECONDARY);
        cancel.addActionListener(e -> SocialProfileGUI.createProfileGUI());
        doneButton.addActionListener(e -> {
            String newPassword = String.valueOf(password.getPassword());
            if (name.getText().isBlank() || email.getText().isBlank() || website.getText().isBlank()
                    || interests.getText().isBlank() || aboutMe.getText().isBlank()) {
                Ui.error(status, "Fill in every field.");
                return;
            }
            if (!email.getText().trim().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
                Ui.error(status, "That email doesn't look right.");
                return;
            }
            if (!website.getText().contains(".")) {
                Ui.error(status, "That website doesn't look right (e.g. yourname.com).");
                return;
            }
            if (!newPassword.isEmpty() && !newPassword.equals(String.valueOf(confirm.getPassword()))) {
                Ui.error(status, "The new passwords don't match.");
                return;
            }
            Profile profile = UserClient.profile;
            profile.setName(name.getText().trim());
            profile.setEmail(email.getText().trim());
            profile.setWebsite(website.getText().trim());
            profile.setInterests(Arrays.stream(interests.getText().split(","))
                    .map(String::trim).filter(s -> !s.isEmpty())
                    .collect(Collectors.toCollection(ArrayList::new)));
            profile.setAboutMe(aboutMe.getText().trim());
            if (!newPassword.isEmpty()) profile.setRawPassword(newPassword);
            try {
                UserInput.userClient.updateAccount(profile);
                UserInput.userClient.refreshPage();
            } catch (IOException ex) {
                Ui.error(status, "Couldn't reach the server, so nothing was saved.");
                return;
            }
            SocialProfileGUI.createProfileGUI();
        });
        actions.add(doneButton);
        actions.add(cancel);
        form.add(actions);
        card.add(form);
        body.add(card);

        // deleting the account, kept apart from the form
        JPanel danger = Ui.card(new BorderLayout(16, 0));
        JPanel text = Ui.stack(4);
        text.add(Ui.label("Delete account", Font.BOLD, 14, Ui.TEXT));
        text.add(Ui.muted("Removes your profile and takes you off everyone's friends list."));
        danger.add(text, BorderLayout.CENTER);
        JButton deleteButton = Ui.button("Delete account", Ui.Kind.DANGER);
        deleteButton.addActionListener((ActionEvent event) -> {
            int answer = JOptionPane.showConfirmDialog(Ui.window(),
                    "Delete @" + me.getUsername() + "? This can't be undone.", "Delete account",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
            if (answer != JOptionPane.OK_OPTION) return;
            try {
                UserInput.userClient.deleteAccount(UserClient.profile);
            } catch (IOException e) {
                e.printStackTrace();
            }
            UserInput.makeLoginScreenVisible();
        });
        JPanel holder = new JPanel(new GridBagLayout());
        holder.setOpaque(false);
        holder.add(deleteButton);
        danger.add(holder, BorderLayout.EAST);
        body.add(danger);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(body, BorderLayout.NORTH);
        Ui.show("Edit profile", Ui.screen("profile", top));
        Ui.window().getRootPane().setDefaultButton(null);
        name.requestFocusInWindow();
    }

    private static JPanel pair(JComponent a, JComponent b) {
        JPanel p = new JPanel(new GridLayout(1, 2, 14, 0));
        p.setOpaque(false);
        p.add(a);
        p.add(b);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, p.getPreferredSize().height));
        return p;
    }

    @Override
    public void actionPerformed(ActionEvent e) {

    }
}
