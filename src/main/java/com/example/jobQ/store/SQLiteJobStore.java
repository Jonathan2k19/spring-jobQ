package com.example.jobQ.store;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import com.example.jobQ.job.Job;
import com.example.jobQ.job.JobStatus;


public class SQLiteJobStore implements IJobStore, AutoCloseable {
    private Connection conn;
    private final String url = "jdbc:sqlite:jobstore.db";

    public SQLiteJobStore() {
        try (InputStream sqlSchemaStream =
                getClass().getClassLoader().getResourceAsStream("jobstore_schema.sql")) {
            if (sqlSchemaStream == null) {
                throw new IllegalArgumentException(
                        "Excepted SQL schema in src/resources/jobstore_schema.sql");
            }

            conn = DriverManager.getConnection(url);
            formatDB(sqlSchemaStream);
        } catch (final Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void formatDB(final InputStream sqlSchemaStream) throws Exception {
        final String sqlSchema = new String(sqlSchemaStream.readAllBytes(), StandardCharsets.UTF_8);

        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sqlSchema.toString());
        }
    }

    @Override
    public void cancel(final int jobId) {
        final String q = "UPDATE jobs SET cancelled=1 WHERE id=?";

        try (PreparedStatement s = conn.prepareStatement(q)) {
            s.setInt(1, jobId);
            s.executeUpdate();
        } catch (final SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean isCancelled(final int jobId) {
        final String q = "SELECT cancelled FROM jobs WHERE id=?";

        try (PreparedStatement s = conn.prepareStatement(q)) {
            s.setInt(1, jobId);

            try (ResultSet res = s.executeQuery()) {
                if (res.next()) {
                    return res.getInt(1) == 0 ? false : true;
                }
                throw new RuntimeException(
                        "Failed checking if job #" + jobId + " has been cancelled");
            } catch (final SQLException e) {
                throw new RuntimeException(e);
            }
        } catch (final SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int store(final Job job) {
        final String q = "INSERT INTO jobs "
                + "(createdAt, minSleep, maxSleep, sleptFor, status, cancelled) "
                + "VALUES (?, ?, ?, ?, ?, 0)";

        try (PreparedStatement s = conn.prepareStatement(q, Statement.RETURN_GENERATED_KEYS)) {
            s.setString(1, job.createdAt().toString());
            s.setInt(2, job.minSleep());
            s.setInt(3, job.maxSleep());
            s.setInt(4, job.sleptFor());
            s.setString(5, job.status().name());
            s.executeUpdate();

            try (ResultSet res = s.getGeneratedKeys()) {
                if (res.next()) {
                    return res.getInt(1);
                }
                throw new RuntimeException("Couldn't get job ID");
            } catch (final SQLException e) {
                throw new RuntimeException(e);
            }
        } catch (final SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Job find(final int jobId) {
        final String q = "SELECT * FROM jobs WHERE id=?";

        try (PreparedStatement s = conn.prepareStatement(q)) {
            s.setInt(1, jobId);

            try (ResultSet res = s.executeQuery()) {
                if (!res.next()) {
                    return null;
                }

                return new Job(res.getInt("id"),
                        java.time.Instant.parse(res.getString("createdAt")), res.getInt("minSleep"),
                        res.getInt("maxSleep"), res.getInt("sleptFor"),
                        JobStatus.valueOf(res.getString("status")));
            }
        } catch (final SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Integer> findAll() {
        final String q = "SELECT * FROM jobs";
        final List<Integer> jobs = new ArrayList<>();

        try (PreparedStatement s = conn.prepareStatement(q)) {
            try (ResultSet res = s.executeQuery()) {
                while (res.next()) {
                    jobs.add(res.getInt("id"));
                }
            }
            return jobs;
        } catch (final SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void update(final int jobId, final Job newJob) {
        final String q =
                "UPDATE jobs " + "SET minSleep=?, maxSleep=?, sleptFor=?, status=?" + "WHERE id=?";

        try (PreparedStatement s = conn.prepareStatement(q)) {
            s.setInt(1, newJob.minSleep());
            s.setInt(2, newJob.maxSleep());
            s.setInt(3, newJob.sleptFor());
            s.setString(4, newJob.status().name());
            s.setInt(5, jobId);
            s.executeUpdate();
        } catch (final SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void remove(final int jobId) {
        final String q = "DELETE FROM jobs WHERE id=?";

        try (PreparedStatement s = conn.prepareStatement(q)) {
            s.setInt(1, jobId);
            s.executeUpdate();
        } catch (final SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void close() throws Exception {
        if (conn != null) {
            conn.close();
        }
    }
}

