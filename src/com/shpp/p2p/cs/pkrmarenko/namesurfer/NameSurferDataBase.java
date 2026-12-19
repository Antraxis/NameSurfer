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

public class NameSurferDataBase implements NameSurferConstants {

    /**
     * Массив для хранения имени и его рангов записанных в очередности по годам
     */
    HashMap<String, NameSurferEntry> nameSurfersMap = new HashMap<>();



    /**
     * Creates a new NameSurferDataBase and initializes it using the
     * data in the specified file.  The constructor throws an error
     * exception if the requested file does not exist or if an error
     * occurs as the file is being read.
     */
    public NameSurferDataBase(String filename) {

        String line;
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {

            while ((line = br.readLine()) != null) {
               NameSurferEntry entry= new NameSurferEntry(line);
                String name = entry.getName();
                nameSurfersMap.put(name.toLowerCase(), entry);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "File not found");
        }

    }

    /**
     * метод получает имя из программы
     * ишет имя в hashMap если находит возврашает
     * если не находит возврашает null
     * заменчание поскольку использован HashMap и теперь непонятно зачем
     * в классе NameSurferEntry метод принемает строку(но это было предусмотренно заданием )
     * а метод findEntry возврашает обьект
     * использован конструкт когда  данные HashMap преобразованны в строку
     * запакованны в обьект ради сохранения индентичности задания
     */
    public NameSurferEntry findEntry(String name) {
        String nameLower = name.toLowerCase();
        if (nameSurfersMap.get(nameLower) != null) {
            return nameSurfersMap.get(nameLower);
        }
        return null;
    }

}

