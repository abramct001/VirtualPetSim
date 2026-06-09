// Dog is a subclass of Pet
// It inherits all fields and methods from Pet, and adds its own sound and art
public class Dog extends Pet {

    // Constructor for a brand new dog — passes the name up to the Pet constructor
    Dog(String name) {
        super(name);    // calls Pet(String name), which sets all stats to 70
    }

    // Constructor for loading a saved dog from a file
    // Passes all values up to the Pet constructor that accepts saved stats
    Dog(String name, int hunger, int energy, int happiness, int hygiene) {
        super(name, hunger, energy, happiness, hygiene);    // calls the Pet loading constructor
    }

    // makeSound() returns the sound a dog makes
    // This overrides the abstract method declared in Pet
    String makeSound() {
        return name + " says: Woof! Woof!";     // uses the inherited name field from Pet
    }

    // getType() returns "Dog" so we know what kind of pet this is
    // Used when saving to file and when displaying the pet type label
    String getType() {
        return "Dog";   // returns the type name as a String
    }

    // getAsciiArt() returns a multi-line String that draws a dog using text characters
    String getAsciiArt() {
        return
            "  ^---^    \n" +
            " ( o  o )  \n" +  
            "  |  V  |  \n" +  
            " /|     |\\ \n" +  
            "  |_| |_|  ";    
    }

}
