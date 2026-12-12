import java.io.IOException;

public class AdminClass extends Person {
    private final AccountFacade facade = new AccountFacade();

    public AdminClass(String name, String password, String phoneNum, String address) {
        super(name, password, phoneNum, address);
    }

    @Override
    public String readType() {
        return "Admin";
    }

    //Actions/ability (Admin)
    public void banAccount(String[] account, String reason) throws IOException {
        facade.ban(account, reason, getName());
    }
    public void unbanAccount(String[] account) throws IOException {
        facade.unban(account, getName());
    }
    public void removeAccount(String[] account, String reason) throws IOException {
        facade.remove(account, reason, getName());
    }
}