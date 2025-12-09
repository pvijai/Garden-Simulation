# Bloom Garden Simulation

A comprehensive Java-based garden simulation system with automated plant care, pest control, temperature management, and watering systems. This application provides both a graphical user interface for interactive gardening and a programmatic API for automated testing and simulation.

---

## Overview

Bloom Garden Simulation is an automated gardening system that simulates the care and maintenance of various plant types including trees, flowers, bushes, grass, and succulents. The system includes:

- **Automated Watering System**: Sprinklers automatically water plants based on their requirements
- **Pest Control System**: Detects and treats parasite infestations
- **Temperature Control System**: Monitors and adjusts for temperature effects on plants
- **Real-time Monitoring**: Visual indicators for plant health, moisture, temperature, and pest status
- **Automated Simulation**: Runs continuous simulation with random environmental events

---


## Headless Mode (API Testing)


The `GertenSimulationAPI` class provides methods for automated testing and simulation.

### API Class

```java
import com.example.garden_simulation.api.GertenSimulationAPI;

GertenSimulationAPI api = new GertenSimulationAPI();
```

### API Methods

#### `void initializeGarden()`
Initializes the garden with plants from the CSV configuration file, starts the scheduler and runs the first watering pass.

**Usage:**
```java
api.initializeGarden();
```

**Note:** This should be called first before any other API methods. The simulation clock starts after this call.

---

#### `Map<String, Object> getPlants()`
Returns a snapshot of all plants in the garden with their properties.

**Returns:**
```java
{
    "plants": List<String>,           // Plant names
    "waterRequirement": List<Integer>, // Water requirements for each plant
    "parasites": List<List<String>>    // Parasites each plant is vulnerable to
}
```

---

#### `void rain(int amount)`
Simulates rainfall, adding the specified amount of water to all plants.

**Parameters:**
- `amount`: Amount of water to add (typically 5-20 based on plant requirements)

---

#### `void temperature(int temp)`
Sets the garden temperature and applies temperature effects to all plants.

**Parameters:**
- `temp`: Temperature in Fahrenheit (range: 40-120°F)

---

#### `void parasite(String parasiteName)`
Triggers a parasite attack on all plants vulnerable to the specified parasite.

**Parameters:**
- `parasiteName`: Name of the parasite (must match registered parasite names)

---

#### `void getState()`
Logs the current state of all plants to the log file, including health, moisture, parasites, and death status.

**Usage:**
```java
api.getState(); // Dump garden state to log
```

**Output Format:**
```
=== Garden State Snapshot ===
Plant: Rose | health=0.85 | moisture=10.0/15 | attackedBy=[] | dead=false
Plant: Oak | health=0.92 | moisture=20.0/20 | attackedBy=[Aphids] | dead=false
...
=== End Garden State Snapshot ===
```

---

### Automated Testing Script

For automated testing, refer to the `GraderTestScript` class located at:
```
src/test/java/com/example/garden_simulation/GraderTestScript.java
```

This script simulates exactly what the grader should use to test the system. It:
- Initializes the garden and starts the simulation clock
- Waits for each simulated day to complete
- Randomly invokes `rain()`, `temperature()`, or `parasite()` events each day
- Synchronizes with the scheduler to ensure proper timing
- Calls `getState()` after 24 simulated days

To change the speed of the simulation, modify the TICK_INTERVAL constant in `Scheduler.java`.
The default value is 10 minutes (600,000 milliseconds) for each tick, to have 60 milnutes for simulated day like requested in the requirements document.


### Operational Overview

According to the API specification:
- Each hour post-initialization represents a new day in the simulation
- A script should randomly invoke `rain()`, `temperature()`, or `parasite()` every hour
- After 24 simulated hours (24 days), `getState()` should be invoked to assess performance
- All events are logged to `log.txt`

---
---

## User Interface Guide

### Main Window Layout

The application window consists of:

1. **Control Bar** (Top): Contains all action buttons and simulation controls
2. **Garden Grid** (Center): 8x8 grid displaying all plants and empty spaces
3. **Log Panel** (Right, Optional): Real-time simulation log viewer

### Control Bar Buttons

| Button | Icon | Function |
|--------|------|----------|
| **Water Plants** | 💧 | Manually trigger the watering system to water all plants to their required levels |
| **Start Raining** | ⚡ | Simulate rainfall (adds 5 units of water to all plants) |
| **Pest Attack!** | 🪲 | Trigger a parasite attack - opens dialog to select which parasite to attack |
| **Set Temperature** | 🌡️ | Set the garden temperature - opens dialog to enter temperature (40-120°F) |
| **Pest Treatment** | 🛑🪲 | Apply pest control treatment to eliminate active parasites |
| **Show/Hide Log** | 📜 | Toggle the simulation log panel on/off |
| **Restart** | 🔄 | Restart the entire simulation (resets garden to initial state) |
| **Pause/Resume** | ⏸/▶ | Pause or resume the simulation clock |

### Simulation Clock

