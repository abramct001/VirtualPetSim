import javax.swing.*;       // imports all Swing components: JFrame, JPanel, JLabel, etc.
import java.awt.*;          // imports layout managers and Color
import java.awt.event.*;    // imports ActionListener and ActionEvent for button clicks
import java.io.IOException; // imports IOException for handling file errors

// GameGUI is the main class that creates the window and handles all user interaction
// It implements ActionListener so it can respond to button clicks
public class GameGUI extends JFrame implements ActionListener {

    // The pet the player is currently taking care of
    Pet pet;

    //Setup screen components
    JPanel setupPanel;      // the panel shown on the start screen
    JTextField nameField;   // text field where the player types the pet's name
    JComboBox typeCombo;    // dropdown to choose Dog or Cat
    JButton startButton;    // button to create a new pet
    JButton loadButton;     // button to load a saved pet

    //Game screen components
    JPanel gamePanel;           // the panel shown during gameplay
    JLabel petNameLabel;        // displays the pet's name
    JLabel petTypeLabel;        // displays the pet's type (Dog or Cat)
    JLabel moodLabel;           // displays the pet's current mood
    JLabel messageLabel;        // displays feedback messages to the player
    JTextArea asciiArtArea;     // displays the ASCII art of the pet

    // Progress bars that show each stat visually from 0 to 100
    JProgressBar hungerBar;
    JProgressBar energyBar;
    JProgressBar happinessBar;
    JProgressBar hygieneBar;

    // Action buttons the player can click to interact with the pet
    JButton feedButton;
    JButton playButton;
    JButton sleepButton;
    JButton cleanButton;
    JButton soundButton;
    JButton saveButton;
    JButton newPetButton;

    // Timer that fires every 3 seconds to reduce pet stats over time
    Timer gameTimer;

    // Constructor: sets up the window and shows the setup screen
    GameGUI() {
        setTitle("Virtual Pet Simulator");              // sets the text in the title bar
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // closes the program when the window is closed
        setSize(620, 580);                              // sets the window width and height in pixels
        setResizable(false);                            // prevents the user from resizing the window
        setLocationRelativeTo(null);                    // centres the window on the screen

        buildSetupPanel();  // create all components for the setup screen
        buildGamePanel();   // create all components for the game screen

        showSetup();        // display the setup screen first
        setVisible(true);   // make the window visible
    }

