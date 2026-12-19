package com.shpp.p2p.cs.pkrmarenko.namesurfer;

/*
 * File: NameSurferDataBase.java
 * -----------------------------
 * This class keeps track of the complete database of names.
 * The constructor reads in the database from a file, and
 * the only public method makes it possible to look up a
 * name and get back the corresponding NameSurferEntry.
 * Names are matched independent of case, so that "Eric"
 * and "ERIC" are the same names.
 */

import javax.swing.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;

/**
 * In-memory database of historical baby name rankings loaded from a text file.
 */
public class NameSurferDataBase implements NameSurferConstants {

    /**
     * Maps lowercase names to their corresponding {@link NameSurferEntry} records
     * for case-insensitive O(1) lookups.
     */
    private final HashMap<String, NameSurferEntry> nameSurfersMap = new HashMap<>();

    /**
     * Creates a new {@code NameSurferDataBase} and populates it from the specified file.
     * Shows an error dialog if reading fails instead of propagating {@link IOException}.
     *
     * @param filename path to the tab/space-delimited names dataset file
     */
    public NameSurferDataBase(String filename) {
        String line;
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            // Parse each non-null line into an entry and index by lowercase name
            while ((line = br.readLine()) != null) {
                NameSurferEntry entry = new NameSurferEntry(line);
                String name = entry.getName();
                nameSurfersMap.put(name.toLowerCase(), entry);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "File not found");
        }
    }

    /**
     * Looks up a name in the database using case-insensitive matching.
     * Note: the assignment's API expects a raw string line in {@link NameSurferEntry}
     * and an object return here, so this class keeps that contract even though
     * the map already stores the parsed entry.
     *
     * @param name target name to search for
     * @return the matching {@link NameSurferEntry}, or {@code null} if not found
     */
    public NameSurferEntry findEntry(String name) {
        String nameLower = name.toLowerCase();
        if (nameSurfersMap.get(nameLower) != null) {
            return nameSurfersMap.get(nameLower);
        }
        return null;
    }
}

