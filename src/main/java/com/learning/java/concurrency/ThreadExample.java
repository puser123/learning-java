package com.learning.java.concurrency;

class DataValue {
    int v = 0;
    public synchronized void inc() {
        v = v +1;
    }

    public int getV() {
        return v;
    }
}
class PrinterClass extends Thread {
    private DataValue data;
    PrinterClass(DataValue d) {
        this.data = d;
    }

    @Override
    public void run() {
        for(int i=0;i<10;i++) {
            this.data.inc();
        }
    }
}


public class ThreadExample {

    public static void main(String[] args) throws InterruptedException {
//
//        for(int i=0;i<100;i++)
//            System.out.print(i);
        DataValue d = new DataValue();

        PrinterClass printerClass1 = new PrinterClass(d);
        PrinterClass printerClass2 = new PrinterClass(d);
        //printerClass.start();
        //printerClass.join();
        printerClass1.start(); // 10 times
        printerClass2.start(); // 10 times.

        printerClass1.join();
        printerClass2.join();
        System.out.println(d.getV());
    }
}
