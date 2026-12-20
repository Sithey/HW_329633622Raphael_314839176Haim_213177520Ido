package exe3KnockKnock.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClientRegistry {

    private final List<Client> clientState = new ArrayList<>();

    public synchronized boolean isUsernameTaken(String username){
        for (Client client : clientState){
            if (client.getUsername().equals(username)){
                return true;
            }
        }

        return false;
    }

    public synchronized boolean setUsername(Client client, String username){
        if (isUsernameTaken(username)){
            return false;
        }
        client.setUsername(username);
        return true;
    }

    public synchronized void setPassword(Client client, String password){
        client.setPassword(password);
    }

    public synchronized void setYearAtRuppin(Client client, int yearAtRuppin) {
        client.setYearAtRuppin(yearAtRuppin);
    }

    public synchronized boolean register(Client candidate){
        if (clientState.contains(candidate)){
            return false;
        }
        clientState.add(candidate);
        return true;
    }

    public synchronized Optional<Client> authenticate(String username, String password){
        for (Client client : clientState){
            if (client.getUsername().equals(username) && client.getPassword().equals(password)){
                return Optional.of(client);
            }
        }
        return Optional.empty();
    }
}
