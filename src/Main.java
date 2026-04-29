import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class Main {
    static StringBuilder sb = new StringBuilder();

    public static void main(String[] args) {
        File src = new File("C:/Users/X/IdeaProjects/Games/src");
        File res = new File("C:/Users/X/IdeaProjects/Games/res");
        File savegames = new File("C:/Users/X/IdeaProjects/Games/savegames");
        File temp = new File("C:/Users/X/IdeaProjects/Games/temp");
        File mainDir = new File("C:/Users/X/IdeaProjects/Games/src/main");
        File test = new File("C:/Users/X/IdeaProjects/Games/src/test");
        File drawables = new File("C:/Users/X/IdeaProjects/Games/res/drawables");
        File vectors = new File("C:/Users/X/IdeaProjects/Games/res/vectors");
        File icons = new File("C:/Users/X/IdeaProjects/Games/res/icons");

        File mainFile = new File(mainDir, "Main.java");
        File utils = new File(mainDir, "Utils.java");
        File tempFile = new File(temp, "temp.txt");

        createDir(src);
        createDir(res);
        createDir(savegames);
        createDir(temp);
        createDir(mainDir);
        createDir(test);
        createDir(drawables);
        createDir(vectors);
        createDir(icons);

        createFile(mainFile);
        createFile(utils);
        createFile(tempFile);

        String resultString = sb.toString();

        System.out.println(resultString);

        GameProgress gp1 = new GameProgress(99, 99, 99, 99);
        GameProgress gp2 = new GameProgress(80, 80, 80, 80);
        GameProgress gp3 = new GameProgress(70, 70, 70, 70);

        saveGame("C:/Users/X/IdeaProjects/Games/savegames/save1.dat", gp1);
        saveGame("C:/Users/X/IdeaProjects/Games/savegames/save2.dat", gp2);
        saveGame("C:/Users/X/IdeaProjects/Games/savegames/save3.dat", gp3);

        List<String> listOfFiles = new ArrayList<>();
        listOfFiles.add("C:/Users/X/IdeaProjects/Games/savegames/save1.dat");
        listOfFiles.add("C:/Users/X/IdeaProjects/Games/savegames/save2.dat");
        listOfFiles.add("C:/Users/X/IdeaProjects/Games/savegames/save3.dat");

        zipFiles("C:/Users/X/IdeaProjects/Games/savegames/zip.zip", listOfFiles);

        openZip("C:/Users/X/IdeaProjects/Games/savegames/zip.zip", "C:/Users/X/IdeaProjects/Games/savegames/");

        GameProgress gp = openProgress("C:/Users/X/IdeaProjects/Games/savegames/save1.dat");

        System.out.println(gp);

        try (FileOutputStream fos = new FileOutputStream("C:/Users/X/IdeaProjects/Games/temp/temp.txt")) {
            byte[] bytes = resultString.getBytes();
            fos.write(bytes);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public static void createDir(File dir) {
        if (dir.mkdir()) {
            sb.append("[" + LocalDateTime.now() + "] " + "Directory " + dir + " has been created\n");
        } else {
            sb.append("[" + LocalDateTime.now() + "] " + "Directory" + dir + " could not be created\n");
        }
    }

    public static void createFile(File file) {
        try {
            if (file.createNewFile()) {
                sb.append("[" + LocalDateTime.now() + "] " + "File " + file.getName() + " has been created\n");
            } else {
                System.out.println("[" + LocalDateTime.now() + "] " + "File" + file.getName() + " already exists\n");
            }
        } catch (IOException e) {
            sb.append("[" + LocalDateTime.now() + "] " + e.getMessage());
        }
    }

    public static void saveGame(String path, GameProgress gp) {
        try (FileOutputStream fos = new FileOutputStream(path);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(gp);
        } catch (Exception exc) {
            System.out.println(exc.getMessage());
        }
    }

    public static void zipFiles(String pathToZip, List<String> list) {
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(pathToZip))) {
            for (String s : list) {
                File file = new File(s);
                try (FileInputStream fis = new FileInputStream(s)) {
                    ZipEntry entry = new ZipEntry(file.getName());
                    zos.putNextEntry(entry);
                    byte[] buffer = new byte[1024];
                    int length;
                    while ((length = fis.read(buffer)) > 0) {
                        zos.write(buffer, 0, length);
                    }
                    zos.closeEntry();
                } catch (Exception ex2) {
                    System.out.println(ex2.getMessage());
                }
                file.delete();
            }
        } catch (Exception ex3) {
            System.out.println(ex3.getMessage());
        }
    }

    public static void openZip(String pathToFileZip, String pathToFolder) {
        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(pathToFileZip))) {
            ZipEntry entry;
            String name;
            while ((entry = zis.getNextEntry()) != null) {
                name = entry.getName();
                FileOutputStream fos = new FileOutputStream(pathToFolder + name);
                for (int c = zis.read(); c != -1; c = zis.read()) {
                    fos.write(c);
                }
                fos.flush();
                zis.closeEntry();
                fos.close();
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    public static GameProgress openProgress(String pathToUnzipFile) {
        GameProgress gp = null;
        try (FileInputStream fis = new FileInputStream(pathToUnzipFile);
        ObjectInputStream ois = new ObjectInputStream(fis)) {
            gp = (GameProgress) ois.readObject();
        } catch (Exception ex) {
            System.out.println(ex.getMessage());
        }
        return gp;
    }
}
