// Cat is a subclass of Pet
// It inherits all fields and methods from Pet, and adds its own sound and art
public class Cat extends Pet {

    // Constructor for a brand new cat — passes the name up to the Pet constructor
    Cat(String name) {
        super(name);    // calls Pet(String name), which sets all stats to 70
    }

    // Constructor for loading a saved cat from a file
    // Passes all values up to the Pet constructor that accepts saved stats
    Cat(String name, int hunger, int energy, int happiness, int hygiene) {
        super(name, hunger, energy, happiness, hygiene);    // calls the Pet loading constructor
    }

    // makeSound() returns the sound a cat makes
    // This overrides the abstract method declared in Pet
    String makeSound() {
        return name + " says: Meow~";   // uses the inherited name field from Pet
    }

    // getType() returns "Cat" so we know what kind of pet this is
    // Used when saving to file and when displaying the pet type label
    String getType() {
        return "Cat";   // returns the type name as a String
    }

    // getAsciiArt() returns a multi-line String that draws a cat using text characters
    String getAsciiArt() {
        return
            " /\\_____/\\ \n" +
            "(  o   o  )\n" +   
            " =  w w  = \n" +   
            "  )     (  \n" +   
            " (_|___|_) ";      
    }

}
