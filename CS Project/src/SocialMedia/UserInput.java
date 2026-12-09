package SocialMedia;

import SocialMedia.GUIs.SocialProfileGUI;
import SocialMedia.GUIs.Ui;
import SocialMedia.ServerAndClient.SettingsAndConstants;
import SocialMedia.ServerAndClient.UserClient;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * The client's entry point: the sign-in and create-account screens.
 *
 * @author Paul Gherghetta
 * @version 12/6/2020, remastered 2026 (one window, inline errors, no files written by the client)
 */

public class UserInput extends JFrame implements ActionListener {
    public static File UsernamesList;
    public static UserClient userClient;
    public static ArrayList<String> listOfUsernames = new ArrayList<>();
    public static JFrame welcomeFrame;
    public static Profile currentUserProfile;
    public static JTextField username;
    public static JPasswordField password;
    public static JTextField usernameTextField;
    public static JPasswordField passwordTextField;
    public static JTextField nameTextField;
    public static JTextField ageTextField;
    public static JTextField emailTextField;
    public static JTextField websiteTextField;
    public static JTextField likesInterestsTextField;
    public static JTextArea aboutMeTextArea;
    public static JPasswordField confirmPasswordTextField;
    public static JFrame createAccountFrame;
    //An array that holds the username and password to be sent
    //to the SocialProfile GUI.
    public static String[] usernameAndPassword;
    //Components
    public JButton signInButton;
    private static JLabel loginStatus;
    private static JLabel createStatus;

