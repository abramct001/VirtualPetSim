import java.io.*;   // imports BufferedReader, BufferedWriter, FileReader, FileWriter, File, IOException

// SaveManager handles all file reading and writing for the game
// It saves pet data to a text file and loads it back when needed
public class SaveManager {

    // The name of the file where pet data is stored
    private static final String SAVE_FILE = "pets_save.txt";

    // savePet() writes the pet's current data to the save file
    // If a pet with the same name already exists in the file, it is replaced
    public static void savePet(Pet pet) throws IOException {

        // Step 1: read every line currently in the save file into an array
        String[] existing = readAllLines();

        // Create a temporary array big enough to hold all existing lines plus one new one
        String[] filtered = new String[existing.length + 1];

        // count tracks how many lines we have kept so far
        int count = 0;

        // Loop through every existing line in the file
        for (int i = 0; i < existing.length; i++) {
            String[] parts = existing[i].split(",");    // split the line by commas into fields
            // parts[1] is the pet name stored in that line
            // If the name does NOT match the pet we are saving, keep that line
            if (parts.length == 6 && !parts[1].equalsIgnoreCase(pet.getName())) {
                filtered[count] = existing[i];  // copy the line into our filtered array
                count++;                         // move to the next position
            }
            // If the name matches, we skip it — it will be replaced by the new entry
        }

        // Step 3: add the current pet's data as a new line at the end
        filtered[count] = pet.toString();   // toString() formats pet data as: type,name,hunger,...
        count++;                            // increase count to include this new line

        // Step 4: copy the kept lines into a correctly-sized array (no empty slots)
        String[] toSave = new String[count];    // create array exactly the right size
        for (int i = 0; i < count; i++) {
            toSave[i] = filtered[i];            // copy each line across
        }

        // Step 5: sort the array alphabetically by pet name before saving
        selectionSort(toSave);

        // Step 6: open the file for writing and write each line
        BufferedWriter writer = new BufferedWriter(new FileWriter(SAVE_FILE));  // open file
        try {
            for (int i = 0; i < toSave.length; i++) {  // loop through every line to save
                writer.write(toSave[i]);                 // write the line to the file
                writer.newLine();                        // add a line break after each entry
            }
        } catch (IOException e) {
            throw e;        // re-throw the exception so the caller can handle it
        } finally {
            writer.close(); // always close the file, even if an error occurred
        }
    }

    // loadPet() searches the save file for a pet with the given name
    // Returns the Pet object if found, or null if no match exists
    public static Pet loadPet(String name) throws IOException {

        File file = new File(SAVE_FILE);    // create a File object to check if the file exists
        if (!file.exists()) {               // if the save file doesn't exist yet
            return null;                    // return null — nothing to load
        }

        // Open the file for reading
        BufferedReader reader = new BufferedReader(new FileReader(SAVE_FILE));
        try {
            String line;    // holds each line as we read it
            // readLine() returns null when there are no more lines
            while ((line = reader.readLine()) != null) {
                if (line.trim().length() > 0) {         // skip blank lines
                    String[] parts = line.split(",");   // split the line by commas
                    // parts[1] is the saved pet name — check if it matches what we want
                    if (parts.length == 6 && parts[1].equalsIgnoreCase(name)) {
                        return parsePet(parts);         // found a match — build and return the Pet
                    }
                }
            }
        } catch (IOException e) {
            throw e;        // re-throw so the caller can handle it
        } finally {
            reader.close(); // always close the file
        }

        return null;    // no matching pet was found in the file
    }

    // getSavedPetNames() returns an array of all pet names currently in the save file
    // Used to show the player a list of pets they can load
    public static String[] getSavedPetNames() throws IOException {

        String[] lines = readAllLines();            // get all lines from the file
        String[] names = new String[lines.length];  // temporary array to hold names
        int count = 0;                              // tracks how many names we have found

        // Loop through every line and extract the pet name (field index 1)
        for (int i = 0; i < lines.length; i++) {
            String[] parts = lines[i].split(",");   // split by comma to get each field
            if (parts.length == 6) {                // make sure the line has all 6 fields
                names[count] = parts[1];            // field index 1 is the pet name
                count++;                            // move to the next slot
            }
        }

        // Copy into a correctly-sized array so there are no empty slots
        String[] result = new String[count];
        for (int i = 0; i < count; i++) {
            result[i] = names[i];   // copy each name across
        }
        return result;  // return the final array of names
    }

