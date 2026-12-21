package exe3KnockKnock.client;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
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
        if (clientState.size() % 3 == 0){
            try {
                writeBackup();
            }catch (UncheckedIOException e){
                clientState.removeLast();
                throw e;
            }

        }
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

    public synchronized void writeBackup(){
        try {
            Path folder = Files.createDirectories(Path.of("backups"));
            Path file = Files.createTempFile(folder, "backup_" + new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(System.currentTimeMillis()) + "_",".csv");

            try (BufferedWriter writer = Files.newBufferedWriter(file)) {
                writer.write("username,password,academicStatus,yearsAtRuppin");
                writer.newLine();

                for (Client client : clientState) {
                    writer.write(client.getUsername() + ","
                            + client.getPassword() + ","
                            + client.getAcademicStatus() + ","
                            + client.getYearAtRuppin());
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
