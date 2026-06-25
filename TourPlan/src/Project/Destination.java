package Project;

public class Destination {

    int id;
    String name;
    double rating;

    Destination left, right;

    public Destination(int id, String name, double rating) {

        this.id = id;
        this.name = name;
        this.rating = rating;
    }
}
