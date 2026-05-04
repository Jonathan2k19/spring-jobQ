package com.example.jobQ.store;

public class SQLiteJobStoreTests extends JobStoreTests {
    public SQLiteJobStoreTests() {
        super(new SQLiteJobStore());
    }
}