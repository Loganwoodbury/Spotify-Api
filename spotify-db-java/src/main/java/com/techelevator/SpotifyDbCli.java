package com.techelevator;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

import javax.sql.DataSource;

import com.techelevator.dao.JdbcJokeDao;
import com.techelevator.dao.JdbcUserDao;
import com.techelevator.dao.JokeDao;
import com.techelevator.model.User;
import com.techelevator.dao.UserDao;
import com.techelevator.security.PasswordHasher;

import com.techelevator.service.JokeService;
import com.techelevator.service.SpotifyService;
import org.apache.commons.dbcp2.BasicDataSource;
import org.bouncycastle.util.encoders.Base64;
import se.michaelthelin.spotify.model_objects.specification.Artist;
import se.michaelthelin.spotify.model_objects.specification.Track;

public class SpotifyDbCli {

    private final UserDao userDao;
    private final JokeDao jokeDao;
    private final Scanner userInput;
    private final PasswordHasher passwordHasher;
    private User loggedInUser;

    public static void main(String[] args) {
        BasicDataSource dataSource = new BasicDataSource();
        dataSource.setUrl("jdbc:postgresql://localhost:5432/spotify_java");
        dataSource.setUsername("postgres");
        dataSource.setPassword("postgres1");

        SpotifyDbCli application = new SpotifyDbCli(dataSource);
        application.run();
    }

    /**
     * Set up the DAOs and scanner for the application
     *
     * @param datasource the connection information to the SQL database
     */
    public SpotifyDbCli(DataSource datasource) {
        passwordHasher = new PasswordHasher();
        userDao = new JdbcUserDao(datasource);
        jokeDao = new JdbcJokeDao(datasource);
        userInput = new Scanner(System.in);
    }

    /**
     * The main run loop.
     */
    public void run() {
        printGreeting();

        while (true) {
            printMenu();
            String option = askPrompt();

            if ("a".equalsIgnoreCase(option)) {
                addNewUser();
            } else if ("s".equalsIgnoreCase(option)) {
                if (isLoggedInUser()) {
                    showUsers();
                }
            } else if ("l".equalsIgnoreCase(option)) {
                loginUser();
            } else if ("t".equalsIgnoreCase(option)) {
                // write method to handle joke
                if (isLoggedInUser()) {
                    getAJoke();
                }
            } else if ("f".equalsIgnoreCase(option)) {
                // write method to handle find artist
                if (isLoggedInUser()) {
                    getSpotifyByArtist();
                }
            } else if ("q".equalsIgnoreCase(option)) {
                System.out.println("Thanks for using the Spotify CLI!");
                break;
            } else {
                System.out.println(option + " is not a valid option. Please select again.");
            }
        }
    }

    public void getSpotifyByArtist(){
        System.out.print("Enter an artist name: ");
        String artistName = userInput.nextLine();
        SpotifyService spotifyService = new SpotifyService();

        Artist artist = spotifyService.getArtist(artistName);
        System.out.println("Artist: " + artistName);
        System.out.println("Followers: " + artist.getFollowers().getTotal());

        Track[] tracks = spotifyService.getArtistTracks(artist.getId());
        for (int i = 0; i < tracks.length; i++){
            System.out.println(i + 1 + ". " + tracks[i].getName());
        }
        System.out.println("\n\n");
    }

    public void getAJoke(){
        JokeService jokeService = new JokeService();

        String joke = jokeService.getDadJoke();
        System.out.println(joke);
        System.out.print("Want to save to your favorites? (y/n): ");
        String choice = userInput.nextLine();
        if (choice.toLowerCase().startsWith("y")){
            jokeDao.insertJoke(loggedInUser.getUserId(), joke);
        }
    }