The top-right corner displays:
- **Runtime**: Real-world time elapsed since simulation start (HH:MM:SS format)
- **Day**: Current simulated day number (increments every 6 simulation hours)

---

## Understanding the Garden Grid

### Plant Display

Each plant in the grid is displayed with:

- **Center Icon**: Plant type icon (tree, flower, bush, grass, or succulent)
- **Health Bar** (Bottom): 
  - Red = Low health (0-33%)
  - Yellow = Medium health (34-66%)
  - Green = High health (67-100%)
- **Water Bar** (Left, Vertical): Blue gradient showing moisture level relative to requirement
- **Heat Bar** (Right, Vertical): Yellow/orange gradient showing temperature stress level
- **Parasite Bar** (Top): Brown gradient showing parasite infestation level

### Visual Indicators

- **Pest Badge** (🪲): Red badge in top-left corner indicates plant is under parasite attack
- **Dead Icon** (💀): Overlay icon indicates plant has died
- **Red Glow**: Plants under pest attack have a red glow effect
- **Sprinkler Effect**: Visual animation when plants are being watered

### Empty Spaces

Empty grid cells display a "+" symbol. Click on an empty cell to add a new plant (opens plant selection dialog).

### Plant Details

Click on any plant to view detailed information in a popup window showing:
- Plant name and type
- Current health index
- Moisture level and requirement
- Temperature range and current heat index
- Active parasites (if any)
- Survival status

---

## Features and Controls

### Automated Systems

The simulation runs three automated systems:

1. **Watering System**
   - Automatically waters plants every day to meet their requirements
   - Consumes water hourly (1/6th of daily requirement per tick)
   - Auto-waters plants that become extremely dry (moisture ≤ 2)

2. **Pest Control System**
   - Automatically detects active parasites daily
   - Releases appropriate pest killers based on parasite type
   - Removes parasites from affected plants

3. **Temperature Control System**
   - Monitors temperature effects on all plants
   - Calculates heat index based on plant's temperature tolerance range
   - Updates plant health based on temperature stress

### Manual Controls

**Water Plants (💧)**
- Immediately waters all plants to their full requirement
- Useful for emergency watering or testing

**Start Raining (⚡)**
- Simulates rainfall adding 5 units of water to all plants
- Can be triggered multiple times

**Pest Attack (🪲)**
- Opens dialog to select a parasite type
- Attacks all vulnerable plants with the selected parasite
- Plants show pest badge immediately after attack

**Set Temperature (🌡️)**
- Opens dialog to set garden temperature (40-120°F)
- Temperature affects all plants based on their tolerance ranges
- Plants outside their range suffer health penalties

**Pest Treatment (🛑🪲)**
- Immediately treats all active parasites in the garden
- Uses registered pest killers for each parasite type
- Removes parasites from affected plants

### Simulation Controls

**Pause (⏸)**
- Pauses the simulation clock
- Stops all automated systems
- UI remains interactive for manual operations

**Resume (▶)**
- Resumes the simulation from where it was paused
- Restarts automated systems

**Restart (🔄)**
- Completely resets the simulation
- Reloads plants from CSV configuration
- Resets all systems to initial state
- Clears the log

**Show/Hide Log (📜)**
- Toggles the log panel on the right side
- Shows real-time simulation events
- Scrollable log with timestamped entries

---

## Log Files

The application maintains detailed logs in two locations:

### 1. `logs/garden.log`
- Detailed log file with timestamps
- Contains all simulation events, system operations, and plant status updates
- Format: `YYYY-MM-DD HH:mm:ss [thread] LEVEL logger - message`
- Appends to existing file on each run

### 2. `log.txt`
- Required log file for automated testing
- Contains the same information as `garden.log`
- Used by testing scripts to verify system operation
- Resets the log on each run

### Log Levels

- **INFO**: Normal operations, plant status, system events
- **WARN**: Non-critical issues (e.g., missing pest killers)
- **ERROR**: Errors that are caught and handled (system continues operating)

### Reading the Logs

Key log entries to look for:
- `=== Simulated Day X begins ===` / `=== Simulated Day X end ===`: Day boundaries
- `Plant X has died`: Plant death notifications
- `[API] method_name() called`: API method invocations
- `Launching parasite attack`: Pest attack events
- `Temperature effects applied`: Temperature change events
- `Hey!! It is raining`: Rainfall events

---


## Plant Configuration

### CSV File Format

Plants are configured in `src/main/java/com/example/garden_simulation/garden/plants/plants.csv`:

**Format:** `PlantName,X,Y`

- **PlantName**: Must match a registered plant type (case-sensitive)
- **X**: Grid X coordinate (0-7 for 8x8 grid)
- **Y**: Grid Y coordinate (0-7 for 8x8 grid)

**Example:**
```
Rose,0,0
Oak,1,1
Daisy,2,2
```

### Available Plant Types

The system supports five categories of plants:

