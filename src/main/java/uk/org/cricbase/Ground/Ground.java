package uk.org.cricbase.Ground;



/**
 * @author Benjamin Foster
 */
public class Ground {
    private long id;
    private String name;
    private String city;
    
    public Ground() {
    }
    
    public Ground(String name, String city) {
        this.name = name;
        this.city = city;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }
    
    
}
