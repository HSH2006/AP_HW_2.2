import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class Bank {
    private static ArrayList<String[]> users = new ArrayList<>();
    private static String[] loggedInUser = null;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        while (1 == 1) {
            System.out.print("\nvorodi: ");
            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("khoroj")) {
                System.out.println("khodafez!");
                break;
            }

            String[] parts = input.split(" ");
            String command = parts[0].toLowerCase();
            try {
                if (command.equals("register")) {
                    if (parts.length == 7)
                        register(parts[1], parts[2], parts[3] + " " + parts[4], parts[5], parts[6]);
                    else
                        System.out.println("Error: vorodi eshtebah.");
                }
                else if (command.equals("login")) {
                    if (parts.length == 3)
                        login(parts[1], parts[2]);
                    else
                        System.out.println("Error: vorodi eshtebah.");
                }
                else if (command.equals("show")) {
                    if (parts.length == 2 && parts[1].equalsIgnoreCase("balance"))
                        showBalance();
                    else
                        System.out.println("Error: vorodi eshtebah.");
                }
                else if (command.equals("deposit")) {
                    if (parts.length == 2)
                        deposit(Double.parseDouble(parts[1]));
                    else
                        System.out.println("Error: vorodi eshtebah.");
                }
                else if (command.equals("withdraw")) {
                    if (parts.length == 2)
                        withdraw(Double.parseDouble(parts[1]));
                    else
                        System.out.println("Error: vorodi eshtebah.");
                }
                else if (command.equals("transfer")) {
                    if (parts.length == 3)
                        transfer(parts[1], Double.parseDouble(parts[2]));
                    else
                        System.out.println("Error: vorodi eshtebah.");
                }
                else if (command.equals("logout"))
                    logout();

                else
                    System.out.println("Error: vorodi eshtebah.");
            } catch (NumberFormatException e) {
                System.out.println("Error: vorodi moshkel darad.");
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

    }

    private static void register(String username, String password, String fullName, String phoneNumber, String email) {
        for (String[] user : users)
            if (user[0].equals(username)) {
                System.out.println("Error: username vojod darad.");
                return;
            }

        if (!isValidPhoneNumber(phoneNumber)) {
            System.out.println("Error: phone number moshkel dare.");
            return;
        }

        if (!isValidEmail(email)) {
            System.out.println("Error: email moshkel dare.");
            return;
        }

        if (!isValidPassword(password)) {
            System.out.println("Error: password moshkel dare.");
            return;
        }
        Random random = new Random();
        String cardNumber;

        while (1 == 1) {
            cardNumber = "6037";
            for (int i = 0; i < 12; i++)
                cardNumber += random.nextInt(10);
            if (isCardNumberExists(cardNumber) == false)
                break;
        }

        String[] newUser = {username, password, fullName, phoneNumber, email, cardNumber, "0"};
        users.add(newUser);
        System.out.println("ba movafaghiat sakhte shod.");
        System.out.println("card number: " + cardNumber);
    }

    private static void login(String username, String password) {
        for (String[] user : users) {
            if (user[0].equals(username) && user[1].equals(password)) {
                loggedInUser = user;
                System.out.println("Login anjam shod.");
                return;
            }
        }
        System.out.println("Error: username ia password eshtebah ast.");
    }

    private static void showBalance() {
        if (isLoggedIn() == false) return;

        double balance = Double.parseDouble(loggedInUser[6]);
        System.out.println("balance alan: " + balance);
    }

    private static void deposit(double amount) {
        if (isLoggedIn() == false)
            return;
        if (amount <= 0) {
            System.out.println("Error: baid mosbat bashad.");
            return;
        }
        double currentBalance = Double.parseDouble(loggedInUser[6]);
        double newBalance = currentBalance + amount;
        loggedInUser[6] = String.valueOf(newBalance);
        System.out.println("anjam shod. balance alan: " + newBalance);
    }

    private static void withdraw(double amount) {
        if (!isLoggedIn()) return;
        if (amount <= 0) {
            System.out.println("Error: baid mosbatt bashe.");
            return;
        }
        double currentBalance = Double.parseDouble(loggedInUser[6]);
        if (currentBalance < amount) {
            System.out.println("Error: mojodi nadri.");
            return;
        }
        double newBalance = currentBalance - amount;
        loggedInUser[6] = String.valueOf(newBalance);
        System.out.println("anjam shod. mojodi alan: " + newBalance);
    }

    private static void transfer(String targetCardNumber, double amount) {
        if (isLoggedIn() == false)
            return;
        if (amount <= 0) {
            System.out.println("Error: baid mosbat bashe.");
            return;
        }
        String[] user2 = null;
        for (String[] user : users)
            if (user[5].equals(targetCardNumber)) {
                user2 = user;
                break;
            }

        if (user2 == null) {
            System.out.println("Error: card number irad darad.");
            return;
        }
        if (user2[5].equals(loggedInUser[5]) == true) {
            System.out.println("Error: be khodet nemitoni enteghal bedi.");
            return;
        }

        double currentBalance = Double.parseDouble(loggedInUser[6]);
        if (currentBalance < amount) {
            System.out.println("Error: mojodi nadri.");
            return;
        }
        double userNewBalance = currentBalance - amount;
        double user2Balance = Double.parseDouble(user2[6]);
        double user2NewBalance = user2Balance + amount;

        loggedInUser[6] = String.valueOf(userNewBalance);
        user2[6] = String.valueOf(user2NewBalance);

        System.out.println("enteghal ba mvafaghiat anjam shod.");
        System.out.println("balance driaft konnde alan: " + user2NewBalance);
    }

    private static void logout() {
        if (loggedInUser == null) {
            System.out.println("Error: loggin nashde asla.");
            return;
        }
        loggedInUser = null;
        System.out.println("Logout anjam shod.");
    }

    private static boolean isValidPhoneNumber(String phone) {
        if (phone.length() != 11)
            return false;
        if (phone.startsWith("09") == false)
            return false;
        for (int i = 0; i < phone.length(); i++)
            if (Character.isDigit(phone.charAt(i)) == false)
                return false;
        return true;
    }

    private static boolean isValidEmail(String email) {
        int atIndex = email.indexOf('@');
        if (atIndex == -1)
            return false;
        String part1 = email.substring(0, atIndex);
        String part2 = email.substring(atIndex + 1);
        if (part1.length() < 1 || part1.charAt(0) == '.')
            return false;
        if (part2.equals("aut.com") == false)
                return false;
        return true;
    }

    private static boolean isValidPassword(String password) {
        if (password.length() < 8)
            return false;
        boolean u = false;
        boolean l = false;
        boolean d = false;
        boolean s = false;

        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isUpperCase(c))
                u = true;
            else if (Character.isLowerCase(c))
                l = true;
            else if (Character.isDigit(c))
                d = true;
            else if (c == '@' || c == '!' || c == '&' || c == '$' || c == '؟')
                s = true;
        }
        if (u == false || l == false || d == false || s == false)
                return false;
        return true;
    }

    private static boolean isLoggedIn() {
        if (loggedInUser == null) {
            System.out.println("Error: baiad ebteda vard shavid.");
            return false;
        }
        return true;
    }

    private static boolean isCardNumberExists(String cardNumber) {
        for (String[] user : users)
            if (user[5].equals(cardNumber))
                return true;
        return false;
    }
}
