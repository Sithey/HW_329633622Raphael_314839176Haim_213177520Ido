package exe3KnockKnock.client;

public class Client {

    private  String username, password, academicStatus;
    private int yearAtRuppin;

    public Client(String username, String password, String academicStatus, int yearAtRuppin){
        this.username = username;
        this.password = password;
        this.academicStatus = academicStatus;
        this.yearAtRuppin = yearAtRuppin;
    }

    public int getYearAtRuppin() {
        return yearAtRuppin;
    }

    public void setYearAtRuppin(int yearAtRuppin) {
        this.yearAtRuppin = yearAtRuppin;
    }

    public String getAcademicStatus() {
        return academicStatus;
    }

    public String getPassword() {
        return password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Client && ((Client) obj).username.equals(username);
    }

    @Override
    public int hashCode() {
        return username.hashCode();
    }
}
