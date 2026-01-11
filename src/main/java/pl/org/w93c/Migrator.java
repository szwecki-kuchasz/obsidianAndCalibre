package pl.org.w93c;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Migrator {

    // public static final String INPUT = "c:\\Users\\Andrzej\\Biblioteka calibre\\";
    //public static final String INPUT = "C:\\tmp\\calibre2Obsidian\\";
    //public static final String INPUT = "C:\\tmp\\calibre2Obsidian\\";
    public static final String INPUT = "L:\\"; // subst-ed
    // public static final String INPUT = "c:\\tmp\\x\\";


    //public static final String OUTPUT = "c:\\tmp\\calibInc\\";
    public static final String OUTPUT = "c:\\@data\\obsidian-vaults\\Brain2\\Biblioteka\\Calibre\\";
    public static final String AUTHOR = OUTPUT + "author.md";
    public static final String BOOK = OUTPUT + "book.md";
    SimpleDateFormat SDT = new SimpleDateFormat("yyyyMMddHHmmss");

    public void migrate() {
        File inputFolder = new File(INPUT);
        File outputFolder = new File(OUTPUT + SDT.format(new Date()) + '\\');

        System.out.println("Migration from " + inputFolder);
        System.out.println("to " + outputFolder);

        final Path authorTemplate = new File(AUTHOR).toPath();
        final Path bookTemplate = new File(BOOK).toPath();


        if (!outputFolder.exists()) {
            outputFolder.mkdir();
        }

        for (File folder : inputFolder.listFiles()) {
            if (folder.isDirectory()) {
                String authorName = folder.getName();
                File authorOutputFolder = new File(outputFolder.getPath() + File.separator + authorName);
                authorOutputFolder.mkdir();
                System.out.println("Tworzę folder " + authorOutputFolder);

                File authorNoteFile = null;

                try {
                    authorNoteFile = new File(authorOutputFolder.getPath() + File.separator + '@' + authorName + ".md");
                            Files.copy(authorTemplate,
                            authorNoteFile.toPath(),
                            StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException e) {
                    e.printStackTrace();
                }

                File coversFolder = new File(authorOutputFolder.getPath() + File.separator + "images");
                coversFolder.mkdir();

                for (File bookOnDisk : folder.listFiles()) {
                    if (bookOnDisk.isDirectory()) {
                        String bookTitle = bookOnDisk.getName();

                        Path bookNotePath = new File(authorOutputFolder.getPath() + File.separator + bookTitle + ".md").toPath();
                        try {
                            File coverFile = new File(bookOnDisk.getPath() + File.separator + "cover.jpg");
                            if (coverFile.exists()) {
                                // Resize the image
                                // Implementation for resizing image to 100x200 goes here
                                Path coverPath = new File(coversFolder.getPath() + File.separator + coverFile.getName().replace("cover", bookTitle)).toPath();

                                File targetCoverFile = coverPath.toFile();

                                try {
                                    ImageResizer.resizeImage(coverFile, targetCoverFile);
                                } catch (IOException e) {
                                    System.out.println("Błąd generowania okładki " + bookNotePath + ". Wstaw ręcznie");
                                }

                                // Files.copy(coverFile.toPath(), coverPath, StandardCopyOption.REPLACE_EXISTING);
                                // na razie rezygnujemy z szablonu
                                // Files.copy(bookTemplate, bookPath, StandardCopyOption.REPLACE_EXISTING);
                                // tworzymy MD na piechotę
                                createBookMD(true, bookOnDisk, bookNotePath, bookTitle, authorName, authorNoteFile);

                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
            }
        }
    }

    public void migrateToFolderIncrementally() {
        migrateToFolderIncrementally(OUTPUT, true);
    }

    public void migrateToFolderIncrementally(String outputFolderName, boolean really) {
        File inputFolder = new File(INPUT);
        File outputFolder = new File(outputFolderName);

        System.out.println("Migration of authors incrementally from " + inputFolder);
        System.out.println("to " + outputFolder);

        final Path authorTemplate = new File(AUTHOR).toPath();
        final Path bookTemplate = new File(BOOK).toPath();

// w migracji przyrostowej nie tworzymy folderu wyjściowego
//        if (!outputFolder.exists()) {
//            outputFolder.mkdir();
//        }

        for (File authorInputFolder : inputFolder.listFiles()) {
            if (authorInputFolder.isDirectory()) {

                String authorName = authorInputFolder.getName();

                if (authorName.startsWith(".")) {
                    // technical folders: .calnotes, .caltrash
                    System.out.println("Technical folder: " + authorName);
                    continue;
                }

                if (
                        "Jakub Wozinski".equals(authorName)
                ) {
                    System.out.println("Known exception: " + authorName);
                    continue;
                }

                File authorOutputFolder = new File(outputFolder.getPath() + File.separator + authorName);
                if (!authorOutputFolder.exists()) {
                    System.out.println("Will create authors folder " + authorOutputFolder);
                    if (really) {
                        authorOutputFolder.mkdir();
                    }
                } else {
                    // System.out.println("author folder exists " + authorName);
                }

                File authorNoteFile = null;

                try {
                    authorNoteFile = new File(authorOutputFolder.getPath() + File.separator + '@' + authorName + ".md");
                    if (!authorNoteFile.exists()) {
                        System.out.println("Will copy author note " + authorNoteFile);
                        if (really) {
                            Files.copy(authorTemplate, authorNoteFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                        }
                    } else {
                        // System.out.println("author note exists " + authorName);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

                File coversFolder = new File(authorOutputFolder.getPath() + File.separator + "images");
                if (!coversFolder.exists()) {
                    // System.out.println("Will create covers folder: "+ coversFolder);
                    if (really) {
                        coversFolder.mkdir();
                    }
                } else {
                    // System.out.println("covers folder exists " + authorName);
                }

                /* w tym miejscu mamy już pozakładane:
                    authorOutputFolder - będziemy w nim tworzyć brakujące notki książek
                    authorNoteFile - będziemy do niej dopisywać referencje nowych notek książek
                    coversFolder - będziemy do niego dokładać utworzone miniaturki okładek
                 */

                for (File bookOnDisk : authorInputFolder.listFiles()) {
                    if (bookOnDisk.isDirectory()) {
                        String bookTitle = bookOnDisk.getName();

                        Path bookNotePath = new File(authorOutputFolder.getPath() + File.separator + bookTitle + ".md").toPath();
                        try {

                            File originalCoverFile = new File(bookOnDisk.getPath() + File.separator + "cover.jpg");
                            Path targetCoverPath = new File(coversFolder.getPath() + File.separator + originalCoverFile.getName().replace("cover", bookTitle)).toPath();
                            File targetCoverFile = targetCoverPath.toFile();
                            if (originalCoverFile.exists() && !targetCoverFile.exists()) {
                                // Resize the image
                                // Implementation for resizing image to 100x200 goes here
                                try {
                                   // System.out.println("Will create miniature for " + bookTitle);
                                    if (really) {
                                        ImageResizer.resizeImage(originalCoverFile, targetCoverFile);
                                    } else {
                                        // System.out.println("make miniature " + targetCoverPath);
                                    }
                                } catch (IOException e) {
                                    System.out.println("Błąd generowania okładki " + bookNotePath + ". Wstaw ręcznie");
                                }
                            }

                            {
                               // na razie rezygnujemy z szablonu
                                // Files.copy(bookTemplate, bookPath, StandardCopyOption.REPLACE_EXISTING);
                                // tworzymy MD na piechotę
                                createBookMD(really, bookOnDisk, bookNotePath, bookTitle, authorName, authorNoteFile);
                            }

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }

            }
        }
    }

    private void insertTitleToFile(File changedFile, String bookTitle) {
        if (changedFile == null || bookTitle == null) {
            throw new IllegalArgumentException("File or title cannot be null");
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(changedFile, true))) {
            writer.newLine();
            writer.write("[["+ bookTitle + "]]");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void createBookMD(boolean really, File bookOnDisk, Path bookNotePath, String bookTitle, String authorName, File authorNoteFile) {
        String coverFileName =  bookTitle + ".jpg";
        File bookNoteFile = new File(bookNotePath.toString());
        if (bookNoteFile.exists()) {
            // System.out.println("Book note exists, omitted " + bookNoteFile);
            return;
        }

        if (really) {

            try (FileWriter writer = new FileWriter(bookNotePath.toString())) {
                writer.write(createCoverLink(coverFileName) + "\n");
                writer.write("Autor: [[@" + authorName + "]]\n");
                writer.write(getDiskLink(bookOnDisk) + "\n");
                System.out.println("book note created: " + bookNotePath);

                insertTitleToFile(authorNoteFile, bookTitle);

            } catch (IOException e) {
                System.err.println("Błąd zapisu do pliku: " + e.getMessage());
            }
        } else {
            System.out.println("Will create book note " + bookNotePath);
        }

    }

    private String getDiskLink(File bookOnDisk) {
        ;
        return "[Lokalizacja](<file:///" + bookOnDisk.toString().replace("\\", "//") + ">)";
    }

    private String createCoverLink(String coverFileName) {
        // ![|175](filename.jpeg)
        // ![[Szum (6).jpg]]
        return "![[" + coverFileName + "]]";
        // return "![|175]("+ coverFileName +")"; to nie bardzo się sprawdza
    }

}
