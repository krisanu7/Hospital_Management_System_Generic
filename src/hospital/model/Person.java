package hospital.model;

/** Common abstract parent for people managed by the hospital. */
public abstract class Person {
    private int id;
    private String name;
    private int age;
    private String phone;

    protected Person() {
    }

    protected Person(int id, String name, int age, String phone) {
        this.id = id;
        setName(name);
        setAge(age);
        setPhone(phone);
    }

    public int getId() {
         return id; 
        }
    public String getName() {
         return name; 
        }
    public int getAge() {
         return age; 
        }
    public String getPhone() {
         return phone; 
        }

    public void setName(String name) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Name cannot be blank.");
        this.name = name.trim();
    }

    public void setAge(int age) {
        if (age < 0 || age > 120)
            throw new IllegalArgumentException("Age must be between 0 and 120.");
        this.age = age;
    }

    public void setPhone(String phone) {
        if (phone == null || !phone.matches("\\d{10}"))
            throw new IllegalArgumentException("Phone must contain exactly 10 digits.");
        this.phone = phone;
    }

    public abstract String getRole();

    public String summary() {
        return getRole() + " | ID: " + id + " | Name: " + name
                + " | Age: " + age + " | Phone: " + phone;
    }
}
