package com.shpp.p2p.cs.pkrmarenko.namesurfer;

/*
 * File: NameSurferEntry.java
 * --------------------------
 * This class represents a single entry in the database. Each
 * NameSurferEntry contains a name and a list giving the popularity
 * of that name for each decade stretching back to 1900.
 */

import java.util.Arrays;

/**
 * Represents a single baby name record containing the name and its
 * popularity ranks across consecutive decades.
 */
public class NameSurferEntry implements NameSurferConstants {

    /**
     * Stores the name extracted from the data line (in lowercase).
     */
    private final String nameOnLine;

    /**
     * Stores the popularity ranks of the name ordered chronologically by decade.
     */
    private final int[] ranksName;

    /**
     * Creates a new {@code NameSurferEntry} from a data line as it appears
     * in the data file. Each line begins with the name, followed by integers
     * giving the rank of that name for each decade.
     *
     * @param line a single line of text from the database file
     */
    public NameSurferEntry(String line) {
        nameOnLine = extractName(line);
        ranksName = extractNumbers(line);
    }

    /**
     * Returns the name associated with this entry.
     *
     * @return the name string
     */
    public String getName() {
        return nameOnLine;
    }

    /**
     * Returns the rank associated with an entry for a particular decade.
     * The decade value is an integer indicating the year.
     * If a name does not appear in a decade, the rank value is 0.
     *
     * @param decade the year for which the rank is requested
     * @return the rank of the name in the given decade
     */
    public int getRank(int decade) {
        return ranksName[(decade - START_DECADE) / INTERVAL_BETWEEN_YEARS];
    }

    /**
     * Parses the numeric rank values from a data line into an integer array.
     *
     * @param input a line from the data file containing the name followed by decade ranks
     * @return an array of integer ranks ordered by decade
     */
    private int[] extractNumbers(String input) {
        String[] parts = input.trim().split("\\s+");
        int[] numbers = new int[N_DECADES];
        for (int i = 1; i < parts.length; i++) {
            numbers[i - 1] = Integer.parseInt(parts[i]);
        }
        return numbers;
    }

    /**
     * Extracts the name token from the beginning of a data line and normalizes it to lowercase.
     *
     * @param filename a line from the data file containing the name and its ranks
     * @return the extracted name in lowercase
     */
    private String extractName(String filename) {
        int number = filename.indexOf(" ");
        return filename.substring(0, number).toLowerCase();
    }

    /**
     * Returns a string that makes it easy to see the value of a
     * {@code NameSurferEntry} in a readable format.
     *
     * @return string representation of the entry
     */
    @Override
    public String toString() {
        return nameOnLine + " " + Arrays.toString(ranksName);
    }
}