1. **Trees**: Apple, Birch, Cedar, Cherry, Dogwood, Maple, Oak, Palm, Pine, Redwood, Willow
2. **Flowers**: Daisy, Lavender, Lily, Marigold, Orchid, Pansy, Petunia, Sunflower, Tulip, Zinnia
3. **Bushes**: Azalea, Boxwood, ButterflyBush, Camellia, Forsythia, Holly, Hydrangea, Lilac, Rhododendron, Rose, Spirea
4. **Grass**: BermudaGrass, Bluegrass, BuffaloGrass, CarpetGrass, CentipedeGrass, Fescue, Ryegrass, StAugustineGrass, ZoysiaGrass
5. **Succulents**: Agave, AloeVera, Crassula, Echeveria, Haworthia, JadePlant, Kalanchoe, Sedum, Sempervivum, Senecio

To add new kinds of plants, simply add it's subclass and add a new entry to the CSV file. No changes are required to the model or UI. It'll be included automatically.

### Plant Data Reference

Each plant in the system has the following properties:
- **Water Requirement**: Daily water units needed (integer)
- **Temperature Range**: Minimum and maximum acceptable temperature in °F
- **Parasite Vulnerabilities**: List of parasites that can attack this plant
- **Notes**: Additional information about the plant

**Note:** For the complete dataset with all plant properties (water requirements, temperature tolerances, parasite vulnerabilities), see the **Requirements Document - Appendix A: Plant Data Specification** in `problem_statement/Requirements_Document.pdf`.

### Adding Plants via UI

1. Click on an empty grid cell (shows "+" symbol)
2. Select plant type from the dialog
3. Plant is immediately added to that position

---

## System Architecture

### Core Systems

1. **Garden**: Manages the 8x8 grid and plant collection
2. **WaterSystem**: Handles watering, rainfall, and water consumption
3. **PestControlSystem**: Manages parasite attacks and treatments
4. **TempControlSystem**: Monitors and applies temperature effects

### Plant Health Calculation

Plant health is calculated from three factors:
- **Moisture Index**: Current moisture level vs. requirement (0-1)
- **Heat Index**: Temperature stress based on plant's tolerance range (0-1)
- **Parasite Index**: Parasite infestation level (0-1)

Health decreases when any index is below 1.0. Plants die after spending more than their maximum survival days (differs for different plant types) with zero health.
Dead plants can't be revived.

---

## Documentation

### JavaDoc API Documentation

The project includes comprehensive JavaDoc documentation for all classes, methods, and fields. The generated JavaDoc is located in the `javadoc/` directory.

**Viewing JavaDoc After Pushing to Repository:**

#### Option 1: View on GitHub/GitLab
1. Navigate to your repository on GitHub/GitLab
2. Browse to the `javadoc/` folder
3. Click on `index.html`
4. GitHub will render the HTML file directly in the browser
5. You can navigate through all classes and methods using the links

#### Option 2: View Locally After Cloning
1. Clone the repository: `git clone <repository-url>`
2. Navigate to the project directory
3. Open `javadoc/index.html` in your web browser:
   - **macOS/Linux**: `open javadoc/index.html` or `xdg-open javadoc/index.html`
   - **Windows**: Double-click `javadoc/index.html` or open it with your browser
   - **Any OS**: Right-click the file → "Open with" → Choose your browser

#### Option 3: Use a Local Web Server (Recommended for Full Functionality)
Some Javadoc features work better with a web server due to CORS restrictions:
```bash
# Python 3
cd javadoc
python3 -m http.server 8000
# Then open http://localhost:8000/index.html in your browser

# Or using Node.js (if you have it installed)
npx http-server javadoc -p 8000
# Then open http://localhost:8000/index.html in your browser
```

#### Option 4: GitHub Pages (For Public Hosting)
If you want to host the Javadoc publicly via GitHub Pages:

**Method A: Deploy Javadoc folder directly**
1. Go to repository Settings → Pages
2. Under "Build and deployment", select "Deploy from a branch"
3. Set Branch to `main` (or your default branch)
4. Set Folder to `/javadoc` (select it from the dropdown)
5. Click "Save"
6. Your Javadoc will be available at: `https://<username>.github.io/<repo-name>/index.html`

**Method B: Use /docs folder (Alternative)**
1. Copy the `javadoc/` folder contents to a `docs/` folder in your repository
2. In Settings → Pages, set Folder to `/docs`
3. Access at: `https://<username>.github.io/<repo-name>/index.html`

**Note:** After enabling GitHub Pages, it may take a few minutes for the site to be available. GitHub will provide the exact URL once deployment is complete.

**Regenerating JavaDoc:**
To regenerate the JavaDoc documentation from source code:
```bash
mvn javadoc:javadoc
```
This will update the `javadoc/` directory with the latest documentation from the source code comments.

**Note:** The JavaDoc is included in the repository for easy access during code review and submission. It can be regenerated at any time using the Maven command above.

---

**Note:** This system is designed to run continuously for 24+ hours without crashing. All exceptions are handled gracefully to ensure continuous operation.
