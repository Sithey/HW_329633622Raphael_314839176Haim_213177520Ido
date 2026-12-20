package exe3KnockKnock.protocol;

public interface ConversationProtocol {

    String processInput(String input);

    default boolean isFinished() {
        return false;
    }

}
