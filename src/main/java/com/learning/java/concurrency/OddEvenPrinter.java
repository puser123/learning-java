package com.learning.java.concurrency;

import java.util.concurrent.Semaphore;

/*
    This is thread synchronization problem
    There is simple odd even printer, where one thread is printing odd and other thread is printing even number,
     1. using binary semaphore.
     2. Using Object wait and Object notify.

     Udit Aggarwal Odd Even Printer.
     https://www.youtube.com/watch?v=eRNTx8k5cmA&list=PL564gOx0bCLqTolRIHIsR2JPv11w8LESW&index=16

2 thread and one thread will print even and one thread will print order

1 2 3 4 5 6 7 8 9 10 11 12


 */
// Using Object wait and notify system.

enum PrinterType {
    EVEN,
    ODD;
}
class State {
    private PrinterType printerType;

    State(PrinterType printerType) {
        this.printerType = printerType;
    }
    public PrinterType getPrinterType() {
        return printerType;
    }

    public void setPrinterType(PrinterType printerType) {
        this.printerType = printerType;
    }
}

class Printer implements Runnable {

    private PrinterType currentPrinter;
    private PrinterType nextPrinterType;
    private State state;
    private int maxValue;
    private int value;
    private int step;

    Printer(int initialValue, int step, int maxValue, State state, PrinterType currentPrinter, PrinterType nextPrinterType) {
        this.step = step;
        this.state = state;
        this.value = initialValue;
        this.maxValue = maxValue;
        this.currentPrinter =currentPrinter;
        this.nextPrinterType = nextPrinterType;
    }

    @Override
    public void run() {
        synchronized (state) {
            while(value <= maxValue) {
                while (this.currentPrinter != state.getPrinterType()) {
                    try {
                        state.wait();
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
                System.out.println(state.getPrinterType() + " :" + value);
                value += step;
                state.setPrinterType(nextPrinterType);
                state.notifyAll();
            }

        }
    }
}
// Using binary Semaphore.
class EvenPrinter implements Runnable {

    private volatile int start = 2;
    private Semaphore odd;
    private Semaphore even;

    EvenPrinter(Semaphore oddSemaphore, Semaphore evenSemaphore) {
        this.odd = oddSemaphore;
        this.even = evenSemaphore;
    }

    @Override
    public void run() {
        for(int i=0;i<100;i++) {
            try {
                even.acquire();
                System.out.println("(" + start + ":" + Thread.currentThread().getName() + ")");
                start+=2;
                odd.release();
            } catch (InterruptedException e) {
               System.out.println("Exception occurred");
            }
        }
    }
}

class OddPrinter implements Runnable {

    private volatile int start = 1;
    private Semaphore odd;
    private Semaphore even;

    OddPrinter(Semaphore oddSemaphore, Semaphore evenSemaphore) {
        this.odd = oddSemaphore;
        this.even = evenSemaphore;
    }

    @Override
    public void run() {
        for(int i=0;i<100;i++)  {
            try {
                odd.acquire();
                System.out.println("(" + start + ":" + Thread.currentThread().getName() + ")");
                start+=2;
                even.release();
            } catch (InterruptedException e) {
                System.out.println("Exception occurred");
            }
        }
    }
}


public class OddEvenPrinter {

    public static void main(String[] args) {
//        Semaphore odd = new Semaphore(1);
//        Semaphore even = new Semaphore(0);
//        Thread evenPrinter = new Thread(new EvenPrinter(odd, even));
//        Thread oddPrinter = new Thread(new OddPrinter(odd, even));
//        evenPrinter.start();
//        oddPrinter.start();

        State state = new State(PrinterType.ODD);
        Printer oddPrinter = new Printer(1, 2, 50,state, PrinterType.ODD, PrinterType.EVEN);
        Printer evenPrinter = new Printer(2, 2, 50,state, PrinterType.EVEN, PrinterType.ODD);

        final Thread oddThread = new Thread(oddPrinter);
        final Thread evenThread = new Thread(evenPrinter);
        oddThread.start();
        evenThread.start();

    }
}
