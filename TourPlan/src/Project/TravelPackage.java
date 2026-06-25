package Project;

public class TravelPackage {
    private String packageName;
    private String destination;
    private int days;
    private double price;
    private String packageType;
    private String includes;

    public TravelPackage(String packageName, String destination, int days, double price, String packageType,
            String includes) {
        this.packageName = packageName;
        this.destination = destination;
        this.days = days;
        this.price = price;
        this.packageType = packageType;
        this.includes = includes;
    }

    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public int getDays() {
        return days;
    }

    public void setDays(int days) {
        this.days = days;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getPackageType() {
        return packageType;
    }

    public void setPackageType(String packageType) {
        this.packageType = packageType;
    }

    public String getIncludes() {
        return includes;
    }

    public void setIncludes(String includes) {
        this.includes = includes;
    }
}
