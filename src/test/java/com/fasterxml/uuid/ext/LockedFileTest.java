package com.fasterxml.uuid.ext;


import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static com.fasterxml.uuid.ext.LockedFile.READ_ERROR;
import static org.junit.jupiter.api.Assertions.*;

class LockedFileTest
{
    @TempDir
    File temporaryFolder;

    @Test
    void constructor_givenNull_shouldThrowNullPointerException() throws IOException {
        NullPointerException nullPointerException = assertThrows(NullPointerException.class, () -> new LockedFile(null), "This should have thrown a null pointer exception");
        // good
    }

    @Test
    void constructor_givenEmptyFile_shouldLeaveFileAsIs() throws IOException {
        // given
        File emptyFile = Files.createTempFile(temporaryFolder.toPath(), "temp", null).toFile();

        // when
        new LockedFile(emptyFile);

        // then
        assertTrue(emptyFile.exists());
        assertTrue(emptyFile.canRead());
        assertTrue(emptyFile.canWrite());
    }

    @Test
    void constructor_givenNonExistentFile_shouldCreateANewFile() throws IOException {
        // given
        File blankFile = Files.createTempFile(temporaryFolder.toPath(), "temp", null).toFile();
        File nonExistentFile = new File(blankFile + ".nonexistent");

        if (Files.exists(nonExistentFile.toPath())) {
            fail("temp file should not exist");
        }

        // when
        new LockedFile(nonExistentFile);

        // then - the nonexistent file now exists?
        assertTrue(Files.exists(nonExistentFile.toPath()));
        assertTrue(nonExistentFile.canRead());
        assertTrue(nonExistentFile.canWrite());
    }

    @Test
    void constructor_canOnlyTakeAFile_shouldThrowFileNotFoundException() throws IOException {
        // given
        File blankFolder = Files.createTempDirectory(temporaryFolder.toPath(), "temp").toFile();

        // when
        FileNotFoundException fileNotFoundException = assertThrows(FileNotFoundException.class, () -> new LockedFile(blankFolder), "This should not succeed");
        // then
        assertEquals(
                    String.format("%s (Is a directory)", blankFolder.getPath()),
                    fileNotFoundException.getMessage()
            );
    }

    @Test
    void readStamp_givenEmptyFile_shouldReturnREADERROR() throws IOException {
        // given
        File emptyFile = Files.createTempFile(temporaryFolder.toPath(), "temp", null).toFile();

        // when
        LockedFile lockedFile = new LockedFile(emptyFile);
        long stamp = lockedFile.readStamp();

        // then
        assertEquals(READ_ERROR, stamp);
    }

    @Test
    void readStamp_givenGibberishFile_shouldReturnREADERROR() throws IOException {
        // given
        File gibberishFile = Files.createTempFile(temporaryFolder.toPath(), "temp", null).toFile();
        try(FileWriter fileWriter = new FileWriter(gibberishFile)) {
            fileWriter.write(UUID.randomUUID().toString().substring(0, 22));
            fileWriter.flush();
        }

        assertEquals(22, Files.size(gibberishFile.toPath()));

        // when
        LockedFile lockedFile = new LockedFile(gibberishFile);
        long stamp = lockedFile.readStamp();

        // then
        assertEquals(READ_ERROR, stamp);
    }

    @Test
    void readStamp_givenTimestampedFile_shouldReturnValueInside() throws IOException {
        // given
        File timeStampedFile = Files.createTempFile(temporaryFolder.toPath(), "temp", null).toFile();
        try(FileWriter fileWriter = new FileWriter(timeStampedFile)) {
            // we are faking the timestamp format
            fileWriter.write("[0x0000000000000001]");
            fileWriter.flush();
        }

        // when
        LockedFile lockedFile = new LockedFile(timeStampedFile);
        long stamp = lockedFile.readStamp();

        // then
        long expectedTimestamp = 1;
        assertEquals(expectedTimestamp, stamp);
    }