    // buildSetupPanel() creates all components shown on the start screen
    void buildSetupPanel() {
        setupPanel = new JPanel(new GridBagLayout()); // GridBagLayout allows precise positioning

        GridBagConstraints gbc = new GridBagConstraints(); // gbc controls where each component goes
        gbc.insets = new Insets(8, 8, 8, 8);   // adds 8px of padding around every component
        gbc.fill = GridBagConstraints.HORIZONTAL; // makes components stretch horizontally

        // Title label — spans both columns
        JLabel title = new JLabel("Virtual Pet Simulator", SwingConstants.CENTER); // centred text
        title.setFont(new Font("Arial", Font.BOLD, 24)); // large bold font for the title
        gbc.gridx = 0;          // column 0
        gbc.gridy = 0;          // row 0
        gbc.gridwidth = 2;      // span across 2 columns
        setupPanel.add(title, gbc); // add the title to the panel

        // Subtitle label — instructions for the player
        JLabel subtitle = new JLabel("Enter a name and choose a pet type to begin.", SwingConstants.CENTER);
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13)); // smaller plain font
        gbc.gridy = 1;          // move to row 1
        setupPanel.add(subtitle, gbc); // add subtitle to the panel

        // "Pet Name:" label — goes in column 0, row 2
        gbc.gridwidth = 1;  // back to spanning 1 column
        gbc.gridx = 0;      // column 0
        gbc.gridy = 2;      // row 2
        setupPanel.add(new JLabel("Pet Name:"), gbc);   // add the label

        // Text field where the player types the pet's name — goes in column 1
        nameField = new JTextField(16); // 16 characters wide
        gbc.gridx = 1;      // column 1
        setupPanel.add(nameField, gbc); // add the text field

        // "Pet Type:" label — goes in column 0, row 3
        gbc.gridx = 0;      // column 0
        gbc.gridy = 3;      // row 3
        setupPanel.add(new JLabel("Pet Type:"), gbc);   // add the label

        // Dropdown to choose Dog or Cat — goes in column 1
        typeCombo = new JComboBox(new String[]{"Dog", "Cat"}); // options for the combo box
        gbc.gridx = 1;      // column 1
        setupPanel.add(typeCombo, gbc); // add the combo box

        // Start button — spans both columns, row 4
        startButton = new JButton("Start New Game"); // create the button with a label
        startButton.addActionListener(this); // register this class to listen for clicks
        gbc.gridx = 0;          // start from column 0
        gbc.gridy = 4;          // row 4
        gbc.gridwidth = 2;      // span 2 columns
        setupPanel.add(startButton, gbc); // add to panel

        // Load button — spans both columns, row 5
        loadButton = new JButton("Load Saved Pet"); // create the load button
        loadButton.addActionListener(this); // register listener
        gbc.gridy = 5;          // row 5
        setupPanel.add(loadButton, gbc); // add to panel
    }

    // buildGamePanel() creates all components shown during gameplay
    void buildGamePanel() {
        gamePanel = new JPanel(new BorderLayout(8, 8)); // BorderLayout with 8px gaps

        // ---- TOP section: pet info labels ----
        JPanel topPanel = new JPanel(new GridLayout(2, 2, 5, 5)); // 2 rows, 2 columns, 5px gaps
        topPanel.setBorder(BorderFactory.createTitledBorder("Pet Info")); // adds a titled border

        petNameLabel = new JLabel("Name: ");            // will show the pet's name
        petNameLabel.setFont(new Font("Arial", Font.BOLD, 14)); // bold font for name

        petTypeLabel = new JLabel("Type: ");            // will show Dog or Cat
        petTypeLabel.setFont(new Font("Arial", Font.PLAIN, 13)); // plain font for type

        moodLabel = new JLabel("Mood: ");               // will show the current mood
        moodLabel.setFont(new Font("Arial", Font.BOLD, 13)); // bold font for mood

        messageLabel = new JLabel("Welcome!");          // will show feedback messages
        messageLabel.setFont(new Font("Arial", Font.ITALIC, 13)); // italic for messages

        topPanel.add(petNameLabel);     // add name label to top panel
        topPanel.add(petTypeLabel);     // add type label to top panel
        topPanel.add(moodLabel);        // add mood label to top panel
        topPanel.add(messageLabel);     // add message label to top panel

        // ---- CENTRE section: ASCII art on left, stat bars on right ----
        JPanel centrePanel = new JPanel(new BorderLayout(10, 0)); // 10px horizontal gap

        // Text area that displays the ASCII art of the pet
        asciiArtArea = new JTextArea(6, 14);    // 6 rows tall, 14 columns wide
        asciiArtArea.setFont(new Font("Monospaced", Font.BOLD, 16)); // monospaced so art lines up
        asciiArtArea.setEditable(false);         // player cannot type in this area
        asciiArtArea.setBorder(BorderFactory.createTitledBorder("Your Pet")); // titled border

        // Panel that holds all four stat progress bars
        JPanel statsPanel = new JPanel(new GridLayout(4, 1, 5, 5)); // 4 rows, 1 column
        statsPanel.setBorder(BorderFactory.createTitledBorder("Stats")); // titled border

        // Create each progress bar using the helper method
        hungerBar    = makeBar("Hunger");       // creates hunger bar and its label
        energyBar    = makeBar("Energy");       // creates energy bar and its label
        happinessBar = makeBar("Happiness");    // creates happiness bar and its label
        hygieneBar   = makeBar("Hygiene");      // creates hygiene bar and its label

        // getParent() gets the JPanel that wraps each bar and its label
        statsPanel.add(hungerBar.getParent());      // add hunger row to stats panel
        statsPanel.add(energyBar.getParent());      // add energy row to stats panel
        statsPanel.add(happinessBar.getParent());   // add happiness row to stats panel
        statsPanel.add(hygieneBar.getParent());     // add hygiene row to stats panel

        centrePanel.add(asciiArtArea, BorderLayout.WEST);   // art goes on the left
        centrePanel.add(statsPanel, BorderLayout.CENTER);   // bars go in the centre

        // ---- BOTTOM section: action buttons ----
        // First build the main 2-row action grid (Feed, Play, Sleep, Clean, Sound, empty)
        JPanel actionsPanel = new JPanel(new GridLayout(2, 3, 8, 8)); // 2 rows, 3 columns
        actionsPanel.setBorder(BorderFactory.createTitledBorder("Actions")); // titled border

        feedButton   = new JButton("Feed");         // button to feed the pet
        playButton   = new JButton("Play");         // button to play with the pet
        sleepButton  = new JButton("Sleep");        // button to put the pet to sleep
        cleanButton  = new JButton("Clean");        // button to clean the pet
        soundButton  = new JButton("Make Sound");   // button to hear the pet's sound
        saveButton   = new JButton("Save");         // button to save the game
        newPetButton = new JButton("New Pet");      // button to return to the start screen

        // Register this class as the listener for every button
        feedButton.addActionListener(this);
        playButton.addActionListener(this);
        sleepButton.addActionListener(this);
        cleanButton.addActionListener(this);
        soundButton.addActionListener(this);
        saveButton.addActionListener(this);
        newPetButton.addActionListener(this);

        // Add the main action buttons to the grid (left to right, top to bottom)
        actionsPanel.add(feedButton);       // row 1, col 1
        actionsPanel.add(playButton);       // row 1, col 2
        actionsPanel.add(sleepButton);      // row 1, col 3
        actionsPanel.add(cleanButton);      // row 2, col 1
        actionsPanel.add(soundButton);      // row 2, col 2
        actionsPanel.add(new JLabel());     // row 2, col 3 — empty placeholder cell

        // Bottom strip holds Save and New Pet side by side below the main buttons
        JPanel bottomStrip = new JPanel(new GridLayout(1, 2, 8, 0)); // 1 row, 2 columns
        bottomStrip.add(saveButton);        // save button on the left
        bottomStrip.add(newPetButton);      // new pet button on the right

        // actionWrapper stacks the main buttons above the bottom strip
        JPanel actionWrapper = new JPanel(new BorderLayout(0, 5)); // 5px vertical gap
        actionWrapper.add(actionsPanel, BorderLayout.CENTER);   // main buttons in centre
        actionWrapper.add(bottomStrip, BorderLayout.SOUTH);     // save/new pet at the bottom

        // mainArea stacks the centre section above the action buttons
        JPanel mainArea = new JPanel(new BorderLayout(8, 8)); // 8px gaps
        mainArea.add(centrePanel, BorderLayout.CENTER);     // art + bars in centre
        mainArea.add(actionWrapper, BorderLayout.SOUTH);    // buttons at bottom

        // Add everything to the game panel
        gamePanel.add(topPanel, BorderLayout.NORTH);    // info labels at top
        gamePanel.add(mainArea, BorderLayout.CENTER);   // art, bars, buttons in centre
    }

    // makeBar() creates a JProgressBar with a label and wraps them in a JPanel
    // Returns the bar so we can update its value later
    JProgressBar makeBar(String label) {
        JPanel row = new JPanel(new BorderLayout(5, 0)); // row panel with 5px gap
        JLabel lbl = new JLabel(label);                  // label showing the stat name
        lbl.setPreferredSize(new Dimension(85, 20));      // fixed width so bars all line up
        JProgressBar bar = new JProgressBar(0, 100);     // bar goes from 0 to 100
        bar.setStringPainted(true);                       // shows the number inside the bar
        row.add(lbl, BorderLayout.WEST);                  // label on the left
        row.add(bar, BorderLayout.CENTER);                // bar fills the rest of the space
        return bar; // return the bar so the caller can call setValue() on it later
    }

    // showSetup() switches the window to display the setup screen
    private void showSetup() {
        getContentPane().removeAll();   // remove whatever panel is currently showing
        getContentPane().add(setupPanel); // add the setup panel
        revalidate();   // tell the layout manager to re-calculate positions
        repaint();      // redraw the window
    }

    // showGame() switches the window to display the game screen
    private void showGame() {
        getContentPane().removeAll();   // remove the setup panel
        getContentPane().add(gamePanel); // add the game panel
        revalidate();       // recalculate layout
        repaint();          // redraw
        updateDisplay();    // fill in the pet's current stats right away
        startTimer();       // begin the stat decay timer
    }

    // actionPerformed() is called automatically whenever a button is clicked
    // The ActionEvent e tells us which button was pressed
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource(); // getSource() returns the button that was clicked

        // Check if one of the setup screen buttons was clicked
        if (src == startButton) {
            handleStartNew();   // create a new pet
            return;             // stop here so we don't run the game button checks below
        }
        if (src == loadButton) {
            handleLoad();   // load a saved pet
            return;         // stop here
        }

        // Check which game screen button was clicked
        if (src == feedButton) {
            setMessage(pet.feed());         // call feed() on the pet and show the returned message
        } else if (src == playButton) {
            setMessage(pet.play());         // call play() and show the message
        } else if (src == sleepButton) {
            setMessage(pet.sleep());        // call sleep() and show the message
        } else if (src == cleanButton) {
            setMessage(pet.clean());        // call clean() and show the message
        } else if (src == soundButton) {
            setMessage(pet.makeSound());    // call makeSound() and show the message
        } else if (src == saveButton) {
            handleSave();       // save the pet to the file
        } else if (src == newPetButton) {
            handleNewPet();     // ask to confirm, then return to setup screen
        }

        updateDisplay();    // refresh all labels and bars after any action
    }

    // handleStartNew() reads the name field and creates a new pet
    void handleStartNew() {
        String name = nameField.getText().trim(); // read text from field and remove extra spaces

        // Validate: name must not be empty
        if (name.length() == 0) {
            // show an error dialog if no name was entered
            JOptionPane.showMessageDialog(this, "Please enter a name for your pet.", "Error", JOptionPane.ERROR_MESSAGE);
            return; // stop the method here
        }

        // Validate: name must not be too long
        if (name.length() > 20) {
            // show an error dialog if the name is too long
            JOptionPane.showMessageDialog(this, "Name must be 20 characters or fewer.", "Error", JOptionPane.ERROR_MESSAGE);
            return; // stop the method here
        }

        String typeStr = (String) typeCombo.getSelectedItem(); // get the selected option ("Dog" or "Cat")

        // Create either a Dog or a Cat depending on what was selected
        if (typeStr.equals("Dog")) {
            pet = new Dog(name);    // create a new Dog with the entered name
        } else {
            pet = new Cat(name);    // create a new Cat with the entered name
        }

        showGame();                                     // switch to the game screen
        setMessage("Welcome, " + pet.getName() + "!"); // show a welcome message
    }

    // handleLoad() loads a saved pet from the file
    void handleLoad() {
        String name = nameField.getText().trim(); // check if the player typed a name

        if (name.length() == 0) {
            // If no name was typed, show a list of all saved pets to choose from
            try {
                String[] names = SaveManager.getSavedPetNames(); // get all saved pet names
                if (names.length == 0) {
                    // no saved pets exist at all
                    JOptionPane.showMessageDialog(this, "No saved pets found. Start a new game!", "Error", JOptionPane.ERROR_MESSAGE);
                    return; // stop here
                }
                // Show a dropdown dialog so the player can pick which pet to load
                String chosen = (String) JOptionPane.showInputDialog(
                    this,               // parent window
                    "Select a saved pet:",  // message text
                    "Load Pet",         // dialog title
                    JOptionPane.PLAIN_MESSAGE, // no icon
                    null,               // no custom icon
                    names,              // array of options to show
                    names[0]            // default selection is the first name
                );
                if (chosen == null) {
                    return; // player clicked Cancel — do nothing
                }
                name = chosen; // use the pet name the player selected
            } catch (IOException ex) {
                // show an error if the file could not be read
                JOptionPane.showMessageDialog(this, "Error reading save file: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        // Try to load the pet with the chosen name
        try {
            Pet loaded = SaveManager.loadPet(name); // search the file for the pet
            if (loaded == null) {
                // no pet with that name was found in the file
                JOptionPane.showMessageDialog(this, "No saved pet named \"" + name + "\" was found.", "Error", JOptionPane.ERROR_MESSAGE);
                return; // stop here
            }
            pet = loaded;   // store the loaded pet as our current pet
            showGame();     // switch to the game screen
            setMessage("Welcome back, " + pet.getName() + "!"); // show a welcome back message
        } catch (IOException ex) {
            // show an error if the file could not be read
            JOptionPane.showMessageDialog(this, "Error loading pet: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // handleSave() saves the current pet's data to the file
    private void handleSave() {
        try {
            SaveManager.savePet(pet);   // call the SaveManager to write the pet to the file
            setMessage("Game saved!");  // tell the player it worked
        } catch (IOException ex) {
            // show an error if the file could not be written
            JOptionPane.showMessageDialog(this, "Could not save: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // handleNewPet() asks the player to confirm, then returns to the setup screen
    void handleNewPet() {
        // Show a yes/no confirmation dialog before discarding the current pet
        int confirm = JOptionPane.showConfirmDialog(
            this,                                                           // parent window
            "Return to the main menu? Unsaved progress will be lost.",     // message
            "New Pet",                                                      // dialog title
            JOptionPane.YES_NO_OPTION                                       // show Yes and No buttons
        );
        if (confirm == JOptionPane.YES_OPTION) {    // player clicked Yes
            stopTimer();            // stop the stat decay timer
            pet = null;             // clear the current pet
            nameField.setText("");  // clear the name field for next time
            showSetup();            // go back to the setup screen
        }
        // if player clicked No, nothing happens and the game continues
    }

    // updateDisplay() refreshes all labels and bars to show the pet's current stats
    void updateDisplay() {
        if (pet == null) {
            return; // nothing to update if there is no pet yet
        }

        petNameLabel.setText("Name: " + pet.getName());     // update the name label
        petTypeLabel.setText("Type: " + pet.getType());     // update the type label
        moodLabel.setText("Mood: " + pet.getMood());        // update the mood label

        asciiArtArea.setText(pet.getAsciiArt());    // update the ASCII art for the current pet

        // Set each progress bar to the pet's current stat value
        hungerBar.setValue(pet.getHunger());        // update hunger bar
        energyBar.setValue(pet.getEnergy());        // update energy bar
        happinessBar.setValue(pet.getHappiness());  // update happiness bar
        hygieneBar.setValue(pet.getHygiene());      // update hygiene bar

        // Change the hunger bar colour — red if low, green if okay
        if (pet.getHunger() < 30) {
            hungerBar.setForeground(Color.RED);     // red means the stat is critically low
        } else {
            hungerBar.setForeground(Color.GREEN);   // green means the stat is fine
        }

        // Change the energy bar colour — red if low, blue if okay
        if (pet.getEnergy() < 30) {
            energyBar.setForeground(Color.RED);
        } else {
            energyBar.setForeground(Color.BLUE);
        }

        // Change the happiness bar colour — red if low, orange if okay
        if (pet.getHappiness() < 30) {
            happinessBar.setForeground(Color.RED);
        } else {
            happinessBar.setForeground(Color.ORANGE);
        }

        // Change the hygiene bar colour — red if low, cyan if okay
        if (pet.getHygiene() < 30) {
            hygieneBar.setForeground(Color.RED);
        } else {
            hygieneBar.setForeground(Color.CYAN);
        }
    }

    // setMessage() updates the message label with whatever text is passed in
    void setMessage(String msg) {
        messageLabel.setText(msg);  // set the label text to the given message
    }

    // startTimer() begins the countdown that reduces pet stats every 3 seconds
    void startTimer() {
        if (gameTimer != null && gameTimer.isRunning()) {
            gameTimer.stop(); // stop any existing timer before starting a new one
        }
        // Create a new Timer that fires every 3000 milliseconds (3 seconds)
        gameTimer = new Timer(3000, new ActionListener() {
            public void actionPerformed(ActionEvent e) {    // this runs every 3 seconds
                if (pet != null) {
                    pet.updateStats();  // reduce all stats slightly
                    updateDisplay();    // refresh the bars and labels

                    // Warn the player if any stat is critically low (below 15)
                    if (pet.getHunger() < 15) {
                        setMessage(pet.getName() + " is starving!");        // hunger warning
                    } else if (pet.getEnergy() < 15) {
                        setMessage(pet.getName() + " is exhausted!");       // energy warning
                    } else if (pet.getHappiness() < 15) {
                        setMessage(pet.getName() + " is miserable!");       // happiness warning
                    } else if (pet.getHygiene() < 15) {
                        setMessage(pet.getName() + " needs a bath!");       // hygiene warning
                    }
                }
            }
        });
        gameTimer.start();  // start the timer running
    }

    // stopTimer() stops the stat decay timer (called when leaving the game screen)
    void stopTimer() {
        if (gameTimer != null) {
            gameTimer.stop();   // stop the timer if it exists
        }
    }

    // main() is the entry point — it creates the window to start the program
    public static void main(String[] args) {
        new GameGUI();  // create a new GameGUI object which opens the window
    }

}
