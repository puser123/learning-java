package com.learning.java.dsa;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.LinkedHashMap;

public class JavaUtilLibrary {
    public static void main(String[] args) {
        LinkedHashMap<Integer, Integer> map = new LinkedHashMap<>();

        map.put(1,50);
        map.put(2,100);
        map.put(1,100);
        map.put(3,150);

        map.entrySet()
                .stream().forEach(v -> System.out.println(v.getKey() + " Value: " + v.getValue()));

    }

    /*
    How to processs file
     */
    public static void processFile(String fileName) throws Exception{
        final File file = new java.io.File(fileName);
        final BufferedReader reader;

        try {
            reader = new BufferedReader(new FileReader(fileName));
        } catch (FileNotFoundException ex) {
            throw new Exception("File not found");
        }
        String input  = reader.readLine();
        while(input != null) {
            // process file
            input = reader.readLine();
        }
    }
}
