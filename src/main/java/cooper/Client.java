package cooper;

public class Client {
    private final String clientId;
    private final String name;
    private final String country;

    public Client(String clientId, String name, String country) {
        this.clientId = clientId;
        this.name = name;
        this.country = country;
    }

    public String getClientId() {
        return clientId;
    }

    public String getName() {
        return name;
    }

    public String getCountry() {
        return country;
    }

}
