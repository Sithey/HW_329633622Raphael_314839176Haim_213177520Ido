package exe3KnockKnock.protocol;

import exe3KnockKnock.client.Client;
import exe3KnockKnock.client.ClientRegistry;

import java.io.UncheckedIOException;
import java.util.Optional;

public class RuppinRegistrationProtocol implements ConversationProtocol{

    private final ClientRegistry registry;

    private enum State {
        START, CHOOSE_MODE, REGISTER_USERNAME, LOGIN_USERNAME, UPDATE_INFORMATION,
        UPDATE_USERNAME, ENTER_NEW_USERNAME, UPDATE_PASSWORD, ENTER_NEW_PASSWORD,
        UPDATE_YEARS, ENTER_NEW_YEARS, FINISH
    }

    private State state = State.START;
    private String username = null, password = null, academicStatus;
    private int yearInRuppin = -1;
    private Client loggedInClient;
    public RuppinRegistrationProtocol(ClientRegistry registry){
        this.registry = registry;
    }

    @Override
    public String processInput(String input) {

        if (state == State.START){
            state = State.CHOOSE_MODE;
            return "Do you want to register ? (yes/no)";
        }

        if (state == State.CHOOSE_MODE){
            if (input.equals("yes")){
                state = State.REGISTER_USERNAME;
                return "Enter a username: ";
            }else if (input.equals("no")){
                state = State.LOGIN_USERNAME;
                return "Enter your username: ";
            }
        }

        if (state == State.REGISTER_USERNAME){
            if (username == null){
                if (registry.isUsernameTaken(input))
                    return "Name not OK. Username exists. Choose a different name: ";
                username = input;
                return "Enter a password: ";
            }
            if (password == null){
                if (!isStrongPassword(input)){
                    return "Your password need 9 characters 1 uppercase 1 lowercase and a digit: ";
                }
                password = input;
                return "What is your academic status: (student/teacher/other)";
            }

            if (academicStatus == null){
                if (!input.equalsIgnoreCase("student") && !input.equalsIgnoreCase("teacher") && !input.equalsIgnoreCase("other")){
                    return "please chose student/teacher/other";
                }
                academicStatus = input;

                return "How many year/s at Ruppin: ";
            }

            yearInRuppin = Integer.parseInt(input);

            Client client = new Client(username, password, academicStatus, yearInRuppin);
            try {
                if (registry.register(client)){
                    state = State.FINISH;
                    return "Registration complete.";
                }
            } catch (UncheckedIOException e){
                System.err.println("Backup failed: "  + e.getMessage());
                return "Backup failed, enter the number of years to retry: ";
            }

            username = null;
            password = null;
            academicStatus = null;
            yearInRuppin = -1;
            return "Name not OK. Username exists. Choose a different name:";
        }

        if (state == State.LOGIN_USERNAME){
            if (username == null){
                username = input;
                return "Enter a password: ";
            }
            password = input;
            Optional<Client> optional = registry.authenticate(username, password);

            if (optional.isEmpty()){
                username = null;
                password = null;
                return "Password or Username incorrect, please try again, what your username: ";
            }
            loggedInClient = optional.get();
            state = State.UPDATE_INFORMATION;

            synchronized (registry) {
                return "Welcome back, " + loggedInClient.getUsername() + ". "
                        + "Last time you defined yourself as " + loggedInClient.getAcademicStatus()
                        + " for " + loggedInClient.getYearAtRuppin() + " years. "
                        + "Do you want to update your information? (yes/no)";
            }
        }

        if (state == State.UPDATE_INFORMATION){
            if (input.equalsIgnoreCase("no")){
                state = State.FINISH;
                return "Bye.";
            }
            state = State.UPDATE_USERNAME;
            return "Do you want to change your username? (yes/no)";
        }

        if (state == State.UPDATE_USERNAME) {
            if (input.equalsIgnoreCase("yes")) {
                state = State.ENTER_NEW_USERNAME;
                return "Enter new username:";
            }
            state = State.UPDATE_PASSWORD;
            return "Do you want to change your password? (yes/no)";
        }

        if (state == State.ENTER_NEW_USERNAME) {
            if (!registry.setUsername(loggedInClient, input)) {
                return "Name not OK. Username exists. Choose a different name:";
            }
            state = State.UPDATE_PASSWORD;
            return "Username updated successfully. Do you want to change your password? (yes/no)";
        }

        if (state == State.UPDATE_PASSWORD) {
            if (input.equalsIgnoreCase("yes")) {
                state = State.ENTER_NEW_PASSWORD;
                return "Enter new password:";
            }
            state = State.UPDATE_YEARS;
            return "Do you want to update your years of study? (yes/no)";
        }

        if (state == State.ENTER_NEW_PASSWORD) {
            if (!isStrongPassword(input)) {
                return "Your password needs at least 9 characters, including an uppercase letter, a lowercase letter and a digit. Enter new password:";
            }
            registry.setPassword(loggedInClient, input);
            state = State.UPDATE_YEARS;
            return "Password updated successfully. Do you want to update your years of study? (yes/no)";
        }

        if (state == State.UPDATE_YEARS) {
            if (input.equalsIgnoreCase("yes")) {
                state = State.ENTER_NEW_YEARS;
                return "Enter number of years:";
            }
            state = State.FINISH;
            return "Thanks. Your information has been updated.";
        }

        if (state == State.ENTER_NEW_YEARS) {
            registry.setYearAtRuppin(loggedInClient, Integer.parseInt(input));
            state = State.FINISH;
            return "Years of study updated successfully. Thanks. Your information has been updated.";
        }

       state = State.START;
       return "An error occurred, the conversation will restart.";
    }

    @Override
    public boolean isFinished() {
        return state == State.FINISH;
    }

    private static boolean isStrongPassword(String password) {
        return password != null
                && password.codePointCount(0, password.length()) >= 9
                && password.codePoints().anyMatch(Character::isUpperCase)
                && password.codePoints().anyMatch(Character::isLowerCase)
                && password.codePoints().anyMatch(Character::isDigit);
    }


}