    /**
     * Take a username and password from the user and check it against
     * the DAO via the isUsernameAndPasswordValid() method.
     * If the method returns false it means the username/password aren't valid.
     * You don't know what's specifically wrong about the login, just that the combined
     * username & password aren't valid. You don't want to give an attacker any information about
     * what they got right or what they got wrong when trying this. Information
     * like that is gold to an attacker because then they know what they're
     * getting right and what they're getting wrong.
     */
    private void loginUser() {
        System.out.println("Log into the system");
        System.out.print("Username: ");
        System.out.flush();
        String username = userInput.nextLine();
        System.out.print("Password: ");
        System.out.flush();
        String password = userInput.nextLine();

        if (isUsernameAndPasswordValid(username, password)) {
            loggedInUser = userDao.getUserByUsername(username);
            System.out.println("Welcome " + username + "!");
            System.out.println();
        } else {
            System.out.println("That login is not valid, please try again.");
            System.out.println();
        }
    }

    private boolean isLoggedInUser() {
        if (loggedInUser == null) {
            System.out.println("Sorry. Only logged in users can see other users.");
            System.out.println("Press enter to continue...");
            System.out.flush();
            userInput.nextLine();
            return false;
        }
        return true;
    }
    /**
     * Check the username and password are valid.
     *
     * @param username the supplied username to validate
     * @param password the supplied password to validate
     * @return true is username and password are valid and correct
     */
    private boolean isUsernameAndPasswordValid(String username, String password) {
        Map<String, String> passwordAndSalt = userDao.getPasswordAndSaltByUsername(username);
        String storedSalt = passwordAndSalt.get("salt");
        String storedPassword = passwordAndSalt.get("password");
        String hashedPassword = passwordHasher.computeHash(password, Base64.decode(storedSalt));
        return storedPassword.equals(hashedPassword);
    }

    /**
     * Add a new user to the system. Anyone can register a new account like
     * this. It calls createUser() in the DAO to save it to the data store.
     */
    private void addNewUser() {
        System.out.println("Enter the following information for a new user: ");
        System.out.print("Username: ");
        System.out.flush();
        String username = userInput.nextLine();
        System.out.print("Password: ");
        System.out.flush();
        String password = userInput.nextLine();

        // generate hashed password and salt
        byte[] salt = passwordHasher.generateRandomSalt();
        String hashedPassword = passwordHasher.computeHash(password, salt);
        String saltString = new String(Base64.encode(salt));

        User user = userDao.createUser(username, hashedPassword, saltString);
        System.out.println("User " + user.getUsername() + " added with ID " + user.getUserId() + "!");
        System.out.println();
    }

    /**
     * Show all the users that are in the data store. You can't show passwords
     * because you don't have them! Passwords in the data store are hashed and
     * you can see that by opening up a SQL client like pgAdmin or DbVisualizer
     * and looking at what's stored in the `users` table.
     *
     * Only allow access to this to logged-in users. If a user isn't logged
     * in, give them a message and leave. Having an `if` statement like this
     * at the top of the method is a common way of handling authorization checks.
     */
    private void showUsers() {
        if (loggedInUser == null) {
            System.out.println("Sorry. Only logged in users can see other users.");
            System.out.println("Press enter to continue...");
            System.out.flush();
            userInput.nextLine();
            return;
        }

        List<User> users = userDao.getUsers();
        System.out.println("Users currently in the system are: ");
        for (User user : users) {
            System.out.println(user.getUserId() + ". " + user.getUsername());
        }
        System.out.println();
        System.out.println("Press enter to continue...");
        System.out.flush();
        userInput.nextLine();
        System.out.println();
    }

    private void printMenu() {
        System.out.println("(A)dd a new User");
        System.out.println("(S)how all users");
        System.out.println("(L)og in");
        System.out.println("(T)ell a joke");
        System.out.println("(F)ind an artist");
        System.out.println("(Q)uit");
        System.out.println();
    }


    private String askPrompt() {
        String name;
        if (loggedInUser == null) {
            name = "Unauthenticated User";
        } else {
            name = loggedInUser.getUsername();
        }

        System.out.println("Welcome " + name + "!");
        System.out.print("What would you like to do today? ");
        System.out.flush();
        String selection;
        try {
            selection = userInput.nextLine();
        } catch (Exception ex) {
            selection = "*";
        }
        return selection;
    }

    private void printGreeting() {
        System.out.println("Welcome to the User Manager Application!");
        System.out.println();
    }
}
