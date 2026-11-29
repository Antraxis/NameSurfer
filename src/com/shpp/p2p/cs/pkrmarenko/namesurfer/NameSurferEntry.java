package com.shpp.p2p.cs.pkrmarenko.namesurfer;

/*
 * File: NameSurferEntry.java
 * --------------------------
 * This class represents a single entry in the database.  Each
 * NameSurferEntry contains a name and a list giving the popularity
 * of that name for each decade stretching back to 1900.
 */

import java.util.Arrays;

public class NameSurferEntry implements NameSurferConstants {

    /**
     * Переменная используется для хранения имени вырезанного и строки
     */
    String nameOnLine;

    /**
     * Массив рангов имени расположенных по очереди как идут года
     */
    int[] ranksName;

    /**
     * Creates a new NameSurferEntry from a data line as it appears
     * in the data file. Each line begins with the name, which is
     * followed by integers giving the rank of that name for each
     * decade.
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
     * Returns the rank associated with an entry for a particular
     * decade. The decade value is an integer indicating the year.
     * If a name does not appear in a decade, the rank value is 0.
     *
     * @param decade the year for which the rank is requested
     * @return the rank of the name in the given decade
     */
    public int getRank(int decade) {
        return ranksName[(decade - START_DECADE )/INTERVAL_BETWEEN_YEARS];
    }

    /**
     * метод извлекает ранги имени и возврашает массив рангов
     *
     * @param input строка ииз файла состоит из имени и рангов по годам
     * @return массив интов состоит из рангов уже в инт состоянии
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
     * метот извлекает имя из строки и возврашает его
     *
     * @param filename строка из файла в которой хранится имя и ранги имени по годам
     * @return только имя от строки
     */
    private String extractName(String filename) {
        int number = filename.indexOf(" ");
        return filename.substring(0, number).toLowerCase();
    }

    /**
     * Returns a string that makes it easy to see the value of a
     * NameSurferEntry in a readable format.
     *
     * @return string representation of the entry
     */
    public String toString() {

        return nameOnLine + " " + Arrays.toString(ranksName);
    }
}