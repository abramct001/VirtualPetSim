// Abstract class that represents a generic pet
// All pets (Dog, Cat) extend this class and inherit its fields and methods
public abstract class Pet {

    String name; // The pet's name, stored as a String
    int hunger; // Hunger level: 0 = starving, 100 = completely full
    int energy;  // Energy level: 0 = exhausted, 100 = fully rested
    int happiness;  // Happiness level: 0 = miserable, 100 = very happy
    int hygiene;  // Hygiene level: 0 = filthy, 100 = spotless clean

    // Constructor used when creating a brand new pet
    // Sets all stats to 70 as a reasonable starting point
    Pet(String n) {
        name = n;       // store the name passed in
        hunger = 70;       // start with 70% hunger
        energy = 70;       // start with 70% energy
        happiness = 70;    // start with 70% happiness
        hygiene = 70;      // start with 70% hygiene
    }

    // Constructor used when loading a saved pet from a file
    // Takes all five values as parameters instead of using defaults
    Pet(String name, int hunger, int energy, int happiness, int hygiene) {
        this.name = name;                   // store the loaded name
        this.hunger = clamp(hunger);        // clamp ensures value stays between 0 and 100
        this.energy = clamp(energy);        // clamp the loaded energy value
        this.happiness = clamp(happiness);  // clamp the loaded happiness value
        this.hygiene = clamp(hygiene);      // clamp the loaded hygiene value
    }

    // feed() increases the pet's hunger and slightly boosts happiness
    String feed() {
        if (hunger >= 95) {                         // check if the pet is already nearly full
            return name + " is already full!";      // return early with a message
        }
        hunger = clamp(hunger + 20);                // increase hunger by 20, clamped to max 100
        happiness = clamp(happiness + 5);           // feeding also makes the pet a little happier
        return name + " enjoyed the food!";         // return a success message
    }

    // sleep() increases the pet's energy but uses up some hunger
    String sleep() {
        if (energy >= 95) {                         // check if the pet is already well rested
            return name + " is not tired!";         // return early with a message
        }
        energy = clamp(energy + 30);                // sleeping restores 30 energy
        hunger = clamp(hunger - 10);                // sleeping makes the pet a little hungry
        return name + " feels rested!";             // return a success message
    }

    // play() increases happiness but uses up energy and hunger
    String play() {
        if (energy < 20) {                          // check if the pet has enough energy to play
            return name + " is too tired to play!"; // return early if energy is too low
        }
        happiness = clamp(happiness + 20);          // playing boosts happiness by 20
        energy = clamp(energy - 15);                // playing uses up 15 energy
        hunger = clamp(hunger - 10);                // playing makes the pet hungry
        return name + " had fun!";                  // return a success message
    }

    // clean() improves hygiene and slightly boosts happiness
    String clean() {
        if (hygiene >= 95) {                        // check if the pet is already clean
            return name + " is already clean!";     // return early with a message
        }
        hygiene = clamp(hygiene + 25);              // cleaning improves hygiene by 25
        happiness = clamp(happiness + 5);           // being clean makes the pet a little happier
        return name + " is clean now!";             // return a success message
    }

    // updateStats() is called every few seconds by the game timer
    // It slowly reduces all stats to simulate the pet needing care over time
    void updateStats() {
        hunger    = clamp(hunger    - 3);   // pet gets hungrier over time
        energy    = clamp(energy    - 2);   // pet gets tired over time
        happiness = clamp(happiness - 2);   // pet gets sadder over time
        hygiene   = clamp(hygiene   - 1);   // pet gets dirtier over time
    }

    // getMood() calculates the pet's overall mood based on the average of all four stats
    String getMood() {
        int avg = (hunger + energy + happiness + hygiene) / 4;  // calculate the average stat
        if (avg >= 80) return "Thriving :D";    // very high average means the pet is thriving
        if (avg >= 60) return "Happy :)";       // above 60 means the pet is happy
        if (avg >= 40) return "Okay :|";        // above 40 means the pet is just okay
        if (avg >= 20) return "Sad :(";         // above 20 means the pet is sad
        return "Miserable :'(";                 // anything below 20 means the pet is miserable
    }

    // Getter method: returns the pet's name
    String getName() { return name; }

    // Getter method: returns the pet's current hunger level
    int getHunger() { return hunger; }

    // Getter method: returns the pet's current energy level
    int getEnergy() { return energy; }

    // Getter method: returns the pet's current happiness level
    int getHappiness() { return happiness; }

    // Getter method: returns the pet's current hygiene level
    int getHygiene() { return hygiene; }

    // Abstract method: each subclass (Dog, Cat) must provide its own sound
    abstract String makeSound();

    // Abstract method: each subclass must return its type as a String (e.g. "Dog")
    abstract String getType();

    // Abstract method: each subclass must return its own ASCII art String
    abstract String getAsciiArt();

    // clamp() makes sure a value never goes below 0 or above 100
    int clamp(int value) {
        return Math.max(0, Math.min(100, value));   // Math.max and Math.min keep value in range
    }

    // toString() converts the pet's data into a comma-separated String for saving to a file
    // Format: type,name,hunger,energy,happiness,hygiene
    public String toString() {
        return getType() + "," + name + "," + hunger + "," + energy + "," + happiness + "," + hygiene;
    }

}
