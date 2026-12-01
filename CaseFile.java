package mission1;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

/**
 * Reads a case file at run time and splits it into its sections.
 * Every section is kept as a plain String array (no java.util collections).
 *
 * Other missions use this class to get their own section, for example:
 *   caseFile.getSection("CCTV"), caseFile.getSection("GATE"),
 *   caseFile.getCaseValue("crimeRoom").
 */
public class CaseFile {

    /** The section names, in the order they appear in the case file format. */
    public static final String[] SECTION_NAMES = {
        "CASE", "SUSPECTS", "MESSAGES", "BADGE_LOG", "CCTV",
        "MAP", "STATEMENTS", "LOCKS", "GATE"
    };

    private String fileName;
    private String[][] sectionLines;   // one growing array per section
    private int[] sectionCounts;       // how many lines each section holds

    private Suspect[] suspects;
    private int suspectCount;

    public CaseFile(String path) throws FileNotFoundException {
        File file = new File(path);
        fileName = file.getName();
        sectionLines = new String[SECTION_NAMES.length][];
        sectionCounts = new int[SECTION_NAMES.length];
        for (int i = 0; i < SECTION_NAMES.length; i++) {
            sectionLines[i] = new String[8];
        }
        readFile(file);
        parseSuspects();
    }

    // ------------------------------------------------------------------
    // Reading and splitting
    // ------------------------------------------------------------------

    private void readFile(File file) throws FileNotFoundException {
        Scanner in = new Scanner(file);
        int current = -1;   // no section yet
        while (in.hasNextLine()) {
            String line = in.nextLine().trim();
            if (line.length() == 0) {
                continue;                       // skip blank lines
            }
            if (line.startsWith("[") && line.endsWith("]")) {
                String name = line.substring(1, line.length() - 1).trim();
                current = sectionIndex(name);   // -1 if unknown section
                continue;
            }
            if (current != -1) {
                addLine(current, line);
            }
        }
        in.close();
    }

    /** Adds a line to a section and doubles that section's array when it is full. */
    private void addLine(int section, String line) {
        if (sectionCounts[section] == sectionLines[section].length) {
            String[] bigger = new String[sectionLines[section].length * 2];
            for (int i = 0; i < sectionCounts[section]; i++) {
                bigger[i] = sectionLines[section][i];
            }
            sectionLines[section] = bigger;
        }
        sectionLines[section][sectionCounts[section]] = line;
        sectionCounts[section]++;
    }

    private int sectionIndex(String name) {
        for (int i = 0; i < SECTION_NAMES.length; i++) {
            if (SECTION_NAMES[i].equalsIgnoreCase(name)) {
                return i;
            }
        }
        return -1;
    }

    private void parseSuspects() {
        String[] lines = getSection("SUSPECTS");
        suspects = new Suspect[lines.length];
        suspectCount = 0;
        for (int i = 0; i < lines.length; i++) {
            Suspect s = Suspect.parse(lines[i]);
            if (s != null) {
                suspects[suspectCount] = s;
                suspectCount++;
            }
        }
    }

    // ------------------------------------------------------------------
    // Public access for all missions
    // ------------------------------------------------------------------

    /** Returns a copy of the lines of a section (empty array if the section is missing). */
    public String[] getSection(String name) {
        int index = sectionIndex(name);
        if (index == -1) {
            return new String[0];
        }
        String[] copy = new String[sectionCounts[index]];
        for (int i = 0; i < copy.length; i++) {
            copy[i] = sectionLines[index][i];
        }
        return copy;
    }

    /**
     * Returns an integer value from the [CASE] section, e.g. getCaseValue("crimeRoom").
     * Returns -1 if the key is not found.
     */
    public int getCaseValue(String key) {
        String[] lines = getSection("CASE");
        for (int i = 0; i < lines.length; i++) {
            int eq = lines[i].indexOf('=');
            if (eq == -1) {
                continue;
            }
            String k = lines[i].substring(0, eq).trim();
            String v = lines[i].substring(eq + 1).trim();
            if (k.equals(key)) {
                try {
                    return Integer.parseInt(v);
                } catch (NumberFormatException e) {
                    return -1;
                }
            }
        }
        return -1;
    }

    /** Returns the suspects in the order of the [SUSPECTS] section. */
    public Suspect[] getSuspects() {
        Suspect[] copy = new Suspect[suspectCount];
        for (int i = 0; i < suspectCount; i++) {
            copy[i] = suspects[i];
        }
        return copy;
    }

    public int getSuspectCount() {
        return suspectCount;
    }

    /** Finds a suspect by id, or null. */
    public Suspect findById(int id) {
        for (int i = 0; i < suspectCount; i++) {
            if (suspects[i].getId() == id) {
                return suspects[i];
            }
        }
        return null;
    }

    /** Finds the owner of a badge number, or null if no suspect owns it (FORGED). */
    public Suspect findByBadge(int badge) {
        for (int i = 0; i < suspectCount; i++) {
            if (suspects[i].getBadge() == badge) {
                return suspects[i];
            }
        }
        return null;
    }

    public String getFileName() {
        return fileName;
    }
}
