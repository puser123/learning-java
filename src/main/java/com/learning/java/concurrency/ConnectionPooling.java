package com.learning.java.concurrency;

import java.util.ArrayList;
import java.util.List;

/*
    Connection pooling, object pooling pattern uses resource management
    Connection pooling is mechainsm to efficiently use resource to improve performance of applicaiton by caching, managing and reusing connection to remove server
    This prevents tearing the connection and making the connection again and again to the remote server which can reduces performance.

    Connection pooling is currnetly widly used in highly performant, available application

    Disadvantage:
        1. Increased complexity
        2. You need synchronization mechanism as connection pool is a shared resource.
 */
// Resource
class DBConnection {
    String connection;

    DBConnection(String connection) {
        this.connection = connection;
    }
}

class DBConnectionProvider {
    List<DBConnection> freeResources;
    List<DBConnection> inUseConnection;
    private static final int MAX_POOL_SIZE = 5;
    private static final int INITIAL_POOL_SIZE = 3;
    public static DBConnectionProvider instance = null;
    private DBConnectionProvider() {
        freeResources = new ArrayList<>();
        inUseConnection = new ArrayList<>();
        for(int i=0;i<this.INITIAL_POOL_SIZE;i++) {
            freeResources.add(new DBConnection("connection:"));
        }
    }

    /**
     * Why double check,
     * it make sure
     * - no overhead of lock contention
     * - ensure no double instance is created
     * - efficient way to implement thread safe singleton initialization with minimal performance impact by reducing unncessary synchronization
     * while insuring that only one instance of the class got created.
     * @return
     */
    public static DBConnectionProvider getInstance() {
        if(instance == null) {
            synchronized (DBConnectionProvider.class) {
                if(instance == null) {
                    instance = new DBConnectionProvider();
                }
            }
        }
        return instance;
    }

    /**
     * Single locking
     * - Every call of get instance will require acquiring lock which is a locking overhead.
     * - Scalability issue: due to lock contention
     * - If two thread run simultaneously  and both find instance as null , and both thread would create the instance.
     * @return
     */
    public static synchronized DBConnectionProvider getInstanceSingleLocking() {
        if(instance == null) {
            instance = new DBConnectionProvider();
        }
        return instance;
    }



    DBConnection getDBConnection() {
        if(freeResources.isEmpty() && inUseConnection.size() < MAX_POOL_SIZE) {
            freeResources.add(new DBConnection("connection"));
        }
        if(freeResources.isEmpty()) return null;
        DBConnection dbConnection = freeResources.get(freeResources.size() - 1);
        freeResources.remove(freeResources.size() -1);
        inUseConnection.add(dbConnection);
        return dbConnection;
    }

}
public class ConnectionPooling {

    public static void main(String[] args) {
        DBConnectionProvider dbConnectionProvider = DBConnectionProvider.getInstance();
    }
}
