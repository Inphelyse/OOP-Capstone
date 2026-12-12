public class PersonFactory {
    public static Person createPerson(String type, String username, String password, String phoneNum, String address) {
        switch (type){
            case "Seller":
                System.out.println("na");
                return new Seller(username,password,phoneNum,address);
            case "Customer":
                return new CustomerClass(username,password,phoneNum,address);
            case "Courier":
                return new Courier(username,password,phoneNum,address);
            case "Admin":
                return new AdminClass(username, password, phoneNum, address);
            default:
                System.out.println("error");
                return null;
        }
    }
}
