import java.io.IOException;
//
// They only talk to this one class. It hides the steps behind simple methods
public class AccountFacade {

    // The result of a log in. If it failed, account is null and message says why
    public static class LogInResult {
        public final String[] account;   // role|name|password|phone|address
        public final String message;

        private LogInResult(String[] account, String message) {
            this.account = account;
            this.message = message;
        }

        public boolean isSuccess() {
            return account != null;
        }
    }

    // Log in =checks empty fields, username, password and if the account is banned
    public LogInResult logIn(String username, String password) {
        if (username.isEmpty() || password.isEmpty()) {
            return new LogInResult(null, "Please enter username and password");
        }
        String[] account = Files.findAccount(username);

        if (account == null) {
            return new LogInResult(null, "Username does not exist");
        }

        if (!account[2].equals(password)) {
            return new LogInResult(null, "Incorrect password");
        }

        try {
            if (Files.isBanned(account[0], account[1])) {
                return new LogInResult(null, "User banned. Reason: " + Files.getBanReason(account[1]));
            }
        } catch (IOException e) {
            return new LogInResult(null, "Could not check if the account is banned");
        }
        return new LogInResult(account, null);
    }

    // Sign up = returns null if the account was created, otherwise the error message to show
    public String signUp(String type, String username, String password, String confirmPass, String phone, String address) {
        phone = phone.trim();

        if (username.isEmpty()) {
            return "Please enter a username";
        }
        if (Files.findAccount(username) != null) {
            return "Username already exist";
        }
        if (phone.isEmpty()) {
            return "Please enter phone number";
        }
        // Philippine mobile number: 11 digits and starts with 09
        if (!phone.matches("09\\d{9}")) {
            return "Enter a valid Philippine mobile number (11 digits, starts with 09)";
        }
        if (Files.findPhoneNum(phone)) {
            return "Phone number already taken";
        }
        if (password.isEmpty()) {
            return "Please enter a password";
        }
        if (password.length() < 8) {
            return "Password must be at least 8 characters";
        }
        if (confirmPass.isEmpty()) {
            return "Confirm password";
        }
        if (!confirmPass.equals(password)) {
            return "Password do not match";
        }
        if (address.isEmpty()) {
            return "Enter your address";
        }

        Person p = PersonFactory.createPerson(type, username, password, phone, address);

        if (p == null) {
            return "Unknown account type";
        }

        Files.saveAccount(p);
        return null;
    }

    //Admin actions = each one does the action AND saves it in the history
    public void ban(String[] account, String reason, String admin) throws IOException {
        Files.banAccount(account[0], account, reason);
        Files.saveHistory("Banned", account[1], account[0], admin);
    }

    public void unban(String[] account, String admin) throws IOException {
        Files.unbanAccount(account[0], account[1]);
        Files.saveHistory("Unbanned", account[1], account[0], admin);
    }

    public void remove(String[] account, String reason, String admin) throws IOException {
        Files.removeAccount(account[0], account, reason);
        Files.saveHistory("Removed", account[1], account[0], admin);
    }
}
