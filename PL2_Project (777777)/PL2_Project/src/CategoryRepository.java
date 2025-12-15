import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class CategoryRepository {
    private final String FILE = "Categories.txt";
    private final List<Category> categories = new ArrayList<>();

    public CategoryRepository() {
        loadFromFile();
    }

    public List<Category> getAll() {
        return new ArrayList<>(categories);
    }

    public void add(Category c) {
        if (c == null) return;
        if (!categories.contains(c)) {
            categories.add(c);
            saveToFile();
        }
    }

    public boolean contains(Category c) {
        return categories.contains(c);
    }

    public void loadFromFile() {
        categories.clear();
        File f = new File(FILE);
        if (!f.exists()) {
            saveToFile();
            return;
        }

        try (Scanner sc = new Scanner(f)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;
                try {
                    categories.add(Category.valueOf(line));
                } catch (IllegalArgumentException ex) {
                    // Ignoring unknown enum value
                    System.out.println("Unknown category in file: " + line);
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading categories: " + e.getMessage());
        }
    }

    public void saveToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE))) {
            for (Category c : categories) {
                pw.println(c.name());
            }
        } catch (Exception e) {
            System.out.println("Error saving categories: " + e.getMessage());
        }
    }
}