    public static void main(String[] args) {
        Ui.install();
        userClient = new UserClient();
        if (!userClient.isConnected()) {
            JOptionPane.showMessageDialog(null,
                    "Can't reach The Wall's server at " + SettingsAndConstants.SERVER_HOST + ":"
                            + SettingsAndConstants.SERVER_PORT + ".\nStart it first: "
                            + "java -cp build SocialMedia.ServerAndClient.CentralServer",
                    "The Wall", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        try {
            userClient.refreshPageNoLogin();
        } catch (IOException e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(UserInput::createWelcomeScreen);
    }

    public static void createWelcomeScreen() {
        welcomeFrame = Ui.window();

        JPanel card = Ui.card(new BorderLayout());
        card.setBorder(new EmptyBorder(32, 32, 28, 32));
        JPanel form = Ui.stack(14);

        JPanel brand = Ui.row(12);
        brand.add(Ui.logo(40));
        brand.add(Ui.label("The Wall", Font.BOLD, 26, Ui.TEXT));
        form.add(brand);
        form.add(Ui.muted("Sign in to see your profile and your friends."));

        username = Ui.field(new JTextField(18));
        password = Ui.field(new JPasswordField(18));
        form.add(Ui.labeled("Username", username));
        form.add(Ui.labeled("Password", password));

        loginStatus = Ui.status();
        form.add(loginStatus);

        JButton signInButton = Ui.button("Sign in", Ui.Kind.PRIMARY);
        signInButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        signInButton.addActionListener(e -> {
            try {
                validateLoginCredentials();
            } catch (IOException ioException) {
                Ui.error(loginStatus, "Couldn't reach the server.");
            }
        });
        form.add(signInButton);

        JPanel create = Ui.row(4);
        create.add(Ui.muted("New here?"));
        JButton createAccountButton = Ui.button("Create an account", Ui.Kind.GHOST);
        createAccountButton.setForeground(Ui.ACCENT);
        createAccountButton.addActionListener(e -> createAccount());
        create.add(createAccountButton);
        form.add(create);

        card.add(form);
        card.setPreferredSize(new Dimension(400, card.getPreferredSize().height));

        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(Ui.BG);
        center.add(card);
        Ui.show("Sign in", center);
        welcomeFrame.getRootPane().setDefaultButton(signInButton);
        username.requestFocusInWindow();
    }

    //A method to check if the username and password are valid
    //Invoked when the sign in button is clicked
    public static void validateLoginCredentials() throws IOException {
        String user = username.getText().trim();
        String pass = String.valueOf(password.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            Ui.error(loginStatus, "Enter your username and password.");
            return;
        }
        if (userClient.isAlive()) {
            userClient.interrupt();
            userClient = new UserClient();
        }
        if (!userClient.login(user, pass)) {
            Ui.error(loginStatus, "That username and password don't match an account.");
            return;
        }
        usernameAndPassword = new String[] {user, pass};
        currentUserProfile = UserClient.profile;
        // Keeps the profile list fresh in the background while the user is signed in.
        userClient.start();
        SocialProfileGUI.createProfileGUI();
    }

    // Shows the create-account form when the user clicks "Create an account"
    public static void createAccount() {
        createAccountFrame = Ui.window();
        usernameTextField = Ui.field(new JTextField());
        passwordTextField = Ui.field(new JPasswordField());
        confirmPasswordTextField = Ui.field(new JPasswordField());
        nameTextField = Ui.field(new JTextField());
        ageTextField = Ui.field(new JTextField());
        emailTextField = Ui.field(new JTextField());
        websiteTextField = Ui.field(new JTextField());
        likesInterestsTextField = Ui.field(new JTextField());
        aboutMeTextArea = Ui.textArea(new JTextArea(), 4);

        JPanel body = Ui.stack(18);
        JPanel head = Ui.stack(6);
        JPanel brand = Ui.row(10);
        brand.add(Ui.logo(28));
        brand.add(Ui.label("The Wall", Font.BOLD, 16, Ui.TEXT));
        head.add(brand);
        head.add(Box.createVerticalStrut(8));
        head.add(Ui.heading("Create an account"));
        head.add(Ui.muted("Everyone on the server can see your profile, except your password."));
        body.add(head);

        JPanel card = Ui.card(new BorderLayout());
        JPanel form = Ui.stack(14);
        form.add(pair(Ui.labeled("Username", usernameTextField), Ui.labeled("Full name", nameTextField)));
        form.add(pair(Ui.labeled("Password", passwordTextField), Ui.labeled("Confirm password", confirmPasswordTextField)));
        form.add(pair(Ui.labeled("Email", emailTextField), Ui.labeled("Age", ageTextField)));
        form.add(pair(Ui.labeled("Website", websiteTextField),
                Ui.labeled("Interests (separated by commas)", likesInterestsTextField)));
        form.add(Ui.labeled("About me", aboutMeTextArea));
        createStatus = Ui.status();
        form.add(createStatus);

        JPanel actions = Ui.row(10);
        JButton confirmButton = Ui.button("Create account", Ui.Kind.PRIMARY);
        JButton back = Ui.button("Back to sign in", Ui.Kind.SECONDARY);
        back.addActionListener(e -> createWelcomeScreen());
        confirmButton.addActionListener(e -> {
            switch (performCreateAccountConfirmButtonAction()) {
                case 1:
                    Ui.error(createStatus, "Fill in every field.");
                    break;
                case 2:
                    Ui.error(createStatus, "The passwords don't match.");
                    break;
                case 4:
                    Ui.error(createStatus, "That email doesn't look right.");
                    break;
                case 5:
                    Ui.error(createStatus, "That website doesn't look right (e.g. yourname.com).");
                    break;
                case 6:
                    Ui.error(createStatus, "That username is taken. Pick another one.");
                    break;
                case 7:
                    Ui.error(createStatus, "Age has to be a whole number.");
                    break;
                case 0:
                    String created = usernameTextField.getText().trim();
                    createWelcomeScreen();
                    username.setText(created);
                    Ui.success(loginStatus, "Account created. Sign in with your new password.");
                    password.requestFocusInWindow();
                    break;
                default:
                    Ui.error(createStatus, "Couldn't create the account.");
            }
        });
        actions.add(confirmButton);
        actions.add(back);
        form.add(actions);
        card.add(form);
        body.add(card);

        JPanel narrow = new JPanel(new BorderLayout());
        narrow.setOpaque(false);
        body.setMaximumSize(new Dimension(720, Integer.MAX_VALUE));
        narrow.add(body, BorderLayout.NORTH);
        Ui.show("Create an account", Ui.screen(null, narrow));
        createAccountFrame.getRootPane().setDefaultButton(confirmButton);
        usernameTextField.requestFocusInWindow();
    }

    private static JPanel pair(JComponent a, JComponent b) {
        JPanel p = new JPanel(new GridLayout(1, 2, 14, 0));
        p.setOpaque(false);
        p.add(a);
        p.add(b);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, p.getPreferredSize().height));
        return p;
    }

    /**
     * Checks the create-account form and sends the new profile to the server.
     * Returns 0 when the account was created, or the reason it wasn't:
     * 1 a blank field, 2 passwords differ, 4 bad email, 5 bad website, 6 username taken, 7 age isn't a number.
     */
    public static int performCreateAccountConfirmButtonAction() {
        String user = usernameTextField.getText().trim();
        String password1 = String.valueOf(passwordTextField.getPassword());
        String password2 = String.valueOf(confirmPasswordTextField.getPassword());
        if (user.isEmpty() || password1.isEmpty() || password2.isEmpty()
                || nameTextField.getText().isBlank() || ageTextField.getText().isBlank()
                || emailTextField.getText().isBlank() || websiteTextField.getText().isBlank()
                || likesInterestsTextField.getText().isBlank() || aboutMeTextArea.getText().isBlank()) {
            return 1;
        }
        if (!password1.equals(password2)) {
            return 2;
        }
        if (!emailTextField.getText().trim().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            return 4;
        }
        if (!websiteTextField.getText().contains(".")) {
            return 5;
        }
        int age;
        try {
            age = Integer.parseInt(ageTextField.getText().trim());
        } catch (NumberFormatException e) {
            return 7;
        }
        try {
            userClient.refreshPageNoLogin();
        } catch (IOException e) {
            e.printStackTrace();
        }
        for (Profile p : UserClient.profilesList) {
            if (p.getUsername().equalsIgnoreCase(user)) {
                return 6;
            }
        }
        ArrayList<String> interests = Arrays.stream(likesInterestsTextField.getText().split(","))
                .map(String::trim).filter(s -> !s.isEmpty())
                .collect(Collectors.toCollection(ArrayList::new));
        try {
            userClient.createAccount(nameTextField.getText().trim(), age, emailTextField.getText().trim(),
                    websiteTextField.getText().trim(), interests, new FriendsList(),
                    aboutMeTextArea.getText().trim(), user, password2);
            userClient.refreshPageNoLogin();
        } catch (IOException e) {
            e.printStackTrace();
            return -1;
        }
        listOfUsernames.add(user);
        return 0;
    }

    //A method to return the array with the login credentials entered.
    //It will be used in SocialProfileGUI.java
    public static String[] getUsernameAndPassword() {
        return usernameAndPassword;
    }

    /** Signs out: stops the background refresh, opens a fresh connection and shows the sign-in screen. */
    public static void makeLoginScreenVisible() {
        if (userClient != null && userClient.isAlive()) {
            userClient.interrupt();
            userClient = new UserClient();
        }
        UserClient.profile = null;
        currentUserProfile = null;
        usernameAndPassword = null;
        createWelcomeScreen();
    }

    public static Profile getUserProfile() {
        return currentUserProfile;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == signInButton) {
            try {
                validateLoginCredentials();
            } catch (IOException ioe) {
                Ui.error(loginStatus, "Couldn't reach the server.");
            }
        }
    }
}
