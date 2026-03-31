package com.learning.java.dsa.atlassian;

import java.util.*;

/**
 * Imagine we have a system that stores files, and these files can be grouped into collections. We are interested in knowing where our resources are being taken up.
 * For this system we would like to generate a report that lists:
 * - The total size of all files stored;
 * - The top N collections (by file size) where N can be a user-defined value
 *
 * An example input into your report generator might look like:
 * file1.txt (size: 100)
 * file2.txt (size: 200) in collection "collection1"
 * file3.txt (size: 200) in collection "collection1"
 * file4.txt (size: 300) in collection "collection2"
 * file5.txt (size: 10)
 *
 * So, basically collections are like tags and files can be tagged. We have to implement methods that can return total size of all the files added to the system and topN collections. TopN collections is based on total size of all the files tagged with particular collection. In above example "collection1" has 2 files with total size 400, "collection2" has 1 file with total size 300 and there are 2 files without any collection with total size 110.
 * Top2 collections would return ["collection1", "collection2"]
 *
 */
class File {
    String name;
    String collection;
    int size;

    public File(String fileName, String collectionName, int fileSize) {
        this.name = fileName;
        this.collection = collectionName;
        this.size = fileSize;
    }

    public String getName() {
        return name;
    }

    public int getSize() {
        return size;
    }

    public String getCollection() {
        return collection;
    }
}
class MemoryFile {
    Map<String, List<File>> collectionToFilesMap;
    int totalSize;
    public MemoryFile() {
        this.collectionToFilesMap = new HashMap<>();
        this.totalSize = 0;
    }

    public int totalSize() {
        return this.totalSize;
    }

    public void addFile(File f) {
        collectionToFilesMap.computeIfAbsent(f.getCollection(), k -> new ArrayList<>());
        collectionToFilesMap.get(f.getCollection()).add(f);
        this.addSize(f.getSize());
    }

    private void addSize(int size) {
        this.totalSize += size;
    }

//    public List<String> topN(int n) {
//        // using heap approach.
//        PriorityQueue<List<File>> pq = new PriorityQueue<>((a,b) -> calculateSize(a).compareTo(calculateSize(b)));
//        collectionToFilesMap.entrySet()
//                .stream()
//                .forEach(stringListEntry -> {
//                    if(pq.size() <= n) {
//                        pq.offer(stringListEntry.getValue());
//                    } else if(calculateSize(pq.peek()) < calculateSize(stringListEntry.getValue())) {
//                        pq.offer(stringListEntry.getValue());
//                        pq.poll();
//                    }
//                });
//    }

    private Integer calculateSize(List<File> files) {
        return files.stream()
                .mapToInt(f -> f.getSize())
                .sum();
    }
}
public class FileMapAtlassianQuestion {

    public static void main(String[] args) {

    }
}