    // test for overflows
    @Test
    void readStamp_givenOverflowedDigitFile_shouldReturnREADERROR() throws IOException {
        // given
        File timeStampedFile = Files.createTempFile(temporaryFolder.toPath(), "temp", null).toFile();
        try(FileWriter fileWriter = new FileWriter(timeStampedFile)) {
            // we are faking an overflowed timestamp
            fileWriter.write("[0x10000000000000000]");
            fileWriter.flush();
        }

        // when
        LockedFile lockedFile = new LockedFile(timeStampedFile);
        long stamp = lockedFile.readStamp();

        // then
        assertEquals(READ_ERROR, stamp);
    }

    @Test
    void readStamp_givenMaxLongFile_shouldReturnLargeTimestamp() throws IOException {
        // given
        File timeStampedFile = Files.createTempFile(temporaryFolder.toPath(), "temp", null).toFile();
        try(FileWriter fileWriter = new FileWriter(timeStampedFile)) {
            // we are faking an overflowed timestamp
            fileWriter.write("[0x7fffffffffffffff]");
            fileWriter.flush();
        }

        // when
        LockedFile lockedFile = new LockedFile(timeStampedFile);
        long stamp = lockedFile.readStamp();

        // then
        assertEquals(Long.MAX_VALUE, stamp);
    }

    @Test
    void writeStamp_givenNegativeTimestamps_shouldThrowIOException() throws IOException {
        // given
        File timeStampedFile = Files.createTempFile(temporaryFolder.toPath(), "temp", null).toFile();

        // when
        LockedFile lockedFile = new LockedFile(timeStampedFile);
        IOException ioException = assertThrows(IOException.class, () -> lockedFile.writeStamp(Long.MIN_VALUE), "This should throw an exception");
        // then
        assertTrue(ioException.getMessage().contains("trying to overwrite existing value"));
        assertTrue(ioException.getMessage().contains("with an earlier timestamp"));
    }

    @Test
    void writeStamp_givenTimestampedFile_withLowerValue_shouldOverrideValue() throws IOException {
        // given
        String inputValue = "[0x0000000000000000]";
        long numericInputValue = 0L;
        long newTimestamp = ThreadLocalRandom.current().nextLong(Long.MAX_VALUE);

        File timeStampedFile = Files.createTempFile(temporaryFolder.toPath(), "temp", null).toFile();
        try(FileWriter fileWriter = new FileWriter(timeStampedFile)) {
            fileWriter.write(inputValue);
            fileWriter.flush();
        }

        // when
        LockedFile lockedFile = new LockedFile(timeStampedFile);

        lockedFile.writeStamp(newTimestamp);
        long stamp = lockedFile.readStamp();

        // then
        assertNotEquals(numericInputValue, stamp);
        assertEquals(newTimestamp, stamp);
    }

    @Test
    void writeStamp_givenNewerTimestampedFile_writeNegativeTimestamp_shouldThrowException() throws IOException {
        // given
        String inputValue = "[0x7fffffffffffffff]";
        long newTimestamp = Long.MIN_VALUE;

        File timeStampedFile = Files.createTempFile(temporaryFolder.toPath(), "temp", null).toFile();
        try(FileWriter fileWriter = new FileWriter(timeStampedFile)) {
            fileWriter.write(inputValue);
            fileWriter.flush();
        }

        // when
        LockedFile lockedFile = new LockedFile(timeStampedFile);

        IOException ioException = assertThrows(IOException.class, () -> lockedFile.writeStamp(newTimestamp), "This should throw an exception");
        // then
        assertTrue(ioException.getMessage().contains("trying to overwrite existing value"));
        assertTrue(ioException.getMessage().contains("with an earlier timestamp"));
    }

    @Test
    void writeStamp_givenTimestampedFile_writeSameTimestamp_shouldLeaveFileAlone() throws IOException {
        // given
        String inputValue = "[0x7fffffffffffffff]";
        long numericInputValue = Long.MAX_VALUE;
        long newTimestamp = Long.MAX_VALUE;

        File timeStampedFile = Files.createTempFile(temporaryFolder.toPath(), "temp", null).toFile();
        try(FileWriter fileWriter = new FileWriter(timeStampedFile)) {
            fileWriter.write(inputValue);
            fileWriter.flush();
        }

        // when
        LockedFile lockedFile = new LockedFile(timeStampedFile);

        lockedFile.writeStamp(newTimestamp);
        long stamp = lockedFile.readStamp();

        // then
        assertEquals(numericInputValue, stamp);
        assertEquals(newTimestamp, stamp);
    }
}
