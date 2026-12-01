package model;

public class User {
    private final int id;
    private final String name;
    private final String division;

    public User(int id, String name) {
        this(id, name, "Admin");
    }

    public User(int id, String name, String division) {
        this.id = id; 
        this.name = name;
        this.division = division;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDivision() {
        return division;
    }
}