    // readAllLines() reads every non-empty line from the save file into a String array
    // This is a helper method used by savePet() and getSavedPetNames()
    private static String[] readAllLines() throws IOException {

        File file = new File(SAVE_FILE);    // check whether the save file exists
        if (!file.exists()) {
            return new String[0];           // return an empty array if there is no file yet
        }

        // First pass: count how many non-empty lines are in the file
        int count = 0;
        BufferedReader reader = new BufferedReader(new FileReader(SAVE_FILE));  // open file
        try {
            String line;
            while ((line = reader.readLine()) != null) {    // read each line
                if (line.trim().length() > 0) {             // skip blank lines
                    count++;                                 // count this valid line
                }
            }
        } finally {
            reader.close(); // close after counting
        }

        // Second pass: now we know the size, so create the array and fill it
        String[] lines = new String[count]; // array sized exactly right
        int index = 0;                      // tracks the position to insert into
        reader = new BufferedReader(new FileReader(SAVE_FILE)); // re-open the file
        try {
            String line;
            while ((line = reader.readLine()) != null) {    // read each line again
                if (line.trim().length() > 0) {             // skip blank lines
                    lines[index] = line;                     // store the line in the array
                    index++;                                 // move to the next slot
                }
            }
        } finally {
            reader.close(); // always close the file
        }

        return lines;   // return the filled array
    }

    // parsePet() takes a split line (String array) and creates the correct Pet subclass
    // parts format: [type, name, hunger, energy, happiness, hygiene]
    private static Pet parsePet(String[] parts) {
        String type     = parts[0];                     // first field is the pet type
        String name     = parts[1];                     // second field is the pet name
        int hunger      = Integer.parseInt(parts[2]);   // parse hunger from String to int
        int energy      = Integer.parseInt(parts[3]);   // parse energy from String to int
        int happiness   = Integer.parseInt(parts[4]);   // parse happiness from String to int
        int hygiene     = Integer.parseInt(parts[5]);   // parse hygiene from String to int

        if (type.equals("Dog")) {
            // create and return a Dog with the loaded values
            return new Dog(name, hunger, energy, happiness, hygiene);
        } else if (type.equals("Cat")) {
            // create and return a Cat with the loaded values
            return new Cat(name, hunger, energy, happiness, hygiene);
        } else {
            // if the type is unrecognised, default to Dog
            return new Dog(name, hunger, energy, happiness, hygiene);
        }
    }

    // selectionSort() sorts an array of save-file lines alphabetically by pet name
    // Selection sort works by repeatedly finding the smallest remaining element
    private static void selectionSort(String[] lines) {
        int n = lines.length;               // total number of lines to sort
        for (int i = 0; i < n - 1; i++) {  // outer loop: go through each position
            int minIdx = i;                 // assume the current position has the smallest name
            for (int j = i + 1; j < n; j++) {                          // inner loop: check the rest
                String nameJ   = lines[j].split(",")[1].toLowerCase();          // name at position j
                String nameMin = lines[minIdx].split(",")[1].toLowerCase();      // current minimum name
                if (nameJ.compareTo(nameMin) < 0) { // if j's name comes before the current minimum
                    minIdx = j;                     // update minIdx to the new smallest position
                }
            }
            if (minIdx != i) {              // if we found a smaller element somewhere else
                String temp    = lines[i];      // swap lines[i] and lines[minIdx]
                lines[i]       = lines[minIdx]; // put the smaller line at position i
                lines[minIdx]  = temp;          // put the old line[i] at minIdx
            }
        }
    }

}
