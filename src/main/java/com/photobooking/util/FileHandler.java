package com.photobooking.util;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.logging.Logger;
import java.util.logging.Level;
import javax.servlet.ServletContext;


public class FileHandler {
    private static final Logger LOGGER = Logger.getLogger(com.photobooking.util.FileHandler.class.getName());
    private static String DATA_DIRECTORY = "WEB-INF/data";
    private static boolean initialized = false;
    private static ServletContext servletContext = null;

    private FileHandler() {
        throw new AssertionError("Cannot be instantiated");
    }


    public static void setServletContext(ServletContext context) {
        servletContext = context;
        initialize();
    }


    public static synchronized void initialize() {
        if (initialized) {
            return;
        }

        try {
            if (servletContext != null) {
                String realPath = servletContext.getRealPath("/" + DATA_DIRECTORY);

                if (realPath != null) {
                    DATA_DIRECTORY = realPath;
                    File directory = new File(DATA_DIRECTORY);

                    if (!directory.exists()) {
                        boolean created = directory.mkdirs();
                        if (created) {
                            LOGGER.info("Created data directory: " + directory.getAbsolutePath());
                        } else {
                            LOGGER.warning("Failed to create data directory: " + directory.getAbsolutePath());
                        }
                    } else {
                        LOGGER.info("Using existing data directory: " + directory.getAbsolutePath());
                    }
                } else {
                    String userDir = System.getProperty("user.dir");
                    DATA_DIRECTORY = userDir + File.separator + "src" + File.separator + "main" +
                            File.separator + "webapp" + File.separator + "WEB-INF" +
                            File.separator + "data";

                    File directory = new File(DATA_DIRECTORY);
                    if (!directory.exists()) {
                        boolean created = directory.mkdirs();
                        if (created) {
                            LOGGER.info("Created fallback data directory: " + directory.getAbsolutePath());
                        } else {
                            LOGGER.warning("Failed to create fallback data directory: " + directory.getAbsolutePath());
                        }
                    }
                    LOGGER.info("Using fallback data directory: " + directory.getAbsolutePath());
                }
            } else {
                String userDir = System.getProperty("user.dir");
                DATA_DIRECTORY = userDir + File.separator + "src" + File.separator + "main" +
                        File.separator + "webapp" + File.separator + "WEB-INF" +
                        File.separator + "data";

                File directory = new File(DATA_DIRECTORY);
                if (!directory.exists()) {
                    boolean created = directory.mkdirs();
                    if (created) {
                        LOGGER.info("Created standalone data directory: " + directory.getAbsolutePath());
                    } else {
                        LOGGER.warning("Failed to create standalone data directory: " + directory.getAbsolutePath());
                    }
                }
                LOGGER.info("Using standalone data directory: " + directory.getAbsolutePath());
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error initializing data directory", e);
            String userDir = System.getProperty("user.dir");
            DATA_DIRECTORY = userDir + File.separator + "data";

            File directory = new File(DATA_DIRECTORY);
            if (!directory.exists()) {
                directory.mkdirs();
            }
            LOGGER.info("Using emergency fallback data directory: " + directory.getAbsolutePath());
        }

        initialized = true;
        LOGGER.info("FileHandler initialized with data directory: " + DATA_DIRECTORY);
    }


    public static boolean createDirectory(String directoryPath) {
        initialize();

        String fullPath;
        File dataDir = new File(DATA_DIRECTORY);

        if (directoryPath.startsWith(dataDir.getAbsolutePath()) || new File(directoryPath).isAbsolute()) {
            fullPath = directoryPath;
        } else {
            fullPath = DATA_DIRECTORY + File.separator + directoryPath;
        }

        File directory = new File(fullPath);
        if (!directory.exists()) {
            boolean created = directory.mkdirs();
            if (created) {
                LOGGER.info("Created directory: " + directory.getAbsolutePath());
            } else {
                LOGGER.warning("Failed to create directory: " + directory.getAbsolutePath());
            }
            return created;
        }
        return true;
    }


    public static boolean fileExists(String filePath) {
        initialize();

        String fullPath = getFullPath(filePath);
        boolean exists = new File(fullPath).exists();
        return exists;
    }


    public static boolean ensureFileExists(String filePath) {
        try {
            initialize();

            String fullPath = getFullPath(filePath);

            File file = new File(fullPath);

            if (file.getParentFile() != null && !file.getParentFile().exists()) {
                boolean dirCreated = file.getParentFile().mkdirs();
                if (dirCreated) {
                    LOGGER.info("Created directory: " + file.getParentFile().getAbsolutePath());
                } else {
                    LOGGER.warning("Could not create directory: " + file.getParentFile().getAbsolutePath());
                    return false;
                }
            }

            if (!file.exists()) {
                boolean created = file.createNewFile();
                if (created) {
                    LOGGER.info("Created new file: " + filePath);
                } else {
                    LOGGER.warning("Could not create file: " + filePath);
                }
                return created;
            }
            return true;
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error ensuring file exists: " + filePath, e);
            return false;
        }
    }


    public static boolean writeToFile(String filePath, String content, boolean append) {
        try {
            initialize();

            String fullPath = getFullPath(filePath);

            if (!ensureFileExists(fullPath)) {
                LOGGER.warning("Could not create file: " + filePath);
                return false;
            }

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(fullPath, append))) {
                writer.write(content);
            }

            LOGGER.info("Successfully wrote to file: " + filePath);
            return true;
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error writing to file: " + filePath, e);
            return false;
        }
    }


    public static List<String> readLines(String filePath) {
        List<String> lines = new ArrayList<>();

        try {
            initialize();

            String fullPath = getFullPath(filePath);
            File file = new File(fullPath);

            if (!file.exists()) {
                ensureFileExists(fullPath);
                return lines;
            }

            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error reading file: " + filePath, e);
        }

        return lines;
    }


    public static String readFileContent(String filePath) {
        try {
            initialize();

            String fullPath = getFullPath(filePath);
            File file = new File(fullPath);

            if (!file.exists()) {
                ensureFileExists(fullPath);
                return "";
            }

            byte[] bytes = new byte[(int) file.length()];
            try (FileInputStream fis = new FileInputStream(file)) {
                fis.read(bytes);
            }

            return new String(bytes, StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error reading file content: " + filePath, e);
            return "";
        }
    }


    public static boolean appendLine(String filePath, String line) {
        return writeToFile(filePath, line + System.lineSeparator(), true);
    }


    public static boolean deleteFile(String filePath) {
        initialize();

        String fullPath = getFullPath(filePath);
        File file = new File(fullPath);

        if (!file.exists()) {
            LOGGER.info("File does not exist: " + filePath);
            return true;
        }

        boolean deleted = file.delete();
        if (deleted) {
            LOGGER.info("Successfully deleted file: " + filePath);
        } else {
            LOGGER.warning("Failed to delete file: " + filePath);
        }

        return deleted;
    }


    public static boolean copyFile(String sourcePath, String destinationPath) {
        try {
            initialize();

            String fullSourcePath = getFullPath(sourcePath);
            String fullDestPath = getFullPath(destinationPath);

            File sourceFile = new File(fullSourcePath);
            File destFile = new File(fullDestPath);

            if (!sourceFile.exists()) {
                LOGGER.warning("Source file does not exist: " + sourcePath);
                return false;
            }

            if (destFile.getParentFile() != null && !destFile.getParentFile().exists()) {
                destFile.getParentFile().mkdirs();
            }

            try (
                    FileInputStream inputStream = new FileInputStream(sourceFile);
                    FileOutputStream outputStream = new FileOutputStream(destFile)
            ) {
                byte[] buffer = new byte[1024];
                int length;
                while ((length = inputStream.read(buffer)) > 0) {
                    outputStream.write(buffer, 0, length);
                }

                LOGGER.info("Successfully copied file from " + sourcePath + " to " + destinationPath);
                return true;
            }
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error copying file from " + sourcePath + " to " + destinationPath, e);
            return false;
        }
    }


    private static String getFullPath(String filePath) {
        if (new File(filePath).isAbsolute()) {
            return filePath;
        }

        if (filePath.startsWith(DATA_DIRECTORY)) {
            return filePath;
        }

        return DATA_DIRECTORY + File.separator + filePath;
    }
}